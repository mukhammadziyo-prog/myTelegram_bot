package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.Achievement;

import java.util.List;

public interface AchievementRepository {

    List<Achievement> findAllActive(String languageCode);
}