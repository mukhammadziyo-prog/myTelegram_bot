
        package com.ourlittleplanet.bot;

import com.ourlittleplanet.handlers.AchievementHandler;
import com.ourlittleplanet.handlers.CommandHandler;
import com.ourlittleplanet.handlers.DailyMissionHandler;
import com.ourlittleplanet.handlers.EcoKnowledgeHandler;
import com.ourlittleplanet.handlers.LeaderboardHandler;
import com.ourlittleplanet.handlers.SettingsHandler;
import com.ourlittleplanet.repositories.AchievementRepository;
import com.ourlittleplanet.repositories.DailyMissionRepository;
import com.ourlittleplanet.repositories.EcoKnowledgeRepository;
import com.ourlittleplanet.repositories.LeaderboardRepository;
import com.ourlittleplanet.repositories.MissionRepository;
import com.ourlittleplanet.repositories.MissionTranslationRepository;
import com.ourlittleplanet.repositories.PostgresAchievementRepository;
import com.ourlittleplanet.repositories.PostgresDailyMissionRepository;
import com.ourlittleplanet.repositories.PostgresEcoKnowledgeRepository;
import com.ourlittleplanet.repositories.PostgresLeaderboardRepository;
import com.ourlittleplanet.repositories.PostgresMissionRepository;
import com.ourlittleplanet.repositories.PostgresMissionTranslationRepository;
import com.ourlittleplanet.repositories.PostgresUserAchievementRepository;
import com.ourlittleplanet.repositories.PostgresUserMissionRepository;
import com.ourlittleplanet.repositories.PostgresUserRepository;
import com.ourlittleplanet.repositories.PostgresUserStatisticsRepository;
import com.ourlittleplanet.repositories.UserAchievementRepository;
import com.ourlittleplanet.repositories.UserMissionRepository;
import com.ourlittleplanet.repositories.UserRepository;
import com.ourlittleplanet.repositories.UserStatisticsRepository;
import com.ourlittleplanet.services.AchievementService;
import com.ourlittleplanet.services.BotLocalization;
import com.ourlittleplanet.services.DailyMissionGenerationService;
import com.ourlittleplanet.services.DailyMissionService;
import com.ourlittleplanet.services.DailyMissionViewService;
import com.ourlittleplanet.services.EcoKnowledgeService;
import com.ourlittleplanet.services.LeaderboardService;
import com.ourlittleplanet.services.UserRegistrationService;
import com.ourlittleplanet.services.UserStatisticsService;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;

public class MyBot extends TelegramLongPollingBot {

    private final CommandHandler commandHandler;
    private final UserRegistrationService registrationService;
    private final DailyMissionHandler dailyMissionHandler;
    private final EcoKnowledgeHandler ecoKnowledgeHandler;
    private final SettingsHandler settingsHandler;

