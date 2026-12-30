package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.LeaderboardEntry;

import java.util.List;

public interface LeaderboardRepository {

    List<LeaderboardEntry> findTop10WithUser(long telegramId);
}