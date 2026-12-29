
package com.ourlittleplanet.services;

import com.ourlittleplanet.model.*;
import com.ourlittleplanet.repositories.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class DailyMissionViewServiceTest {

    private static final long TELEGRAM_ID = 123456L;
    private static final LocalDate DATE = LocalDate.of(2099, 1, 10);

    private DailyMissionViewService viewService;

    private FakeDailyMissionRepository dailyMissionRepository;
    private FakeMissionRepository missionRepository;
    private FakeTranslationRepository translationRepository;
    private FakeUserMissionRepository userMissionRepository;

    @BeforeEach
    void setUp() {
        dailyMissionRepository = new FakeDailyMissionRepository();
        missionRepository = new FakeMissionRepository();
        translationRepository = new FakeTranslationRepository();
        userMissionRepository = new FakeUserMissionRepository();

        dailyMissionRepository.add(
                new DailyMission(1, 101, DATE, Instant.now())
        );

        missionRepository.add(
                new Mission(101, "recycling", 20, true, Instant.now())
        );

        DailyMissionService dailyMissionService = new DailyMissionService(
                dailyMissionRepository,
                userMissionRepository
        );

        viewService = new DailyMissionViewService(
                dailyMissionService,
                dailyMissionRepository,
                missionRepository,
                translationRepository
        );
    }

    @Test
    void shouldReturnTranslationInRequestedLanguage() {
        translationRepository.add(
                new MissionTranslation(
                        101,
                        "uz",
                        "Chiqindini sarala",
                        "Plastik va qog'ozni alohida ajrating"
                )
        );

        List<DailyMissionView> views =
                viewService.getDailyMissionViews(TELEGRAM_ID, DATE, "uz");

        assertEquals(1, views.size());
        assertEquals("Chiqindini sarala", views.getFirst().title());
        assertEquals("uz", translationRepository.lastRequestedLanguage);
        assertEquals("uz", translationRepository.lastSuccessfulLanguage);
    }

    @Test
    void shouldFallbackToEnglishWhenRequestedTranslationIsMissing() {
        translationRepository.add(
                new MissionTranslation(
                        101,
                        "en",
                        "Sort waste",
                        "Separate plastic and paper"
                )
        );

        List<DailyMissionView> views =
                viewService.getDailyMissionViews(TELEGRAM_ID, DATE, "ru");

        assertEquals("Sort waste", views.getFirst().title());
        assertEquals("en", translationRepository.lastSuccessfulLanguage);
    }

    @Test
    void shouldFallbackToEnglishForUnsupportedLanguage() {
        translationRepository.add(
                new MissionTranslation(
                        101,
                        "en",
                        "Sort waste",
                        "Separate plastic and paper"
                )
        );

        List<DailyMissionView> views =
                viewService.getDailyMissionViews(TELEGRAM_ID, DATE, "fr");

        assertEquals("Sort waste", views.getFirst().title());
        assertEquals("en", translationRepository.lastSuccessfulLanguage);
    }

    @Test
    void shouldThrowWhenNoTranslationExists() {
        assertThrows(
                IllegalStateException.class,
                () -> viewService.getDailyMissionViews(
                        TELEGRAM_ID,
                        DATE,
                        "uz"
                )
        );
    }

    private static class FakeDailyMissionRepository
            implements DailyMissionRepository {

        private final Map<Long, DailyMission> data = new HashMap<>();

        void add(DailyMission mission) {
            data.put(mission.id(), mission);
        }

        @Override
        public Optional<DailyMission> findById(long id) {
            return Optional.ofNullable(data.get(id));
        }

        @Override
        public List<DailyMission> findAllByDate(LocalDate date) {
            return data.values().stream()
                    .filter(m -> m.missionDate().equals(date))
                    .toList();
        }

        @Override
        public Optional<DailyMission> findByMissionIdAndDate(
                long missionId,
                LocalDate date
        ) {
            return data.values().stream()
                    .filter(m -> m.missionId() == missionId)
                    .filter(m -> m.missionDate().equals(date))
                    .findFirst();
        }

        @Override
        public boolean createIfAbsent(long missionId, LocalDate date) {
            if (findByMissionIdAndDate(missionId, date).isPresent()) {
                return false;
            }

            long nextId = data.keySet().stream()
                    .mapToLong(Long::longValue)
                    .max()
                    .orElse(0) + 1;

            DailyMission dailyMission = new DailyMission(
                    nextId,
                    missionId,
                    date,
                    Instant.now()
            );

            data.put(dailyMission.id(), dailyMission);

            return true;
        }
    }

    private static class FakeMissionRepository
            implements MissionRepository {

        private final Map<Long, Mission> data = new HashMap<>();

        void add(Mission mission) {
            data.put(mission.id(), mission);
        }

        @Override
        public Optional<Mission> findById(long id) {
            return Optional.ofNullable(data.get(id));
        }

        @Override
        public List<Mission> findAllActive() {
            return data.values().stream()
                    .filter(Mission::active)
                    .toList();
        }
    }

    private static class FakeTranslationRepository
            implements MissionTranslationRepository {

        private final Map<String, MissionTranslation> data = new HashMap<>();

        String lastRequestedLanguage;
        String lastSuccessfulLanguage;

        void add(MissionTranslation translation) {
            data.put(
                    translation.missionId() + ":" + translation.languageCode(),
                    translation
            );
        }

        @Override
        public Optional<MissionTranslation> findByMissionIdAndLanguage(
                long missionId,
                String languageCode
        ) {
            lastRequestedLanguage = languageCode;

            Optional<MissionTranslation> result = Optional.ofNullable(
                    data.get(missionId + ":" + languageCode)
            );

            if (result.isPresent()) {
                lastSuccessfulLanguage = languageCode;
            }

            return result;
        }

        @Override
        public List<MissionTranslation> findAllByMissionId(long missionId) {
            return data.values().stream()
                    .filter(t -> t.missionId() == missionId)
                    .toList();
        }
    }

    private static class FakeUserMissionRepository
            implements UserMissionRepository {

        private final Map<Long, UserMission> data = new HashMap<>();
        private long nextId = 1;

        @Override
        public boolean assignIfAbsent(long telegramId, long dailyMissionId) {
            boolean exists = data.values().stream()
                    .anyMatch(m -> m.telegramId() == telegramId
                            && m.dailyMissionId() == dailyMissionId);

            if (exists) {
                return false;
            }

            UserMission mission = new UserMission(
                    nextId++,
                    telegramId,
                    dailyMissionId,
                    MissionStatus.ASSIGNED,
                    0,
                    Instant.now(),
                    null
            );

            data.put(mission.id(), mission);
            return true;
        }

        @Override
        public Optional<UserMission> findById(
                long telegramId,
                long userMissionId
        ) {
            return Optional.ofNullable(data.get(userMissionId))
                    .filter(m -> m.telegramId() == telegramId);
        }

        @Override
        public List<UserMission> findAllByTelegramId(long telegramId) {
            return data.values().stream()
                    .filter(m -> m.telegramId() == telegramId)
                    .toList();
        }

        @Override
        public boolean completeIfAssigned(
                long telegramId,
                long userMissionId
        ) {
            Optional<UserMission> result =
                    findById(telegramId, userMissionId);

            if (result.isEmpty()
                    || result.get().status() != MissionStatus.ASSIGNED) {
                return false;
            }

            UserMission old = result.get();

            UserMission updated = new UserMission(
                    old.id(),
                    old.telegramId(),
                    old.dailyMissionId(),
                    MissionStatus.COMPLETED,
                    20,
                    old.assignedAt(),
                    Instant.now()
            );

            data.put(updated.id(), updated);
            return true;
        }

        @Override
        public boolean skipIfAssigned(
                long telegramId,
                long userMissionId
        ) {
            Optional<UserMission> result =
                    findById(telegramId, userMissionId);

            if (result.isEmpty()
                    || result.get().status() != MissionStatus.ASSIGNED) {
                return false;
            }

            UserMission old = result.get();

            UserMission updated = new UserMission(
                    old.id(),
                    old.telegramId(),
                    old.dailyMissionId(),
                    MissionStatus.SKIPPED,
                    0,
                    old.assignedAt(),
                    null
            );

            data.put(updated.id(), updated);
            return true;
        }
    }
}
