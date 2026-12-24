import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class MyBot extends TelegramLongPollingBot {

    @Override
    public String getBotUsername() {
        // @BotFather bergan bot username (masalan: "mening_botim_bot")
        return "OurLittlePlanet_bot";
    }

    @Override
    public String getBotToken() {
        return System.getenv("BOT_TOKEN");
         }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String xabar = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            SendMessage javob = new SendMessage();
            javob.setChatId(String.valueOf(chatId));

            if (xabar.equals("/start")) {
                javob.setText("Assalomu alaykum! Bot ishga tushdi.");
                javob.setText("Nimalar bilan bilan bo'lishmoqchisiz?");
            } else {
                javob.setText("Siz yozdingiz: " + xabar);
            }

            try {
                execute(javob);
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }
            if (xabar.equals("/start") || xabar.equals("/restart") || xabar.equals("🔄 Qayta boshlash")) {
                // 1. Agar foydalanuvchi holati (state) saqlanayotgan bo'lsa, uni tozalaymiz:
                // userStates.remove(chatId);

                // 2. Boshlang'ich salomlashish va menyuni qayta yuboramiz:
                javob.setText("Bot qayta ishga tushirildi! Bosh menyudasiz.");
            }

        }
    }
}
