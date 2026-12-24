package com.ourlittleplanet.database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseConnectionCheck {

    public static void main(String[] args) {

        String sql = """
                SELECT
                    current_database(),
                    current_user,
                    CURRENT_TIMESTAMP
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)
        ) {

            if (resultSet.next()) {

                System.out.println("Database connection successful!");

                System.out.println(
                        "Database: " + resultSet.getString(1)
                );

                System.out.println(
                        "User: " + resultSet.getString(2)
                );

                System.out.println(
                        "Connected at: " + resultSet.getTimestamp(3)
                );
            }

        } catch (Exception e) {

            System.err.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}