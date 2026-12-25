package com.ourlittleplanet.services;

import com.ourlittleplanet.model.AppUser;
import com.ourlittleplanet.repositories.UserRepository;
import org.telegram.telegrambots.meta.api.objects.User;

import java.time.Instant;
import java.util.Optional;

public class UserRegistrationService {

    private final UserRepository userRepository;

    public UserRegistrationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean registerIfAbsent(User telegramUser) {

        if (telegramUser == null) {
            return false;
        }

        AppUser appUser = new AppUser(
                telegramUser.getId(),
                telegramUser.getFirstName(),
                telegramUser.getLastName(),
                telegramUser.getUserName(),
                telegramUser.getLanguageCode(),
                Instant.now()
        );

        return userRepository.saveIfAbsent(appUser);
    }

    public Optional<AppUser> findUser(long telegramId) {
        return userRepository.findByTelegramId(telegramId);
    }

    public boolean updateProfile(User telegramUser) {

        if (telegramUser == null) {
            return false;
        }

        Optional<AppUser> existingUser =
                userRepository.findByTelegramId(telegramUser.getId());

        if (existingUser.isEmpty()) {
            return false;
        }

        AppUser currentUser = existingUser.get();

        AppUser updatedUser = new AppUser(
                telegramUser.getId(),
                telegramUser.getFirstName(),
                telegramUser.getLastName(),
                telegramUser.getUserName(),
                telegramUser.getLanguageCode(),
                currentUser.registeredAt()
        );

        boolean profileChanged =
                !java.util.Objects.equals(
                        currentUser.firstName(), updatedUser.firstName()
                ) ||
                        !java.util.Objects.equals(
                                currentUser.lastName(), updatedUser.lastName()
                        ) ||
                        !java.util.Objects.equals(
                                currentUser.username(), updatedUser.username()
                        ) ||
                        !java.util.Objects.equals(
                                currentUser.languageCode(), updatedUser.languageCode()
                        );

        if (!profileChanged) {
            return false;
        }

        return userRepository.updateProfile(updatedUser);
    }
}