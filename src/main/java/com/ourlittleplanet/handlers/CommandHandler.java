
package com.ourlittleplanet.handlers;

import com.ourlittleplanet.keyboards.MainMenu;
import com.ourlittleplanet.model.AppUser;
import com.ourlittleplanet.model.UserStatistics;
import com.ourlittleplanet.services.UserRegistrationService;
import com.ourlittleplanet.services.UserStatisticsService;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

public class CommandHandler {

    private final MenuHandler menuHandler;
    private final UserRegistrationService registrationService;
    private final DailyMissionHandler dailyMissionHandler;
    private final UserStatisticsService statisticsService;

    public CommandHandler(
            UserRegistrationService registrationService,
            DailyMissionHandler dailyMissionHandler,
            UserStatisticsService statisticsService
    ) {
        this.menuHandler = new MenuHandler();
        this.registrationService = registrationService;
        this.dailyMissionHandler = dailyMissionHandler;
        this.statisticsService = statisticsService;
    }

    // Backward-compatible constructor.
    public CommandHandler(
            UserRegistrationService registrationService,
            DailyMissionHandler dailyMissionHandler
    ) {
        this(registrationService, dailyMissionHandler, null);
    }

    public CommandHandler(UserRegistrationService registrationService) {
        this(registrationService, null, null);
    }

    public SendMessage handle(
            String text,
            String chatId,
            long telegramId
    ) {
        return handle(text, chatId, telegramId, "en");
    }

    public SendMessage handle(
            String text,
            String chatId,
            long telegramId,
            String languageCode
    ) {
        if (text == null || text.isBlank()) {
            return createUnknownMessage(chatId);
        }

        String command = text.trim().toLowerCase(Locale.ROOT);

        if (command.contains("@")) {
            command = command.substring(0, command.indexOf("@"));
        }

        switch (command) {
            case "/start":
            case "/restart":
                return createWelcomeMessage(chatId, telegramId);

            case "/help":
                return createHelpMessage(chatId);

            default:
                if (text.trim().equals("🌍 My Planet")) {
                    return createProfileMessage(chatId, telegramId);
                }

                if (text.trim().equals("🌱 Daily Mission")) {
                    if (dailyMissionHandler == null) {
                        return createUnavailableMessage(chatId);
                    }

                    return dailyMissionHandler.createDailyMissionMessage(
                            chatId,
                            telegramId,
                            languageCode
                    );
                }

                SendMessage menuResponse =
                        menuHandler.handle(text, chatId);

                if (menuResponse != null) {
                    return menuResponse;
                }

                return createUnknownMessage(chatId);
        }
    }

    private SendMessage createWelcomeMessage(
            String chatId,
            long telegramId
    ) {
        String firstName = registrationService.findUser(telegramId)
                .map(AppUser::firstName)
                .filter(name -> name != null && !name.isBlank())
                .orElse("Friend");

        SendMessage message = new SendMessage();
        message.setChatId(chatId);

        message.setText(
                "🌍 Welcome to Our Little Planet, " + firstName + "!\n\n" +
                        "Your journey towards a greener planet starts here.\n" +
                        "Small actions can make a big difference!"
        );

        message.setReplyMarkup(MainMenu.createMainMenu(
                "🌱 Daily Mission",
                "🌍 My Planet",
                "🏆 Achievements",
                "📚 Eco Knowledge",
                "🌎 Leaderboard",
                "⚙️ Settings"
        ));

        return message;
    }

    private SendMessage createProfileMessage(
            String chatId,
            long telegramId
    ) {
        Optional<AppUser> optionalUser =
                registrationService.findUser(telegramId);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);

        if (optionalUser.isEmpty()) {
            message.setText(
                    "Your profile was not found. Please use /start."
            );
            return message;
        }

        AppUser user = optionalUser.get();

        String fullName = user.firstName() == null
                || user.firstName().isBlank()
                ? "Unknown"
                : user.firstName();

        if (user.lastName() != null && !user.lastName().isBlank()) {
            fullName += " " + user.lastName();
        }

        String username = user.username() == null
                || user.username().isBlank()
                ? "Not provided"
                : "@" + user.username();

        String language = user.languageCode() == null
                || user.languageCode().isBlank()
                ? "Unknown"
                : user.languageCode();

        String registrationDate = DateTimeFormatter
                .ofPattern("dd.MM.yyyy HH:mm")
                .withZone(ZoneId.of("Asia/Tashkent"))
                .format(user.registeredAt());

        StringBuilder profile = new StringBuilder();

        profile.append("🌍 MY PLANET — YOUR PROFILE\n\n");

        profile.append("👤 Name: ")
                .append(fullName)
                .append("\n");

        profile.append("🆔 Telegram ID: ")
                .append(user.telegramId())
                .append("\n");

        profile.append("📱 Username: ")
                .append(username)
                .append("\n");

        profile.append("🌐 Language: ")
                .append(language)
                .append("\n");

        profile.append("📅 Joined: ")
                .append(registrationDate)
                .append("\n\n");

        profile.append("🌱 ENVIRONMENTAL STATISTICS\n\n");

        if (statisticsService == null) {
            profile.append(
                    "Statistics are temporarily unavailable."
            );
        } else {
            Optional<UserStatistics> optionalStatistics =
                    statisticsService.getStatistics(telegramId);

            if (optionalStatistics.isPresent()) {
                UserStatistics statistics = optionalStatistics.get();

                profile.append("⭐ Total points: ")
                        .append(statistics.totalPoints())
                        .append("\n");

                profile.append("✅ Completed missions: ")
                        .append(statistics.completedMissions())
                        .append("\n");

                profile.append("🟡 Active missions: ")
                        .append(statistics.activeMissions())
                        .append("\n");

                profile.append("⏭ Skipped missions: ")
                        .append(statistics.skippedMissions());

            } else {
                profile.append(
                        "Statistics are not available yet."
                );
            }
        }

        profile.append("\n\n");
        profile.append(
                "Your eco journey starts with small actions! 🌍"
        );

        message.setText(profile.toString());

        return message;
    }

    private SendMessage createHelpMessage(String chatId) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);

        message.setText(
                "🌍 Our Little Planet — Help\n\n" +
                        "/start - Start the bot\n" +
                        "/help - Show help\n" +
                        "/restart - Return to main menu"
        );

        return message;
    }

    private SendMessage createUnknownMessage(String chatId) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);

        message.setText(
                "I don't understand that message. 🤔\n\n" +
                        "Please use /help or choose an option from the menu."
        );

        return message;
    }

    private SendMessage createUnavailableMessage(String chatId) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);

        message.setText(
                "Daily Missions are temporarily unavailable. Please try again later."
        );

        return message;
    }
}
