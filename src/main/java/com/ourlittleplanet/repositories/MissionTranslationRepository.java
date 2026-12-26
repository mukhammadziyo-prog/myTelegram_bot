
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.MissionTranslation;

import java.util.List;
import java.util.Optional;

/**
 * Defines data access operations for mission translations.
 */
public interface MissionTranslationRepository {

    Optional<MissionTranslation> findByMissionIdAndLanguage(
            long missionId,
            String languageCode
    );

    List<MissionTranslation> findAllByMissionId(long missionId);
}
