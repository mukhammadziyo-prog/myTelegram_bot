package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.DatabaseConnection;
import com.ourlittleplanet.model.Achievement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * PostgreSQL implementation of AchievementRepository.
 */
public class PostgresAchievementRepository implements AchievementRepository {

    private final ConnectionProvider connectionProvider;

    public PostgresAchievementRepository() {
        this(DatabaseConnection::getConnection);
    }

    public PostgresAchievementRepository(ConnectionProvider connectionProvider) {
        if (connectionProvider == null) {
            throw new IllegalArgumentException(
                    "ConnectionProvider cannot be null"
            );
        }

        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<Achievement> findAllActive(String languageCode) {

        String normalizedLanguage = normalizeLanguage(languageCode);

        String sql = """
                SELECT
                    a.id,
                    a.code,
                    a.required_completed_missions,
                    t.title,
                    t.description
                FROM achievements AS a
                JOIN achievement_translations AS t
                    ON t.achievement_id = a.id
                WHERE a.is_active = TRUE
                  AND t.language_code = ?
                ORDER BY a.required_completed_missions, a.id
                """;

        List<Achievement> achievements = new ArrayList<>();

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, normalizedLanguage);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    achievements.add(mapAchievement(resultSet));
                }
            }

            return achievements;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to retrieve active achievements from PostgreSQL",
                    e
            );
        }
    }

    private String normalizeLanguage(String languageCode) {

        if (languageCode == null || languageCode.isBlank()) {
            return "en";
        }

        String normalized = languageCode
                .trim()
                .toLowerCase(Locale.ROOT)
                .split("[-_]", 2)[0];

        return switch (normalized) {
            case "uz", "ru" -> normalized;
            default -> "en";
        };
    }

    private Achievement mapAchievement(ResultSet resultSet)
            throws SQLException {

        return new Achievement(
                resultSet.getLong("id"),
                resultSet.getString("code"),
                resultSet.getInt("required_completed_missions"),
                resultSet.getString("title"),
                resultSet.getString("description")
        );
    }
}
