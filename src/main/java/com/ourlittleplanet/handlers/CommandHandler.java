package com.ourlittleplanet.handlers;

import com.ourlittleplanet.keyboards.MainMenu;
import com.ourlittleplanet.model.AppUser;
import com.ourlittleplanet.services.UserRegistrationService;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

public class CommandHandler {

    private final MenuHandler menuHandler;
    private final UserRegistrationService registrationService;
    private final DailyMissionHandler dailyMissionHandler;

    public CommandHandler(
            UserRegistrationService registrationService,
            DailyMissionHandler dailyMissionHandler
    ) {
        this.menuHandler = new MenuHandler();
        this.registrationService = registrationService;
        this.dailyMissionHandler = dailyMissionHandler;
    }

    // Backward-compatible constructor.
    public CommandHandler(UserRegistrationService registrationService) {
        this(registrationService, null);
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
                .filter(name -> !name.isBlank())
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

        String fullName = user.firstName();

        if (user.lastName() != null && !user.lastName().isBlank()) {
            fullName += " " + user.lastName();
        }

        String username = user.username() == null
                ? "Not provided"
                : "@" + user.username();

        String language = user.languageCode() == null
                ? "Unknown"
                : user.languageCode();

        String registrationDate = DateTimeFormatter
                .ofPattern("dd.MM.yyyy HH:mm")
                .withZone(ZoneId.of("Asia/Tashkent"))
                .format(user.registeredAt());

        message.setText(
                "🌍 MY PLANET — YOUR PROFILE\n\n" +
                        "👤 Name: " + fullName + "\n" +
                        "🆔 Telegram ID: " + user.telegramId() + "\n" +
                        "📱 Username: " + username + "\n" +
                        "🌐 Language: " + language + "\n" +
                        "📅 Joined: " + registrationDate + "\n\n" +
                        "Your eco journey starts with small actions!"
        );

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