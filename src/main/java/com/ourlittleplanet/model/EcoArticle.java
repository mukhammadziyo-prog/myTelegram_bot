package com.ourlittleplanet.model;

public record EcoArticle(
        long id,
        long categoryId,
        String code,
        String title,
        String summary,
        String content
) {
    public EcoArticle {
        if (id <= 0) {
            throw new IllegalArgumentException("Article ID must be positive");
        }
        if (categoryId <= 0) {
            throw new IllegalArgumentException("Category ID must be positive");
        }
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Article code must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Article title must not be blank");
        }
        if (summary == null || summary.isBlank()) {
            throw new IllegalArgumentException("Article summary must not be blank");
        }
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Article content must not be blank");
        }
    }
}