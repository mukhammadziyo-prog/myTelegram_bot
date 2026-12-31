CREATE TABLE IF NOT EXISTS achievements (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code VARCHAR(60) NOT NULL UNIQUE,
    required_completed_missions INTEGER NOT NULL
        CHECK (required_completed_missions > 0),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS achievement_translations (
    achievement_id BIGINT NOT NULL
        REFERENCES achievements(id) ON DELETE CASCADE,
    language_code VARCHAR(5) NOT NULL
        CHECK (language_code IN ('uz', 'en', 'ru')),
    title VARCHAR(100) NOT NULL,
    description VARCHAR(500) NOT NULL,

    PRIMARY KEY (achievement_id, language_code)
);

CREATE TABLE IF NOT EXISTS user_achievements (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    telegram_id BIGINT NOT NULL
        REFERENCES app_users(telegram_id) ON DELETE CASCADE,
    achievement_id BIGINT NOT NULL
        REFERENCES achievements(id) ON DELETE CASCADE,
    unlocked_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_user_achievement
        UNIQUE (telegram_id, achievement_id)
);

CREATE INDEX IF NOT EXISTS idx_user_achievements_telegram_id
    ON user_achievements(telegram_id);

CREATE INDEX IF NOT EXISTS idx_user_achievements_achievement_id
    ON user_achievements(achievement_id);

INSERT INTO achievements (
    code,
    required_completed_missions
)
VALUES
    ('FIRST_STEP', 1),
    ('ECO_BEGINNER', 5),
    ('NATURE_PROTECTOR', 10),
    ('PLANET_GUARDIAN', 25)
ON CONFLICT (code) DO NOTHING;

INSERT INTO achievement_translations (
    achievement_id,
    language_code,
    title,
    description
)
SELECT
    a.id,
    t.language_code,
    t.title,
    t.description
FROM achievements AS a
JOIN (
    VALUES
        ('FIRST_STEP', 'uz', 'Birinchi qadam',
         'Birinchi ekologik vazifangizni bajaring.'),
        ('FIRST_STEP', 'en', 'First Step',
         'Complete your first eco mission.'),
        ('FIRST_STEP', 'ru', 'Первый шаг',
         'Выполните свою первую экологическую миссию.'),

        ('ECO_BEGINNER', 'uz', 'Yosh ekolog',
         '5 ta ekologik vazifani bajaring.'),
        ('ECO_BEGINNER', 'en', 'Eco Beginner',
         'Complete 5 eco missions.'),
        ('ECO_BEGINNER', 'ru', 'Начинающий эколог',
         'Выполните 5 экологических миссий.'),

        ('NATURE_PROTECTOR', 'uz', 'Tabiat himoyachisi',
         '10 ta ekologik vazifani bajaring.'),
        ('NATURE_PROTECTOR', 'en', 'Nature Protector',
         'Complete 10 eco missions.'),
        ('NATURE_PROTECTOR', 'ru', 'Защитник природы',
         'Выполните 10 экологических миссий.'),

        ('PLANET_GUARDIAN', 'uz', 'Sayyora posboni',
         '25 ta ekologik vazifani bajaring.'),
        ('PLANET_GUARDIAN', 'en', 'Planet Guardian',
         'Complete 25 eco missions.'),
        ('PLANET_GUARDIAN', 'ru', 'Хранитель планеты',
         'Выполните 25 экологических миссий.')
) AS t(code, language_code, title, description)
    ON a.code = t.code
ON CONFLICT (achievement_id, language_code) DO NOTHING;
