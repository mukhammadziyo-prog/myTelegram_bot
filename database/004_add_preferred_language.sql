BEGIN;

ALTER TABLE app_users
    ADD COLUMN IF NOT EXISTS preferred_language_code VARCHAR(5)
    NOT NULL DEFAULT 'en';

-- Mavjud foydalanuvchilarning tilini Telegram profilidan boshlang‘ich qiymat sifatida olamiz.
UPDATE app_users
SET preferred_language_code = CASE
                                  WHEN LOWER(language_code) IN ('uz', 'en', 'ru')
                                      THEN LOWER(language_code)
                                  ELSE 'en'
    END
WHERE preferred_language_code = 'en';

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'app_users_preferred_language_check'
    ) THEN
ALTER TABLE app_users
    ADD CONSTRAINT app_users_preferred_language_check
        CHECK (preferred_language_code IN ('uz', 'en', 'ru'));
END IF;
END
$$;

COMMIT;