package com.ourlittleplanet.bot;

import com.ourlittleplanet.handlers.CommandHandler;
import com.ourlittleplanet.repositories.PostgresUserRepository;
import com.ourlittleplanet.repositories.UserRepository;
import com.ourlittleplanet.services.UserRegistrationService;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class MyBot extends TelegramLongPollingBot {

    private final CommandHandler commandHandler;
    private final UserRegistrationService registrationService;

    public MyBot() {
        UserRepository userRepository = new PostgresUserRepository();

        this.registrationService = new UserRegistrationService(userRepository);
        this.commandHandler = new CommandHandler(registrationService);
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

        System.out.println("========== UPDATE RECEIVED ==========");

        if (update == null) {
            System.out.println("Update is NULL");
            return;
        }

        System.out.println("Update ID: " + update.getUpdateId());

        if (!update.hasMessage()) {
            System.out.println("Update has no message");
            return;
        }

        if (!update.getMessage().hasText()) {
            System.out.println("Message has no text");
            return;
        }

        var telegramUser = update.getMessage().getFrom();

        System.out.println("Message: " + update.getMessage().getText());
        System.out.println("Telegram User ID: " + telegramUser.getId());

        try {

            boolean isNewUser =
                    registrationService.registerIfAbsent(telegramUser);

            if (isNewUser) {

                System.out.println(
                        "New user registered: " + telegramUser.getId()
                );

            } else {

                boolean profileUpdated =
                        registrationService.updateProfile(telegramUser);

                if (profileUpdated) {
                    System.out.println(
                            "User profile updated: " + telegramUser.getId()
                    );
                }
            }

            String text = update.getMessage().getText();
            String chatId = update.getMessage().getChatId().toString();
            long telegramId = telegramUser.getId();

            SendMessage response =
                    commandHandler.handle(text, chatId, telegramId);

            System.out.println("Response prepared successfully.");

            execute(response);

            System.out.println("Response sent successfully.");

        } catch (Exception e) {

            System.err.println("ERROR WHILE PROCESSING UPDATE:");
            e.printStackTrace();
        }
    }}