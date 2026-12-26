
package com.ourlittleplanet.model;

/**
 * Represents a mission translation.
 *
 * Maps to the "mission_translations" database table.
 */
public record MissionTranslation(
        long missionId,
        String languageCode,
        String title,
        String description
) {
}
