BEGIN;

-- Add a stable business key so this seed can safely run more than once.
ALTER TABLE missions
    ADD COLUMN IF NOT EXISTS code VARCHAR(60);

-- Preserve any existing missions before making code mandatory.
UPDATE missions
SET code = 'legacy-' || id
WHERE code IS NULL;

ALTER TABLE missions
    ALTER COLUMN code SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_missions_code
    ON missions(code);

-- Insert or update the mission catalog.
INSERT INTO missions (code, category, points, is_active)
VALUES
    ('save_water',          'water',       10, TRUE),
    ('turn_off_lights',     'energy',      10, TRUE),
    ('reusable_bag',        'plastic',     15, TRUE),
    ('sort_waste',          'recycling',   15, TRUE),
    ('walk_short_distance', 'transport',   15, TRUE),
    ('plant_something',     'nature',      20, TRUE),
    ('reusable_bottle',     'plastic',     10, TRUE),
    ('avoid_food_waste',    'food',        15, TRUE),
    ('unplug_devices',      'energy',      10, TRUE),
    ('clean_public_area',   'community',   20, TRUE),
    ('eco_fact',             'awareness',   10, TRUE),
    ('use_daylight',         'energy',      10, TRUE)
ON CONFLICT (code)
    DO UPDATE SET
                  category = EXCLUDED.category,
                  points = EXCLUDED.points,
                  is_active = EXCLUDED.is_active;

-- Insert or update Uzbek, English and Russian translations.
INSERT INTO mission_translations
(mission_id, language_code, title, description)
SELECT
    m.id,
    t.language_code,
    t.title,
    t.description
