package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.AppUser;

import java.util.Optional;

public interface UserRepository {

    boolean saveIfAbsent(AppUser user);

    boolean updateProfile(AppUser user);

    Optional<AppUser> findByTelegramId(long telegramId);

    boolean updatePreferredLanguage(long telegramId, String languageCode);

    Optional<String> findPreferredLanguageByTelegramId(long telegramId);
}