package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.DatabaseConnection;
import com.ourlittleplanet.model.LeaderboardEntry;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PostgresLeaderboardRepository
        implements LeaderboardRepository {

    private final ConnectionProvider connectionProvider;

    public PostgresLeaderboardRepository() {
        this(DatabaseConnection::getConnection);
    }

    public PostgresLeaderboardRepository(
            ConnectionProvider connectionProvider
    ) {
        this.connectionProvider = Objects.requireNonNull(
                connectionProvider,
                "ConnectionProvider cannot be null"
        );
    }

    @Override
    public List<LeaderboardEntry> findTop10WithUser(long telegramId) {

        if (telegramId <= 0) {
            throw new IllegalArgumentException(
                    "Telegram ID must be positive"
            );
        }

        String sql = """
                WITH user_scores AS (
                    SELECT
                        u.telegram_id,
                        u.first_name,
                        u.last_name,

                        COALESCE(
                            SUM(um.points_awarded)
                                FILTER (WHERE um.status = 'completed'),
                            0
                        ) AS total_points,

                        COUNT(um.id)
                            FILTER (WHERE um.status = 'completed')
                            AS completed_missions

                    FROM app_users AS u

                    LEFT JOIN user_missions AS um
                        ON um.telegram_id = u.telegram_id

                    GROUP BY
                        u.telegram_id,
                        u.first_name,
                        u.last_name
                ),

                ranked_users AS (
                    SELECT
                        telegram_id,
                        first_name,
                        last_name,
                        total_points,
                        completed_missions,

                        RANK() OVER (
                            ORDER BY
                                total_points DESC,
                                completed_missions DESC
                        ) AS user_rank

                    FROM user_scores
                )

                SELECT
                    user_rank,
                    telegram_id,
                    first_name,
                    last_name,
                    total_points,
                    completed_missions,
                    (telegram_id = ?) AS current_user

                FROM ranked_users

                WHERE user_rank <= 10
                   OR telegram_id = ?

                ORDER BY
                    user_rank ASC,
                    telegram_id ASC
                """;

        List<LeaderboardEntry> entries = new ArrayList<>();

        try (
                Connection connection = connectionProvider.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, telegramId);
            statement.setLong(2, telegramId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    entries.add(mapEntry(resultSet));
                }
            }

            return List.copyOf(entries);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to retrieve leaderboard from PostgreSQL",
                    e
            );
        }
    }

    private LeaderboardEntry mapEntry(ResultSet resultSet)
            throws SQLException {

        return new LeaderboardEntry(
                resultSet.getLong("user_rank"),
                resultSet.getLong("telegram_id"),
                resultSet.getString("first_name"),
                resultSet.getString("last_name"),
                resultSet.getLong("total_points"),
                resultSet.getLong("completed_missions"),
                resultSet.getBoolean("current_user")
        );
    }
}