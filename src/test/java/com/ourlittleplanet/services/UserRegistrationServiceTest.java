
package com.ourlittleplanet.services;

import com.ourlittleplanet.model.AppUser;
import com.ourlittleplanet.repositories.InMemoryUserRepository;
import com.ourlittleplanet.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.objects.User;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserRegistrationServiceTest {

    private UserRepository userRepository;
    private UserRegistrationService registrationService;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        registrationService =
                new UserRegistrationService(userRepository);
    }

    @Test
    void shouldRegisterNewUser() {
        User telegramUser = createTelegramUser(
                1001L, "Alex", "Smith", "alex123", "en"
        );

        boolean result =
                registrationService.registerIfAbsent(telegramUser);

        assertTrue(result);

        AppUser savedUser = registrationService
                .findUser(1001L)
                .orElseThrow();

        assertEquals("Alex", savedUser.firstName());
        assertEquals("Smith", savedUser.lastName());
        assertEquals("alex123", savedUser.username());
    }

    @Test
    void shouldNotRegisterSameUserTwice() {
        User telegramUser = createTelegramUser(
                1002L, "John", "Smith", "john123", "en"
        );

        assertTrue(
                registrationService.registerIfAbsent(telegramUser)
        );

        assertFalse(
                registrationService.registerIfAbsent(telegramUser)
        );
    }

    @Test
    void shouldReturnFalseWhenRegisteringNullUser() {
        boolean result =
                registrationService.registerIfAbsent(null);

        assertFalse(result);
    }

    @Test
    void shouldUpdateExistingUserProfile() {
        User originalUser = createTelegramUser(
                1003L, "Alex", "Smith", "alex123", "en"
        );

        registrationService.registerIfAbsent(originalUser);

        User updatedTelegramUser = createTelegramUser(
                1003L, "Alexander", "Smith", "alex_new", "ru"
        );

        boolean result =
                registrationService.updateProfile(updatedTelegramUser);

        assertTrue(result);

        AppUser savedUser = registrationService
                .findUser(1003L)
                .orElseThrow();

        assertEquals("Alexander", savedUser.firstName());
        assertEquals("alex_new", savedUser.username());
        assertEquals("ru", savedUser.languageCode());
    }

    @Test
    void shouldNotUpdateProfileWhenNothingChanged() {
        User telegramUser = createTelegramUser(
                1004L, "David", "Brown", "david123", "en"
        );

        registrationService.registerIfAbsent(telegramUser);

        boolean result =
                registrationService.updateProfile(telegramUser);

        assertFalse(result);
    }

    @Test
    void shouldReturnFalseWhenUpdatingNonExistingUser() {
        User telegramUser = createTelegramUser(
                1005L, "Mike", "Brown", "mike123", "en"
        );

        boolean result =
                registrationService.updateProfile(telegramUser);

        assertFalse(result);
    }

    @Test
    void shouldPreserveRegistrationDateWhenProfileIsUpdated() {
        User originalUser = createTelegramUser(
                1006L, "Anna", "White", "anna123", "en"
        );

        registrationService.registerIfAbsent(originalUser);

        AppUser registeredUser = registrationService
                .findUser(1006L)
                .orElseThrow();

        User updatedTelegramUser = createTelegramUser(
                1006L, "Anna Maria", "White", "anna_new", "ru"
        );

        registrationService.updateProfile(updatedTelegramUser);

        AppUser updatedUser = registrationService
                .findUser(1006L)
                .orElseThrow();

        assertEquals(
                registeredUser.registeredAt(),
                updatedUser.registeredAt()
        );
    }

    private User createTelegramUser(
            Long id,
            String firstName,
            String lastName,
            String username,
            String languageCode
    ) {
        User user = new User();

        user.setId(id);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUserName(username);
        user.setLanguageCode(languageCode);

        return user;
    }
}
