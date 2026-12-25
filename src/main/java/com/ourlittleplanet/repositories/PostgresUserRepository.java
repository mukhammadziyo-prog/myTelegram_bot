
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.DatabaseConnection;
import com.ourlittleplanet.model.AppUser;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

public class PostgresUserRepository implements UserRepository {

    @Override
    public boolean saveIfAbsent(AppUser user) {

        String sql = """
                INSERT INTO app_users (
                    telegram_id,
                    first_name,
                    last_name,
                    username,
                    language_code
                )
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (telegram_id) DO NOTHING
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, user.telegramId());
            statement.setString(2, user.firstName());
            statement.setString(3, user.lastName());
            statement.setString(4, user.username());
            statement.setString(5, user.languageCode());

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save user to PostgreSQL", e);
        }
    }

    @Override
    public boolean updateProfile(AppUser user) {

        String sql = """
            UPDATE app_users
            SET
                first_name = ?,
                last_name = ?,
                username = ?,
                language_code = ?
            WHERE telegram_id = ?
            """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, user.firstName());
            statement.setString(2, user.lastName());
            statement.setString(3, user.username());
            statement.setString(4, user.languageCode());
            statement.setLong(5, user.telegramId());

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to update user profile in PostgreSQL", e
            );
        }
    }

    @Override
    public Optional<AppUser> findByTelegramId(long telegramId) {

        String sql = """
                SELECT
                    telegram_id,
                    first_name,
                    last_name,
                    username,
                    language_code,
                    registered_at
                FROM app_users
                WHERE telegram_id = ?
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, telegramId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    Timestamp registeredAt =
                            resultSet.getTimestamp("registered_at");

                    AppUser user = new AppUser(
                            resultSet.getLong("telegram_id"),
                            resultSet.getString("first_name"),
                            resultSet.getString("last_name"),
                            resultSet.getString("username"),
                            resultSet.getString("language_code"),
                            registeredAt.toInstant()
                    );

                    return Optional.of(user);
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user in PostgreSQL", e);
        }
    }
}
