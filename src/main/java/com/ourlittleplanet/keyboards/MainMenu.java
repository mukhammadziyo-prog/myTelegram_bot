
package com.ourlittleplanet.keyboards;

import com.ourlittleplanet.services.BotLocalization;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

public final class MainMenu {

    private MainMenu() {
    }

    public static ReplyKeyboardMarkup createMainMenu(String language) {

        KeyboardRow firstRow = new KeyboardRow();
        firstRow.add(new KeyboardButton(
                BotLocalization.dailyMission(language)
        ));
        firstRow.add(new KeyboardButton(
                BotLocalization.myPlanet(language)
        ));

        KeyboardRow secondRow = new KeyboardRow();
        secondRow.add(new KeyboardButton(
                BotLocalization.achievements(language)
        ));
        secondRow.add(new KeyboardButton(
                BotLocalization.ecoKnowledge(language)
        ));

        KeyboardRow thirdRow = new KeyboardRow();
        thirdRow.add(new KeyboardButton(
                BotLocalization.leaderboard(language)
        ));
        thirdRow.add(new KeyboardButton(
                BotLocalization.settings(language)
        ));

        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup();

        keyboard.setKeyboard(List.of(
                firstRow,
                secondRow,
                thirdRow
        ));

        keyboard.setResizeKeyboard(true);
        keyboard.setOneTimeKeyboard(false);

        return keyboard;
    }
}
