        package com.ourlittleplanet.handlers;

import com.ourlittleplanet.model.AchievementProgress;
import com.ourlittleplanet.services.AchievementService;
import com.ourlittleplanet.services.BotLocalization;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;

import java.util.List;
import java.util.Objects;

public class AchievementHandler {

    private final AchievementService achievementService;

    public AchievementHandler(AchievementService achievementService) {
        this.achievementService = Objects.requireNonNull(
                achievementService,
                "AchievementService cannot be null"
        );
    }

    public SendMessage createAchievementMessage(
            String chatId,
            long telegramId,
            String languageCode
    ) {
        String language = BotLocalization.normalize(languageCode);

        List<AchievementProgress> progressList =
                achievementService.getProgressForUser(
                        telegramId,
                        language
                );

        SendMessage message = new SendMessage();
        message.setChatId(chatId);

        if (progressList.isEmpty()) {
            message.setText(emptyMessage(language));
            return message;
        }

        StringBuilder text = new StringBuilder();

        text.append(title(language)).append("\n\n");
        text.append(introduction(language)).append("\n\n");

        for (AchievementProgress progress : progressList) {
            text.append(progress.unlocked() ? "🏅 " : "🔒 ");

            text.append(progress.achievement().title())
                    .append("\n");

            text.append(progress.achievement().description())
                    .append("\n");

            if (progress.unlocked()) {
                text.append(unlockedText(language))
                        .append("\n");
            } else {
                text.append(progressLabel(language))
                        .append(": ")
                        .append(progress.completedMissions())
                        .append("/")
                        .append(progress.requiredMissions())
                        .append(" ")
                        .append(missionsLabel(language))
                        .append("\n");

                text.append(remainingLabel(language))
                        .append(": ")
                        .append(progress.remainingMissions())
                        .append("\n");

                text.append(createProgressBar(
                        progress.progressPercentage()
                ));

                text.append(" ")
                        .append(progress.progressPercentage())
                        .append("%\n");
            }

            text.append("\n");
        }

        text.append(footer(language));

        message.setText(text.toString());

        return message;
    }

    private String title(String language) {
        return switch (language) {
            case "uz" -> "🏆 SIZNING YUTUQLARINGIZ";
            case "ru" -> "🏆 ВАШИ ДОСТИЖЕНИЯ";
            default -> "🏆 YOUR ACHIEVEMENTS";
        };
    }

    private String introduction(String language) {
        return switch (language) {
            case "uz" ->
                    "Kunlik vazifalarni bajarib, yangi nishonlarni qo‘lga kiriting!";
            case "ru" ->
                    "Выполняйте ежедневные задания и получайте новые награды!";
            default ->
                    "Complete daily missions to earn new badges!";
        };
    }

    private String emptyMessage(String language) {
        return switch (language) {
            case "uz" ->
                    "🏆 YUTUQLAR\n\nHozircha yutuqlar mavjud emas. Keyinroq qayta urinib ko‘ring.";
            case "ru" ->
                    "🏆 ДОСТИЖЕНИЯ\n\nПока достижений нет. Попробуйте позже.";
            default ->
                    "🏆 ACHIEVEMENTS\n\nNo achievements are available yet. Please try again later.";
        };
    }

    private String unlockedText(String language) {
        return switch (language) {
            case "uz" -> "Holat: QO‘LGA KIRITILDI ✅";
            case "ru" -> "Статус: ПОЛУЧЕНО ✅";
            default -> "Status: UNLOCKED ✅";
        };
    }

    private String progressLabel(String language) {
        return switch (language) {
            case "uz" -> "Jarayon";
            case "ru" -> "Прогресс";
            default -> "Progress";
        };
    }

    private String missionsLabel(String language) {
        return switch (language) {
            case "uz" -> "vazifa";
            case "ru" -> "заданий";
            default -> "missions";
        };
    }

    private String remainingLabel(String language) {
        return switch (language) {
            case "uz" -> "Qolgan vazifalar";
            case "ru" -> "Осталось заданий";
            default -> "Remaining missions";
        };
    }

    private String footer(String language) {
        return switch (language) {
            case "uz" ->
                    "🌱 Davom eting! Har bir kichik harakat muhim.";
            case "ru" ->
                    "🌱 Продолжайте! Каждое маленькое действие имеет значение.";
            default ->
                    "🌱 Keep going. Every small action matters!";
        };
    }

    private String createProgressBar(int percentage) {
        int safePercentage = Math.max(
                0,
                Math.min(100, percentage)
        );

        int filledBlocks = safePercentage / 10;
        int emptyBlocks = 10 - filledBlocks;

        return "▓".repeat(filledBlocks)
                + "░".repeat(emptyBlocks);
    }
}
