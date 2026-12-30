
package com.ourlittleplanet.services;

import java.util.Locale;

public final class BotLocalization {

    private BotLocalization() {
    }

    public static String normalize(String language) {
        if (language == null || language.isBlank()) {
            return "en";
        }

        String normalized = language.trim()
                .toLowerCase(Locale.ROOT)
                .split("[-_]", 2)[0];

        return switch (normalized) {
            case "uz", "en", "ru" -> normalized;
            default -> "en";
        };
    }

    public static String dailyMission(String language) {
        return switch (normalize(language)) {
            case "uz" -> "🌱 Kunlik vazifa";
            case "ru" -> "🌱 Ежедневная миссия";
            default -> "🌱 Daily Mission";
        };
    }

    public static String myPlanet(String language) {
        return switch (normalize(language)) {
            case "uz" -> "🌍 Mening sayyoram";
            case "ru" -> "🌍 Моя планета";
            default -> "🌍 My Planet";
        };
    }

    public static String achievements(String language) {
        return switch (normalize(language)) {
            case "uz" -> "🏆 Yutuqlar";
            case "ru" -> "🏆 Достижения";
            default -> "🏆 Achievements";
        };
    }

    public static String ecoKnowledge(String language) {
        return switch (normalize(language)) {
            case "uz" -> "📚 Ekologik bilimlar";
            case "ru" -> "📚 Экознания";
            default -> "📚 Eco Knowledge";
        };
    }

    public static String leaderboard(String language) {
        return switch (normalize(language)) {
            case "uz" -> "🌎 Reyting";
            case "ru" -> "🌎 Рейтинг";
            default -> "🌎 Leaderboard";
        };
    }

    public static String settings(String language) {
        return switch (normalize(language)) {
            case "uz" -> "⚙️ Sozlamalar";
            case "ru" -> "⚙️ Настройки";
            default -> "⚙️ Settings";
        };
    }

    public static String welcome(String language, String firstName) {
        return switch (normalize(language)) {
            case "uz" ->
                    "🌍 Our Little Planet'ga xush kelibsiz, " + firstName + "!\n\n" +
                            "🌱 Yashil va toza sayyora sari sayohatingiz shu yerdan boshlanadi.\n\n" +
                            "♻️ Kichik harakatlar katta o‘zgarishlarga sabab bo‘ladi!\n\n" +
                            "🌿 Keling, birgalikda sayyoramizni asraylik!";
            case "ru" ->
                    "🌍 Добро пожаловать в Our Little Planet, " + firstName + "!\n\n" +
                            "🌱 Ваш путь к более зелёной планете начинается здесь.\n\n" +
                            "♻️ Маленькие действия могут привести к большим переменам!\n\n" +
                            "🌿 Давайте вместе заботиться о нашей планете!";
            default ->
                    "🌍 Welcome to Our Little Planet, " + firstName + "!\n\n" +
                            "🌱 Your journey towards a greener planet starts here.\n\n" +
                            "♻️ Small actions can make a big difference!\n\n" +
                            "🌿 Together, let's protect our beautiful planet!";
        };
    }

    public static String chooseLanguage(String language) {
        return switch (normalize(language)) {
            case "uz" -> "🌐 Bot tilini tanlang:";
            case "ru" -> "🌐 Выберите язык бота:";
            default -> "🌐 Choose your language:";
        };
    }

    public static String unknownMessage(String language) {
        return switch (normalize(language)) {
            case "uz" ->
                    "🤔 Bu buyruqni tushunmadim.\n\nMenyudan variant tanlang yoki /help buyrug‘idan foydalaning.";
            case "ru" ->
                    "🤔 Я не понял это сообщение.\n\nВыберите пункт меню или используйте /help.";
            default ->
                    "🤔 I don't understand that message.\n\nPlease choose an option from the menu or use /help.";
        };
    }
    public static String languageSaved(String language) {
        return switch (normalize(language)) {
            case "uz" -> "✅ Til muvaffaqiyatli saqlandi!";
            case "ru" -> "✅ Язык успешно сохранён!";
            default -> "✅ Language saved successfully!";
        };
    }

    public static String profileNotFound(String language) {
        return switch (normalize(language)) {
            case "uz" -> "Profil topilmadi. Iltimos, /start buyrug‘ini yuboring.";
            case "ru" -> "Профиль не найден. Пожалуйста, отправьте /start.";
            default -> "Your profile was not found. Please use /start.";
        };
    }
}


