
package com.ourlittleplanet.services;

import com.ourlittleplanet.model.DailyMission;
import com.ourlittleplanet.model.MissionStatus;
import com.ourlittleplanet.model.UserMission;
import com.ourlittleplanet.repositories.DailyMissionRepository;
import com.ourlittleplanet.repositories.UserMissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class DailyMissionServiceTest {

    private FakeDailyMissionRepository dailyRepository;
    private FakeUserMissionRepository userRepository;
    private DailyMissionService service;

    private final long telegramId = 123456789L;
    private final LocalDate testDate = LocalDate.of(2099, 1, 10);

    @BeforeEach
    void setUp() {
        dailyRepository = new FakeDailyMissionRepository();
        userRepository = new FakeUserMissionRepository();

        service = new DailyMissionService(
                dailyRepository,
                userRepository
        );
    }

    @Test
    void shouldAssignAndReturnDailyMissionsForUser() {
        dailyRepository.add(
                new DailyMission(1L, 101L, testDate, Instant.now())
        );

        dailyRepository.add(
                new DailyMission(2L, 102L, testDate, Instant.now())
        );

        List<UserMission> result =
                service.getDailyMissionsForUser(telegramId, testDate);

        assertEquals(2, result.size());

        assertTrue(
                result.stream().allMatch(
                        item -> item.telegramId() == telegramId
                )
        );

        assertTrue(
                result.stream().allMatch(
                        item -> item.status() == MissionStatus.ASSIGNED
                )
        );
    }

    @Test
    void shouldNotCreateDuplicateAssignmentsWhenCalledTwice() {
        dailyRepository.add(
                new DailyMission(1L, 101L, testDate, Instant.now())
        );

        service.getDailyMissionsForUser(telegramId, testDate);
        service.getDailyMissionsForUser(telegramId, testDate);

        List<UserMission> result =
                userRepository.findAllByTelegramId(telegramId);

        assertEquals(1, result.size());
    }

    @Test
    void shouldReturnEmptyWhenNoDailyMissionsExist() {
        List<UserMission> result =
                service.getDailyMissionsForUser(telegramId, testDate);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldCompleteMission() {
        dailyRepository.add(
                new DailyMission(1L, 101L, testDate, Instant.now())
        );

        UserMission assigned =
                service.getDailyMissionsForUser(telegramId, testDate)
                        .getFirst();

        boolean completed = service.completeMission(
                telegramId,
                assigned.id()
        );

        assertTrue(completed);

        UserMission updated = userRepository.findById(
                telegramId,
                assigned.id()
        ).orElseThrow();

        assertEquals(MissionStatus.COMPLETED, updated.status());
    }

    @Test
    void shouldSkipMission() {
        dailyRepository.add(
                new DailyMission(1L, 101L, testDate, Instant.now())
        );

        UserMission assigned =
                service.getDailyMissionsForUser(telegramId, testDate)
                        .getFirst();

        boolean skipped = service.skipMission(
                telegramId,
                assigned.id()
        );

        assertTrue(skipped);

        UserMission updated = userRepository.findById(
                telegramId,
                assigned.id()
        ).orElseThrow();

        assertEquals(MissionStatus.SKIPPED, updated.status());
    }

    @Test
    void shouldRejectInvalidTelegramId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.getDailyMissionsForUser(0, testDate)
        );
    }

    @Test
    void shouldRejectNullDate() {
        assertThrows(
                NullPointerException.class,
                () -> service.getDailyMissionsForUser(telegramId, null)
        );
    }

    private static class FakeDailyMissionRepository
            implements DailyMissionRepository {

        private final List<DailyMission> missions = new ArrayList<>();

        void add(DailyMission mission) {
            missions.add(mission);
        }

        @Override
        public Optional<DailyMission> findById(long id) {
            return missions.stream()
                    .filter(mission -> mission.id() == id)
                    .findFirst();
        }

        @Override
        public List<DailyMission> findAllByDate(LocalDate date) {
            return missions.stream()
                    .filter(mission -> mission.missionDate().equals(date))
                    .toList();
        }

        @Override
        public Optional<DailyMission> findByMissionIdAndDate(
                long missionId,
                LocalDate date
        ) {
            return missions.stream()
                    .filter(mission ->
                            mission.missionId() == missionId
                                    && mission.missionDate().equals(date)
                    )
                    .findFirst();
        }

        @Override
        public boolean createIfAbsent(long missionId, LocalDate date) {
            if (findByMissionIdAndDate(missionId, date).isPresent()) {
                return false;
            }

            long nextId = missions.stream()
                    .mapToLong(DailyMission::id)
                    .max()
                    .orElse(0) + 1;

            DailyMission dailyMission = new DailyMission(
                    nextId,
                    missionId,
                    date,
                    Instant.now()
            );

            missions.add(dailyMission);

            return true;
        }
    }

    private static class FakeUserMissionRepository
            implements UserMissionRepository {

        private final List<UserMission> missions = new ArrayList<>();
        private final AtomicLong idSequence = new AtomicLong(1);

        @Override
        public boolean assignIfAbsent(
                long telegramId,
                long dailyMissionId
        ) {
            boolean exists = missions.stream().anyMatch(mission ->
                    mission.telegramId() == telegramId
                            && mission.dailyMissionId() == dailyMissionId
            );

            if (exists) {
                return false;
            }

            missions.add(
                    new UserMission(
                            idSequence.getAndIncrement(),
                            telegramId,
                            dailyMissionId,
                            MissionStatus.ASSIGNED,
                            0,
                            Instant.now(),
                            null
                    )
            );

            return true;
        }

        @Override
        public Optional<UserMission> findById(
                long telegramId,
                long userMissionId
        ) {
            return missions.stream()
                    .filter(mission ->
                            mission.telegramId() == telegramId
                                    && mission.id() == userMissionId
                    )
                    .findFirst();
        }

        @Override
        public List<UserMission> findAllByTelegramId(long telegramId) {
            return missions.stream()
                    .filter(mission -> mission.telegramId() == telegramId)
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

            missions.set(missions.indexOf(old), updated);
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

            missions.set(missions.indexOf(old), updated);
            return true;
        }
    }
}
