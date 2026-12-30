package com.ourlittleplanet.handlers;

import com.ourlittleplanet.model.EcoArticle;
import com.ourlittleplanet.model.EcoCategory;
import com.ourlittleplanet.services.EcoKnowledgeService;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

public class EcoKnowledgeHandler {

    private final EcoKnowledgeService ecoKnowledgeService;

    public EcoKnowledgeHandler(EcoKnowledgeService ecoKnowledgeService) {
        if (ecoKnowledgeService == null) {
            throw new IllegalArgumentException(
                    "Eco knowledge service must not be null"
            );
        }

        this.ecoKnowledgeService = ecoKnowledgeService;
    }

    public SendMessage createCategoriesMessage(
            String chatId,
            String languageCode
    ) {
        String language = normalizeLanguage(languageCode);

        List<EcoCategory> categories =
                ecoKnowledgeService.getAllCategories(language);

        SendMessage message = createMessage(
                chatId,
                getCategoriesTitle(language)
        );

        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        for (EcoCategory category : categories) {
            rows.add(List.of(
                    createButton(
                            category.title(),
                            "eco:category:" + category.id()
                    )
            ));
        }

        message.setReplyMarkup(createKeyboard(rows));
        return message;
    }

    public SendMessage createArticlesMessage(
            String chatId,
            long categoryId,
            String languageCode
    ) {
        String language = normalizeLanguage(languageCode);

        List<EcoArticle> articles =
                ecoKnowledgeService.getArticlesByCategory(
                        categoryId,
                        language
                );

        SendMessage message = createMessage(
                chatId,
                getArticlesTitle(language)
        );

        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        for (EcoArticle article : articles) {
            rows.add(List.of(
                    createButton(
                            article.title(),
                            "eco:article:" + article.id()
                    )
            ));
        }

        rows.add(List.of(
                createButton(
                        getBackText(language),
                        "eco:categories"
                )
        ));

        message.setReplyMarkup(createKeyboard(rows));
        return message;
    }

    public SendMessage createArticleMessage(
            String chatId,
            long articleId,
            String languageCode
    ) {
        String language = normalizeLanguage(languageCode);

        EcoArticle article = ecoKnowledgeService
                .getArticleById(articleId, language)
                .orElse(null);

        if (article == null) {
            return createMessage(
                    chatId,
                    getArticleNotFoundText(language)
            );
        }

        String text = article.title()
                + "\n\n"
                + article.summary()
                + "\n\n"
                + article.content();

        SendMessage message = createMessage(chatId, text);

        List<List<InlineKeyboardButton>> rows = List.of(
                List.of(
                        createButton(
                                getBackText(language),
                                "eco:category:" + article.categoryId()
                        )
                ),
                List.of(
                        createButton(
                                getCategoriesText(language),
                                "eco:categories"
                        )
                )
        );

        message.setReplyMarkup(createKeyboard(rows));
        return message;
    }

    public CallbackResult processCallback(
            String chatId,
            String callbackData,
            String languageCode
    ) {
        String language = normalizeLanguage(languageCode);

        if (callbackData == null || callbackData.isBlank()) {
            return new CallbackResult(
                    false,
                    getInvalidActionText(language),
                    null
            );
        }

        try {
            if ("eco:categories".equals(callbackData)) {
                return new CallbackResult(
                        true,
                        getOpenedText(language),
                        createCategoriesMessage(chatId, language)
                );
            }

            if (callbackData.startsWith("eco:category:")) {
                long categoryId = parseId(
                        callbackData.substring("eco:category:".length())
                );

                return new CallbackResult(
                        true,
                        getOpenedText(language),
                        createArticlesMessage(
                                chatId,
                                categoryId,
                                language
                        )
                );
            }

            if (callbackData.startsWith("eco:article:")) {
                long articleId = parseId(
                        callbackData.substring("eco:article:".length())
                );

                return new CallbackResult(
                        true,
                        getOpenedText(language),
                        createArticleMessage(
                                chatId,
                                articleId,
                                language
                        )
                );
            }

            return new CallbackResult(
                    false,
                    getInvalidActionText(language),
                    null
            );

        } catch (IllegalArgumentException exception) {
            return new CallbackResult(
                    false,
                    getInvalidActionText(language),
                    null
            );
        }
    }

    private long parseId(String value) {
        try {
            long id = Long.parseLong(value);

            if (id <= 0) {
                throw new IllegalArgumentException("ID must be positive");
            }

            return id;

        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid callback ID",
                    exception
            );
        }
    }

    private SendMessage createMessage(String chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        return message;
    }

    private InlineKeyboardMarkup createKeyboard(
            List<List<InlineKeyboardButton>> rows
    ) {
        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        keyboard.setKeyboard(rows);
        return keyboard;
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

    private String normalizeLanguage(String languageCode) {
        if (languageCode == null) {
            return "en";
        }

        return switch (languageCode.trim().toLowerCase()) {
            case "uz", "en", "ru" -> languageCode.trim().toLowerCase();
            default -> "en";
        };
    }

    private String getCategoriesTitle(String language) {
        return switch (language) {
            case "uz" -> "📚 EKO BILIMLAR\n\nO‘rganmoqchi bo‘lgan mavzuni tanlang:";
            case "ru" -> "📚 ЭКОЗНАНИЯ\n\nВыберите тему для изучения:";
            default -> "📚 ECO KNOWLEDGE\n\nChoose a topic to explore:";
        };
    }

    private String getArticlesTitle(String language) {
        return switch (language) {
            case "uz" -> "📖 Maqolalardan birini tanlang:";
            case "ru" -> "📖 Выберите статью:";
            default -> "📖 Choose an article:";
        };
    }

    private String getBackText(String language) {
        return switch (language) {
            case "uz" -> "⬅️ Orqaga";
            case "ru" -> "⬅️ Назад";
            default -> "⬅️ Back";
        };
    }

    private String getCategoriesText(String language) {
        return switch (language) {
            case "uz" -> "📚 Kategoriyalar";
            case "ru" -> "📚 Категории";
            default -> "📚 Categories";
        };
    }

    private String getArticleNotFoundText(String language) {
        return switch (language) {
            case "uz" -> "Bu maqola topilmadi.";
            case "ru" -> "Статья не найдена.";
            default -> "Article not found.";
        };
    }

    private String getInvalidActionText(String language) {
        return switch (language) {
            case "uz" -> "Noto‘g‘ri amal. Qaytadan urinib ko‘ring.";
            case "ru" -> "Недопустимое действие. Попробуйте ещё раз.";
            default -> "Invalid action. Please try again.";
        };
    }

    private String getOpenedText(String language) {
        return switch (language) {
            case "uz" -> "Ochildi";
            case "ru" -> "Открыто";
            default -> "Opened";
        };
    }

    public record CallbackResult(
            boolean successful,
            String message,
            SendMessage refreshedMessage
    ) {
    }
}