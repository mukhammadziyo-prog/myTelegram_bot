
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.DailyMission;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Defines data access operations for scheduled daily missions.
 */
public interface DailyMissionRepository {

    Optional<DailyMission> findById(long id);

    List<DailyMission> findAllByDate(LocalDate date);

    Optional<DailyMission> findByMissionIdAndDate(
            long missionId,
            LocalDate date
    );
}
