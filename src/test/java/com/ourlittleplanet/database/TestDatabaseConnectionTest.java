
package com.ourlittleplanet.database;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TestDatabaseConnectionTest {

    @Test
    void shouldConnectToTestDatabase() throws SQLException {

        ConnectionProvider provider =
                new TestDatabaseConnectionProvider();

        String sql = "SELECT current_database()";

        try (Connection connection = provider.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (!resultSet.next()) {
                throw new SQLException(
                        "Database name was not returned"
                );
            }

            String databaseName = resultSet.getString(1);

            assertEquals(
                    "our_little_planet_test",
                    databaseName
            );
        }
    }
}
