
package com.ourlittleplanet.model;

public record DailyMissionView(
        long userMissionId,
        long dailyMissionId,
        String category,
        String title,
        String description,
        int points,
        MissionStatus status
) {}
