package com.ourlittleplanet.services;

import com.ourlittleplanet.model.AppUser;
import com.ourlittleplanet.repositories.UserRepository;
import org.telegram.telegrambots.meta.api.objects.User;

import java.time.Instant;
import java.util.Locale;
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

        AppUser updatedUser = new AppUser(
                telegramUser.getId(),
                telegramUser.getFirstName(),
                telegramUser.getLastName(),
                telegramUser.getUserName(),
                telegramUser.getLanguageCode(),
                Instant.now()
        );

        return userRepository.updateProfile(updatedUser);
    }

    public String getPreferredLanguage(long telegramId) {
        return userRepository
                .findPreferredLanguageByTelegramId(telegramId)
                .orElse("en");
    }

    public boolean updatePreferredLanguage(
            long telegramId,
            String languageCode
    ) {
        String normalized = normalizeLanguage(languageCode);

        if (normalized == null) {
            throw new IllegalArgumentException(
                    "Supported languages are: uz, en, ru"
            );
        }

        return userRepository.updatePreferredLanguage(
                telegramId,
                normalized
        );
    }

    private String normalizeLanguage(String languageCode) {
        if (languageCode == null) {
            return null;
        }

        String normalized = languageCode
                .toLowerCase(Locale.ROOT)
                .trim();

        return switch (normalized) {
            case "uz", "en", "ru" -> normalized;
            default -> null;
        };
    }
}