
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.AppUser;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class InMemoryUserRepository implements UserRepository {

    private final ConcurrentMap<Long, AppUser> users =
            new ConcurrentHashMap<>();

    @Override
    public boolean saveIfAbsent(AppUser user) {
        Objects.requireNonNull(user, "AppUser must not be null");

        return users.putIfAbsent(user.telegramId(), user) == null;
    }

    @Override
    public Optional<AppUser> findByTelegramId(long telegramId) {
        return Optional.ofNullable(users.get(telegramId));
    }

    @Override
    public boolean updateProfile(AppUser user) {
        if (user == null) {
            return false;
        }

        AtomicBoolean changed = new AtomicBoolean(false);

        users.computeIfPresent(
                user.telegramId(),
                (telegramId, existingUser) -> {

                    boolean profileChanged =
                            !Objects.equals(existingUser.firstName(), user.firstName())
                                    || !Objects.equals(existingUser.lastName(), user.lastName())
                                    || !Objects.equals(existingUser.username(), user.username())
                                    || !Objects.equals(existingUser.languageCode(), user.languageCode());

                    if (!profileChanged) {
                        return existingUser;
                    }

                    changed.set(true);

                    return new AppUser(
                            user.telegramId(),
                            user.firstName(),
                            user.lastName(),
                            user.username(),
                            user.languageCode(),
                            existingUser.registeredAt()
                    );
                }
        );

        return changed.get();
    }
}
