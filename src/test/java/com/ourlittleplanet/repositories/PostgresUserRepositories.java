
package com.ourlittleplanet.repositories;

import com.ourlittleplanet.database.DatabaseConnection;
import com.ourlittleplanet.model.AppUser;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PostgresUserRepositoryTest {

    @Test
    void shouldSaveFindAndAvoidDuplicateUsers() throws SQLException {

        PostgresUserRepository repository = new PostgresUserRepository();

        long telegramId = 7_000_000_000L + System.currentTimeMillis();

        AppUser user = new AppUser(
                telegramId,
                "Test",
                "User",
                "test_user",
                "en",
                Instant.now()
        );

        try {
            // 1. Yangi foydalanuvchini saqlash
            assertTrue(repository.saveIfAbsent(user));

            // 2. Xuddi shu foydalanuvchini takroran saqlamaslik
            assertFalse(repository.saveIfAbsent(user));

            // 3. Telegram ID orqali foydalanuvchini topish
            Optional<AppUser> result = repository.findByTelegramId(telegramId);

            assertTrue(result.isPresent());

            AppUser savedUser = result.orElseThrow();

            assertEquals(telegramId, savedUser.telegramId());
            assertEquals("Test", savedUser.firstName());
            assertEquals("User", savedUser.lastName());
            assertEquals("test_user", savedUser.username());
            assertEquals("en", savedUser.languageCode());
            assertNotNull(savedUser.registeredAt());

        } finally {
            // Test ma'lumotini database'dan o'chirish
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "DELETE FROM app_users WHERE telegram_id = ?"
                 )) {

                statement.setLong(1, telegramId);
                statement.executeUpdate();
            }
        }
    }
}
