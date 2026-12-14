package dev.chetan.nlsql.sql;

import dev.chetan.nlsql.ai.AiResult;
import dev.chetan.nlsql.ai.ClaudeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class NlToSqlService {

    private final ClaudeService claude;
    private final JdbcTemplate readOnlyJdbc;
    private final int maxRows;
    private final String systemPrompt;

    public NlToSqlService(ClaudeService claude,
                          @Value("${spring.datasource.url}") String url,
                          @Value("${app.readonly.username}") String user,
                          @Value("${app.readonly.password}") String password,
                          @Value("${app.max-rows}") int maxRows) throws IOException {
        this.claude = claude;
        this.maxRows = maxRows;

        // A separate connection as the SELECT-only ANALYST user: even if a bad query got past
        // SqlGuard, the database itself would refuse to change anything.
        this.readOnlyJdbc = new JdbcTemplate(new DriverManagerDataSource(url, user, password));
        this.readOnlyJdbc.setMaxRows(maxRows + 1);
        this.readOnlyJdbc.setQueryTimeout(5);

        String schema = new ClassPathResource("schema.sql").getContentAsString(StandardCharsets.UTF_8);
        this.systemPrompt = """
                You translate questions about a retail bank's data into SQL for an H2 database.
                Rules:
                - Write exactly one SELECT (or WITH ... SELECT) query. Never modify data.
                - Use only the tables and columns in the schema below.
                - Use CURRENT_DATE / CURRENT_TIMESTAMP for relative dates ("last week", "this month").
                - Always alias aggregate columns with readable names, and add ORDER BY where it helps.
                - Add LIMIT %d unless the question asks for a single aggregate.
                - If the question can't be answered from this schema, or asks to change data,
                  set answerable=false and explain why.

                <schema>
                %s
                </schema>
                """.formatted(maxRows, schema);
    }

    public QueryResponse ask(String question) {
        if (question == null || question.isBlank() || question.length() > 500) {
            throw new IllegalArgumentException("Question must be 1-500 characters.");
        }
        AiResult<SqlPlan> result = claude.structured(systemPrompt, question, SqlPlan.class);
        SqlPlan plan = result.value();

        if (!plan.answerable()) {
            return new QueryResponse(question, false, "", plan.explanation(), List.of(), List.of(), false,
                    result.inputTokens(), result.outputTokens(), result.latencyMs());
        }

        String sql = SqlGuard.validate(plan.sql());
        List<String> columns = new ArrayList<>();
        List<Map<String, Object>> rows = readOnlyJdbc.query(sql, (rs, rowNum) -> {
            ResultSetMetaData md = rs.getMetaData();
            if (rowNum == 0 && columns.isEmpty()) {
                for (int i = 1; i <= md.getColumnCount(); i++) columns.add(md.getColumnLabel(i));
            }
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= md.getColumnCount(); i++) row.put(md.getColumnLabel(i), rs.getObject(i));
            return row;
        });

        boolean truncated = rows.size() > maxRows;
        if (truncated) rows = rows.subList(0, maxRows);

        return new QueryResponse(question, true, sql, plan.explanation(), columns, rows, truncated,
                result.inputTokens(), result.outputTokens(), result.latencyMs());
    }
}
