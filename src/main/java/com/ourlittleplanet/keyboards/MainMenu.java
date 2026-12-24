
package com.ourlittleplanet.keyboards;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

public final class MainMenu {

    private MainMenu() {
    }

    public static ReplyKeyboardMarkup createMainMenu(
            String dailyMission,
            String myPlanet,
            String achievements,
            String ecoKnowledge,
            String leaderboard,
            String settings
    ) {

        KeyboardRow firstRow = new KeyboardRow();
        firstRow.add(new KeyboardButton(dailyMission));
        firstRow.add(new KeyboardButton(myPlanet));

        KeyboardRow secondRow = new KeyboardRow();
        secondRow.add(new KeyboardButton(achievements));
        secondRow.add(new KeyboardButton(ecoKnowledge));

        KeyboardRow thirdRow = new KeyboardRow();
        thirdRow.add(new KeyboardButton(leaderboard));
        thirdRow.add(new KeyboardButton(settings));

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
