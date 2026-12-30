package com.ourlittleplanet.model;

import java.util.Objects;

public record LeaderboardEntry(
        long rank,
        long telegramId,
        String firstName,
        String lastName,
        long totalPoints,
        long completedMissions,
        boolean currentUser
) {

    public LeaderboardEntry {
        if (rank <= 0) {
            throw new IllegalArgumentException("Rank must be positive");
        }

        if (telegramId <= 0) {
            throw new IllegalArgumentException("Telegram ID must be positive");
        }

        if (totalPoints < 0 || completedMissions < 0) {
            throw new IllegalArgumentException(
                    "Points and completed missions cannot be negative"
            );
        }

        Objects.requireNonNull(firstName, "First name cannot be null");
    }

    public String displayName() {
        String first = firstName.trim();
        String last = lastName == null ? "" : lastName.trim();

        String fullName = (first + " " + last).trim();

        return fullName.isBlank() ? "Eco Friend" : fullName;
    }
}