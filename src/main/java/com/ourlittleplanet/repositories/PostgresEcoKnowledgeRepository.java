package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.DatabaseConnection;
import com.ourlittleplanet.model.EcoArticle;
import com.ourlittleplanet.model.EcoCategory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PostgresEcoKnowledgeRepository
        implements EcoKnowledgeRepository {

    private final ConnectionProvider connectionProvider;

    public PostgresEcoKnowledgeRepository() {
        this(DatabaseConnection::getConnection);
    }

    public PostgresEcoKnowledgeRepository(
            ConnectionProvider connectionProvider
    ) {
        if (connectionProvider == null) {
            throw new IllegalArgumentException(
                    "Connection provider must not be null"
            );
        }

        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<EcoCategory> findAllCategories(String languageCode) {

        String sql = """
                SELECT
                    c.id,
                    c.code,
                    t.title,
                    t.description
                FROM eco_categories c
                JOIN LATERAL (
                    SELECT title, description
                    FROM eco_category_translations
                    WHERE category_id = c.id
                      AND language_code IN (?, 'en', 'uz', 'ru')
                    ORDER BY
                        CASE
                            WHEN language_code = ? THEN 0
                            WHEN language_code = 'en' THEN 1
                            WHEN language_code = 'uz' THEN 2
                            ELSE 3
                        END
                    LIMIT 1
                ) t ON TRUE
                WHERE c.is_active = TRUE
                ORDER BY c.sort_order, c.id
                """;

        String normalizedLanguage = normalizeLanguage(languageCode);
        List<EcoCategory> categories = new ArrayList<>();

        try (
                Connection connection = connectionProvider.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, normalizedLanguage);
            statement.setString(2, normalizedLanguage);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    categories.add(new EcoCategory(
                            resultSet.getLong("id"),
                            resultSet.getString("code"),
                            resultSet.getString("title"),
                            resultSet.getString("description")
                    ));
                }
            }

            return categories;

        } catch (SQLException exception) {
            throw new RuntimeException(
                    "Failed to load eco categories",
                    exception
            );
        }
    }

    @Override
    public List<EcoArticle> findArticlesByCategory(
            long categoryId,
            String languageCode
    ) {
        if (categoryId <= 0) {
            throw new IllegalArgumentException(
                    "Category ID must be positive"
            );
        }

        String sql = """
                SELECT
                    a.id,
                    a.category_id,
                    a.code,
                    t.title,
                    t.summary,
                    t.content
                FROM eco_articles a
                JOIN LATERAL (
                    SELECT title, summary, content
                    FROM eco_article_translations
                    WHERE article_id = a.id
                      AND language_code IN (?, 'en', 'uz', 'ru')
                    ORDER BY
                        CASE
                            WHEN language_code = ? THEN 0
                            WHEN language_code = 'en' THEN 1
                            WHEN language_code = 'uz' THEN 2
                            ELSE 3
                        END
                    LIMIT 1
                ) t ON TRUE
                WHERE a.category_id = ?
                  AND a.is_active = TRUE
                ORDER BY a.sort_order, a.id
                """;

        String normalizedLanguage = normalizeLanguage(languageCode);
        List<EcoArticle> articles = new ArrayList<>();

        try (
                Connection connection = connectionProvider.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, normalizedLanguage);
            statement.setString(2, normalizedLanguage);
            statement.setLong(3, categoryId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    articles.add(mapArticle(resultSet));
                }
            }

            return articles;

        } catch (SQLException exception) {
            throw new RuntimeException(
                    "Failed to load eco articles for category " + categoryId,
                    exception
            );
        }
    }

    @Override
    public Optional<EcoArticle> findArticleById(
            long articleId,
            String languageCode
    ) {
        if (articleId <= 0) {
            throw new IllegalArgumentException(
                    "Article ID must be positive"
            );
        }

        String sql = """
                SELECT
                    a.id,
                    a.category_id,
                    a.code,
                    t.title,
                    t.summary,
                    t.content
                FROM eco_articles a
                JOIN LATERAL (
                    SELECT title, summary, content
                    FROM eco_article_translations
                    WHERE article_id = a.id
                      AND language_code IN (?, 'en', 'uz', 'ru')
                    ORDER BY
                        CASE
                            WHEN language_code = ? THEN 0
                            WHEN language_code = 'en' THEN 1
                            WHEN language_code = 'uz' THEN 2
                            ELSE 3
                        END
                    LIMIT 1
                ) t ON TRUE
                WHERE a.id = ?
                  AND a.is_active = TRUE
                """;

        String normalizedLanguage = normalizeLanguage(languageCode);

        try (
                Connection connection = connectionProvider.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, normalizedLanguage);
            statement.setString(2, normalizedLanguage);
            statement.setLong(3, articleId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapArticle(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException exception) {
            throw new RuntimeException(
                    "Failed to load eco article " + articleId,
                    exception
            );
        }
    }

    private EcoArticle mapArticle(ResultSet resultSet)
            throws SQLException {

        return new EcoArticle(
                resultSet.getLong("id"),
                resultSet.getLong("category_id"),
                resultSet.getString("code"),
                resultSet.getString("title"),
                resultSet.getString("summary"),
                resultSet.getString("content")
        );
    }

    private String normalizeLanguage(String languageCode) {
        if (languageCode == null) {
            return "en";
        }

        String normalized = languageCode.trim().toLowerCase();

        return switch (normalized) {
            case "uz", "en", "ru" -> normalized;
            default -> "en";
        };
    }
}