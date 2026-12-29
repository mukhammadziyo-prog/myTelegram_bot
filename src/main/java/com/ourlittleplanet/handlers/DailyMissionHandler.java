package com.ourlittleplanet.handlers;

import com.ourlittleplanet.model.DailyMissionView;
import com.ourlittleplanet.model.MissionStatus;
import com.ourlittleplanet.services.DailyMissionGenerationService;
import com.ourlittleplanet.services.DailyMissionService;
import com.ourlittleplanet.services.DailyMissionViewService;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DailyMissionHandler {

    private static final ZoneId BOT_ZONE = ZoneId.of("Asia/Tashkent");

    private final DailyMissionGenerationService generationService;
    private final DailyMissionService dailyMissionService;
    private final DailyMissionViewService viewService;

    public DailyMissionHandler(
            DailyMissionGenerationService generationService,
            DailyMissionService dailyMissionService,
            DailyMissionViewService viewService
    ) {
        this.generationService = Objects.requireNonNull(generationService);
        this.dailyMissionService = Objects.requireNonNull(dailyMissionService);
        this.viewService = Objects.requireNonNull(viewService);
    }

    public SendMessage createDailyMissionMessage(
            String chatId,
            long telegramId,
            String languageCode
    ) {
        LocalDate today = LocalDate.now(BOT_ZONE);

        generationService.generateForDate(today);

        List<DailyMissionView> missions =
                viewService.getDailyMissionViews(
                        telegramId,
                        today,
                        languageCode
                );

        SendMessage message = new SendMessage();
        message.setChatId(chatId);

        if (missions.isEmpty()) {
            message.setText(
                    "🌱 DAILY MISSIONS\n\n" +
                            "No missions are available today. Please try again later."
            );
            return message;
        }

        StringBuilder text = new StringBuilder();
        text.append("🌱 DAILY ECO MISSIONS\n");
        text.append("📅 ").append(today).append("\n\n");
        text.append("Complete your missions and earn eco points!\n\n");

        List<List<InlineKeyboardButton>> keyboardRows =
                new ArrayList<>();

        for (int i = 0; i < missions.size(); i++) {
            DailyMissionView mission = missions.get(i);

            text.append(i + 1).append(". ")
                    .append(mission.title()).append("\n");

            text.append(mission.description()).append("\n");
            text.append("🏷 Category: ")
                    .append(mission.category()).append("\n");
            text.append("⭐ Points: ")
                    .append(mission.points()).append("\n");

            text.append("Status: ")
                    .append(getStatusLabel(mission.status()))
                    .append("\n\n");

            if (mission.status() == MissionStatus.ASSIGNED) {
                InlineKeyboardButton completeButton =
                        new InlineKeyboardButton();

                completeButton.setText("✅ Complete");
                completeButton.setCallbackData(
                        "dm:complete:" + mission.userMissionId()
                );

                InlineKeyboardButton skipButton =
                        new InlineKeyboardButton();

                skipButton.setText("⏭ Skip");
                skipButton.setCallbackData(
                        "dm:skip:" + mission.userMissionId()
                );

                keyboardRows.add(
                        List.of(completeButton, skipButton)
                );
            }
        }

        if (!keyboardRows.isEmpty()) {
            InlineKeyboardMarkup keyboard =
                    new InlineKeyboardMarkup();

            keyboard.setKeyboard(keyboardRows);
            message.setReplyMarkup(keyboard);
        }

        message.setText(text.toString());
        return message;
    }

    public CallbackResult processCallback(
            long telegramId,
            String callbackData,
            String languageCode
    ) {
        if (callbackData == null || callbackData.isBlank()) {
            return new CallbackResult(
                    false,
                    "Invalid mission action."
            );
        }

        String[] parts = callbackData.split(":", -1);

        if (parts.length != 3 || !"dm".equals(parts[0])) {
            return new CallbackResult(
                    false,
                    "Invalid mission action."
            );
        }

        long userMissionId;

        try {
            userMissionId = Long.parseLong(parts[2]);
        } catch (NumberFormatException e) {
            return new CallbackResult(
                    false,
                    "Invalid mission ID."
            );
        }

        if (userMissionId <= 0) {
            return new CallbackResult(
                    false,
                    "Invalid mission ID."
            );
        }

        LocalDate today = LocalDate.now(BOT_ZONE);

        generationService.generateForDate(today);

        List<DailyMissionView> todaysMissions =
                viewService.getDailyMissionViews(
                        telegramId,
                        today,
                        languageCode
                );

        boolean isAvailable = todaysMissions.stream()
                .anyMatch(mission ->
                        mission.userMissionId() == userMissionId
                                && mission.status() == MissionStatus.ASSIGNED
                );

        if (!isAvailable) {
            return new CallbackResult(
                    false,
                    "This mission is no longer available."
            );
        }

        return switch (parts[1]) {
            case "complete" -> {
                boolean completed =
                        dailyMissionService.completeMission(
                                telegramId,
                                userMissionId
                        );

                yield completed
                        ? new CallbackResult(
                        true,
                        "Mission completed! Points awarded. 🌱"
                )
                        : new CallbackResult(
                        false,
                        "Mission was already processed."
                );
            }

            case "skip" -> {
                boolean skipped =
                        dailyMissionService.skipMission(
                                telegramId,
                                userMissionId
                        );

                yield skipped
                        ? new CallbackResult(
                        true,
                        "Mission skipped."
                )
                        : new CallbackResult(
                        false,
                        "Mission was already processed."
                );
            }

            default -> new CallbackResult(
                    false,
                    "Unknown mission action."
            );
        };
    }

    private String getStatusLabel(MissionStatus status) {
        return switch (status) {
            case ASSIGNED -> "⏳ In progress";
            case COMPLETED -> "✅ Completed";
            case SKIPPED -> "⏭ Skipped";
        };
    }

    public record CallbackResult(
            boolean successful,
            String message
    ) {
    }
}