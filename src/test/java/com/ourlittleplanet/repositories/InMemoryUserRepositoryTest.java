
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.model.AppUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryUserRepositoryTest {

    private InMemoryUserRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
    }

    @Test
    void shouldSaveNewUser() {
        AppUser user = createUser(2001L, "Alex", "alex123");

        boolean result = repository.saveIfAbsent(user);

        assertTrue(result);
    }

    @Test
    void shouldNotSaveDuplicateUser() {
        AppUser user = createUser(2002L, "John", "john123");

        repository.saveIfAbsent(user);

        boolean result = repository.saveIfAbsent(user);

        assertFalse(result);
    }

    @Test
    void shouldFindExistingUser() {
        AppUser user = createUser(2003L, "David", "david123");

        repository.saveIfAbsent(user);

        Optional<AppUser> result =
                repository.findByTelegramId(2003L);

        assertTrue(result.isPresent());
        assertEquals("David", result.orElseThrow().firstName());
    }

    @Test
    void shouldReturnEmptyForNonExistingUser() {
        Optional<AppUser> result =
                repository.findByTelegramId(9999L);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldUpdateExistingUser() {
        AppUser originalUser =
                createUser(2004L, "Anna", "anna123");

        repository.saveIfAbsent(originalUser);

        AppUser updatedUser = new AppUser(
                2004L,
                "Anna Maria",
                "White",
                "anna_new",
                "ru",
                originalUser.registeredAt()
        );

        boolean result = repository.updateProfile(updatedUser);

        assertTrue(result);

        AppUser savedUser =
                repository.findByTelegramId(2004L).orElseThrow();

        assertEquals("Anna Maria", savedUser.firstName());
        assertEquals("anna_new", savedUser.username());
        assertEquals("ru", savedUser.languageCode());
    }

    @Test
    void shouldNotUpdateNonExistingUser() {
        AppUser user = createUser(2005L, "Mike", "mike123");

        boolean result = repository.updateProfile(user);

        assertFalse(result);
    }

    private AppUser createUser(
            long telegramId,
            String firstName,
            String username
    ) {
        return new AppUser(
                telegramId,
                firstName,
                "Test",
                username,
                "en",
                Instant.parse("2026-12-25T10:00:00Z")
        );
    }
}
