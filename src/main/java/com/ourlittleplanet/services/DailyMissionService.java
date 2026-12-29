
package com.ourlittleplanet.services;

import com.ourlittleplanet.model.DailyMission;
import com.ourlittleplanet.model.UserMission;
import com.ourlittleplanet.repositories.DailyMissionRepository;
import com.ourlittleplanet.repositories.UserMissionRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class DailyMissionService {

    private final DailyMissionRepository dailyMissionRepository;
    private final UserMissionRepository userMissionRepository;

    public DailyMissionService(
            DailyMissionRepository dailyMissionRepository,
            UserMissionRepository userMissionRepository
    ) {
        this.dailyMissionRepository =
                Objects.requireNonNull(dailyMissionRepository);

        this.userMissionRepository =
                Objects.requireNonNull(userMissionRepository);
    }

    public List<UserMission> getDailyMissionsForUser(
            long telegramId,
            LocalDate date
    ) {
        validateTelegramId(telegramId);
        Objects.requireNonNull(date, "Date cannot be null");

        List<DailyMission> dailyMissions =
                dailyMissionRepository.findAllByDate(date);

        if (dailyMissions.isEmpty()) {
            return List.of();
        }

        // Har bir kunlik missiyani foydalanuvchiga
        // faqat bir marta biriktiramiz.
        for (DailyMission dailyMission : dailyMissions) {
            userMissionRepository.assignIfAbsent(
                    telegramId,
                    dailyMission.id()
            );
        }

        Set<Long> dailyMissionIds = dailyMissions.stream()
                .map(DailyMission::id)
                .collect(Collectors.toSet());

        // Foydalanuvchining aynan shu kundagi missiyalarini qaytaramiz.
        return userMissionRepository.findAllByTelegramId(telegramId)
                .stream()
                .filter(userMission ->
                        dailyMissionIds.contains(
                                userMission.dailyMissionId()
                        )
                )
                .toList();
    }

    public boolean completeMission(
            long telegramId,
            long userMissionId
    ) {
        validateTelegramId(telegramId);
        validateId(userMissionId, "User mission ID");

        // Status va points PostgreSQL'da bitta atomik
        // UPDATE orqali o'zgaradi.
        return userMissionRepository.completeIfAssigned(
                telegramId,
                userMissionId
        );
    }

    public boolean skipMission(
            long telegramId,
            long userMissionId
    ) {
        validateTelegramId(telegramId);
        validateId(userMissionId, "User mission ID");

        return userMissionRepository.skipIfAssigned(
                telegramId,
                userMissionId
        );
    }

    private void validateTelegramId(long telegramId) {
        validateId(telegramId, "Telegram ID");
    }

    private void validateId(long id, String fieldName) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be positive"
            );
        }
    }
}
