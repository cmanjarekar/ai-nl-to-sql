package dev.chetan.nlsql.sql;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * First line of defence for model-written SQL: allow a single read-only query and nothing else.
 * The second line is the SELECT-only database user the query runs as.
 * Never execute LLM output against a database without both.
 */
public final class SqlGuard {

    private static final Pattern FORBIDDEN = Pattern.compile(
            "\\b(INSERT|UPDATE|DELETE|MERGE|UPSERT|DROP|ALTER|CREATE|TRUNCATE|GRANT|REVOKE|CALL|EXEC|EXECUTE"
                    + "|RUNSCRIPT|SCRIPT|BACKUP|SHUTDOWN|SET|LINK_SCHEMA|CSVWRITE|CSVREAD|FILE_READ|FILE_WRITE)\\b",
            Pattern.CASE_INSENSITIVE);

    private SqlGuard() {
    }

    /** @return the cleaned SQL, or throws if it is not a single read-only query */
    public static String validate(String sql) {
        if (sql == null || sql.isBlank()) {
            throw new UnsafeSqlException("Empty SQL.");
        }
        String cleaned = sql.strip();
        if (cleaned.endsWith(";")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1).strip();
        }
        if (cleaned.contains(";")) {
            throw new UnsafeSqlException("Only one statement is allowed.");
        }
        if (cleaned.contains("--") || cleaned.contains("/*")) {
            throw new UnsafeSqlException("SQL comments are not allowed.");
        }
        String upper = cleaned.toUpperCase(Locale.ROOT);
        if (!(upper.startsWith("SELECT") || upper.startsWith("WITH"))) {
            throw new UnsafeSqlException("Only SELECT queries are allowed.");
        }
        // Check keywords outside string literals so WHERE payee_name = 'Delete Ltd' is still allowed.
        String withoutLiterals = cleaned.replaceAll("'([^']|'')*'", "''");
        var m = FORBIDDEN.matcher(withoutLiterals);
        if (m.find()) {
            throw new UnsafeSqlException("Keyword not allowed: " + m.group(1).toUpperCase(Locale.ROOT));
        }
        return cleaned;
    }

    public static class UnsafeSqlException extends IllegalArgumentException {
        public UnsafeSqlException(String message) {
            super("Rejected SQL: " + message);
        }
    }
}
