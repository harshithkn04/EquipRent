package com.equiprent.config;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class FlywayMigrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateUsersTableThroughFlyway() {

        Long usersTableCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM information_schema.tables
                WHERE table_schema = DATABASE()
                  AND table_name = 'users'
                """,
                Long.class
        );

        assertEquals(1L, usersTableCount);

        List<String> columns = jdbcTemplate.queryForList(
                """
                SELECT column_name
                FROM information_schema.columns
                WHERE table_schema = DATABASE()
                  AND table_name = 'users'
                """,
                String.class
        );

        assertTrue(columns.containsAll(List.of(
                "id",
                "name",
                "email",
                "password_hash",
                "phone",
                "role",
                "email_verified",
                "phone_verified",
                "account_status",
                "created_at",
                "updated_at"
        )));

        Long migrationCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM flyway_schema_history
                WHERE version = '1'
                  AND success = 1
                """,
                Long.class
        );

        assertEquals(1L, migrationCount);
    }
}