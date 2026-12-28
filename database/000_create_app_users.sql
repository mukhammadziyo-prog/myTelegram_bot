
BEGIN;

CREATE TABLE IF NOT EXISTS app_users (
                                         telegram_id BIGINT PRIMARY KEY,
                                         first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    username VARCHAR(100),
    language_code VARCHAR(10),
    registered_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

COMMIT;
