package lecture.eight.student;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверяем, что схему создал Liquibase, а не Hibernate. */
@SpringBootTest
class LiquibaseMigrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void allChangeSetsAreApplied() {
        List<String> ids = jdbc.queryForList("SELECT ID FROM DATABASECHANGELOG ORDER BY ORDEREXECUTED", String.class);
        assertThat(ids).containsExactly("001-create-users", "002-create-students", "003-students-search-index");
    }

    @Test
    void tablesAndIndexExist() {
        Integer tables = jdbc.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'PUBLIC' AND TABLE_NAME IN ('USERS', 'STUDENTS')", Integer.class);
        assertThat(tables).isEqualTo(2);
        Integer index = jdbc.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.INDEXES WHERE INDEX_NAME = 'IDX_STUDENTS_SURNAME_NAME'", Integer.class);
        assertThat(index).isEqualTo(1);
    }

    @Test
    void roleColumnHasDefaultUser() {
        jdbc.update("INSERT INTO users (email, password) VALUES ('default.role@example.com', 'x')");
        String role = jdbc.queryForObject("SELECT role FROM users WHERE email = 'default.role@example.com'", String.class);
        assertThat(role).isEqualTo("USER");
        jdbc.update("DELETE FROM users WHERE email = 'default.role@example.com'");
    }
}
