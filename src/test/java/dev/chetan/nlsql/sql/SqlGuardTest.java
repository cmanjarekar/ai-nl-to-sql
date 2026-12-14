package dev.chetan.nlsql.sql;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SqlGuardTest {

    @Test
    void allowsSimpleSelectAndStripsTrailingSemicolon() {
        assertThat(SqlGuard.validate("SELECT * FROM payments;")).isEqualTo("SELECT * FROM payments");
    }

    @Test
    void allowsCteQueries() {
        assertThat(SqlGuard.validate("WITH f AS (SELECT * FROM payments) SELECT COUNT(*) FROM f"))
                .startsWith("WITH");
    }

    @Test
    void allowsForbiddenWordsInsideStringLiterals() {
        assertThat(SqlGuard.validate("SELECT * FROM payments WHERE payee_name = 'Delete Ltd'"))
                .contains("Delete Ltd");
    }

    @Test
    void allowsColumnNamesThatContainKeywords() {
        assertThat(SqlGuard.validate("SELECT created_at FROM payments")).isNotBlank();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "DELETE FROM payments",
            "SELECT 1; DROP TABLE payments",
            "UPDATE accounts SET balance = 0",
            "SELECT * FROM payments -- sneaky",
            "SELECT * FROM payments /* x */",
            "WITH x AS (SELECT 1) DELETE FROM payments",
            "SELECT FILE_READ('/etc/passwd')",
            "CALL SHUTDOWN()",
            ""
    })
    void rejectsUnsafeSql(String sql) {
        assertThatThrownBy(() -> SqlGuard.validate(sql)).isInstanceOf(SqlGuard.UnsafeSqlException.class);
    }
}
