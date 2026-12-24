package com.ourlittleplanet;

import com.ourlittleplanet.bot.MyBot;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class Main {

    public static void main(String[] args) {

        try {
            TelegramBotsApi botsApi =
                    new TelegramBotsApi(DefaultBotSession.class);

            botsApi.registerBot(new MyBot());

            System.out.println(
                    "🌍 Our Little Planet bot started successfully!"
            );

        } catch (TelegramApiException e) {
            System.err.println("Bot startup failed!");
            e.printStackTrace();
        }
    }
}
