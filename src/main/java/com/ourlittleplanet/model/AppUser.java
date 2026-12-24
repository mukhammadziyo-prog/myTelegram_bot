package com.ourlittleplanet.model;

import java.time.Instant;

public record AppUser(
        long telegramId,
        String firstName,
        String lastName,
        String username,
        String languageCode,
        Instant registeredAt
) {
}