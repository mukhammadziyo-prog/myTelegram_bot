package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.UserStatistics;

import java.util.Optional;

public interface UserStatisticsRepository {

    Optional<UserStatistics> findByTelegramId(long telegramId);
}