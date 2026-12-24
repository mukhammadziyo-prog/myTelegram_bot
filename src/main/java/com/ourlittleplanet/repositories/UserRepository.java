package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.AppUser;

import java.util.Optional;

public interface UserRepository {

    boolean saveIfAbsent(AppUser user);

    Optional<AppUser> findByTelegramId(long telegramId);
}