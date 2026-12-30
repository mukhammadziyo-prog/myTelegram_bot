package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.TestDatabaseConnectionProvider;
import com.ourlittleplanet.model.UserStatistics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class PostgresUserStatisticsRepositoryTest {

    private static final AtomicLong ID_GENERATOR =
            new AtomicLong(System.currentTimeMillis() * 1000);

    private final TestDatabaseConnectionProvider connectionProvider =
            new TestDatabaseConnectionProvider();

    private PostgresUserStatisticsRepository statisticsRepository;

    private long emptyUserId;
    private long statisticsUserId;
    private long missionId;

    private final List<Long> dailyMissionIds = new ArrayList<>();

    @BeforeEach
    void setUp() throws Exception {

        statisticsRepository =
                new PostgresUserStatisticsRepository(connectionProvider);

        emptyUserId = nextId();
        statisticsUserId = nextId();

        insertUser(emptyUserId);
        insertUser(statisticsUserId);

        missionId = insertMission();

        for (int i = 0; i < 4; i++) {
            dailyMissionIds.add(
                    insertDailyMission(LocalDate.of(2099, 1, 10 + i))
            );
        }
    }

    @AfterEach
    void tearDown() throws Exception {

        try (Connection connection = connectionProvider.getConnection()) {

            String deleteUserMissions = """
                    DELETE FROM user_missions
                    WHERE telegram_id IN (?, ?)
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(deleteUserMissions)) {

                statement.setLong(1, emptyUserId);
                statement.setLong(2, statisticsUserId);
                statement.executeUpdate();
            }

            String deleteDailyMissions = """
                    DELETE FROM daily_missions
                    WHERE id = ANY(?)
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(deleteDailyMissions)) {

                statement.setArray(
                        1,
                        connection.createArrayOf(
                                "BIGINT",
                                dailyMissionIds.toArray()
                        )
                );

                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM missions WHERE id = ?"
            )) {
                statement.setLong(1, missionId);
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM app_users WHERE telegram_id IN (?, ?)"
            )) {
                statement.setLong(1, emptyUserId);
                statement.setLong(2, statisticsUserId);
                statement.executeUpdate();
            }
        }
    }

    @Test
    void shouldReturnZeroStatisticsForUserWithoutMissions() {

        Optional<UserStatistics> result =
                statisticsRepository.findByTelegramId(emptyUserId);

        assertTrue(result.isPresent());

        UserStatistics statistics = result.orElseThrow();

        assertEquals(emptyUserId, statistics.telegramId());
        assertEquals(0, statistics.totalPoints());
        assertEquals(0, statistics.completedMissions());
        assertEquals(0, statistics.activeMissions());
        assertEquals(0, statistics.skippedMissions());
    }

    @Test
    void shouldCalculateUserStatisticsCorrectly() throws Exception {

        insertUserMission(
                statisticsUserId,
                dailyMissionIds.get(0),
                "completed",
                10
        );

        insertUserMission(
                statisticsUserId,
                dailyMissionIds.get(1),
                "completed",
                15
        );

        insertUserMission(
                statisticsUserId,
                dailyMissionIds.get(2),
                "assigned",
                0
        );

        insertUserMission(
                statisticsUserId,
                dailyMissionIds.get(3),
                "skipped",
                0
        );

        Optional<UserStatistics> result =
                statisticsRepository.findByTelegramId(statisticsUserId);

        assertTrue(result.isPresent());

        UserStatistics statistics = result.orElseThrow();

        assertEquals(statisticsUserId, statistics.telegramId());
        assertEquals(25, statistics.totalPoints());
        assertEquals(2, statistics.completedMissions());
        assertEquals(1, statistics.activeMissions());
        assertEquals(1, statistics.skippedMissions());
    }

    @Test
    void shouldReturnEmptyWhenUserDoesNotExist() {

        long unknownTelegramId = nextId();

        Optional<UserStatistics> result =
                statisticsRepository.findByTelegramId(unknownTelegramId);

        assertTrue(result.isEmpty());
    }

    private void insertUser(long telegramId) throws Exception {

        String sql = """
                INSERT INTO app_users (
                    telegram_id,
                    first_name,
                    language_code
                )
                VALUES (?, ?, ?)
                """;

        try (
                Connection connection = connectionProvider.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, telegramId);
            statement.setString(2, "Statistics Test User");
            statement.setString(3, "en");

            statement.executeUpdate();
        }
    }

    private long insertMission() throws Exception {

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

        try (
                Connection connection = connectionProvider.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, "statistics_test_" + nextId());
            statement.setString(2, "recycling");
            statement.setInt(3, 20);
            statement.setBoolean(4, true);

            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                return resultSet.getLong("id");
            }
        }
    }

    private long insertDailyMission(LocalDate date) throws Exception {

        String sql = """
                INSERT INTO daily_missions (
                    mission_id,
                    mission_date
                )
                VALUES (?, ?)
                RETURNING id
                """;

        try (
                Connection connection = connectionProvider.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, missionId);
            statement.setObject(2, date);

            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                return resultSet.getLong("id");
            }
        }
    }

    private void insertUserMission(
            long telegramId,
            long dailyMissionId,
            String status,
            int pointsAwarded
    ) throws Exception {

        String sql = """
                INSERT INTO user_missions (
                    telegram_id,
                    daily_mission_id,
                    status,
                    points_awarded,
                    assigned_at,
                    completed_at
                )
                VALUES (
                    ?, ?, ?, ?, CURRENT_TIMESTAMP,
                    CASE
                        WHEN ? = 'completed' THEN CURRENT_TIMESTAMP
                        ELSE NULL
                    END
                )
                """;

        try (
                Connection connection = connectionProvider.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, telegramId);
            statement.setLong(2, dailyMissionId);
            statement.setString(3, status);
            statement.setInt(4, pointsAwarded);
            statement.setString(5, status);

            statement.executeUpdate();
        }
    }

    private static long nextId() {
        return ID_GENERATOR.incrementAndGet();
    }
}