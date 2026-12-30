        package com.ourlittleplanet.handlers;

import com.ourlittleplanet.services.BotLocalization;
import com.ourlittleplanet.services.UserRegistrationService;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.List;

public class SettingsHandler {

    private final UserRegistrationService registrationService;

    public SettingsHandler(UserRegistrationService registrationService) {
        if (registrationService == null) {
            throw new IllegalArgumentException(
                    "Registration service must not be null"
            );
        }

        this.registrationService = registrationService;
    }

    public SendMessage createSettingsMessage(
            String chatId,
            long telegramId,
            String languageCode
    ) {
        String currentLanguage = BotLocalization.normalize(
                registrationService.getPreferredLanguage(telegramId)
        );

        return createSettingsMessage(
                chatId,
                currentLanguage,
                getSelectedText(currentLanguage)
        );
    }

    public CallbackResult processCallback(
            String chatId,
            long telegramId,
            String callbackData
    ) {
        if (callbackData == null
                || !callbackData.startsWith("settings:language:")) {
            return new CallbackResult(
                    false,
                    "Invalid settings action.",
                    null
            );
        }

        String selectedLanguage = BotLocalization.normalize(
                callbackData.substring(
                        "settings:language:".length()
                )
        );

        String rawLanguage = callbackData.substring(
                "settings:language:".length()
        );

        if (!List.of("uz", "en", "ru").contains(rawLanguage)) {
            return new CallbackResult(
                    false,
                    "Unsupported language.",
                    null
            );
        }

        String currentLanguage = BotLocalization.normalize(
                registrationService.getPreferredLanguage(telegramId)
        );

        if (currentLanguage.equals(selectedLanguage)) {
            return new CallbackResult(
                    true,
                    getAlreadySelectedText(currentLanguage),
                    null
            );
        }

        boolean updated =
                registrationService.updatePreferredLanguage(
                        telegramId,
                        selectedLanguage
                );

        if (!updated) {
            return new CallbackResult(
                    false,
                    getUpdateFailedText(currentLanguage),
                    null
            );
        }

        String savedLanguage = BotLocalization.normalize(
                registrationService.getPreferredLanguage(telegramId)
        );

        SendMessage refreshedMessage = createSettingsMessage(
                chatId,
                savedLanguage,
                getLanguageChangedText(savedLanguage)
        );

        return new CallbackResult(
                true,
                getSavedCallbackText(savedLanguage),
                refreshedMessage
        );
    }

    private SendMessage createSettingsMessage(
            String chatId,
            String language,
            String informationText
    ) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);

        message.setText(
                getSettingsTitle(language)
                        + "\n\n"
                        + informationText
                        + "\n\n"
                        + getChooseLanguageText(language)
        );

        InlineKeyboardButton uzButton =
                createButton("🇺🇿 O‘zbekcha", "settings:language:uz");

        InlineKeyboardButton enButton =
                createButton("🇬🇧 English", "settings:language:en");

        InlineKeyboardButton ruButton =
                createButton("🇷🇺 Русский", "settings:language:ru");

        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();

        keyboard.setKeyboard(List.of(
                List.of(uzButton),
                List.of(enButton),
                List.of(ruButton)
        ));

        message.setReplyMarkup(keyboard);

        return message;
    }

    private InlineKeyboardButton createButton(
            String text,
            String callbackData
    ) {
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(text);
        button.setCallbackData(callbackData);

        return button;
    }

    private String getSettingsTitle(String language) {
        return switch (language) {
            case "uz" -> "⚙️ SOZLAMALAR";
            case "ru" -> "⚙️ НАСТРОЙКИ";
            default -> "⚙️ SETTINGS";
        };
    }

    private String getChooseLanguageText(String language) {
        return switch (language) {
            case "uz" -> "Bot tilini tanlang:";
            case "ru" -> "Выберите язык бота:";
            default -> "Choose your bot language:";
        };
    }

    private String getSelectedText(String language) {
        return switch (language) {
            case "uz" -> "Joriy til: O‘zbekcha 🇺🇿";
            case "ru" -> "Текущий язык: Русский 🇷🇺";
            default -> "Current language: English 🇬🇧";
        };
    }

    private String getLanguageChangedText(String language) {
        return switch (language) {
            case "uz" ->
                    "✅ Til muvaffaqiyatli o‘zgartirildi: O‘zbekcha.";
            case "ru" ->
                    "✅ Язык успешно изменён: Русский.";
            default ->
                    "✅ Language successfully changed to English.";
        };
    }

    private String getSavedCallbackText(String language) {
        return switch (language) {
            case "uz" -> "Til saqlandi";
            case "ru" -> "Язык сохранён";
            default -> "Language saved";
        };
    }

    private String getAlreadySelectedText(String language) {
        return switch (language) {
            case "uz" -> "Bu til allaqachon tanlangan.";
            case "ru" -> "Этот язык уже выбран.";
            default -> "This language is already selected.";
        };
    }

    private String getUpdateFailedText(String language) {
        return switch (language) {
            case "uz" -> "Tilni saqlashda xatolik yuz berdi.";
            case "ru" -> "Не удалось сохранить язык.";
            default -> "Could not update your language preference.";
        };
    }

    public record CallbackResult(
            boolean successful,
            String message,
            SendMessage refreshedMessage
    ) {
    }
}
