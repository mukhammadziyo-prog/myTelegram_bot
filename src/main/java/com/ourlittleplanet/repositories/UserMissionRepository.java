
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.UserMission;

import java.util.List;
import java.util.Optional;

/**
 * Defines data access operations for user missions.
 */
public interface UserMissionRepository {

    boolean assignIfAbsent(long telegramId, long dailyMissionId);

    Optional<UserMission> findById(long id);

    List<UserMission> findAllByTelegramId(long telegramId);

    boolean completeIfAssigned(long userMissionId);

    boolean skipIfAssigned(long userMissionId);
}
