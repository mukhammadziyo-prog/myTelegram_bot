
BEGIN;

-- 1. Main mission catalog
CREATE TABLE missions (
                          id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          category VARCHAR(50) NOT NULL,
                          points INTEGER NOT NULL CHECK (points > 0),
                          is_active BOOLEAN NOT NULL DEFAULT TRUE,
                          created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Mission translations
CREATE TABLE mission_translations (
                                      mission_id BIGINT NOT NULL,
                                      language_code VARCHAR(2) NOT NULL
                                          CHECK (language_code IN ('uz', 'en', 'ru')),
                                      title VARCHAR(150) NOT NULL,
                                      description TEXT NOT NULL,

                                      PRIMARY KEY (mission_id, language_code),

                                      CONSTRAINT fk_mission_translations_mission
                                          FOREIGN KEY (mission_id)
                                              REFERENCES missions(id)
                                              ON DELETE CASCADE
);

-- 3. Daily missions
CREATE TABLE daily_missions (
                                id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                mission_id BIGINT NOT NULL,
                                mission_date DATE NOT NULL,
                                created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                CONSTRAINT fk_daily_missions_mission
                                    FOREIGN KEY (mission_id)
                                        REFERENCES missions(id)
                                        ON DELETE RESTRICT,

                                CONSTRAINT uq_daily_mission_date
                                    UNIQUE (mission_id, mission_date)
);

-- 4. User mission progress
CREATE TABLE user_missions (
                               id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                               telegram_id BIGINT NOT NULL,
                               daily_mission_id BIGINT NOT NULL,

                               status VARCHAR(20) NOT NULL DEFAULT 'assigned'
                                   CHECK (status IN ('assigned', 'completed', 'skipped')),

                               points_awarded INTEGER NOT NULL DEFAULT 0
                                   CHECK (points_awarded >= 0),

                               assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               completed_at TIMESTAMPTZ,

                               CONSTRAINT fk_user_missions_user
                                   FOREIGN KEY (telegram_id)
                                       REFERENCES app_users(telegram_id)
                                       ON DELETE CASCADE,

                               CONSTRAINT fk_user_missions_daily_mission
                                   FOREIGN KEY (daily_mission_id)
                                       REFERENCES daily_missions(id)
                                       ON DELETE RESTRICT,

                               CONSTRAINT uq_user_daily_mission
                                   UNIQUE (telegram_id, daily_mission_id),

                               CONSTRAINT chk_user_mission_completion
                                   CHECK (
                                       (
                                           status = 'completed'
                                               AND completed_at IS NOT NULL
                                               AND points_awarded > 0
                                           )
                                           OR
                                       (
                                           status IN ('assigned', 'skipped')
                                               AND completed_at IS NULL
                                               AND points_awarded = 0
                                           )
                                       )
);

-- Indexes
CREATE INDEX idx_daily_missions_date
    ON daily_missions(mission_date);

CREATE INDEX idx_user_missions_telegram_status
    ON user_missions(telegram_id, status);

COMMIT;