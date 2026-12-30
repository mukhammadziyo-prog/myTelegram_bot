
package com.ourlittleplanet.bot;

import com.ourlittleplanet.handlers.CommandHandler;
import com.ourlittleplanet.handlers.DailyMissionHandler;

import com.ourlittleplanet.repositories.PostgresUserRepository;
import com.ourlittleplanet.repositories.PostgresMissionRepository;
import com.ourlittleplanet.repositories.PostgresMissionTranslationRepository;
import com.ourlittleplanet.repositories.PostgresDailyMissionRepository;
import com.ourlittleplanet.repositories.PostgresUserMissionRepository;
import com.ourlittleplanet.repositories.PostgresUserStatisticsRepository;

import com.ourlittleplanet.repositories.UserRepository;
import com.ourlittleplanet.repositories.MissionRepository;
import com.ourlittleplanet.repositories.MissionTranslationRepository;
import com.ourlittleplanet.repositories.DailyMissionRepository;
import com.ourlittleplanet.repositories.UserMissionRepository;
import com.ourlittleplanet.repositories.UserStatisticsRepository;

import com.ourlittleplanet.services.UserRegistrationService;
import com.ourlittleplanet.services.DailyMissionGenerationService;
import com.ourlittleplanet.services.DailyMissionService;
import com.ourlittleplanet.services.DailyMissionViewService;
import com.ourlittleplanet.services.UserStatisticsService;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class MyBot extends TelegramLongPollingBot {

    private final CommandHandler commandHandler;
    private final UserRegistrationService registrationService;
    private final DailyMissionHandler dailyMissionHandler;

    public MyBot() {

        // User repositories
        UserRepository userRepository =
                new PostgresUserRepository();

        UserStatisticsRepository statisticsRepository =
                new PostgresUserStatisticsRepository();

        // Mission repositories
        MissionRepository missionRepository =
                new PostgresMissionRepository();

        MissionTranslationRepository translationRepository =
                new PostgresMissionTranslationRepository();

        DailyMissionRepository dailyMissionRepository =
                new PostgresDailyMissionRepository();

        UserMissionRepository userMissionRepository =
                new PostgresUserMissionRepository();

        // Services
        this.registrationService =
                new UserRegistrationService(userRepository);

        UserStatisticsService statisticsService =
                new UserStatisticsService(statisticsRepository);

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

        // Daily Mission Telegram handler
        this.dailyMissionHandler =
                new DailyMissionHandler(
                        generationService,
                        dailyMissionService,
                        viewService
                );

        // Main command handler
        this.commandHandler =
                new CommandHandler(
                        registrationService,
                        dailyMissionHandler,
                        statisticsService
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

            // Callback queries must be processed before messages.
            if (update.hasCallbackQuery()) {
                handleCallbackQuery(update.getCallbackQuery());
                return;
            }

            if (!update.hasMessage()) {
                return;
            }

            if (!update.getMessage().hasText()) {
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

            String text = update.getMessage().getText();

            String chatId =
                    update.getMessage().getChatId().toString();

            long telegramId = telegramUser.getId();

            String languageCode = telegramUser.getLanguageCode();

            SendMessage response =
                    commandHandler.handle(
                            text,
                            chatId,
                            telegramId,
                            languageCode
                    );

            if (response != null) {
                execute(response);
            }

        } catch (Exception e) {
            System.err.println(
                    "ERROR WHILE PROCESSING TELEGRAM UPDATE:"
            );
            e.printStackTrace();
        }
    }

    private void handleCallbackQuery(CallbackQuery callback)
            throws TelegramApiException {

        if (callback == null) {
            return;
        }

        var telegramUser = callback.getFrom();

        if (telegramUser == null) {
            answerCallback(
                    callback.getId(),
                    "Unable to identify the user.",
                    true
            );
            return;
        }

        if (registrationService.findUser(telegramUser.getId()).isEmpty()) {
            answerCallback(
                    callback.getId(),
                    "Please use /start first.",
                    true
            );
            return;
        }

        String callbackData = callback.getData();

        DailyMissionHandler.CallbackResult result =
                dailyMissionHandler.processCallback(
                        telegramUser.getId(),
                        callbackData,
                        telegramUser.getLanguageCode()
                );

        answerCallback(
                callback.getId(),
                result.message(),
                !result.successful()
        );

        // Inline messages can be edited only when the callback
        // contains a regular chat message.
        if (callback.getMessage() == null) {
            return;
        }

        String chatId =
                callback.getMessage().getChatId().toString();

        int messageId =
                callback.getMessage().getMessageId();

        SendMessage refreshedMessage =
                dailyMissionHandler.createDailyMissionMessage(
                        chatId,
                        telegramUser.getId(),
                        telegramUser.getLanguageCode()
                );

        EditMessageText editMessage = new EditMessageText();

        editMessage.setChatId(chatId);
        editMessage.setMessageId(messageId);
        editMessage.setText(refreshedMessage.getText());

        if (refreshedMessage.getReplyMarkup()
                instanceof InlineKeyboardMarkup inlineKeyboard) {
            editMessage.setReplyMarkup(inlineKeyboard);
        }

        execute(editMessage);
    }

    private void answerCallback(
            String callbackId,
            String text,
            boolean showAlert
    ) throws TelegramApiException {

        AnswerCallbackQuery answer =
                new AnswerCallbackQuery();

        answer.setCallbackQueryId(callbackId);
        answer.setText(text);
        answer.setShowAlert(showAlert);

        execute(answer);
    }
}
