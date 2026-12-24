
package com.ourlittleplanet.bot;

import com.ourlittleplanet.handlers.CommandHandler;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;

public class MyBot extends TelegramLongPollingBot {

    private final CommandHandler commandHandler;

    public MyBot() {
        this.commandHandler = new CommandHandler();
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

        String text = update.getMessage().getText();
        String chatId = update.getMessage().getChatId().toString();

        SendMessage response = commandHandler.handle(text, chatId);

        try {
            execute(response);
        } catch (TelegramApiException e) {
            System.err.println("Failed to send Telegram message:");
            e.printStackTrace();
        }
    }
}
