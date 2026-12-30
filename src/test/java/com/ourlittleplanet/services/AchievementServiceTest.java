package com.ourlittleplanet.services;

import com.ourlittleplanet.model.Achievement;
import com.ourlittleplanet.model.AchievementProgress;
import com.ourlittleplanet.model.UserAchievement;
import com.ourlittleplanet.model.UserStatistics;
import com.ourlittleplanet.repositories.AchievementRepository;
import com.ourlittleplanet.repositories.UserAchievementRepository;
import com.ourlittleplanet.repositories.UserStatisticsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class AchievementServiceTest {

    private FakeUserAchievementRepository userAchievementRepository;
    private AchievementService achievementService;

    @BeforeEach
    void setUp() {

        List<Achievement> achievements = List.of(
                new Achievement(
                        1,
                        "FIRST_STEP",
                        1,
                        "First Step",
                        "Complete your first mission."
                ),
                new Achievement(
                        2,
                        "ECO_BEGINNER",
                        5,
                        "Eco Beginner",
                        "Complete five missions."
                ),
                new Achievement(
                        3,
                        "NATURE_PROTECTOR",
                        10,
                        "Nature Protector",
                        "Complete ten missions."
                )
        );

        AchievementRepository achievementRepository =
                languageCode -> achievements;

        userAchievementRepository =
                new FakeUserAchievementRepository();

        UserStatisticsRepository statisticsRepository =
                telegramId -> Optional.of(
                        new UserStatistics(
                                telegramId,
                                50,
                                5,
                                0,
                                0
                        )
                );

        achievementService = new AchievementService(
                achievementRepository,
                userAchievementRepository,
                statisticsRepository
        );
    }

    @Test
    void shouldUnlockAchievementsWhenRequirementsAreReached() {

        List<AchievementProgress> progress =
                achievementService.getProgressForUser(1001, "en");

        assertEquals(3, progress.size());

        assertTrue(progress.get(0).unlocked());
        assertTrue(progress.get(1).unlocked());
        assertFalse(progress.get(2).unlocked());

        assertEquals(2, userAchievementRepository.findAllByTelegramId(1001)
                .size());
    }

    @Test
    void shouldNotUnlockSameAchievementTwice() {

        achievementService.getProgressForUser(1001, "en");
        achievementService.getProgressForUser(1001, "en");

        List<UserAchievement> unlocked =
                userAchievementRepository.findAllByTelegramId(1001);

        assertEquals(2, unlocked.size());
    }

    @Test
    void shouldRejectInvalidTelegramId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> achievementService.getProgressForUser(0, "en")
        );
    }

    private static class FakeUserAchievementRepository
            implements UserAchievementRepository {

        private final List<UserAchievement> achievements =
                new ArrayList<>();

        private final AtomicLong idGenerator = new AtomicLong(1);

        @Override
        public List<UserAchievement> findAllByTelegramId(long telegramId) {
            return achievements.stream()
                    .filter(a -> a.telegramId() == telegramId)
                    .toList();
        }

        @Override
        public boolean unlockIfAbsent(
                long telegramId,
                long achievementId
        ) {
            boolean alreadyUnlocked = achievements.stream()
                    .anyMatch(a ->
                            a.telegramId() == telegramId
                                    && a.achievementId() == achievementId
                    );

            if (alreadyUnlocked) {
                return false;
            }

            achievements.add(
                    new UserAchievement(
                            idGenerator.getAndIncrement(),
                            telegramId,
                            achievementId,
                            Instant.now()
                    )
            );

            return true;
        }
    }
}
