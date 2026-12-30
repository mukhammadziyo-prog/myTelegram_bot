package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.DatabaseConnection;
import com.ourlittleplanet.model.UserAchievement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * PostgreSQL implementation of UserAchievementRepository.
 */
public class PostgresUserAchievementRepository
        implements UserAchievementRepository {

    private final ConnectionProvider connectionProvider;

    public PostgresUserAchievementRepository() {
        this(DatabaseConnection::getConnection);
    }

    public PostgresUserAchievementRepository(
            ConnectionProvider connectionProvider
    ) {
        if (connectionProvider == null) {
            throw new IllegalArgumentException(
                    "ConnectionProvider cannot be null"
            );
        }

        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<UserAchievement> findAllByTelegramId(long telegramId) {

        validateTelegramId(telegramId);

        String sql = """
                SELECT
                    id,
                    telegram_id,
                    achievement_id,
                    unlocked_at
                FROM user_achievements
                WHERE telegram_id = ?
                ORDER BY unlocked_at, achievement_id
                """;

        List<UserAchievement> userAchievements = new ArrayList<>();

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, telegramId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    userAchievements.add(mapUserAchievement(resultSet));
                }
            }

            return userAchievements;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to retrieve user achievements",
                    e
            );
        }
    }

    @Override
    public boolean unlockIfAbsent(
            long telegramId,
            long achievementId
    ) {

        validateTelegramId(telegramId);

        if (achievementId <= 0) {
            throw new IllegalArgumentException(
                    "Achievement ID must be positive"
            );
        }

        String sql = """
                INSERT INTO user_achievements (
                    telegram_id,
                    achievement_id
                )
                VALUES (?, ?)
                ON CONFLICT (telegram_id, achievement_id)
                DO NOTHING
                """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, telegramId);
            statement.setLong(2, achievementId);

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to unlock achievement for user",
                    e
            );
        }
    }

    private UserAchievement mapUserAchievement(ResultSet resultSet)
            throws SQLException {

        Timestamp unlockedAt = resultSet.getTimestamp("unlocked_at");

        return new UserAchievement(
                resultSet.getLong("id"),
                resultSet.getLong("telegram_id"),
                resultSet.getLong("achievement_id"),
                unlockedAt.toInstant()
        );
    }

    private void validateTelegramId(long telegramId) {
        if (telegramId <= 0) {
            throw new IllegalArgumentException(
                    "Telegram ID must be positive"
            );
        }
    }
}
