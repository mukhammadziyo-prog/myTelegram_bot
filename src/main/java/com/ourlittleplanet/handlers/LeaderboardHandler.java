package com.ourlittleplanet.handlers;

import com.ourlittleplanet.model.LeaderboardEntry;
import com.ourlittleplanet.services.LeaderboardService;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class LeaderboardHandler {

    private final LeaderboardService leaderboardService;

    public LeaderboardHandler(LeaderboardService leaderboardService) {
        this.leaderboardService = Objects.requireNonNull(
                leaderboardService,
                "LeaderboardService cannot be null"
        );
    }

    public SendMessage createLeaderboardMessage(
            String chatId,
            long telegramId,
            String languageCode
    ) {
        List<LeaderboardEntry> entries =
                leaderboardService.getLeaderboard(telegramId);

        String language = normalizeLanguage(languageCode);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);

        if (entries.isEmpty()) {
            message.setText(getNoDataMessage(language));
            return message;
        }

        StringBuilder text = new StringBuilder();

        text.append(getTitle(language)).append("\n\n");
        text.append(getDescription(language)).append("\n\n");

        text.append(getTopTitle(language)).append("\n");

        for (LeaderboardEntry entry : entries) {
            if (entry.rank() > 10) {
                continue;
            }

            text.append(formatEntry(entry, language));
        }

        LeaderboardEntry currentUser = entries.stream()
                .filter(LeaderboardEntry::currentUser)
                .findFirst()
                .orElse(null);

        if (currentUser != null && currentUser.rank() > 10) {
            text.append("\n");
            text.append(getYourPositionTitle(language)).append("\n");
            text.append(formatEntry(currentUser, language));
        }

        text.append("\n").append(getFooter(language));

        message.setText(text.toString());

        return message;
    }

    private String formatEntry(
            LeaderboardEntry entry,
            String language
    ) {
        String marker = entry.currentUser() ? " 👤" : "";

        return rankIcon(entry.rank())
                + " #"
                + entry.rank()
                + " "
                + entry.displayName()
                + marker
                + "\n"
                + "   "
                + entry.totalPoints()
                + " "
                + getPointsLabel(language)
                + " | "
                + entry.completedMissions()
                + " "
                + getMissionsLabel(language)
                + "\n";
    }

    private String rankIcon(long rank) {
        return switch ((int) rank) {
            case 1 -> "🥇";
            case 2 -> "🥈";
            case 3 -> "🥉";
            default -> "🏅";
        };
    }

    private String normalizeLanguage(String languageCode) {
        if (languageCode == null || languageCode.isBlank()) {
            return "en";
        }

        String normalized = languageCode
                .trim()
                .toLowerCase(Locale.ROOT)
                .split("[-_]", 2)[0];

        return switch (normalized) {
            case "uz", "ru" -> normalized;
            default -> "en";
        };
    }

    private String getTitle(String language) {
        return switch (language) {
            case "uz" -> "🌎 SAYYORA REYTINGI";
            case "ru" -> "🌎 РЕЙТИНГ ПЛАНЕТЫ";
            default -> "🌎 PLANET LEADERBOARD";
        };
    }

    private String getDescription(String language) {
        return switch (language) {
            case "uz" -> "Eng faol ekologik ishtirokchilar:";
            case "ru" -> "Самые активные защитники природы:";
            default -> "Top eco-friendly participants:";
        };
    }

    private String getTopTitle(String language) {
        return switch (language) {
            case "uz" -> "🏆 TOP 10";
            case "ru" -> "🏆 ТОП 10";
            default -> "🏆 TOP 10";
        };
    }

    private String getYourPositionTitle(String language) {
        return switch (language) {
            case "uz" -> "📍 SIZNING O'RNINGIZ";
            case "ru" -> "📍 ВАШЕ МЕСТО";
            default -> "📍 YOUR POSITION";
        };
    }

    private String getPointsLabel(String language) {
        return switch (language) {
            case "uz" -> "ball";
            case "ru" -> "баллов";
            default -> "points";
        };
    }

    private String getMissionsLabel(String language) {
        return switch (language) {
            case "uz" -> "mission";
            case "ru" -> "миссий";
            default -> "missions";
        };
    }

    private String getFooter(String language) {
        return switch (language) {
            case "uz" -> "🌱 Har bir kichik harakat muhim!";
            case "ru" -> "🌱 Каждое маленькое действие важно!";
            default -> "🌱 Every small action matters!";
        };
    }

    private String getNoDataMessage(String language) {
        return switch (language) {
            case "uz" ->
                    "🌎 Reyting hozircha bo'sh. Birinchi bo'lib mission bajaring!";
            case "ru" ->
                    "🌎 Рейтинг пока пуст. Станьте первым, выполнив миссию!";
            default ->
                    "🌎 The leaderboard is empty. Be the first to complete a mission!";
        };
    }
}