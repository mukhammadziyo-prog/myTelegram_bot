
package com.ourlittleplanet.services;

import com.ourlittleplanet.model.DailyMission;
import com.ourlittleplanet.model.Mission;
import com.ourlittleplanet.repositories.DailyMissionRepository;
import com.ourlittleplanet.repositories.MissionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class DailyMissionGenerationServiceTest {

    private static final LocalDate DATE =
            LocalDate.of(2099, 1, 10);

    private FakeMissionRepository missionRepository;
    private FakeDailyMissionRepository dailyMissionRepository;
    private DailyMissionGenerationService service;

    @BeforeEach
    void setUp() {
        missionRepository = new FakeMissionRepository();
        dailyMissionRepository = new FakeDailyMissionRepository();

        for (long id = 1; id <= 5; id++) {
            missionRepository.add(new Mission(
                    id, "eco", 20, true, Instant.now()
            ));
        }

        service = new DailyMissionGenerationService(
                missionRepository,
                dailyMissionRepository,
                new Random(42)
        );
    }

    @Test
    void shouldGenerateThreeDailyMissions() {
        List<DailyMission> result = service.generateForDate(DATE);

        assertEquals(3, result.size());
        assertTrue(result.stream()
                .allMatch(m -> m.missionDate().equals(DATE)));
    }

    @Test
    void shouldNotCreateDuplicatesWhenCalledAgain() {
        List<DailyMission> first = service.generateForDate(DATE);
        List<DailyMission> second = service.generateForDate(DATE);

        assertEquals(3, first.size());
        assertEquals(3, second.size());

        assertEquals(
                first.stream().map(DailyMission::id).toList(),
                second.stream().map(DailyMission::id).toList()
        );
    }

    @Test
    void shouldCompleteExistingDailyMissionSet() {
        dailyMissionRepository.createIfAbsent(1, DATE);

        List<DailyMission> result = service.generateForDate(DATE);

        assertEquals(3, result.size());
        assertTrue(result.stream()
                .anyMatch(m -> m.missionId() == 1));
    }

    @Test
    void shouldFailWhenThereAreNotEnoughActiveMissions() {
        FakeMissionRepository insufficientRepository =
                new FakeMissionRepository();

        insufficientRepository.add(new Mission(
                1, "eco", 20, true, Instant.now()
        ));

        DailyMissionGenerationService insufficientService =
                new DailyMissionGenerationService(
                        insufficientRepository,
                        new FakeDailyMissionRepository(),
                        new Random(42)
                );

        assertThrows(
                IllegalStateException.class,
                () -> insufficientService.generateForDate(DATE)
        );
    }

    @Test
    void shouldRejectNullDate() {
        assertThrows(
                NullPointerException.class,
                () -> service.generateForDate(null)
        );
    }

    private static class FakeMissionRepository
            implements MissionRepository {

        private final Map<Long, Mission> missions = new HashMap<>();

        void add(Mission mission) {
            missions.put(mission.id(), mission);
        }

        @Override
        public Optional<Mission> findById(long id) {
            return Optional.ofNullable(missions.get(id));
        }

        @Override
        public List<Mission> findAllActive() {
            return missions.values().stream()
                    .filter(Mission::active)
                    .toList();
        }
    }

    private static class FakeDailyMissionRepository
            implements DailyMissionRepository {

        private final Map<Long, DailyMission> dailyMissions =
                new LinkedHashMap<>();

        private long nextId = 1;

        @Override
        public Optional<DailyMission> findById(long id) {
            return Optional.ofNullable(dailyMissions.get(id));
        }

        @Override
        public List<DailyMission> findAllByDate(LocalDate date) {
            return dailyMissions.values().stream()
                    .filter(m -> m.missionDate().equals(date))
                    .toList();
        }

        @Override
        public Optional<DailyMission> findByMissionIdAndDate(
                long missionId,
                LocalDate date
        ) {
            return dailyMissions.values().stream()
                    .filter(m -> m.missionId() == missionId)
                    .filter(m -> m.missionDate().equals(date))
                    .findFirst();
        }

        @Override
        public boolean createIfAbsent(long missionId, LocalDate date) {
            if (findByMissionIdAndDate(missionId, date).isPresent()) {
                return false;
            }

            DailyMission mission = new DailyMission(
                    nextId++, missionId, date, Instant.now()
            );

            dailyMissions.put(mission.id(), mission);
            return true;
        }
    }
}
