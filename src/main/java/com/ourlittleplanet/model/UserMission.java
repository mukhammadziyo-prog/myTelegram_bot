
package com.ourlittleplanet.model;

import java.time.Instant;

/**
 * Represents a user's assigned mission and its completion status.
 *
 * Maps to the "user_missions" database table.
 */
public record UserMission(
        long id,
        long telegramId,
        long dailyMissionId,
        MissionStatus status,
        int pointsAwarded,
        Instant assignedAt,
        Instant completedAt
) {
}
