package com.ourlittleplanet.model;

public record UserStatistics(
        long telegramId,
        long totalPoints,
        long completedMissions,
        long activeMissions,
        long skippedMissions
) {
}