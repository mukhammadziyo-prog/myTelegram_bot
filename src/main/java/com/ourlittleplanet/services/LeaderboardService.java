package com.ourlittleplanet.services;

import com.ourlittleplanet.model.LeaderboardEntry;
import com.ourlittleplanet.repositories.LeaderboardRepository;

import java.util.List;
import java.util.Objects;

public class LeaderboardService {

    private final LeaderboardRepository leaderboardRepository;

    public LeaderboardService(
            LeaderboardRepository leaderboardRepository
    ) {
        this.leaderboardRepository = Objects.requireNonNull(
                leaderboardRepository,
                "LeaderboardRepository cannot be null"
        );
    }

    public List<LeaderboardEntry> getLeaderboard(long telegramId) {

        if (telegramId <= 0) {
            throw new IllegalArgumentException(
                    "Telegram ID must be positive"
            );
        }

        return leaderboardRepository.findTop10WithUser(telegramId);
    }
}