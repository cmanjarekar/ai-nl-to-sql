# Ask the Bank Database: Natural Language → SQL with Claude

Type a question such as *"Which customers had failed payments last week?"*. **Claude** writes the SQL, the app checks that it is safe, runs it as a **read-only** database user and shows the results with a plain-English explanation.

Built with **Java 21, Spring Boot 3, H2 and the official [Anthropic Java SDK](https://github.com/anthropics/anthropic-sdk-java)**. The demo database is a small synthetic retail bank: customers, accounts and payments across FPS, BACS, CHAPS and card.

## What this project demonstrates

| Skill | Where |
|---|---|
| Giving an LLM **schema context** (the real `schema.sql`, comments included) | [`NlToSqlService`](src/main/java/dev/chetan/nlsql/sql/NlToSqlService.java) |
| **Structured outputs** with an explicit "can't answer" path | [`SqlPlan`](src/main/java/dev/chetan/nlsql/sql/SqlPlan.java) |
| **Guardrails / defence in depth** for executing model output | [`SqlGuard`](src/main/java/dev/chetan/nlsql/sql/SqlGuard.java) + SELECT-only `ANALYST` user + row limit + query timeout |
| Security unit tests (injection, multi-statement, comment tricks) | [`SqlGuardTest`](src/test/java/dev/chetan/nlsql/sql/SqlGuardTest.java) |
| Handling model mistakes (bad column names) gracefully | `QueryController.sqlFailed` |

## Safety layers

Never run LLM-generated SQL directly. This app uses four independent controls:

1. **Prompt rules:** Claude is told to write only one SELECT and to refuse write requests (`answerable=false`).
2. **`SqlGuard`:** rejects anything that isn't a single `SELECT`/`WITH` query, any SQL comments, and dangerous keywords outside string literals.
3. **Database permissions:** queries run as `ANALYST`, which only has `GRANT SELECT`. A query that slipped past the guard still couldn't change data.
4. **Resource limits:** max 200 rows and a 5-second query timeout.

Try *"Delete all failed payments"* in the UI to see layer 1 in action.

## Run it

Prerequisites: JDK 21+ and Maven (or import into Eclipse/IntelliJ as a Maven project).

```bash
ant auth login                       # or: export ANTHROPIC_API_KEY=sk-ant-...
mvn spring-boot:run
```

Open http://localhost:8084 and click one of the example questions.

API:
```bash
curl -X POST http://localhost:8084/api/ask -H "Content-Type: application/json" \
     -d '{"question":"Top 5 customers by total balance"}'
```

## Ideas to extend

- Point it at PostgreSQL with a real read-only role
- Ask Claude for a chart type as well, and render the results as a chart
- Self-correction: if the SQL fails, send the error back to Claude once and let it fix the query
- A text-to-SQL eval: 20 questions with expected result sets, scored by comparing results rather than SQL text
