
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.TestDatabaseConnectionProvider;
import com.ourlittleplanet.model.DailyMission;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresDailyMissionRepositoryTest {

    private ConnectionProvider connectionProvider;
    private DailyMissionRepository dailyMissionRepository;

    private final List<Long> createdMissionIds = new ArrayList<>();
    private final List<Long> createdDailyMissionIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        connectionProvider = new TestDatabaseConnectionProvider();

        dailyMissionRepository =
                new PostgresDailyMissionRepository(connectionProvider);
    }

    @AfterEach
    void cleanUp() throws SQLException {

        try (Connection connection = connectionProvider.getConnection()) {

            // Avval daily_missions yozuvlarini o'chiramiz.
            // Chunki ular missions jadvaliga FK orqali bog'langan.
            String dailySql = "DELETE FROM daily_missions WHERE id = ?";

            try (PreparedStatement statement =
                         connection.prepareStatement(dailySql)) {

                for (Long id : createdDailyMissionIds) {
                    statement.setLong(1, id);
                    statement.addBatch();
                }

                if (!createdDailyMissionIds.isEmpty()) {
                    statement.executeBatch();
                }
            }

            // Keyin missions yozuvlarini o'chiramiz.
            String missionSql = "DELETE FROM missions WHERE id = ?";

            try (PreparedStatement statement =
                         connection.prepareStatement(missionSql)) {

                for (Long id : createdMissionIds) {
                    statement.setLong(1, id);
                    statement.addBatch();
                }

                if (!createdMissionIds.isEmpty()) {
                    statement.executeBatch();
                }
            }
        }
    }

    @Test
    void shouldFindDailyMissionById() throws SQLException {

        long missionId = insertMission();

        LocalDate missionDate = LocalDate.of(2099, 1, 10);

        long dailyMissionId = insertDailyMission(
                missionId,
                missionDate
        );

        var result = dailyMissionRepository.findById(dailyMissionId);

        assertTrue(result.isPresent());

        DailyMission dailyMission = result.orElseThrow();

        assertEquals(dailyMissionId, dailyMission.id());
        assertEquals(missionId, dailyMission.missionId());
        assertEquals(missionDate, dailyMission.missionDate());
        assertNotNull(dailyMission.createdAt());
    }

    @Test
    void shouldFindDailyMissionsByDate() throws SQLException {

        LocalDate missionDate = LocalDate.of(2099, 2, 15);

        long firstMissionId = insertMission();
        long secondMissionId = insertMission();

        long firstDailyMissionId = insertDailyMission(
                firstMissionId,
                missionDate
        );

        long secondDailyMissionId = insertDailyMission(
                secondMissionId,
                missionDate
        );

        List<DailyMission> dailyMissions =
                dailyMissionRepository.findAllByDate(missionDate);

        assertTrue(
                dailyMissions.stream()
                        .anyMatch(item -> item.id() == firstDailyMissionId)
        );

        assertTrue(
                dailyMissions.stream()
                        .anyMatch(item -> item.id() == secondDailyMissionId)
        );
    }

    @Test
    void shouldFindDailyMissionByMissionIdAndDate()
            throws SQLException {

        long missionId = insertMission();

        LocalDate missionDate = LocalDate.of(2099, 3, 20);

        long dailyMissionId = insertDailyMission(
                missionId,
                missionDate
        );

        var result =
                dailyMissionRepository.findByMissionIdAndDate(
                        missionId,
                        missionDate
                );

        assertTrue(result.isPresent());
        assertEquals(dailyMissionId, result.orElseThrow().id());
    }

    @Test
    void shouldReturnEmptyWhenDailyMissionDoesNotExist() {

        var result = dailyMissionRepository.findById(Long.MAX_VALUE);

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

    private long insertDailyMission(
            long missionId,
            LocalDate missionDate
    ) throws SQLException {

        String sql = """
                INSERT INTO daily_missions (mission_id, mission_date)
                VALUES (?, ?)
                RETURNING id
                """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, missionId);
            statement.setObject(2, missionDate);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException(
                            "Daily mission ID was not generated"
                    );
                }

                long id = resultSet.getLong("id");
                createdDailyMissionIds.add(id);
                return id;
            }
        }
    }
}
