BEGIN;

CREATE TABLE IF NOT EXISTS eco_categories (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code VARCHAR(60) NOT NULL UNIQUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS eco_category_translations (
    category_id BIGINT NOT NULL
        REFERENCES eco_categories(id) ON DELETE CASCADE,
    language_code VARCHAR(5) NOT NULL
        CHECK (language_code IN ('uz', 'en', 'ru')),
    title VARCHAR(120) NOT NULL,
    description VARCHAR(500) NOT NULL,
    PRIMARY KEY (category_id, language_code)
);

CREATE TABLE IF NOT EXISTS eco_articles (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category_id BIGINT NOT NULL
        REFERENCES eco_categories(id) ON DELETE CASCADE,
    code VARCHAR(80) NOT NULL UNIQUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS eco_article_translations (
    article_id BIGINT NOT NULL
        REFERENCES eco_articles(id) ON DELETE CASCADE,
    language_code VARCHAR(5) NOT NULL
        CHECK (language_code IN ('uz', 'en', 'ru')),
    title VARCHAR(180) NOT NULL,
    summary VARCHAR(500) NOT NULL,
    content TEXT NOT NULL,
    PRIMARY KEY (article_id, language_code)
);

CREATE INDEX IF NOT EXISTS idx_eco_categories_active_sort
    ON eco_categories(is_active, sort_order);

CREATE INDEX IF NOT EXISTS idx_eco_articles_category_active_sort
    ON eco_articles(category_id, is_active, sort_order);

-- Categories
INSERT INTO eco_categories (code, sort_order)
VALUES
    ('RECYCLING', 1),
    ('WATER', 2),
    ('ENERGY', 3),
    ('BIODIVERSITY', 4)
ON CONFLICT (code) DO NOTHING;

-- Category translations
INSERT INTO eco_category_translations
    (category_id, language_code, title, description)
SELECT c.id, t.language_code, t.title, t.description
FROM eco_categories c
JOIN (
    VALUES
    ('RECYCLING', 'uz', '♻️ Qayta ishlash',
     'Chiqindilarni kamaytirish va resurslardan oqilona foydalanish.'),
    ('RECYCLING', 'en', '♻️ Recycling',
     'Reduce waste and use resources responsibly.'),
    ('RECYCLING', 'ru', '♻️ Переработка',
     'Сокращение отходов и ответственное использование ресурсов.'),

    ('WATER', 'uz', '💧 Suvni tejash',
     'Suv resurslarini asrash va kundalik hayotda tejash usullari.'),
    ('WATER', 'en', '💧 Water Conservation',
     'Protect water resources and learn how to save water every day.'),
    ('WATER', 'ru', '💧 Экономия воды',
     'Защита водных ресурсов и способы экономии воды.'),

    ('ENERGY', 'uz', '⚡ Energiya',
     'Elektr energiyasini tejash va toza energiya haqida.'),
    ('ENERGY', 'en', '⚡ Energy',
     'Learn about energy efficiency and cleaner energy sources.'),
    ('ENERGY', 'ru', '⚡ Энергия',
     'Энергоэффективность и более чистые источники энергии.'),

    ('BIODIVERSITY', 'uz', '🌳 Biologik xilma-xillik',
     'Hayvonlar, o‘simliklar va tabiiy ekotizimlarni himoya qilish.'),
    ('BIODIVERSITY', 'en', '🌳 Biodiversity',
     'Protect animals, plants and natural ecosystems.'),
    ('BIODIVERSITY', 'ru', '🌳 Биоразнообразие',
     'Защита животных, растений и природных экосистем.')
) AS t(code, language_code, title, description)
    ON c.code = t.code
ON CONFLICT (category_id, language_code) DO NOTHING;

-- Articles
INSERT INTO eco_articles (category_id, code, sort_order)
SELECT c.id, a.code, a.sort_order
FROM (
    VALUES
        ('RECYCLING', 'WASTE_SEPARATION', 1),
        ('RECYCLING', 'REUSABLE_ITEMS', 2),
        ('WATER', 'SAVE_WATER_AT_HOME', 1),
        ('WATER', 'WATER_POLLUTION', 2),
        ('ENERGY', 'SAVE_ELECTRICITY', 1),
        ('ENERGY', 'RENEWABLE_ENERGY', 2),
        ('BIODIVERSITY', 'PROTECT_TREES', 1),
        ('BIODIVERSITY', 'PROTECT_WILDLIFE', 2)
) AS a(category_code, code, sort_order)
JOIN eco_categories c ON c.code = a.category_code
ON CONFLICT (code) DO NOTHING;

-- Article translations
INSERT INTO eco_article_translations
    (article_id, language_code, title, summary, content)
SELECT a.id, t.language_code, t.title, t.summary, t.content
FROM eco_articles a
JOIN (
    VALUES
    (
        'WASTE_SEPARATION', 'uz',
        'Chiqindilarni to‘g‘ri saralash',
        'Chiqindilarni turlariga qarab ajratish qayta ishlashni osonlashtiradi.',
        'Chiqindilarni qog‘oz, plastik, shisha va metall kabi turlarga ajratish ularni qayta ishlash imkoniyatini oshiradi.

Avval yashayotgan hududingizda qaysi materiallar qabul qilinishini aniqlang. Qayta ishlashga topshiriladigan idishlarni bo‘shating va zarur bo‘lsa chaying.

Barcha chiqindilar qayta ishlanmaydi. Shu sababli eng yaxshi yechim — keraksiz qadoqlardan foydalanishni kamaytirish.'
    ),
    (
        'WASTE_SEPARATION', 'en',
        'How to Separate Waste',
        'Sorting waste by material makes recycling more effective.',
        'Separating paper, plastic, glass and metal can make these materials easier to recycle.

First, check which materials are accepted by recycling services in your area. Empty containers and rinse them when necessary.

Not all waste can be recycled. The best approach is also to reduce unnecessary packaging and avoid creating waste in the first place.'
    ),
    (
        'WASTE_SEPARATION', 'ru',
        'Как сортировать отходы',
        'Разделение отходов по материалам упрощает переработку.',
        'Разделение бумаги, пластика, стекла и металла помогает направлять эти материалы на переработку.

Сначала узнайте, какие материалы принимают службы переработки в вашем районе. Освободите контейнеры от содержимого и при необходимости промойте их.

Не все отходы подлежат переработке. Поэтому важно также сокращать использование ненужной упаковки.'
    ),

    (
        'REUSABLE_ITEMS', 'uz',
        'Qayta foydalaniladigan buyumlar',
        'Bir martalik buyumlar o‘rniga uzoq muddat ishlatiladigan mahsulotlarni tanlang.',
        'Bir martalik plastik paket va idishlar ko‘p chiqindi hosil qiladi. Ularning o‘rniga mato sumka, qayta to‘ldiriladigan suv idishi va ko‘p marta ishlatiladigan idishlardan foydalanish mumkin.

Buyum sotib olishdan oldin uni haqiqatan ham kerakmi, deb o‘ylang. Mavjud buyumni ta’mirlash yoki qayta ishlatish ko‘pincha yangisini sotib olishdan yaxshiroq.

Kichik odatlar vaqt o‘tishi bilan chiqindilarni kamaytirishga yordam beradi.'
    ),
    (
        'REUSABLE_ITEMS', 'en',
        'Choose Reusable Items',
        'Choose durable products instead of disposable alternatives.',
        'Single-use bags and containers create unnecessary waste. Consider using a reusable shopping bag, refillable water bottle and durable food containers.

Before buying something, ask whether you really need it. Repairing or reusing an existing item is often better than replacing it.

Small everyday choices can help reduce the amount of waste we produce.'
    ),
    (
        'REUSABLE_ITEMS', 'ru',
        'Многоразовые вещи',
        'Выбирайте долговечные вещи вместо одноразовых.',
        'Одноразовые пакеты и контейнеры создают лишние отходы. Используйте тканевые сумки, многоразовые бутылки для воды и прочные контейнеры.

Перед покупкой подумайте, действительно ли вам нужна новая вещь. Ремонт и повторное использование часто лучше замены.

Небольшие ежедневные решения помогают сократить количество отходов.'
    ),

    (
        'SAVE_WATER_AT_HOME', 'uz',
        'Uyda suvni tejash',
        'Oddiy kundalik odatlar orqali suv sarfini kamaytirish mumkin.',
        'Tish yuvayotganda kranni yopib qo‘ying. Dush vaqtini qisqartiring va suv sizib chiqayotgan kranlarni ta’mirlang.

Kir yuvish mashinasini faqat yetarli miqdorda kiyim yig‘ilganda ishlatish suv va energiyani tejashga yordam beradi.

Suvni tejash faqat hisob-kitobni kamaytirmaydi — u chuchuk suv resurslarini asrashga ham xizmat qiladi.'
    ),
    (
        'SAVE_WATER_AT_HOME', 'en',
        'Save Water at Home',
        'Simple daily habits can reduce household water use.',
        'Turn off the tap while brushing your teeth. Take shorter showers and repair leaking taps.

Running a washing machine with a full load can help save both water and energy.

Saving water is not only about reducing bills. It also helps protect limited freshwater resources.'
    ),
    (
        'SAVE_WATER_AT_HOME', 'ru',
        'Экономия воды дома',
        'Простые привычки помогают сократить расход воды.',
        'Закрывайте кран во время чистки зубов. Принимайте более короткий душ и ремонтируйте протекающие краны.

Запускайте стиральную машину при полной загрузке — это помогает экономить воду и электричество.

Экономия воды помогает не только уменьшить расходы, но и сохранить ограниченные запасы пресной воды.'
    ),

    (
        'WATER_POLLUTION', 'uz',
        'Suv ifloslanishining oldini olish',
        'Suv havzalariga chiqindi va zararli moddalar tushishiga yo‘l qo‘ymang.',
        'Plastik chiqindilar, moy va ayrim kimyoviy moddalar daryo, ko‘l va boshqa suv havzalarini ifloslantirishi mumkin.

Ishlatilgan moyni rakovinaga quymang. Maishiy kimyoviy vositalarni yo‘riqnomasiga muvofiq utilizatsiya qiling va chiqindilarni suv havzalari yaqinida qoldirmang.

Toza suv ekotizimlar, hayvonlar va insonlar hayoti uchun muhimdir.'
    ),
    (
        'WATER_POLLUTION', 'en',
        'Prevent Water Pollution',
        'Keep waste and harmful substances out of rivers and lakes.',
        'Plastic waste, oil and certain chemicals can pollute rivers, lakes and other water bodies.

Do not pour used cooking oil down the drain. Dispose of household chemicals according to local guidance and never leave litter near waterways.

Clean water is essential for ecosystems, wildlife and human communities.'
    ),
    (
        'WATER_POLLUTION', 'ru',
        'Предотвращение загрязнения воды',
        'Не допускайте попадания мусора и вредных веществ в водоёмы.',
        'Пластиковые отходы, масло и некоторые химические вещества могут загрязнять реки, озёра и другие водоёмы.

Не выливайте использованное масло в раковину. Утилизируйте бытовую химию по правилам и не оставляйте мусор рядом с водоёмами.

Чистая вода необходима экосистемам, животным и людям.'
    ),

    (
        'SAVE_ELECTRICITY', 'uz',
        'Elektr energiyasini tejash',
        'Elektrdan oqilona foydalanish energiya sarfini kamaytiradi.',
        'Keraksiz chiroqlarni o‘chiring va foydalanmayotgan qurilmalarni elektr tarmog‘idan uzing.

Imkon bo‘lsa, energiya tejamkor LED lampalardan foydalaning. Uy jihozlarini tanlayotganda ularning energiya samaradorligiga e’tibor bering.

Elektr energiyasini tejash resurslarga bo‘lgan talabni kamaytirishga yordam beradi.'
    ),
    (
        'SAVE_ELECTRICITY', 'en',
        'Save Electricity',
        'Using electricity wisely helps reduce energy consumption.',
        'Turn off lights when they are not needed and unplug devices that are not in use.

Where practical, choose energy-efficient LED bulbs. Check the energy efficiency information when buying household appliances.

Using less electricity can reduce demand on energy resources and may also lower household costs.'
    ),
    (
        'SAVE_ELECTRICITY', 'ru',
        'Экономия электричества',
        'Разумное использование электричества снижает потребление энергии.',
        'Выключайте свет, когда он не нужен, и отключайте приборы, которыми не пользуетесь.

По возможности выбирайте энергоэффективные светодиодные лампы. При покупке бытовой техники обращайте внимание на её энергоэффективность.

Рациональное использование электричества помогает снизить нагрузку на энергетические ресурсы.'
    ),

    (
        'RENEWABLE_ENERGY', 'uz',
        'Qayta tiklanuvchi energiya',
        'Quyosh va shamol energiyasi tabiiy ravishda tiklanadigan manbalardir.',
        'Quyosh, shamol va suv energiyasi qayta tiklanuvchi energiya manbalariga kiradi.

Ushbu manbalardan foydalanish qazilma yoqilg‘iga bo‘lgan ehtiyojni kamaytirishi mumkin. Biroq har bir texnologiyaning ishlab chiqarish, saqlash va yetkazib berish bilan bog‘liq ekologik ta’siri ham bor.

Energiya tizimini yaxshilashda samaradorlik, ishonchlilik va tabiatga ta’sir birgalikda hisobga olinishi kerak.'
    ),
    (
        'RENEWABLE_ENERGY', 'en',
        'Renewable Energy',
        'Solar and wind power come from naturally replenished sources.',
        'Solar, wind and hydropower are examples of renewable energy sources.

Using these sources can reduce dependence on fossil fuels. However, every technology also has environmental impacts related to manufacturing, storage and delivery.

A sustainable energy system considers efficiency, reliability and environmental impact together.'
    ),
    (
        'RENEWABLE_ENERGY', 'ru',
        'Возобновляемая энергия',
        'Солнечная и ветровая энергия поступают из возобновляемых источников.',
        'Солнечная, ветровая и гидроэнергия относятся к возобновляемым источникам энергии.

Их использование может снизить зависимость от ископаемого топлива. Однако производство оборудования, хранение и передача энергии также имеют экологические последствия.

При развитии энергетики важно учитывать эффективность, надёжность и воздействие на окружающую среду.'
    ),

    (
        'PROTECT_TREES', 'uz',
        'Daraxtlarni asrash',
        'Daraxtlar ekotizimlar va insonlar uchun muhim vazifalarni bajaradi.',
        'Daraxtlar ko‘plab hayvonlar va o‘simliklar uchun yashash muhitini yaratadi. Ular karbonat angidridni yutadi, soyani ta’minlaydi va tuproqni eroziyadan himoya qilishga yordam beradi.

Daraxt ekish foydali, ammo mavjud daraxtlarni asrash ham juda muhim. Mahalliy iqlimga mos turlarni tanlash va yosh ko‘chatlarni to‘g‘ri parvarish qilish kerak.

Yashil hududlarni saqlash sog‘lom shahar va qishloqlar uchun muhimdir.'
    ),
    (
        'PROTECT_TREES', 'en',
        'Protect Trees',
        'Trees provide important benefits for ecosystems and people.',
        'Trees provide habitats for many species. They absorb carbon dioxide, offer shade and help protect soil from erosion.

Planting trees can be useful, but protecting existing trees is equally important. Choose species suited to the local climate and care for young trees properly.

Protecting green spaces contributes to healthier communities.'
    ),
    (
        'PROTECT_TREES', 'ru',
        'Защита деревьев',
        'Деревья важны для экосистем и благополучия людей.',
        'Деревья служат средой обитания для многих видов. Они поглощают углекислый газ, дают тень и помогают защищать почву от эрозии.

Посадка деревьев полезна, но сохранение уже существующих деревьев не менее важно. Выбирайте виды, подходящие местному климату, и правильно ухаживайте за молодыми саженцами.

Сохранение зелёных зон делает населённые пункты более здоровыми.'
    ),

    (
        'PROTECT_WILDLIFE', 'uz',
        'Yovvoyi tabiatni himoya qilish',
        'Hayvonlar va ularning yashash muhitini asrash biologik xilma-xillikni qo‘llab-quvvatlaydi.',
        'Har bir tur ekotizimda muayyan rol bajaradi. Yashash muhitining yo‘qolishi, ifloslanish va noqonuniy ov ko‘plab turlarga xavf tug‘diradi.

Tabiatda chiqindi qoldirmang, yovvoyi hayvonlarni bezovta qilmang va ularni uyga olib ketmang. Mahalliy tabiatni muhofaza qilish tashabbuslarini qo‘llab-quvvatlang.

Biologik xilma-xillikni saqlash tabiatning barqarorligi uchun zarur.'
    ),
    (
        'PROTECT_WILDLIFE', 'en',
        'Protect Wildlife',
        'Protecting animals and their habitats supports biodiversity.',
        'Every species plays a role in its ecosystem. Habitat loss, pollution and illegal hunting threaten many forms of wildlife.

Do not leave litter in nature, disturb wild animals or remove them from their habitats. Support responsible local conservation initiatives.

Biodiversity is essential for healthy and resilient ecosystems.'
    ),
    (
        'PROTECT_WILDLIFE', 'ru',
        'Защита дикой природы',
        'Защита животных и мест их обитания помогает сохранять биоразнообразие.',
        'Каждый вид играет определённую роль в экосистеме. Утрата мест обитания, загрязнение и незаконная охота угрожают многим животным.

Не оставляйте мусор на природе, не беспокойте диких животных и не забирайте их из естественной среды. Поддерживайте ответственные природоохранные инициативы.

Биоразнообразие необходимо для устойчивости экосистем.'
    )
) AS t(code, language_code, title, summary, content)
    ON a.code = t.code
ON CONFLICT (article_id, language_code) DO NOTHING;

COMMIT;
