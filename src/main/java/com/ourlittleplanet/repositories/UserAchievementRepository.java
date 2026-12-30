package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.UserAchievement;

import java.util.List;

public interface UserAchievementRepository {

    List<UserAchievement> findAllByTelegramId(long telegramId);

    boolean unlockIfAbsent(long telegramId, long achievementId);
}