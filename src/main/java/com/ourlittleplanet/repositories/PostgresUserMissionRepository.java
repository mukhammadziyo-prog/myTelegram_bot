
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.DatabaseConnection;
import com.ourlittleplanet.model.MissionStatus;
import com.ourlittleplanet.model.UserMission;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * PostgreSQL implementation of UserMissionRepository.
 */
public class PostgresUserMissionRepository
        implements UserMissionRepository {

    private final ConnectionProvider connectionProvider;

    /**
     * Default constructor for the production application.
     */
    public PostgresUserMissionRepository() {
        this(DatabaseConnection::getConnection);
    }

    /**
     * Constructor for dependency injection.
     */
    public PostgresUserMissionRepository(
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
    public boolean assignIfAbsent(
            long telegramId,
            long dailyMissionId
    ) {

        String sql = """
                INSERT INTO user_missions (
                    telegram_id,
                    daily_mission_id
                )
                VALUES (?, ?)
                ON CONFLICT (telegram_id, daily_mission_id)
                DO NOTHING
                """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, telegramId);
            statement.setLong(2, dailyMissionId);

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to assign mission to user", e
            );
        }
    }

    @Override
    public Optional<UserMission> findById(
            long telegramId,
            long userMissionId
    ) {

        String sql = """
                SELECT id, telegram_id, daily_mission_id,
                       status, points_awarded, assigned_at, completed_at
                FROM user_missions
                WHERE telegram_id = ?
                  AND id = ?
                """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, telegramId);
            statement.setLong(2, userMissionId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapUserMission(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to find user mission", e
            );
        }
    }

    @Override
    public List<UserMission> findAllByTelegramId(long telegramId) {

        String sql = """
                SELECT id, telegram_id, daily_mission_id,
                       status, points_awarded, assigned_at, completed_at
                FROM user_missions
                WHERE telegram_id = ?
                ORDER BY assigned_at DESC
                """;

        List<UserMission> userMissions = new ArrayList<>();

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, telegramId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    userMissions.add(mapUserMission(resultSet));
                }
            }

            return userMissions;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to retrieve user missions", e
            );
        }
    }

    @Override
    public boolean completeIfAssigned(
            long telegramId,
            long userMissionId
    ) {

        String sql = """
                UPDATE user_missions AS um
                SET
                    status = 'completed',
                    points_awarded = m.points,
                    completed_at = CURRENT_TIMESTAMP
                FROM daily_missions AS dm
                JOIN missions AS m
                    ON m.id = dm.mission_id
                WHERE um.daily_mission_id = dm.id
                  AND um.telegram_id = ?
                  AND um.id = ?
                  AND um.status = 'assigned'
                """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, telegramId);
            statement.setLong(2, userMissionId);

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to complete user mission", e
            );
        }
    }

    @Override
    public boolean skipIfAssigned(
            long telegramId,
            long userMissionId
    ) {

        String sql = """
                UPDATE user_missions
                SET status = 'skipped'
                WHERE telegram_id = ?
                  AND id = ?
                  AND status = 'assigned'
                """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, telegramId);
            statement.setLong(2, userMissionId);

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to skip user mission", e
            );
        }
    }

    private UserMission mapUserMission(ResultSet resultSet)
            throws SQLException {

        Timestamp assignedAt =
                resultSet.getTimestamp("assigned_at");

        Timestamp completedAt =
                resultSet.getTimestamp("completed_at");

        return new UserMission(
                resultSet.getLong("id"),
                resultSet.getLong("telegram_id"),
                resultSet.getLong("daily_mission_id"),
                MissionStatus.valueOf(
                        resultSet.getString("status").toUpperCase()
                ),
                resultSet.getInt("points_awarded"),
                assignedAt.toInstant(),
                completedAt == null ? null : completedAt.toInstant()
        );
    }
}
