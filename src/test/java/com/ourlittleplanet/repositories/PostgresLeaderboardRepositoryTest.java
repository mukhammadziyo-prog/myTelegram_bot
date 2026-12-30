
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.TestDatabaseConnectionProvider;
import com.ourlittleplanet.model.LeaderboardEntry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class PostgresLeaderboardRepositoryTest {

    private static final AtomicLong ID_GENERATOR =
            new AtomicLong(System.currentTimeMillis() * 1000L);

    private static final List<Integer> COMPETITOR_POINTS = List.of(
            110, 110, 100, 90, 80, 70,
            60, 50, 40, 30, 20
    );

    private final TestDatabaseConnectionProvider connectionProvider =
            new TestDatabaseConnectionProvider();

    private final List<Long> userIds = new ArrayList<>();
    private final List<Long> missionIds = new ArrayList<>();
    private final List<Long> dailyMissionIds = new ArrayList<>();

    private PostgresLeaderboardRepository repository;
    private long currentUserId;

    @BeforeEach
    void setUp() throws Exception {

        repository = new PostgresLeaderboardRepository(
                connectionProvider
        );

        int dateOffset = 0;

        // Create 11 users with different scores.
        for (int points : COMPETITOR_POINTS) {

            long telegramId = nextId();
            userIds.add(telegramId);

            insertUser(telegramId);

            long missionId = insertMission(points);
            missionIds.add(missionId);

            long dailyMissionId = insertDailyMission(
                    missionId,
                    LocalDate.of(2099, 1, 1).plusDays(dateOffset++)
            );
            dailyMissionIds.add(dailyMissionId);

            insertCompletedMission(
                    telegramId,
                    dailyMissionId,
                    points
            );
        }

        // Create the current user with 1 point.
        currentUserId = nextId();
        userIds.add(currentUserId);

        insertUser(currentUserId);

        long missionId = insertMission(1);
        missionIds.add(missionId);

        long dailyMissionId = insertDailyMission(
                missionId,
                LocalDate.of(2099, 2, 1)
        );
        dailyMissionIds.add(dailyMissionId);

        insertCompletedMission(
                currentUserId,
                dailyMissionId,
                1
        );
    }

    @AfterEach
    void tearDown() throws Exception {

        try (Connection connection =
                     connectionProvider.getConnection()) {

            // User deletion cascades to user_missions.
            deleteByIds(
                    connection,
                    "DELETE FROM app_users WHERE telegram_id = ANY(?)",
                    userIds
            );

            deleteByIds(
                    connection,
                    "DELETE FROM daily_missions WHERE id = ANY(?)",
                    dailyMissionIds
            );

            deleteByIds(
                    connection,
                    "DELETE FROM missions WHERE id = ANY(?)",
                    missionIds
            );
        }
    }

    @Test
    void shouldReturnTopTenAndCurrentUserOutsideTopTen()
            throws Exception {

        List<LeaderboardEntry> entries =
                repository.findTop10WithUser(currentUserId);

        // Ten leaderboard positions plus the current user.
        assertEquals(11, entries.size());

        // The first two users have equal scores and share rank 1.
        assertEquals(1, entries.get(0).rank());
        assertEquals(1, entries.get(1).rank());

        // RANK() leaves a gap after a tie.
        assertEquals(3, entries.get(2).rank());

        long topTenCount = entries.stream()
                .filter(entry -> entry.rank() <= 10)
                .count();

        assertEquals(10, topTenCount);

        LeaderboardEntry currentUser = entries.stream()
                .filter(LeaderboardEntry::currentUser)
                .findFirst()
                .orElseThrow();

        assertEquals(currentUserId, currentUser.telegramId());
        assertEquals(12, currentUser.rank());
        assertEquals(1, currentUser.totalPoints());
        assertTrue(currentUser.currentUser());
    }

    @Test
    void shouldRejectInvalidTelegramId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.findTop10WithUser(0)
        );
    }

    private void insertUser(long telegramId) throws Exception {

        String sql = """
                INSERT INTO app_users (
                    telegram_id,
                    first_name,
                    last_name,
                    language_code
                )
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection =
                     connectionProvider.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, telegramId);
            statement.setString(2, "Leaderboard");
            statement.setString(3, "Test User");
            statement.setString(4, "en");

            statement.executeUpdate();
        }
    }

    private long insertMission(int points) throws Exception {

        String sql = """
                INSERT INTO missions (
                    code,
                    category,
                    points,
                    is_active
                )
                VALUES (?, ?, ?, TRUE)
                RETURNING id
                """;

        try (Connection connection =
                     connectionProvider.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(
                    1,
                    "leaderboard_test_" + nextId()
            );
            statement.setString(2, "testing");
            statement.setInt(3, points);

            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                return resultSet.getLong("id");
            }
        }
    }

    private long insertDailyMission(
            long missionId,
            LocalDate date
    ) throws Exception {

        String sql = """
                INSERT INTO daily_missions (
                    mission_id,
                    mission_date
                )
                VALUES (?, ?)
                RETURNING id
                """;

        try (Connection connection =
                     connectionProvider.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, missionId);
            statement.setObject(2, date);

            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                return resultSet.getLong("id");
            }
        }
    }

    private void insertCompletedMission(
            long telegramId,
            long dailyMissionId,
            int points
    ) throws Exception {

        String sql = """
                INSERT INTO user_missions (
                    telegram_id,
                    daily_mission_id,
                    status,
                    points_awarded,
                    completed_at
                )
                VALUES (?, ?, 'completed', ?, CURRENT_TIMESTAMP)
                """;

        try (Connection connection =
                     connectionProvider.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, telegramId);
            statement.setLong(2, dailyMissionId);
            statement.setInt(3, points);

            statement.executeUpdate();
        }
    }

    private void deleteByIds(
            Connection connection,
            String sql,
            List<Long> ids
    ) throws Exception {

        if (ids.isEmpty()) {
            return;
        }

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setArray(
                    1,
                    connection.createArrayOf(
                            "BIGINT",
                            ids.toArray(Long[]::new)
                    )
            );

            statement.executeUpdate();
        }
    }

    private static long nextId() {
        return ID_GENERATOR.incrementAndGet();
    }
}
