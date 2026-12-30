package com.ourlittleplanet.handlers;

import com.ourlittleplanet.keyboards.MainMenu;
import com.ourlittleplanet.model.AppUser;
import com.ourlittleplanet.model.UserStatistics;
import com.ourlittleplanet.services.BotLocalization;
import com.ourlittleplanet.services.UserRegistrationService;
import com.ourlittleplanet.services.UserStatisticsService;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class CommandHandler {

    private static final ZoneId BOT_ZONE =
            ZoneId.of("Asia/Tashkent");

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern(
                    "yyyy-MM-dd HH:mm",
                    Locale.ROOT
            ).withZone(BOT_ZONE);

    private final UserRegistrationService registrationService;
    private final DailyMissionHandler dailyMissionHandler;
    private final UserStatisticsService statisticsService;
    private final AchievementHandler achievementHandler;
    private final LeaderboardHandler leaderboardHandler;
    private final EcoKnowledgeHandler ecoKnowledgeHandler;
    private final SettingsHandler settingsHandler;

    public CommandHandler(
            UserRegistrationService registrationService,
            DailyMissionHandler dailyMissionHandler,
            UserStatisticsService statisticsService,
            AchievementHandler achievementHandler,
            LeaderboardHandler leaderboardHandler,
            EcoKnowledgeHandler ecoKnowledgeHandler,
            SettingsHandler settingsHandler
    ) {
        this.registrationService = Objects.requireNonNull(
                registrationService,
                "UserRegistrationService cannot be null"
        );

        this.dailyMissionHandler = dailyMissionHandler;
        this.statisticsService = statisticsService;
        this.achievementHandler = achievementHandler;
        this.leaderboardHandler = leaderboardHandler;
        this.ecoKnowledgeHandler = ecoKnowledgeHandler;
        this.settingsHandler = settingsHandler;
    }

    public CommandHandler(
            UserRegistrationService registrationService,
            DailyMissionHandler dailyMissionHandler,
            UserStatisticsService statisticsService,
            AchievementHandler achievementHandler,
            LeaderboardHandler leaderboardHandler
    ) {
        this(
                registrationService,
                dailyMissionHandler,
                statisticsService,
                achievementHandler,
                leaderboardHandler,
                null,
                null
        );
    }

    public CommandHandler(
            UserRegistrationService registrationService,
            DailyMissionHandler dailyMissionHandler,
            UserStatisticsService statisticsService,
            AchievementHandler achievementHandler
    ) {
        this(
                registrationService,
                dailyMissionHandler,
                statisticsService,
                achievementHandler,
                null,
                null,
                null
        );
    }

    public CommandHandler(
            UserRegistrationService registrationService,
            DailyMissionHandler dailyMissionHandler,
            UserStatisticsService statisticsService
    ) {
        this(
                registrationService,
                dailyMissionHandler,
                statisticsService,
                null,
                null,
                null,
                null
        );
    }

    public CommandHandler(
            UserRegistrationService registrationService,
            DailyMissionHandler dailyMissionHandler
    ) {
        this(
                registrationService,
                dailyMissionHandler,
                null,
                null,
                null,
                null,
                null
        );
    }

    public CommandHandler(UserRegistrationService registrationService) {
        this(
                registrationService,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }

    public SendMessage handle(
            String text,
            String chatId,
            long telegramId,
            String languageCode,
            boolean isNewUser
    ) {
        String language = BotLocalization.normalize(languageCode);

        if (text == null || text.isBlank()) {
            return createUnknownMessage(chatId, language);
        }

        String input = text.trim();

        if (isNewUser) {
            return createLanguageSelectionMessage(
                    chatId,
                    telegramId,
                    language
            );
        }

        if (input.equalsIgnoreCase("/start")
                || input.equalsIgnoreCase("/restart")) {
            return createWelcomeMessage(
                    chatId,
                    telegramId,
                    language
            );
        }

        if (input.equalsIgnoreCase("/help")) {
            return createHelpMessage(chatId, language);
        }

        if (input.equals(BotLocalization.dailyMission(language))) {
            if (dailyMissionHandler == null) {
                return createUnavailableMessage(chatId, language);
            }

            return dailyMissionHandler.createDailyMissionMessage(
                    chatId,
                    telegramId,
                    language
            );
        }

        if (input.equals(BotLocalization.myPlanet(language))) {
            return createProfileMessage(
                    chatId,
                    telegramId,
                    language
            );
        }

        if (input.equals(BotLocalization.achievements(language))) {
            if (achievementHandler == null) {
                return createUnavailableMessage(chatId, language);
            }

            return achievementHandler.createAchievementMessage(
                    chatId,
                    telegramId,
                    language
            );
        }

        if (input.equals(BotLocalization.ecoKnowledge(language))) {
            if (ecoKnowledgeHandler == null) {
                return createUnavailableMessage(chatId, language);
            }

            return ecoKnowledgeHandler.createCategoriesMessage(
                    chatId,
                    language
            );
        }

        if (input.equals(BotLocalization.leaderboard(language))) {
            if (leaderboardHandler == null) {
                return createUnavailableMessage(chatId, language);
            }

            return leaderboardHandler.createLeaderboardMessage(
                    chatId,
                    telegramId,
                    language
            );
        }

        if (input.equals(BotLocalization.settings(language))) {
            if (settingsHandler == null) {
                return createUnavailableMessage(chatId, language);
            }

            return settingsHandler.createSettingsMessage(
                    chatId,
                    telegramId,
                    language
            );
        }

        return createUnknownMessage(chatId, language);
    }

    private SendMessage createLanguageSelectionMessage(
            String chatId,
            long telegramId,
            String language
    ) {
        String firstName = registrationService.findUser(telegramId)
                .map(AppUser::firstName)
                .filter(name -> !name.isBlank())
                .orElse("Friend");

        SendMessage message = new SendMessage();
        message.setChatId(chatId);

        message.setText(
                BotLocalization.welcome(language, firstName)
                        + "\n\n"
                        + BotLocalization.chooseLanguage(language)
        );

        InlineKeyboardButton uzButton =
                createLanguageButton("🇺🇿 O‘zbekcha", "uz");

        InlineKeyboardButton enButton =
                createLanguageButton("🇬🇧 English", "en");

        InlineKeyboardButton ruButton =
                createLanguageButton("🇷🇺 Русский", "ru");

        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();

        keyboard.setKeyboard(List.of(
                List.of(uzButton),
                List.of(enButton),
                List.of(ruButton)
        ));

        message.setReplyMarkup(keyboard);

        return message;
    }

    private InlineKeyboardButton createLanguageButton(
            String text,
            String language
    ) {
        InlineKeyboardButton button = new InlineKeyboardButton();

        button.setText(text);
        button.setCallbackData("start:language:" + language);

        return button;
    }

    public SendMessage createPostLanguageWelcomeMessage(
            String chatId,
            long telegramId,
            String languageCode
    ) {
        String language = BotLocalization.normalize(languageCode);

        AppUser user = registrationService.findUser(telegramId)
                .orElse(null);

        String firstName = user == null
                ? "Friend"
                : user.firstName();

        SendMessage message = new SendMessage();

        message.setChatId(chatId);
        message.setText(
                BotLocalization.welcome(language, firstName)
        );

        message.setReplyMarkup(
                MainMenu.createMainMenu(language)
        );

        return message;
    }

    public SendMessage createLanguageUpdatedMenuMessage(
            String chatId,
            String languageCode
    ) {
        String language = BotLocalization.normalize(languageCode);

        SendMessage message = new SendMessage();

        message.setChatId(chatId);
        message.setText(
                BotLocalization.languageSaved(language)
        );

        message.setReplyMarkup(
                MainMenu.createMainMenu(language)
        );

        return message;
    }

    private SendMessage createWelcomeMessage(
            String chatId,
            long telegramId,
            String language
    ) {
        AppUser user = registrationService.findUser(telegramId)
                .orElse(null);

        if (user == null) {
            SendMessage message = new SendMessage();
            message.setChatId(chatId);
            message.setText(
                    BotLocalization.profileNotFound(language)
            );
            return message;
        }

        SendMessage message = new SendMessage();

        message.setChatId(chatId);
        message.setText(
                BotLocalization.welcome(
                        language,
                        user.firstName()
                )
        );

        message.setReplyMarkup(
                MainMenu.createMainMenu(language)
        );

        return message;
    }

    private SendMessage createProfileMessage(
            String chatId,
            long telegramId,
            String language
    ) {
        Optional<AppUser> userOptional =
                registrationService.findUser(telegramId);

        if (userOptional.isEmpty()) {
            SendMessage message = new SendMessage();
            message.setChatId(chatId);
            message.setText(
                    BotLocalization.profileNotFound(language)
            );
            return message;
        }

        AppUser user = userOptional.get();

        UserStatistics statistics = statisticsService == null
                ? new UserStatistics(telegramId, 0, 0, 0, 0)
                : statisticsService.getStatistics(telegramId)
                .orElse(new UserStatistics(
                        telegramId,
                        0,
                        0,
                        0,
                        0
                ));

        StringBuilder text = new StringBuilder();

        text.append(profileTitle(language)).append("\n\n");

        text.append("👤 ")
                .append(user.firstName());

        if (user.lastName() != null
                && !user.lastName().isBlank()) {
            text.append(" ").append(user.lastName());
        }

        text.append("\n");

        if (user.username() != null
                && !user.username().isBlank()) {
            text.append("@")
                    .append(user.username())
                    .append("\n");
        }

        text.append("\n");
        text.append(statisticsTitle(language)).append("\n\n");

        text.append("⭐ ")
                .append(pointsLabel(language))
                .append(": ")
                .append(statistics.totalPoints())
                .append("\n");

        text.append("✅ ")
                .append(completedMissionsLabel(language))
                .append(": ")
                .append(statistics.completedMissions())
                .append("\n");

        text.append("⏳ ")
                .append(activeMissionsLabel(language))
                .append(": ")
                .append(statistics.activeMissions())
                .append("\n");

        text.append("⏭ ")
                .append(skippedMissionsLabel(language))
                .append(": ")
                .append(statistics.skippedMissions())
                .append("\n");

        if (user.registeredAt() != null) {
            text.append("\n📅 ")
                    .append(registrationDateLabel(language))
                    .append(": ")
                    .append(DATE_FORMATTER.format(user.registeredAt()));
        }

        text.append("\n\n")
                .append(profileFooter(language));

        SendMessage message = new SendMessage();

        message.setChatId(chatId);
        message.setText(text.toString());

        return message;
    }

    private SendMessage createHelpMessage(
            String chatId,
            String language
    ) {
        SendMessage message = new SendMessage();

        message.setChatId(chatId);
        message.setText(helpText(language));

        return message;
    }

    private SendMessage createUnknownMessage(
            String chatId,
            String language
    ) {
        SendMessage message = new SendMessage();

        message.setChatId(chatId);
        message.setText(
                BotLocalization.unknownMessage(language)
        );

        return message;
    }

    private SendMessage createUnavailableMessage(
            String chatId,
            String language
    ) {
        SendMessage message = new SendMessage();

        message.setChatId(chatId);
        message.setText(unavailableText(language));

        return message;
    }

    private String profileTitle(String language) {
        return switch (language) {
            case "uz" -> "🌍 MENING SAYYORAM";
            case "ru" -> "🌍 МОЯ ПЛАНЕТА";
            default -> "🌍 MY PLANET";
        };
    }

    private String statisticsTitle(String language) {
        return switch (language) {
            case "uz" -> "📊 STATISTIKA";
            case "ru" -> "📊 СТАТИСТИКА";
            default -> "📊 STATISTICS";
        };
    }

    private String pointsLabel(String language) {
        return switch (language) {
            case "uz" -> "Jami ballar";
            case "ru" -> "Всего баллов";
            default -> "Total points";
        };
    }

    private String completedMissionsLabel(String language) {
        return switch (language) {
            case "uz" -> "Bajarilgan vazifalar";
            case "ru" -> "Выполненные задания";
            default -> "Completed missions";
        };
    }

    private String activeMissionsLabel(String language) {
        return switch (language) {
            case "uz" -> "Faol vazifalar";
            case "ru" -> "Активные задания";
            default -> "Active missions";
        };
    }

    private String skippedMissionsLabel(String language) {
        return switch (language) {
            case "uz" -> "O‘tkazib yuborilgan";
            case "ru" -> "Пропущенные задания";
            default -> "Skipped missions";
        };
    }

    private String registrationDateLabel(String language) {
        return switch (language) {
            case "uz" -> "Ro‘yxatdan o‘tgan sana";
            case "ru" -> "Дата регистрации";
            default -> "Registered";
        };
    }

    private String profileFooter(String language) {
        return switch (language) {
            case "uz" ->
                    "🌱 Har bir harakatingiz sayyoramiz kelajagiga hissa qo‘shadi!";
            case "ru" ->
                    "🌱 Каждое ваше действие помогает нашей планете!";
            default ->
                    "🌱 Every action you take helps our planet!";
        };
    }

    private String helpText(String language) {
        return switch (language) {
            case "uz" ->
                    """
                    🌍 OUR LITTLE PLANET — YORDAM

                    🌱 Kunlik vazifa — ekologik vazifalarni bajaring.
                    🌍 Mening sayyoram — shaxsiy profilingiz va statistikangiz.
                    🏆 Yutuqlar — qo‘lga kiritgan nishonlaringiz.
                    📚 Ekologik bilimlar — ekologiya haqida o‘rganing.
                    🌎 Reyting — boshqa ishtirokchilar bilan taqqoslang.
                    ⚙️ Sozlamalar — bot tilini o‘zgartiring.

                    Buyruqlar:
/start — Botni boshlash
/help — Yordam
/restart — Asosiy menyuga qaytish
                    """;

            case "ru" ->
                    """
                    🌍 OUR LITTLE PLANET — ПОМОЩЬ

                    🌱 Ежедневная миссия — выполняйте экологические задания.
                    🌍 Моя планета — ваш профиль и статистика.
                    🏆 Достижения — ваши награды.
                    📚 Экознания — изучайте экологию.
                    🌎 Рейтинг — сравнивайте результаты с другими.
                    ⚙️ Настройки — изменяйте язык бота.

                    Команды:
/start — Начать
/help — Помощь
/restart — Вернуться в главное меню
                    """;

            default ->
                    """
                    🌍 OUR LITTLE PLANET — HELP

                    🌱 Daily Mission — complete eco-friendly tasks.
                    🌍 My Planet — view your profile and statistics.
                    🏆 Achievements — view your earned badges.
                    📚 Eco Knowledge — learn about the environment.
                    🌎 Leaderboard — compare your progress.
                    ⚙️ Settings — change the bot language.

                    Commands:
/start — Start the bot
/help — Show help
/restart — Return to the main menu
                    """;
        };
    }

    private String unavailableText(String language) {
        return switch (language) {
            case "uz" -> "Bu bo‘lim hozircha mavjud emas.";
            case "ru" -> "Этот раздел пока недоступен.";
            default -> "This section is currently unavailable.";
        };
    }
}