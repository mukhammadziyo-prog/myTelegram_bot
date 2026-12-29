
package com.ourlittleplanet.services;

import com.ourlittleplanet.model.DailyMission;
import com.ourlittleplanet.model.DailyMissionView;
import com.ourlittleplanet.model.Mission;
import com.ourlittleplanet.model.MissionTranslation;
import com.ourlittleplanet.model.UserMission;
import com.ourlittleplanet.repositories.DailyMissionRepository;
import com.ourlittleplanet.repositories.MissionRepository;
import com.ourlittleplanet.repositories.MissionTranslationRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public class DailyMissionViewService {

    private final DailyMissionService dailyMissionService;
    private final DailyMissionRepository dailyMissionRepository;
    private final MissionRepository missionRepository;
    private final MissionTranslationRepository translationRepository;

    public DailyMissionViewService(
            DailyMissionService dailyMissionService,
            DailyMissionRepository dailyMissionRepository,
            MissionRepository missionRepository,
            MissionTranslationRepository translationRepository
    ) {
        this.dailyMissionService = Objects.requireNonNull(dailyMissionService);
        this.dailyMissionRepository = Objects.requireNonNull(dailyMissionRepository);
        this.missionRepository = Objects.requireNonNull(missionRepository);
        this.translationRepository = Objects.requireNonNull(translationRepository);
    }

    public List<DailyMissionView> getDailyMissionViews(
            long telegramId,
            LocalDate date,
            String languageCode
    ) {
        Objects.requireNonNull(date, "Date cannot be null");

        String requestedLanguage = normalizeLanguage(languageCode);

        List<UserMission> userMissions =
                dailyMissionService.getDailyMissionsForUser(telegramId, date);

        List<DailyMissionView> views = new ArrayList<>();

        for (UserMission userMission : userMissions) {

            DailyMission dailyMission =
                    dailyMissionRepository.findById(userMission.dailyMissionId())
                            .orElseThrow(() -> new IllegalStateException(
                                    "Daily mission not found: "
                                            + userMission.dailyMissionId()
                            ));

            Mission mission =
                    missionRepository.findById(dailyMission.missionId())
                            .orElseThrow(() -> new IllegalStateException(
                                    "Mission not found: " + dailyMission.missionId()
                            ));

            MissionTranslation translation =
                    findTranslation(mission.id(), requestedLanguage);

            views.add(new DailyMissionView(
                    userMission.id(),
                    dailyMission.id(),
                    mission.category(),
                    translation.title(),
                    translation.description(),
                    mission.points(),
                    userMission.status()
            ));
        }

        return List.copyOf(views);
    }

    private MissionTranslation findTranslation(
            long missionId,
            String requestedLanguage
    ) {
        Set<String> languages = new LinkedHashSet<>();

        languages.add(requestedLanguage);
        languages.add("en");
        languages.add("uz");
        languages.add("ru");

        for (String language : languages) {
            var translation =
                    translationRepository.findByMissionIdAndLanguage(
                            missionId,
                            language
                    );

            if (translation.isPresent()) {
                return translation.get();
            }
        }

        throw new IllegalStateException(
                "No translation found for mission ID: " + missionId
        );
    }

    private String normalizeLanguage(String languageCode) {
        if (languageCode == null || languageCode.isBlank()) {
            return "en";
        }

        String normalized = languageCode.trim().toLowerCase(Locale.ROOT);

        return switch (normalized) {
            case "uz", "en", "ru" -> normalized;
            default -> "en";
        };
    }
}
