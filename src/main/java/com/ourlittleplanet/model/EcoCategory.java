package com.ourlittleplanet.model;

public record EcoCategory(
        long id,
        String code,
        String title,
        String description
) {
    public EcoCategory {
        if (id <= 0) {
            throw new IllegalArgumentException("Category ID must be positive");
        }
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Category code must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Category title must not be blank");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Category description must not be blank");
        }
    }
}