package com.ourlittleplanet.bot;

import com.ourlittleplanet.handlers.CommandHandler;
import com.ourlittleplanet.repositories.InMemoryUserRepository;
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

        UserRepository userRepository = new InMemoryUserRepository();

        this.registrationService =
                new UserRegistrationService(userRepository);

        this.commandHandler =
                new CommandHandler(registrationService);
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

        if (!update.hasMessage()) {
            return;
        }

        if (!update.getMessage().hasText()) {
            return;
        }

        var telegramUser = update.getMessage().getFrom();

        boolean isNewUser =
                registrationService.registerIfAbsent(telegramUser);

        if (isNewUser) {
            System.out.println(
                    "New user registered: " + telegramUser.getId()
            );
        }

        String text = update.getMessage().getText();
        String chatId = update.getMessage().getChatId().toString();
        long telegramId = telegramUser.getId();

        SendMessage response =
                commandHandler.handle(text, chatId, telegramId);

        try {
            execute(response);
        } catch (TelegramApiException e) {
            System.err.println("Failed to send Telegram message:");
            e.printStackTrace();
        }
    }
}