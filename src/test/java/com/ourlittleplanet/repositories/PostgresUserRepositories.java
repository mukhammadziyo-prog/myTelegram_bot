
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.ConnectionProvider;
import com.ourlittleplanet.database.TestDatabaseConnectionProvider;
import com.ourlittleplanet.model.AppUser;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

class PostgresUserRepositoryTest {

    private ConnectionProvider createConnectionProvider() {
        return new TestDatabaseConnectionProvider();
    }

    private long generateTelegramId() {
        return 7_000_000_000L
                + System.currentTimeMillis()
                + ThreadLocalRandom.current().nextInt(1_000_000);
    }

    private void deleteTestUser(ConnectionProvider provider, long telegramId)
            throws SQLException {

        try (
                Connection connection = provider.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM app_users WHERE telegram_id = ?"
                )
        ) {
            statement.setLong(1, telegramId);
            statement.executeUpdate();
        }
    }

    @Test
    void shouldSaveFindAndAvoidDuplicateUsers() throws SQLException {

        ConnectionProvider provider = createConnectionProvider();
        PostgresUserRepository repository =
                new PostgresUserRepository(provider);

        long telegramId = generateTelegramId();

        AppUser user = new AppUser(
                telegramId,
                "Test",
                "User",
                "test_user",
                "en",
                Instant.now()
        );

        try {
            assertTrue(repository.saveIfAbsent(user));

            assertFalse(repository.saveIfAbsent(user));

            Optional<AppUser> result =
                    repository.findByTelegramId(telegramId);

            assertTrue(result.isPresent());

            AppUser savedUser = result.orElseThrow();

            assertEquals(telegramId, savedUser.telegramId());
            assertEquals("Test", savedUser.firstName());
            assertEquals("User", savedUser.lastName());
            assertEquals("test_user", savedUser.username());
            assertEquals("en", savedUser.languageCode());
            assertNotNull(savedUser.registeredAt());

        } finally {
            deleteTestUser(provider, telegramId);
        }
    }

    @Test
    void shouldUpdateExistingUserProfile() throws SQLException {

        ConnectionProvider provider = createConnectionProvider();
        PostgresUserRepository repository =
                new PostgresUserRepository(provider);

        long telegramId = generateTelegramId();

        AppUser originalUser = new AppUser(
                telegramId,
                "Original",
                "Name",
                "old_username",
                "en",
                Instant.now()
        );

        AppUser updatedUser = new AppUser(
                telegramId,
                "Updated",
                "Profile",
                "new_username",
                "uz",
                Instant.now()
        );

        try {
            // 1. Avval foydalanuvchini yaratamiz.
            assertTrue(repository.saveIfAbsent(originalUser));

            // 2. Database'dagi dastlabki ma'lumotni olamiz.
            AppUser beforeUpdate = repository
                    .findByTelegramId(telegramId)
                    .orElseThrow();

            // 3. Profilni yangilaymiz.
            assertTrue(repository.updateProfile(updatedUser));

            // 4. Yangilangan ma'lumotlarni qayta o'qiymiz.
            AppUser afterUpdate = repository
                    .findByTelegramId(telegramId)
                    .orElseThrow();

            assertEquals(telegramId, afterUpdate.telegramId());
            assertEquals("Updated", afterUpdate.firstName());
            assertEquals("Profile", afterUpdate.lastName());
            assertEquals("new_username", afterUpdate.username());
            assertEquals("uz", afterUpdate.languageCode());

            // Ro'yxatdan o'tgan vaqt o'zgarmasligi kerak.
            assertEquals(
                    beforeUpdate.registeredAt(),
                    afterUpdate.registeredAt()
            );

        } finally {
            deleteTestUser(provider, telegramId);
        }
    }

    @Test
    void shouldReturnFalseWhenUpdatingNonExistingUser() {

        ConnectionProvider provider = createConnectionProvider();
        PostgresUserRepository repository =
                new PostgresUserRepository(provider);

        long telegramId = generateTelegramId();

        AppUser user = new AppUser(
                telegramId,
                "Unknown",
                "User",
                "unknown_user",
                "en",
                Instant.now()
        );

        assertFalse(repository.updateProfile(user));
    }
}
