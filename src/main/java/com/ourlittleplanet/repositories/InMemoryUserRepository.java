package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.AppUser;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class InMemoryUserRepository implements UserRepository {

    private final ConcurrentMap<Long, AppUser> users =
            new ConcurrentHashMap<>();

    @Override
    public boolean saveIfAbsent(AppUser user) {
        return users.putIfAbsent(user.telegramId(), user) == null;
    }

    @Override
    public Optional<AppUser> findByTelegramId(long telegramId) {
        return Optional.ofNullable(users.get(telegramId));
    }

    @Override
    public boolean updateProfile(AppUser user){
        if(user == null){
            return false;
        }
        return users.replace(user.telegramId(), user)!= null;
    }
}