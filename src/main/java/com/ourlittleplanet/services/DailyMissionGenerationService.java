
package com.ourlittleplanet.services;

import com.ourlittleplanet.model.DailyMission;
import com.ourlittleplanet.model.Mission;
import com.ourlittleplanet.repositories.DailyMissionRepository;
import com.ourlittleplanet.repositories.MissionRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class DailyMissionGenerationService {

    public static final int DAILY_MISSION_COUNT = 3;

    private final MissionRepository missionRepository;
    private final DailyMissionRepository dailyMissionRepository;
    private final Random random;

    public DailyMissionGenerationService(
            MissionRepository missionRepository,
            DailyMissionRepository dailyMissionRepository
    ) {
        this(missionRepository, dailyMissionRepository, new Random());
    }

    DailyMissionGenerationService(
            MissionRepository missionRepository,
            DailyMissionRepository dailyMissionRepository,
            Random random
    ) {
        this.missionRepository = Objects.requireNonNull(missionRepository);
        this.dailyMissionRepository = Objects.requireNonNull(dailyMissionRepository);
        this.random = Objects.requireNonNull(random);
    }

    public List<DailyMission> generateForDate(LocalDate date) {
        Objects.requireNonNull(date, "Date cannot be null");

        List<DailyMission> existing =
                dailyMissionRepository.findAllByDate(date);

        if (existing.size() >= DAILY_MISSION_COUNT) {
            return List.copyOf(existing);
        }

        List<Mission> activeMissions =
                missionRepository.findAllActive();

        List<Long> existingMissionIds = existing.stream()
                .map(DailyMission::missionId)
                .toList();

        List<Mission> candidates = new ArrayList<>(
                activeMissions.stream()
                        .filter(m -> !existingMissionIds.contains(m.id()))
                        .toList()
        );

        int remaining = DAILY_MISSION_COUNT - existing.size();

        if (candidates.size() < remaining) {
            throw new IllegalStateException(
                    "Not enough active missions. Required: "
                            + remaining + ", available: " + candidates.size()
            );
        }

        Collections.shuffle(candidates, random);

        for (int i = 0; i < remaining; i++) {
            dailyMissionRepository.createIfAbsent(
                    candidates.get(i).id(),
                    date
            );
        }

        return List.copyOf(dailyMissionRepository.findAllByDate(date));
    }
}
