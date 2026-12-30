package com.ourlittleplanet.model;

import java.time.Instant;
import java.util.Objects;

public record UserAchievement(
        long id,
        long telegramId,
        long achievementId,
        Instant unlockedAt
) {
    public UserAchievement {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }

        if (telegramId <= 0) {
            throw new IllegalArgumentException("Telegram ID must be positive");
        }

        if (achievementId <= 0) {
            throw new IllegalArgumentException("Achievement ID must be positive");
        }

        Objects.requireNonNull(unlockedAt, "Unlocked date must not be null");
    }
}