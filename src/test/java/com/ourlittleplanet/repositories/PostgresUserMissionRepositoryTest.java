
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.TestDatabaseConnectionProvider;
import com.ourlittleplanet.model.MissionStatus;
import com.ourlittleplanet.model.UserMission;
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
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class PostgresUserMissionRepositoryTest {

    private static final AtomicLong USER_ID_SEQUENCE =
            new AtomicLong(System.currentTimeMillis() * 1000);

    private ConnectionProvider connectionProvider;
    private UserMissionRepository userMissionRepository;

    private long firstTelegramId;
    private long secondTelegramId;

    private long dailyMissionId;
    private long missionId;

    @BeforeEach
    void setUp() throws SQLException {

        connectionProvider = new TestDatabaseConnectionProvider();

        userMissionRepository =
                new PostgresUserMissionRepository(connectionProvider);

        firstTelegramId = USER_ID_SEQUENCE.incrementAndGet();
        secondTelegramId = USER_ID_SEQUENCE.incrementAndGet();

        insertUser(firstTelegramId);
        insertUser(secondTelegramId);

        missionId = insertMission();

        dailyMissionId = insertDailyMission(
                missionId,
                LocalDate.of(2099, 1, 10)
        );
    }

    @AfterEach
    void cleanUp() throws SQLException {

        try (Connection connection = connectionProvider.getConnection()) {

            // 1. Avval user_missions yozuvlarini o'chiramiz.
            String userMissionsSql = """
                    DELETE FROM user_missions
                    WHERE telegram_id IN (?, ?)
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(userMissionsSql)) {

                statement.setLong(1, firstTelegramId);
                statement.setLong(2, secondTelegramId);
                statement.executeUpdate();
            }

            // 2. Daily mission yozuvini o'chiramiz.
            String dailyMissionSql =
                    "DELETE FROM daily_missions WHERE id = ?";

            try (PreparedStatement statement =
                         connection.prepareStatement(dailyMissionSql)) {

                statement.setLong(1, dailyMissionId);
                statement.executeUpdate();
            }

            // 3. Mission yozuvini o'chiramiz.
            String missionSql =
                    "DELETE FROM missions WHERE id = ?";

            try (PreparedStatement statement =
                         connection.prepareStatement(missionSql)) {

                statement.setLong(1, missionId);
                statement.executeUpdate();
            }

            // 4. Test foydalanuvchilarini o'chiramiz.
            String usersSql = """
                    DELETE FROM app_users
                    WHERE telegram_id IN (?, ?)
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(usersSql)) {

                statement.setLong(1, firstTelegramId);
                statement.setLong(2, secondTelegramId);
                statement.executeUpdate();
            }
        }
    }

    @Test
    void shouldAssignMissionToUser() {

        boolean assigned = userMissionRepository.assignIfAbsent(
                firstTelegramId,
                dailyMissionId
        );

        assertTrue(assigned);

        List<UserMission> userMissions =
                userMissionRepository.findAllByTelegramId(firstTelegramId);

        assertEquals(1, userMissions.size());

        UserMission userMission = userMissions.getFirst();

        assertEquals(firstTelegramId, userMission.telegramId());
        assertEquals(dailyMissionId, userMission.dailyMissionId());
        assertEquals(MissionStatus.ASSIGNED, userMission.status());
        assertEquals(0, userMission.pointsAwarded());
        assertNotNull(userMission.assignedAt());
        assertNull(userMission.completedAt());
    }

    @Test
    void shouldNotAssignSameMissionTwice() {

        assertTrue(
                userMissionRepository.assignIfAbsent(
                        firstTelegramId,
                        dailyMissionId
                )
        );

        assertFalse(
                userMissionRepository.assignIfAbsent(
                        firstTelegramId,
                        dailyMissionId
                )
        );

        assertEquals(
                1,
                userMissionRepository
                        .findAllByTelegramId(firstTelegramId)
                        .size()
        );
    }

    @Test
    void shouldNotAllowUserToAccessAnotherUsersMission() {

        userMissionRepository.assignIfAbsent(
                firstTelegramId,
                dailyMissionId
        );

        UserMission firstUsersMission =
                userMissionRepository
                        .findAllByTelegramId(firstTelegramId)
                        .getFirst();

        var result = userMissionRepository.findById(
                secondTelegramId,
                firstUsersMission.id()
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldCompleteAssignedMissionAndAwardPointsOnce() {

        userMissionRepository.assignIfAbsent(
                firstTelegramId,
                dailyMissionId
        );

        UserMission assignedMission =
                userMissionRepository
                        .findAllByTelegramId(firstTelegramId)
                        .getFirst();

        assertTrue(
                userMissionRepository.completeIfAssigned(
                        firstTelegramId,
                        assignedMission.id()
                )
        );

        assertFalse(
                userMissionRepository.completeIfAssigned(
                        firstTelegramId,
                        assignedMission.id()
                )
        );

        UserMission completedMission =
                userMissionRepository.findById(
                        firstTelegramId,
                        assignedMission.id()
                ).orElseThrow();

        assertEquals(MissionStatus.COMPLETED, completedMission.status());
        assertEquals(20, completedMission.pointsAwarded());
        assertNotNull(completedMission.completedAt());
    }

    @Test
    void shouldNotCompleteMissionAssignedToAnotherUser() {

        userMissionRepository.assignIfAbsent(
                firstTelegramId,
                dailyMissionId
        );

        UserMission assignedMission =
                userMissionRepository
                        .findAllByTelegramId(firstTelegramId)
                        .getFirst();

        assertFalse(
                userMissionRepository.completeIfAssigned(
                        secondTelegramId,
                        assignedMission.id()
                )
        );

        UserMission unchangedMission =
                userMissionRepository.findById(
                        firstTelegramId,
                        assignedMission.id()
                ).orElseThrow();

        assertEquals(
                MissionStatus.ASSIGNED,
                unchangedMission.status()
        );
    }

    @Test
    void shouldSkipAssignedMissionOnlyOnce() {

        userMissionRepository.assignIfAbsent(
                firstTelegramId,
                dailyMissionId
        );

        UserMission assignedMission =
                userMissionRepository
                        .findAllByTelegramId(firstTelegramId)
                        .getFirst();

        assertTrue(
                userMissionRepository.skipIfAssigned(
                        firstTelegramId,
                        assignedMission.id()
                )
        );

        assertFalse(
                userMissionRepository.skipIfAssigned(
                        firstTelegramId,
                        assignedMission.id()
                )
        );

        UserMission skippedMission =
                userMissionRepository.findById(
                        firstTelegramId,
                        assignedMission.id()
                ).orElseThrow();

        assertEquals(MissionStatus.SKIPPED, skippedMission.status());
        assertEquals(0, skippedMission.pointsAwarded());
        assertNull(skippedMission.completedAt());
    }

    @Test
    void shouldNotCompleteSkippedMission() {

        userMissionRepository.assignIfAbsent(
                firstTelegramId,
                dailyMissionId
        );

        UserMission assignedMission =
                userMissionRepository
                        .findAllByTelegramId(firstTelegramId)
                        .getFirst();

        assertTrue(
                userMissionRepository.skipIfAssigned(
                        firstTelegramId,
                        assignedMission.id()
                )
        );

        assertFalse(
                userMissionRepository.completeIfAssigned(
                        firstTelegramId,
                        assignedMission.id()
                )
        );

        UserMission skippedMission =
                userMissionRepository.findById(
                        firstTelegramId,
                        assignedMission.id()
                ).orElseThrow();

        assertEquals(MissionStatus.SKIPPED, skippedMission.status());
        assertEquals(0, skippedMission.pointsAwarded());
    }

    private void insertUser(long telegramId) throws SQLException {

        String sql = """
                INSERT INTO app_users
                    (telegram_id, first_name, language_code)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, telegramId);
            statement.setString(2, "Integration Test User");
            statement.setString(3, "en");

            statement.executeUpdate();
        }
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

                return resultSet.getLong("id");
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

                return resultSet.getLong("id");
            }
        }
    }
}
