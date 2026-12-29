package com.ourlittleplanet.services;

import com.ourlittleplanet.model.UserStatistics;
import com.ourlittleplanet.repositories.UserStatisticsRepository;

import java.util.Objects;
import java.util.Optional;

public class UserStatisticsService {

    private final UserStatisticsRepository statisticsRepository;

    public UserStatisticsService(
            UserStatisticsRepository statisticsRepository
    ) {
        this.statisticsRepository = Objects.requireNonNull(
                statisticsRepository,
                "UserStatisticsRepository must not be null"
        );
    }

    public Optional<UserStatistics> getStatistics(long telegramId) {

        if (telegramId <= 0) {
            throw new IllegalArgumentException(
                    "Telegram ID must be positive"
            );
        }

        return statisticsRepository.findByTelegramId(telegramId);
    }
}