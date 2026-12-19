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
class UserProfileMigrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateUserProfilesTableThroughFlyway() {

        Long tableCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM information_schema.tables
                WHERE table_schema = DATABASE()
                  AND table_name = 'user_profiles'
                """,
                Long.class
        );

        assertEquals(1L, tableCount);

        List<String> columns = jdbcTemplate.queryForList(
                """
                SELECT column_name
                FROM information_schema.columns
                WHERE table_schema = DATABASE()
                  AND table_name = 'user_profiles'
                """,
                String.class
        );

        assertTrue(columns.containsAll(List.of(
                "id",
                "user_id",
                "profile_image_url",
                "bio",
                "city",
                "locality",
                "created_at",
                "updated_at"
        )));

        Long foreignKeyCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM information_schema.key_column_usage
                WHERE table_schema = DATABASE()
                  AND table_name = 'user_profiles'
                  AND column_name = 'user_id'
                  AND referenced_table_schema = DATABASE()
                  AND referenced_table_name = 'users'
                  AND referenced_column_name = 'id'
                """,
                Long.class
        );

        assertEquals(1L, foreignKeyCount);

        Long migrationCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM flyway_schema_history
                WHERE version = '2'
                  AND success = 1
                """,
                Long.class
        );

        assertEquals(1L, migrationCount);
    }
}