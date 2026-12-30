
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.TestDatabaseConnectionProvider;
import com.ourlittleplanet.model.Mission;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresMissionRepositoryTest {

    private ConnectionProvider connectionProvider;
    private MissionRepository missionRepository;

    private final List<Long> createdMissionIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        connectionProvider = new TestDatabaseConnectionProvider();

        missionRepository =
                new PostgresMissionRepository(connectionProvider);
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
    void shouldFindMissionById() throws SQLException {

        long missionId = insertMission(
                "recycling",
                20,
                true
        );

        var result = missionRepository.findById(missionId);

        assertTrue(result.isPresent());

        Mission mission = result.orElseThrow();

        assertEquals(missionId, mission.id());
        assertEquals("recycling", mission.category());
        assertEquals(20, mission.points());
        assertTrue(mission.active());
        assertNotNull(mission.createdAt());
    }

    @Test
    void shouldReturnOnlyActiveMissions() throws SQLException {

        insertMission("recycling", 20, true);
        insertMission("transport", 15, true);
        insertMission("energy", 10, false);

        List<Mission> activeMissions =
                missionRepository.findAllActive();

        assertFalse(activeMissions.isEmpty());

        assertTrue(
                activeMissions.stream()
                        .allMatch(Mission::active)
        );

        assertTrue(
                activeMissions.stream()
                        .anyMatch(mission ->
                                mission.category().equals("recycling"))
        );
    }

    @Test
    void shouldReturnEmptyWhenMissionDoesNotExist() {

        var result = missionRepository.findById(Long.MAX_VALUE);

        assertTrue(result.isEmpty());
    }

    private long insertMission(
            String category,
            int points,
            boolean isActive
    ) throws SQLException {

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

        String code = "test_" + category + "_" + System.nanoTime();

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, code);
            statement.setString(2, category);
            statement.setInt(3, points);
            statement.setBoolean(4, isActive);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Mission ID was not generated");
                }

                return resultSet.getLong("id");
            }
        }
    }
}