FROM (
         VALUES
             ('save_water', 'uz', 'Suvni tejang',
              'Tish yuvayotganda jo‘mrakni yoping. Suvni faqat kerak bo‘lganda oqizing.'),
             ('save_water', 'en', 'Save Water',
              'Turn off the tap while brushing your teeth. Use only the water you need.'),
             ('save_water', 'ru', 'Экономьте воду',
              'Закрывайте кран во время чистки зубов. Используйте только необходимое количество воды.'),

             ('turn_off_lights', 'uz', 'Chiroqlarni o‘chiring',
              'Xonadan chiqayotganda keraksiz chiroqlarni o‘chiring.'),
             ('turn_off_lights', 'en', 'Turn Off Unneeded Lights',
              'Switch off lights whenever you leave a room and they are not needed.'),
             ('turn_off_lights', 'ru', 'Выключайте лишний свет',
              'Выключайте свет, когда выходите из комнаты и освещение не требуется.'),

             ('reusable_bag', 'uz', 'Qayta ishlatiladigan sumka',
              'Bugun xaridga plastik paket o‘rniga mato sumka olib boring.'),
             ('reusable_bag', 'en', 'Bring a Reusable Bag',
              'Take a reusable cloth bag when shopping instead of using a disposable plastic bag.'),
             ('reusable_bag', 'ru', 'Используйте многоразовую сумку',
              'Возьмите с собой тканевую сумку вместо одноразового пластикового пакета.'),

             ('sort_waste', 'uz', 'Chiqindilarni saralang',
              'Qog‘oz, plastik va boshqa chiqindilarni imkon qadar alohida ajrating.'),
             ('sort_waste', 'en', 'Sort Your Waste',
              'Separate paper, plastic and other waste wherever suitable recycling facilities are available.'),
             ('sort_waste', 'ru', 'Сортируйте отходы',
              'Разделяйте бумагу, пластик и другие отходы там, где доступна соответствующая переработка.'),

             ('walk_short_distance', 'uz', 'Qisqa masofaga piyoda boring',
              'Imkon bo‘lsa, yaqin manzilga avtomobil o‘rniga piyoda boring.'),
             ('walk_short_distance', 'en', 'Walk a Short Distance',
              'If practical, walk to a nearby destination instead of taking a car.'),
             ('walk_short_distance', 'ru', 'Пройдитесь пешком',
              'Если это удобно, пройдите до близкого места пешком вместо поездки на автомобиле.'),

             ('plant_something', 'uz', 'O‘simlik eking',
              'Gul, ko‘chat yoki boshqa mos o‘simlik eking va unga g‘amxo‘rlik qiling.'),
             ('plant_something', 'en', 'Plant Something',
              'Plant a flower, seedling or another suitable plant and take care of it.'),
             ('plant_something', 'ru', 'Посадите растение',
              'Посадите цветок, саженец или другое подходящее растение и ухаживайте за ним.'),

             ('reusable_bottle', 'uz', 'Qayta ishlatiladigan idish',
              'Bir martalik plastik idish o‘rniga qayta ishlatiladigan suv idishidan foydalaning.'),
             ('reusable_bottle', 'en', 'Use a Reusable Bottle',
              'Choose a reusable water bottle instead of a single-use plastic bottle.'),
             ('reusable_bottle', 'ru', 'Используйте многоразовую бутылку',
              'Выберите многоразовую бутылку для воды вместо одноразовой пластиковой.'),

             ('avoid_food_waste', 'uz', 'Oziq-ovqatni isrof qilmang',
              'Ovqat miqdorini ehtiyojingizga qarab oling va ortiqcha mahsulotni tashlamang.'),
             ('avoid_food_waste', 'en', 'Avoid Food Waste',
              'Take only the food you need and store suitable leftovers safely.'),
             ('avoid_food_waste', 'ru', 'Не выбрасывайте еду',
              'Берите столько еды, сколько сможете съесть, а остатки правильно храните.'),

             ('unplug_devices', 'uz', 'Keraksiz qurilmalarni uzing',
              'Ishlatilmayotgan va xavfsiz uzish mumkin bo‘lgan zaryadlovchi qurilmalarni rozetkadan oling.'),
             ('unplug_devices', 'en', 'Unplug Unused Chargers',
              'Unplug chargers and devices when they are not in use, if it is safe to do so.'),
             ('unplug_devices', 'ru', 'Отключайте ненужные зарядные устройства',
              'Отключайте зарядные устройства и приборы, когда они не используются, если это безопасно.'),

             ('clean_public_area', 'uz', 'Atrofni tozalashga yordam bering',
              'Xavfsiz joyda kichik chiqindilarni yig‘ing va ularni tegishli chiqindi qutisiga tashlang.'),
             ('clean_public_area', 'en', 'Help Clean a Public Area',
              'Collect a few pieces of litter in a safe place and put them in the appropriate bin.'),
             ('clean_public_area', 'ru', 'Помогите убрать общественное место',
              'Соберите несколько мелких отходов в безопасном месте и выбросьте их в подходящий контейнер.'),

             ('eco_fact', 'uz', 'Ekologik bilim oling',
              'Bugun bitta ekologik muammo haqida ishonchli manbadan yangi ma’lumot o‘rganing.'),
             ('eco_fact', 'en', 'Learn an Eco Fact',
              'Learn one new fact about an environmental issue from a reliable source today.'),
             ('eco_fact', 'ru', 'Узнайте экологический факт',
              'Сегодня узнайте один новый факт об экологической проблеме из надёжного источника.'),

             ('use_daylight', 'uz', 'Tabiiy yorug‘likdan foydalaning',
              'Kunduz kuni imkon bo‘lsa, elektr chirog‘i o‘rniga tabiiy yorug‘likdan foydalaning.'),
             ('use_daylight', 'en', 'Use Natural Daylight',
              'Use natural daylight instead of electric lighting when it is practical.'),
             ('use_daylight', 'ru', 'Используйте дневной свет',
              'По возможности используйте естественный дневной свет вместо электрического освещения.')
     ) AS t(code, language_code, title, description)
         JOIN missions AS m
              ON m.code = t.code
ON CONFLICT (mission_id, language_code)
    DO UPDATE SET
                  title = EXCLUDED.title,
                  description = EXCLUDED.description;

COMMIT;
