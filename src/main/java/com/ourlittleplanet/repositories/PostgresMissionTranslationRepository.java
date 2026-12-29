
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.DatabaseConnection;
import com.ourlittleplanet.model.MissionTranslation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * PostgreSQL implementation of MissionTranslationRepository.
 */
public class PostgresMissionTranslationRepository
        implements MissionTranslationRepository {

    private final ConnectionProvider connectionProvider;

    public PostgresMissionTranslationRepository() {
        this(DatabaseConnection::getConnection);
    }

    public PostgresMissionTranslationRepository(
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
    public Optional<MissionTranslation> findByMissionIdAndLanguage(
            long missionId,
            String languageCode
    ) {

        String sql = """
                SELECT mission_id, language_code, title, description
                FROM mission_translations
                WHERE mission_id = ?
                  AND language_code = ?
                """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, missionId);
            statement.setString(2, languageCode);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapTranslation(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to find mission translation", e
            );
        }
    }

    @Override
    public List<MissionTranslation> findAllByMissionId(long missionId) {

        String sql = """
                SELECT mission_id, language_code, title, description
                FROM mission_translations
                WHERE mission_id = ?
                ORDER BY language_code
                """;

        List<MissionTranslation> translations = new ArrayList<>();

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, missionId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    translations.add(mapTranslation(resultSet));
                }
            }

            return translations;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to retrieve mission translations", e
            );
        }
    }

    private MissionTranslation mapTranslation(ResultSet resultSet)
            throws SQLException {

        return new MissionTranslation(
                resultSet.getLong("mission_id"),
                resultSet.getString("language_code"),
                resultSet.getString("title"),
                resultSet.getString("description")
        );
    }
}