    public MyBot() {
        UserRepository userRepository =
                new PostgresUserRepository();

        UserStatisticsRepository statisticsRepository =
                new PostgresUserStatisticsRepository();

        AchievementRepository achievementRepository =
                new PostgresAchievementRepository();

        UserAchievementRepository userAchievementRepository =
                new PostgresUserAchievementRepository();

        LeaderboardRepository leaderboardRepository =
                new PostgresLeaderboardRepository();

        MissionRepository missionRepository =
                new PostgresMissionRepository();

        MissionTranslationRepository translationRepository =
                new PostgresMissionTranslationRepository();

        DailyMissionRepository dailyMissionRepository =
                new PostgresDailyMissionRepository();

        UserMissionRepository userMissionRepository =
                new PostgresUserMissionRepository();

        EcoKnowledgeRepository ecoKnowledgeRepository =
                new PostgresEcoKnowledgeRepository();

        this.registrationService =
                new UserRegistrationService(userRepository);

        UserStatisticsService statisticsService =
                new UserStatisticsService(statisticsRepository);

        AchievementService achievementService =
                new AchievementService(
                        achievementRepository,
                        userAchievementRepository,
                        statisticsRepository
                );

        LeaderboardService leaderboardService =
                new LeaderboardService(leaderboardRepository);

        DailyMissionGenerationService generationService =
                new DailyMissionGenerationService(
                        missionRepository,
                        dailyMissionRepository
                );

        DailyMissionService dailyMissionService =
                new DailyMissionService(
                        dailyMissionRepository,
                        userMissionRepository
                );

        DailyMissionViewService viewService =
                new DailyMissionViewService(
                        dailyMissionService,
                        dailyMissionRepository,
                        missionRepository,
                        translationRepository
                );

        this.dailyMissionHandler =
                new DailyMissionHandler(
                        generationService,
                        dailyMissionService,
                        viewService
                );

        AchievementHandler achievementHandler =
                new AchievementHandler(achievementService);

        LeaderboardHandler leaderboardHandler =
                new LeaderboardHandler(leaderboardService);

        EcoKnowledgeService ecoKnowledgeService =
                new EcoKnowledgeService(ecoKnowledgeRepository);

        this.ecoKnowledgeHandler =
                new EcoKnowledgeHandler(ecoKnowledgeService);

        this.settingsHandler =
                new SettingsHandler(registrationService);

        this.commandHandler =
                new CommandHandler(
                        registrationService,
                        dailyMissionHandler,
                        statisticsService,
                        achievementHandler,
                        leaderboardHandler,
                        ecoKnowledgeHandler,
                        settingsHandler
                );
    }

    @Override
    public String getBotUsername() {
        return BotConfig.getBotUsername();
    }

    @Override
    public String getBotToken() {
        return BotConfig.getBotToken();
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update == null) {
            return;
        }

