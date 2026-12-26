
package com.ourlittleplanet.model;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Represents a mission scheduled for a specific date.
 *
 * Maps to the "daily_missions" database table.
 */
public record DailyMission(
        long id,
        long missionId,
        LocalDate missionDate,
        Instant createdAt
) {
}
