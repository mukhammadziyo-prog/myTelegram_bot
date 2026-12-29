package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.DatabaseConnection;
import com.ourlittleplanet.model.UserStatistics;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;

public class PostgresUserStatisticsRepository
        implements UserStatisticsRepository {

    private final ConnectionProvider connectionProvider;

    public PostgresUserStatisticsRepository() {
        this(DatabaseConnection::getConnection);
    }

    public PostgresUserStatisticsRepository(
            ConnectionProvider connectionProvider
    ) {
        this.connectionProvider = Objects.requireNonNull(
                connectionProvider,
                "ConnectionProvider must not be null"
        );
    }

    @Override
    public Optional<UserStatistics> findByTelegramId(long telegramId) {

        if (telegramId <= 0) {
            throw new IllegalArgumentException(
                    "Telegram ID must be positive"
            );
        }

        String sql = """
                SELECT
                    COALESCE(
                        SUM(um.points_awarded)
                            FILTER (WHERE um.status = 'completed'),
                        0
                    ) AS total_points,

                    COUNT(um.id)
                        FILTER (WHERE um.status = 'completed')
                        AS completed_missions,

                    COUNT(um.id)
                        FILTER (WHERE um.status = 'assigned')
                        AS active_missions,

                    COUNT(um.id)
                        FILTER (WHERE um.status = 'skipped')
                        AS skipped_missions

                FROM app_users AS u

                LEFT JOIN user_missions AS um
                    ON um.telegram_id = u.telegram_id

                WHERE u.telegram_id = ?

                GROUP BY u.telegram_id
                """;

        try (
                Connection connection = connectionProvider.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setLong(1, telegramId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (!resultSet.next()) {
                    return Optional.empty();
                }

                UserStatistics statistics = new UserStatistics(
                        resultSet.getLong("telegram_id"),
                        resultSet.getLong("total_points"),
                        resultSet.getLong("completed_missions"),
                        resultSet.getLong("active_missions"),
                        resultSet.getLong("skipped_missions")
                );

                return Optional.of(statistics);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to retrieve user statistics",
                    e
            );
        }
    }
}