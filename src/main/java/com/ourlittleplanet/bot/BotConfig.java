package com.ourlittleplanet.bot;

public final class BotConfig {

    private static final String BOT_USERNAME = "OurLittlePlanet_bot";
    private static final String BOT_TOKEN_ENV = "BOT_TOKEN";

    private BotConfig() {
    }

    public static String getBotUsername() {
        return BOT_USERNAME;
    }

    public static String getBotToken() {
        String token = System.getenv(BOT_TOKEN_ENV);

        if (token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "BOT_TOKEN environment variable is not configured!"
            );
        }

        return token.trim();
    }
}