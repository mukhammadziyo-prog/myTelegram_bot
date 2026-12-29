
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.DailyMission;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyMissionRepository {

    Optional<DailyMission> findById(long id);

    List<DailyMission> findAllByDate(LocalDate date);

    Optional<DailyMission> findByMissionIdAndDate(
            long missionId,
            LocalDate date
    );

    boolean createIfAbsent(long missionId, LocalDate date);
}
