
package com.ourlittleplanet.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class TestDatabaseConnectionProvider
        implements ConnectionProvider {

    private final String url;
    private final String username;
    private final String password;

    public TestDatabaseConnectionProvider() {
        this.url = requireEnvironmentVariable("TEST_DB_URL");
        this.username = requireEnvironmentVariable("TEST_DB_USERNAME");
        this.password = requireEnvironmentVariable("TEST_DB_PASSWORD");

        String jdbcTarget = url.split("\\?", 2)[0];

        if (!jdbcTarget.endsWith("/our_little_planet_test")) {
            throw new IllegalStateException(
                    "Integration tests must use our_little_planet_test database!"
            );
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    private static String requireEnvironmentVariable(String name) {
        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    name + " environment variable is not configured!"
            );
        }

        return value.trim();
    }
}
