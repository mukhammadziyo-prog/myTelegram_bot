        package com.ourlittleplanet.handlers;

import com.ourlittleplanet.model.DailyMissionView;
import com.ourlittleplanet.model.MissionStatus;
import com.ourlittleplanet.services.BotLocalization;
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
import java.util.Locale;
import java.util.Objects;

public class DailyMissionHandler {

    private static final ZoneId BOT_ZONE =
            ZoneId.of("Asia/Tashkent");

    private final DailyMissionGenerationService generationService;
    private final DailyMissionService dailyMissionService;
    private final DailyMissionViewService viewService;

    public DailyMissionHandler(
            DailyMissionGenerationService generationService,
            DailyMissionService dailyMissionService,
            DailyMissionViewService viewService
    ) {
        this.generationService = Objects.requireNonNull(
                generationService,
                "DailyMissionGenerationService cannot be null"
        );

        this.dailyMissionService = Objects.requireNonNull(
                dailyMissionService,
                "DailyMissionService cannot be null"
        );

        this.viewService = Objects.requireNonNull(
                viewService,
                "DailyMissionViewService cannot be null"
        );
    }

    public SendMessage createDailyMissionMessage(
            String chatId,
            long telegramId,
            String languageCode
    ) {
        String language = BotLocalization.normalize(languageCode);
        LocalDate today = LocalDate.now(BOT_ZONE);

        generationService.generateForDate(today);

        List<DailyMissionView> missions =
                viewService.getDailyMissionViews(
                        telegramId,
                        today,
                        language
                );

        SendMessage message = new SendMessage();
        message.setChatId(chatId);

        if (missions.isEmpty()) {
            message.setText(noMissionsText(language));
            return message;
        }

        StringBuilder text = new StringBuilder();

        text.append(title(language)).append("\n");
        text.append("📅 ").append(today).append("\n\n");
        text.append(introduction(language)).append("\n\n");

        List<List<InlineKeyboardButton>> keyboardRows =
                new ArrayList<>();

        for (int i = 0; i < missions.size(); i++) {
            DailyMissionView mission = missions.get(i);

            text.append(i + 1)
                    .append(". ")
                    .append(mission.title())
                    .append("\n");

            text.append(mission.description()).append("\n");

            text.append(categoryLabel(language))
                    .append(": ")
                    .append(categoryName(mission.category(), language))
                    .append("\n");

            text.append(pointsLabel(language))
                    .append(": ⭐ ")
                    .append(mission.points())
                    .append("\n");

            text.append(statusLabel(language))
                    .append(": ")
                    .append(getStatusLabel(mission.status(), language))
                    .append("\n\n");

            if (mission.status() == MissionStatus.ASSIGNED) {
                InlineKeyboardButton completeButton =
                        new InlineKeyboardButton();

                completeButton.setText(
                        completeButtonText(language)
                );

                completeButton.setCallbackData(
                        "dm:complete:" + mission.userMissionId()
                );

                InlineKeyboardButton skipButton =
                        new InlineKeyboardButton();

                skipButton.setText(skipButtonText(language));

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
        String language = BotLocalization.normalize(languageCode);

        if (callbackData == null || callbackData.isBlank()) {
            return new CallbackResult(
                    false,
                    invalidActionText(language)
            );
        }

        String[] parts = callbackData.split(":", -1);

        if (parts.length != 3 || !"dm".equals(parts[0])) {
            return new CallbackResult(
                    false,
                    invalidActionText(language)
            );
        }

        if (!"complete".equals(parts[1])
                && !"skip".equals(parts[1])) {
            return new CallbackResult(
                    false,
                    invalidActionText(language)
            );
        }

        long userMissionId;

        try {
            userMissionId = Long.parseLong(parts[2]);
        } catch (NumberFormatException exception) {
            return new CallbackResult(
                    false,
                    invalidMissionIdText(language)
            );
        }

        if (userMissionId <= 0) {
            return new CallbackResult(
                    false,
                    invalidMissionIdText(language)
            );
        }

        LocalDate today = LocalDate.now(BOT_ZONE);

        generationService.generateForDate(today);

        List<DailyMissionView> todaysMissions =
                viewService.getDailyMissionViews(
                        telegramId,
                        today,
                        language
                );

        boolean isAvailable = todaysMissions.stream()
                .anyMatch(mission ->
                        mission.userMissionId() == userMissionId
                                && mission.status() == MissionStatus.ASSIGNED
                );

        if (!isAvailable) {
            return new CallbackResult(
                    false,
                    unavailableMissionText(language)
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
                        completedText(language)
                )
                        : new CallbackResult(
                        false,
                        alreadyProcessedText(language)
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
                        skippedText(language)
                )
                        : new CallbackResult(
                        false,
                        alreadyProcessedText(language)
                );
            }

            default -> new CallbackResult(
                    false,
                    invalidActionText(language)
            );
        };
    }

    private String title(String language) {
        return switch (language) {
            case "uz" -> "🌱 KUNLIK EKOLOGIK VAZIFALAR";
            case "ru" -> "🌱 ЕЖЕДНЕВНЫЕ ЭКОЗАДАНИЯ";
            default -> "🌱 DAILY ECO MISSIONS";
        };
    }

    private String introduction(String language) {
        return switch (language) {
            case "uz" ->
                    "Vazifalarni bajaring va ekologik ballar to‘plang!";
            case "ru" ->
                    "Выполняйте задания и зарабатывайте эко-баллы!";
            default ->
                    "Complete your missions and earn eco points!";
        };
    }

    private String noMissionsText(String language) {
        return switch (language) {
            case "uz" ->
                    "🌱 KUNLIK VAZIFALAR\n\nBugun uchun vazifalar mavjud emas. Keyinroq qayta urinib ko‘ring.";
            case "ru" ->
                    "🌱 ЕЖЕДНЕВНЫЕ ЗАДАНИЯ\n\nНа сегодня заданий пока нет. Попробуйте позже.";
            default ->
                    "🌱 DAILY MISSIONS\n\nNo missions are available today. Please try again later.";
        };
    }

    private String categoryLabel(String language) {
        return switch (language) {
            case "uz" -> "🏷 Kategoriya";
            case "ru" -> "🏷 Категория";
            default -> "🏷 Category";
        };
    }

    private String pointsLabel(String language) {
        return switch (language) {
            case "uz" -> "Ball";
            case "ru" -> "Баллы";
            default -> "Points";
        };
    }

    private String statusLabel(String language) {
        return switch (language) {
            case "uz" -> "Holat";
            case "ru" -> "Статус";
            default -> "Status";
        };
    }

    private String getStatusLabel(
            MissionStatus status,
            String language
    ) {
        return switch (status) {
            case ASSIGNED -> switch (language) {
                case "uz" -> "⏳ Jarayonda";
                case "ru" -> "⏳ В процессе";
                default -> "⏳ In progress";
            };
            case COMPLETED -> switch (language) {
                case "uz" -> "✅ Bajarildi";
                case "ru" -> "✅ Выполнено";
                default -> "✅ Completed";
            };
            case SKIPPED -> switch (language) {
                case "uz" -> "⏭ O‘tkazib yuborildi";
                case "ru" -> "⏭ Пропущено";
                default -> "⏭ Skipped";
            };
        };
    }

    private String categoryName(
            String category,
            String language
    ) {
        if (category == null || category.isBlank()) {
            return switch (language) {
                case "uz" -> "Boshqa";
                case "ru" -> "Другое";
                default -> "Other";
            };
        }

        return switch (category.trim().toUpperCase(Locale.ROOT)) {
            case "RECYCLING" -> switch (language) {
                case "uz" -> "Qayta ishlash";
                case "ru" -> "Переработка";
                default -> "Recycling";
            };
            case "WATER" -> switch (language) {
                case "uz" -> "Suv";
                case "ru" -> "Вода";
                default -> "Water";
            };
            case "ENERGY" -> switch (language) {
                case "uz" -> "Energiya";
                case "ru" -> "Энергия";
                default -> "Energy";
            };
            case "BIODIVERSITY" -> switch (language) {
                case "uz" -> "Biologik xilma-xillik";
                case "ru" -> "Биоразнообразие";
                default -> "Biodiversity";
            };
            default -> category;
        };
    }

    private String completeButtonText(String language) {
        return switch (language) {
            case "uz" -> "✅ Bajarildi";
            case "ru" -> "✅ Выполнить";
            default -> "✅ Complete";
        };
    }

    private String skipButtonText(String language) {
        return switch (language) {
            case "uz" -> "⏭ O‘tkazish";
            case "ru" -> "⏭ Пропустить";
            default -> "⏭ Skip";
        };
    }

    private String completedText(String language) {
        return switch (language) {
            case "uz" ->
                    "Vazifa bajarildi! Ballar hisobingizga qo‘shildi. 🌱";
            case "ru" ->
                    "Задание выполнено! Баллы начислены. 🌱";
            default ->
                    "Mission completed! Points awarded. 🌱";
        };
    }

    private String skippedText(String language) {
        return switch (language) {
            case "uz" -> "Vazifa o‘tkazib yuborildi.";
            case "ru" -> "Задание пропущено.";
            default -> "Mission skipped.";
        };
    }

    private String alreadyProcessedText(String language) {
        return switch (language) {
            case "uz" -> "Bu vazifa avvalroq qayta ishlangan.";
            case "ru" -> "Это задание уже было обработано.";
            default -> "Mission was already processed.";
        };
    }

    private String unavailableMissionText(String language) {
        return switch (language) {
            case "uz" ->
                    "Bu vazifa endi mavjud emas yoki allaqachon bajarilgan.";
            case "ru" ->
                    "Это задание больше недоступно или уже выполнено.";
            default ->
                    "This mission is no longer available or was already processed.";
        };
    }

    private String invalidActionText(String language) {
        return switch (language) {
            case "uz" -> "Noto‘g‘ri vazifa amali.";
            case "ru" -> "Некорректное действие с заданием.";
            default -> "Invalid mission action.";
        };
    }

    private String invalidMissionIdText(String language) {
        return switch (language) {
            case "uz" -> "Vazifa identifikatori noto‘g‘ri.";
            case "ru" -> "Некорректный идентификатор задания.";
            default -> "Invalid mission ID.";
        };
    }

    public record CallbackResult(
            boolean successful,
            String message
    ) {
    }
}
