
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.TestDatabaseConnectionProvider;
import com.ourlittleplanet.model.MissionTranslation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class PostgresMissionTranslationRepositoryTest {

    private ConnectionProvider connectionProvider;
    private MissionTranslationRepository translationRepository;

    private final List<Long> createdMissionIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        connectionProvider = new TestDatabaseConnectionProvider();

        translationRepository =
                new PostgresMissionTranslationRepository(connectionProvider);
    }

    @AfterEach
    void cleanUp() throws SQLException {
        String sql = "DELETE FROM missions WHERE id = ?";

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            for (Long id : createdMissionIds) {
                statement.setLong(1, id);
                statement.addBatch();
            }

            if (!createdMissionIds.isEmpty()) {
                statement.executeBatch();
            }
        }
    }

    @Test
    void shouldFindTranslationByMissionIdAndLanguage()
            throws SQLException {

        long missionId = insertMission();

        insertTranslation(
                missionId,
                "uz",
                "Plastikni qayta ishlash",
                "Plastik chiqindilarni saralang."
        );

        var result =
                translationRepository.findByMissionIdAndLanguage(
                        missionId,
                        "uz"
                );

        assertTrue(result.isPresent());

        MissionTranslation translation = result.orElseThrow();

        assertEquals(missionId, translation.missionId());
        assertEquals("uz", translation.languageCode());
        assertEquals("Plastikni qayta ishlash", translation.title());
        assertEquals(
                "Plastik chiqindilarni saralang.",
                translation.description()
        );
    }

    @Test
    void shouldReturnAllTranslationsForMission()
            throws SQLException {

        long missionId = insertMission();

        insertTranslation(
                missionId,
                "uz",
                "Plastikni qayta ishlash",
                "Plastik chiqindilarni saralang."
        );

        insertTranslation(
                missionId,
                "en",
                "Recycle Plastic",
                "Sort plastic waste."
        );

        insertTranslation(
                missionId,
                "ru",
                "Переработка пластика",
                "Сортируйте пластиковые отходы."
        );

        List<MissionTranslation> translations =
                translationRepository.findAllByMissionId(missionId);

        assertEquals(3, translations.size());

        Set<String> languages = translations.stream()
                .map(MissionTranslation::languageCode)
                .collect(Collectors.toSet());

        assertEquals(Set.of("uz", "en", "ru"), languages);
    }

    @Test
    void shouldReturnEmptyWhenTranslationDoesNotExist()
            throws SQLException {

        long missionId = insertMission();

        var result =
                translationRepository.findByMissionIdAndLanguage(
                        missionId,
                        "en"
                );

        assertTrue(result.isEmpty());
    }

    private long insertMission() throws SQLException {

        String sql = """
            INSERT INTO missions (
                code,
                category,
                points,
                is_active
            )
            VALUES (?, ?, ?, ?)
            RETURNING id
            """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "test_mission_" + System.nanoTime());
            statement.setString(2, "recycling");
            statement.setInt(3, 20);
            statement.setBoolean(4, true);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Mission ID was not generated");
                }

                long id = resultSet.getLong("id");
                createdMissionIds.add(id);
                return id;
            }
        }
    }

    private void insertTranslation(
            long missionId,
            String languageCode,
            String title,
            String description
    ) throws SQLException {

        String sql = """
                INSERT INTO mission_translations
                    (mission_id, language_code, title, description)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, missionId);
            statement.setString(2, languageCode);
            statement.setString(3, title);
            statement.setString(4, description);

            statement.executeUpdate();
        }
    }
}
