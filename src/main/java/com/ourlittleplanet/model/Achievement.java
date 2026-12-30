package com.ourlittleplanet.model;

public record Achievement(
        long id,
        String code,
        int requiredCompletedMissions,
        String title,
        String description
) {
    public Achievement {
        if (id <= 0) {
            throw new IllegalArgumentException("Achievement ID must be positive");
        }

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Achievement code must not be blank");
        }

        if (requiredCompletedMissions <= 0) {
            throw new IllegalArgumentException(
                    "Required completed missions must be positive"
            );
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Achievement title must not be blank");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Achievement description must not be blank"
            );
        }
    }
}