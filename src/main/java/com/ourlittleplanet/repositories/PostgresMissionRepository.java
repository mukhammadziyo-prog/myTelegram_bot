
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.DatabaseConnection;
import com.ourlittleplanet.model.Mission;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * PostgreSQL implementation of MissionRepository.
 */
public class PostgresMissionRepository implements MissionRepository {

    private final ConnectionProvider connectionProvider;

    /**
     * Default constructor for the production application.
     */
    public PostgresMissionRepository() {
        this(DatabaseConnection::getConnection);
    }

    /**
     * Constructor for dependency injection.
     */
    public PostgresMissionRepository(ConnectionProvider connectionProvider) {
        if (connectionProvider == null) {
            throw new IllegalArgumentException(
                    "ConnectionProvider cannot be null"
            );
        }

        this.connectionProvider = connectionProvider;
    }

    @Override
    public Optional<Mission> findById(long id) {

        String sql = """
                SELECT id, category, points, is_active, created_at
                FROM missions
                WHERE id = ?
                """;

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapMission(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to find mission in PostgreSQL", e
            );
        }
    }

    @Override
    public List<Mission> findAllActive() {

        String sql = """
                SELECT id, category, points, is_active, created_at
                FROM missions
                WHERE is_active = TRUE
                ORDER BY id
                """;

        List<Mission> missions = new ArrayList<>();

        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                missions.add(mapMission(resultSet));
            }

            return missions;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to retrieve active missions from PostgreSQL", e
            );
        }
    }

    private Mission mapMission(ResultSet resultSet) throws SQLException {

        Timestamp createdAt = resultSet.getTimestamp("created_at");

        return new Mission(
                resultSet.getLong("id"),
                resultSet.getString("category"),
                resultSet.getInt("points"),
                resultSet.getBoolean("is_active"),
                createdAt.toInstant()
        );
    }
}