        try {
            if (update.hasCallbackQuery()) {
                handleCallbackQuery(update.getCallbackQuery());
                return;
            }

            if (!update.hasMessage()
                    || !update.getMessage().hasText()) {
                return;
            }

            var telegramUser = update.getMessage().getFrom();

            if (telegramUser == null) {
                return;
            }

            boolean isNewUser =
                    registrationService.registerIfAbsent(telegramUser);

            if (!isNewUser) {
                registrationService.updateProfile(telegramUser);
            }

            String chatId =
                    update.getMessage().getChatId().toString();

            long telegramId = telegramUser.getId();

            String languageCode =
                    registrationService.getPreferredLanguage(telegramId);

            SendMessage response = commandHandler.handle(
                    update.getMessage().getText(),
                    chatId,
                    telegramId,
                    languageCode,
                    isNewUser
            );

            if (response != null) {
                execute(response);
            }

        } catch (Exception exception) {
            System.err.println("Error while processing Telegram update:");
            exception.printStackTrace();
        }
    }

    private void handleCallbackQuery(CallbackQuery callback)
            throws TelegramApiException {

        if (callback == null) {
            return;
        }

        String callbackId = callback.getId();

        var telegramUser = callback.getFrom();

        if (telegramUser == null) {
            answerCallback(callbackId, "Unable to identify the user.", true);
            return;
        }

        long telegramId = telegramUser.getId();

        if (registrationService.findUser(telegramId).isEmpty()) {
            answerCallback(callbackId, "Please use /start first.", true);
            return;
        }

        String callbackData = callback.getData();

        if (callbackData == null || callbackData.isBlank()) {
            answerCallback(callbackId, "Invalid action.", true);
            return;
        }

        if (callback.getMessage() == null) {
            answerCallback(
                    callbackId,
                    "This message is no longer available.",
                    true
            );
            return;
        }

        String chatId =
                callback.getMessage().getChatId().toString();

        int messageId =
                callback.getMessage().getMessageId();

        if (callbackData.startsWith("start:language:")) {
            handleInitialLanguageSelection(
                    callbackId,
                    callbackData,
                    chatId,
                    messageId,
                    telegramId
            );
            return;
        }

        String language =
                registrationService.getPreferredLanguage(telegramId);

        SendMessage refreshedMessage;
        String callbackResponse;
        boolean successful;
        boolean languageChanged = false;

        if (callbackData.startsWith("dm:")) {
            DailyMissionHandler.CallbackResult result =
                    dailyMissionHandler.processCallback(
                            telegramId,
                            callbackData,
                            language
                    );

            successful = result.successful();
            callbackResponse = result.message();

            refreshedMessage =
                    dailyMissionHandler.createDailyMissionMessage(
                            chatId,
                            telegramId,
                            language
                    );

        } else if (callbackData.startsWith("eco:")) {
            EcoKnowledgeHandler.CallbackResult result =
                    ecoKnowledgeHandler.processCallback(
                            chatId,
                            callbackData,
                            language
                    );

            successful = result.successful();
            callbackResponse = result.message();
            refreshedMessage = result.refreshedMessage();

        } else if (callbackData.startsWith("settings:")) {
            String previousLanguage = language;

            SettingsHandler.CallbackResult result =
                    settingsHandler.processCallback(
                            chatId,
                            telegramId,
                            callbackData
                    );

            successful = result.successful();
            callbackResponse = result.message();
            refreshedMessage = result.refreshedMessage();

            String currentLanguage =
                    registrationService.getPreferredLanguage(telegramId);

            languageChanged = successful
                    && !previousLanguage.equals(currentLanguage);

        } else {
            answerCallback(
                    callbackId,
                    "This action is not supported.",
                    true
            );
            return;
        }

        answerCallback(
                callbackId,
                callbackResponse,
                !successful
        );

        if (refreshedMessage != null) {
            var replyMarkup = refreshedMessage.getReplyMarkup();

            InlineKeyboardMarkup inlineKeyboard =
                    replyMarkup instanceof InlineKeyboardMarkup markup
                            ? markup
                            : null;

            editMessage(
                    chatId,
                    messageId,
                    refreshedMessage.getText(),
                    inlineKeyboard
            );
        }

        if (languageChanged) {
            String savedLanguage =
                    registrationService.getPreferredLanguage(telegramId);

            execute(
                    commandHandler.createLanguageUpdatedMenuMessage(
                            chatId,
                            savedLanguage
                    )
            );
        }
    }

    private void handleInitialLanguageSelection(
            String callbackId,
            String callbackData,
            String chatId,
            int messageId,
            long telegramId
    ) throws TelegramApiException {

        String[] parts = callbackData.split(":", -1);

        if (parts.length != 3) {
            answerCallback(callbackId, "Invalid language selection.", true);
            return;
        }

        String selectedLanguage = parts[2];

        boolean updated =
                registrationService.updatePreferredLanguage(
                        telegramId,
                        selectedLanguage
                );

        if (!updated) {
            answerCallback(
                    callbackId,
                    "Could not save language. Please try again.",
                    true
            );
            return;
        }

        String savedLanguage =
                registrationService.getPreferredLanguage(telegramId);

        answerCallback(
                callbackId,
                BotLocalization.languageSaved(savedLanguage),
                false
        );

        editMessage(
                chatId,
                messageId,
                BotLocalization.languageSaved(savedLanguage),
                emptyInlineKeyboard()
        );

        execute(
                commandHandler.createPostLanguageWelcomeMessage(
                        chatId,
                        telegramId,
                        savedLanguage
                )
        );
    }

    private void editMessage(
            String chatId,
            int messageId,
            String text,
            org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup keyboard
    ) throws TelegramApiException {

        EditMessageText editMessage = new EditMessageText();

        editMessage.setChatId(chatId);
        editMessage.setMessageId(messageId);
        editMessage.setText(text);

        if (keyboard == null) {
            editMessage.setReplyMarkup(emptyInlineKeyboard());
        } else {
            editMessage.setReplyMarkup(keyboard);
        }

        execute(editMessage);
    }

    private InlineKeyboardMarkup emptyInlineKeyboard() {
        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        keyboard.setKeyboard(List.of());
        return keyboard;
    }

    private void answerCallback(
            String callbackId,
            String text,
            boolean showAlert
    ) throws TelegramApiException {

        AnswerCallbackQuery answer = new AnswerCallbackQuery();

        answer.setCallbackQueryId(callbackId);
        answer.setText(text);
        answer.setShowAlert(showAlert);

        execute(answer);
    }
}
