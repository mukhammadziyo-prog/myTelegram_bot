
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.Mission;

import java.util.List;
import java.util.Optional;

/**
 * Defines data access operations for ecological missions.
 */
public interface MissionRepository {

    Optional<Mission> findById(long id);

    List<Mission> findAllActive();
}
