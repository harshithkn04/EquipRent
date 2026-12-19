package com.equiprent.config;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class DatabaseConnectionTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void shouldConnectToMySqlTestDatabase() throws Exception {

        try (
                Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(
                        "SELECT DATABASE(), CURRENT_USER(), @@session.time_zone"
                )
        ) {

            assertTrue(connection.isValid(5));
            assertTrue(result.next());

            assertEquals(
                    "equipment_rental_test",
                    result.getString(1)
            );

            assertEquals(
                    "equiprent_test@127.0.0.1",
                    result.getString(2)
            );

            assertEquals(
                    "+00:00",
                    result.getString(3)
            );
        }
    }
}