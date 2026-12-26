
package com.ourlittleplanet.model;

import java.time.Instant;

/**
 * Represents an ecological mission.
 *
 * Maps to the "missions" database table.
 */
public record Mission(
        long id,
        String category,
        int points,
        boolean active,
        Instant createdAt
) {
}
