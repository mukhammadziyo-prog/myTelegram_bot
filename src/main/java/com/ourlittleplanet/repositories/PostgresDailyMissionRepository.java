
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.DatabaseConnection;
import com.ourlittleplanet.model.DailyMission;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

/**
 * PostgreSQL implementation of DailyMissionRepository.
 */
public class PostgresDailyMissionRepository
        implements DailyMissionRepository {

    private final ConnectionProvider connectionProvider;

    public PostgresDailyMissionRepository() {
        this(DatabaseConnection::getConnection);
    }

    public PostgresDailyMissionRepository(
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
    public Optional<DailyMission> findById(long id) {

        String sql = """
                SELECT id, mission_id, mission_date, created_at
                FROM daily_missions
                WHERE id = ?
                """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapDailyMission(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to find daily mission", e
            );
        }
    }

    @Override
    public List<DailyMission> findAllByDate(LocalDate date) {

        String sql = """
                SELECT id, mission_id, mission_date, created_at
                FROM daily_missions
                WHERE mission_date = ?
                ORDER BY id
                """;

        List<DailyMission> dailyMissions = new ArrayList<>();

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, date);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    dailyMissions.add(mapDailyMission(resultSet));
                }
            }

            return dailyMissions;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to retrieve daily missions by date", e
            );
        }
    }

    @Override
    public Optional<DailyMission> findByMissionIdAndDate(
            long missionId,
            LocalDate date
    ) {

        String sql = """
                SELECT id, mission_id, mission_date, created_at
                FROM daily_missions
                WHERE mission_id = ?
                  AND mission_date = ?
                """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, missionId);
            statement.setObject(2, date);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapDailyMission(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to find daily mission by mission ID and date", e
            );
        }
    }


    @Override
    public boolean createIfAbsent(long missionId, LocalDate date) {
        if (missionId <= 0) {
            throw new IllegalArgumentException("Mission ID must be positive");
        }

        Objects.requireNonNull(date, "Date cannot be null");

        String sql = """
            INSERT INTO daily_missions (mission_id, mission_date)
            VALUES (?, ?)
            ON CONFLICT (mission_id, mission_date) DO NOTHING
            """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, missionId);
            statement.setObject(2, date);

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to create daily mission", e
            );
        }
    }


    private DailyMission mapDailyMission(ResultSet resultSet)
            throws SQLException {

        Timestamp createdAt = resultSet.getTimestamp("created_at");

        return new DailyMission(
                resultSet.getLong("id"),
                resultSet.getLong("mission_id"),
                resultSet.getObject("mission_date", LocalDate.class),
                createdAt.toInstant()

        );


    }



}
