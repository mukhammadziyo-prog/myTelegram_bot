package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.EcoArticle;
import com.ourlittleplanet.model.EcoCategory;

import java.util.List;
import java.util.Optional;

public interface EcoKnowledgeRepository {

    List<EcoCategory> findAllCategories(String languageCode);

    List<EcoArticle> findArticlesByCategory(
            long categoryId,
            String languageCode
    );

    Optional<EcoArticle> findArticleById(
            long articleId,
            String languageCode
    );
}