
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.AppUser;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class InMemoryUserRepository implements UserRepository {

    private final ConcurrentMap<Long, AppUser> users =
            new ConcurrentHashMap<>();

    private final ConcurrentMap<Long, String> preferredLanguages =
            new ConcurrentHashMap<>();

    @Override
    public boolean saveIfAbsent(AppUser user) {
        Objects.requireNonNull(user, "AppUser must not be null");

        boolean saved = users.putIfAbsent(user.telegramId(), user) == null;

        if (saved) {
            preferredLanguages.putIfAbsent(
                    user.telegramId(),
                    normalizeLanguage(user.languageCode())
            );
        }

        return saved;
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

    @Override
    public boolean updatePreferredLanguage(
            long telegramId,
            String languageCode
    ) {
        if (!users.containsKey(telegramId)) {
            return false;
        }

        String normalized = normalizeLanguage(languageCode);

        if (!isSupportedLanguage(languageCode)) {
            return false;
        }

        String previous = preferredLanguages.put(
                telegramId,
                normalized
        );

        return !normalized.equals(previous);
    }

    @Override
    public Optional<String> findPreferredLanguageByTelegramId(
            long telegramId
    ) {
        if (!users.containsKey(telegramId)) {
            return Optional.empty();
        }

        return Optional.ofNullable(
                preferredLanguages.get(telegramId)
        );
    }

    private String normalizeLanguage(String languageCode) {
        if (languageCode == null || languageCode.isBlank()) {
            return "en";
        }

        String normalized = languageCode.trim().toLowerCase(Locale.ROOT);

        return switch (normalized) {
            case "uz", "en", "ru" -> normalized;
            default -> "en";
        };
    }

    private boolean isSupportedLanguage(String languageCode) {
        if (languageCode == null) {
            return false;
        }

        return switch (languageCode.trim().toLowerCase(Locale.ROOT)) {
            case "uz", "en", "ru" -> true;
            default -> false;
        };
    }
}
