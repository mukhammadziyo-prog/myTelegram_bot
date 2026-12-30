package com.ourlittleplanet.services;

import com.ourlittleplanet.model.EcoArticle;
import com.ourlittleplanet.model.EcoCategory;
import com.ourlittleplanet.repositories.EcoKnowledgeRepository;

import java.util.List;
import java.util.Optional;

public class EcoKnowledgeService {

    private final EcoKnowledgeRepository repository;

    public EcoKnowledgeService(EcoKnowledgeRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "Eco knowledge repository must not be null"
            );
        }

        this.repository = repository;
    }

    public List<EcoCategory> getAllCategories(String languageCode) {
        return repository.findAllCategories(normalizeLanguage(languageCode));
    }

    public List<EcoArticle> getArticlesByCategory(
            long categoryId,
            String languageCode
    ) {
        if (categoryId <= 0) {
            throw new IllegalArgumentException(
                    "Category ID must be positive"
            );
        }

        return repository.findArticlesByCategory(
                categoryId,
                normalizeLanguage(languageCode)
        );
    }

    public Optional<EcoArticle> getArticleById(
            long articleId,
            String languageCode
    ) {
        if (articleId <= 0) {
            throw new IllegalArgumentException(
                    "Article ID must be positive"
            );
        }

        return repository.findArticleById(
                articleId,
                normalizeLanguage(languageCode)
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