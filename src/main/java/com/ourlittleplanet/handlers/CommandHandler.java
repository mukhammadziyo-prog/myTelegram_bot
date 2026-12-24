package com.ourlittleplanet.handlers;

import com.ourlittleplanet.keyboards.MainMenu;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;

import java.util.Locale;

public class CommandHandler {

    private final MenuHandler menuHandler;

    public CommandHandler() {
        this.menuHandler = new MenuHandler();
    }

    public SendMessage handle(String text, String chatId) {

        String command = text.trim().toLowerCase(Locale.ROOT);

        if (command.contains("@")) {
            command = command.substring(0, command.indexOf("@"));
        }

        switch (command) {

            case "/start":
            case "/restart":
                return createWelcomeMessage(chatId);

            case "/help":
                return createHelpMessage(chatId);

            default:
                SendMessage menuResponse =
                        menuHandler.handle(text, chatId);

                if (menuResponse != null) {
                    return menuResponse;
                }

                return createUnknownMessage(chatId);
        }
    }

    private SendMessage createWelcomeMessage(String chatId) {

        SendMessage message = new SendMessage();
        message.setChatId(chatId);

        message.setText(
                "🌍 Welcome to Our Little Planet!\n\n" +
                        "Small actions can make a big difference.\n" +
                        "Let's make our planet a better place together!"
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
}