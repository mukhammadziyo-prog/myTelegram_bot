package com.ourlittleplanet.services;

import com.ourlittleplanet.model.Achievement;
import com.ourlittleplanet.model.AchievementProgress;
import com.ourlittleplanet.model.UserAchievement;
import com.ourlittleplanet.model.UserStatistics;
import com.ourlittleplanet.repositories.AchievementRepository;
import com.ourlittleplanet.repositories.UserAchievementRepository;
import com.ourlittleplanet.repositories.UserStatisticsRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Handles achievement evaluation and user progress.
 */
public class AchievementService {

    private final AchievementRepository achievementRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final UserStatisticsRepository userStatisticsRepository;

    public AchievementService(
            AchievementRepository achievementRepository,
            UserAchievementRepository userAchievementRepository,
            UserStatisticsRepository userStatisticsRepository
    ) {
        this.achievementRepository = Objects.requireNonNull(
                achievementRepository,
                "AchievementRepository cannot be null"
        );

        this.userAchievementRepository = Objects.requireNonNull(
                userAchievementRepository,
                "UserAchievementRepository cannot be null"
        );

        this.userStatisticsRepository = Objects.requireNonNull(
                userStatisticsRepository,
                "UserStatisticsRepository cannot be null"
        );
    }

    /**
     * Evaluates achievement requirements and returns the user's progress.
     * Calling this method repeatedly does not unlock an achievement twice.
     */
    public List<AchievementProgress> getProgressForUser(
            long telegramId,
            String languageCode
    ) {
        if (telegramId <= 0) {
            throw new IllegalArgumentException(
                    "Telegram ID must be positive"
            );
        }

        List<Achievement> achievements =
                achievementRepository.findAllActive(languageCode);

        Optional<UserStatistics> statistics =
                userStatisticsRepository.findByTelegramId(telegramId);

        long completedMissions = statistics
                .map(UserStatistics::completedMissions)
                .orElse(0L);

        // Unlock every achievement whose requirement has been reached.
        for (Achievement achievement : achievements) {
            if (completedMissions >=
                    achievement.requiredCompletedMissions()) {

                userAchievementRepository.unlockIfAbsent(
                        telegramId,
                        achievement.id()
                );
            }
        }

        // Reload after unlocking so the result includes newly unlocked items.
        List<UserAchievement> unlockedAchievements =
                userAchievementRepository.findAllByTelegramId(telegramId);

        Map<Long, UserAchievement> unlockedByAchievementId =
                new HashMap<>();

        for (UserAchievement userAchievement : unlockedAchievements) {
            unlockedByAchievementId.put(
                    userAchievement.achievementId(),
                    userAchievement
            );
        }

        List<AchievementProgress> progressList = new ArrayList<>();

        for (Achievement achievement : achievements) {

            UserAchievement unlocked = unlockedByAchievementId.get(
                    achievement.id()
            );

            progressList.add(
                    new AchievementProgress(
                            achievement,
                            completedMissions,
                            unlocked != null,
                            unlocked == null ? null : unlocked.unlockedAt()
                    )
            );
        }

        return List.copyOf(progressList);
    }
}
