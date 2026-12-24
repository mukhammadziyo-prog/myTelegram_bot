package com.ourlittleplanet.handlers;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;

public class MenuHandler {

    public SendMessage handle(String text, String chatId) {

        switch (text.trim()) {

            case "🌱 Daily Mission":
                return createMessage(
                        chatId,
                        "🌱 DAILY MISSION\n\n" +
                                "Your daily eco mission will appear here.\n\n" +
                                "Coming soon!"
                );

            case "🌍 My Planet":
                return createMessage(
                        chatId,
                        "🌍 MY PLANET\n\n" +
                                "Your personal environmental profile will appear here.\n\n" +
                                "Coming soon!"
                );

            case "🏆 Achievements":
                return createMessage(
                        chatId,
                        "🏆 ACHIEVEMENTS\n\n" +
                                "Your earned badges and achievements will appear here.\n\n" +
                                "Coming soon!"
                );

            case "📚 Eco Knowledge":
                return createMessage(
                        chatId,
                        "📚 ECO KNOWLEDGE\n\n" +
                                "Learn interesting facts about our planet.\n\n" +
                                "Coming soon!"
                );

            case "🌎 Leaderboard":
                return createMessage(
                        chatId,
                        "🌎 LEADERBOARD\n\n" +
                                "See how you rank among other eco-friendly users.\n\n" +
                                "Coming soon!"
                );

            case "⚙️ Settings":
                return createMessage(
                        chatId,
                        "⚙️ SETTINGS\n\n" +
                                "Manage your language and personal preferences.\n\n" +
                                "Coming soon!"
                );

            default:
                return null;
        }
    }

    private SendMessage createMessage(String chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        return message;
    }
}