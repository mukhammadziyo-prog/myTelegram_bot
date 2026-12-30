package com.ourlittleplanet.model;

import java.time.Instant;

public record AchievementProgress(
        Achievement achievement,
        long completedMissions,
        boolean unlocked,
        Instant unlockedAt
) {
    public AchievementProgress {
        if (achievement == null) {
            throw new NullPointerException("Achievement must not be null");
        }

        if (completedMissions < 0) {
            throw new IllegalArgumentException(
                    "Completed missions must not be negative"
            );
        }

        if (unlocked && unlockedAt == null) {
            throw new IllegalArgumentException(
                    "Unlocked achievement must have an unlock date"
            );
        }

        if (!unlocked && unlockedAt != null) {
            throw new IllegalArgumentException(
                    "Locked achievement must not have an unlock date"
            );
        }
    }

    public int requiredMissions() {
        return achievement.requiredCompletedMissions();
    }

    public long remainingMissions() {
        return Math.max(0, requiredMissions() - completedMissions);
    }

    public int progressPercentage() {
        if (unlocked) {
            return 100;
        }

        return (int) Math.min(
                100,
                completedMissions * 100 / requiredMissions()
        );
    }
}