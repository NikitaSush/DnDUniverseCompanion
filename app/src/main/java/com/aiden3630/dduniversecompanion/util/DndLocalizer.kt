package com.aiden3630.dduniversecompanion.util

object DndLocalizer {

    // --- СЛОВАРИ ДЛЯ ПОИСКА ---
    private val searchDictionary = mapOf(
        // Существа
        "гоблин" to "goblin", "послушник" to "acolyte", "совомедведь" to "owlbear", "зомби" to "zombie","ааракокра" to "aarakocra",
        "аболет" to "aboleth",
        "ангел" to "angel",
        "анкилозавр" to "ankylosaurus",
        "ацтерок" to "axerock",
        "багбир" to "bugbear",
        "банши" to "banshee",
        "бехолдер" to "beholder",
        "василиск" to "basilisk",
        "вампир" to "vampire",
        "виверна" to "wyvern",
        "гарпия" to "harpy",
        "гидра" to "hydra",
        "гитцерай" to "githzerai",
        "гитьянки" to "githyanki",
        "гнашер" to "gnasher",
        "гнолл" to "gnoll",
        "гоблин" to "goblin",
        "голем" to "golem",
        "горгона" to "gorgon",
        "грифон" to "griffon",
        "демон" to "demon",
        "дженни" to "genie",
        "дракон" to "dragon",
        "дример" to "dreamer",
        "дуэргар" to "duergar",
        "дьявол" to "devil",
        "зомби" to "zombie",
        "иллитид" to "illithid",
        "кобольд" to "kobold",
        "кенку" to "kenku",
        "кентавр" to "centaur",
        "кокатрис" to "cockatrice",
        "кракен" to "kraken",
        "лич" to "lich",
        "людоед" to "ogre",
        "мантикора" to "manticore",
        "медуза" to "medusa",
        "мимик" to "mimic",
        "минотавр" to "minotaur",
        "наблюдатель" to "spectator",
        "нага" to "naga",
        "нотик" to "nothic",
        "орк" to "orc",
        "пегас" to "pegasus",
        "пикси" to "pixie",
        "послушник" to "acolyte",
        "привидение" to "ghost",
        "скелет" to "skeleton",
        "слизь" to "ooze",
        "совомедведь" to "owlbear",
        "таrраска" to "tarrasque",
        "тролль" to "troll",
        "фея" to "fey",
        "химера" to "chimera",
        "хобгоблин" to "hobgoblin",
        "циклоп" to "cyclops",
        "элементаль" to "elemental",
        "эттеркап" to "ettercap",
        "эттин" to "ettin",
        "юань-ти" to "yuan-ti",
        "анкхег" to "ankheg",
        "бехир" to "behir",
        "бурый увалень" to "umber hulk",
        "гаст" to "ghast",
        "гиберлинг" to "gibbering mouther",
        "гримлок" to "grimlock",
        "грик" to "grick",
        "доппельгангер" to "doppelganger",
        "драйдер" to "drider",
        "душитель" to "roper",
        "единорог" to "unicorn",
        "йети" to "yeti",
        "коатль" to "couatl",
        "крюкастый ужас" to "hook horror",
        "куо-тоа" to "kuo-toa",
        "ламия" to "lamia",
        "миконид" to "myconid",
        "мумия" to "mummy",
        "отюг" to "otyugh",
        "падальщик" to "carrion crawler",
        "пожиратель интеллекта" to "intellect devourer",
        "призрак" to "wraith",
        "ракшас" to "rakshasa",
        "ржавый монстр" to "rust monster",
        "саламандра" to "salamander",
        "сатир" to "satyr",
        "сахуагин" to "sahuagin",
        "смещающийся зверь" to "displacer beast",
        "топляк" to "shambling mound",
        "троглодит" to "troglodyte",
        "упырь" to "ghoul",
        "фламф" to "flumph",
        "фомор" to "fomorian",
        "адская гончая" to "hell hound",
        "эта" to "ett",
        "булетта" to "bulette",
        "гаргулья" to "gargoyle",
        "глубинный гном" to "svirfneblin",
        "гриб" to "myconid",
        "дроу" to "drow",
        "имп" to "imp",
        "инкуб" to "incubus",
        "ледяной великан" to "frost giant",
        "мефит" to "mephit",
        "модрон" to "modron",
        "невидимый преследователь" to "invisible stalker",
        "огненный великан" to "fire giant",
        "псевдодракон" to "pseudodragon",
        "пурпурный червь" to "purple worm",
        "птица рух" to "roc",
        "ревенант" to "revenant",
        "ремораз" to "remorhaz",
        "русал" to "merfolk",
        "слаад" to "slaad",
        "суккуб" to "succubus",
        "тритон" to "triton",
        "умертвие" to "wight",
        "холмовой великан" to "hill giant",
        "ящеролюд" to "lizardfolk",
        // Заклинания
        "огненный шар" to "fireball", "волшебная стрела" to "magic-missile", "лечение ран" to "cure-wounds",
        "кислотная стрела" to "acid-arrow",
        "пляшущие огоньки" to "dancing-lights",
        "доспехи мага" to "mage-armor",
        "волшебная стрела" to "magic-missile",
        "огненные ладони" to "burning-hands",
        "обнаружение магии" to "detect-magic",
        "огненный шар" to "fireball",
        "удержание личности" to "hold-person",
        "невидимость" to "invisibility",
        "удар молнии" to "lightning-bolt",
        "лечение ран" to "cure-wounds",
        "малая иллюзия" to "minor-illusion",
        "паутина" to "web",
        "сон" to "sleep",
        "луч холода" to "ray-of-frost",
        "щит" to "shield",
        "огненный клинок" to "flame-blade",
        "огненная сфера" to "flaming-sphere",
        "ледяной шторм" to "ice-storm",
        "каменная кожа" to "stoneskin",
        "туманное облако" to "fog-cloud",
        "свет" to "light",
        "послание" to "message",
        "священное пламя" to "sacred-flame",
        "создать или уничтожить воду" to "create-or-destroy-water",
        "оживление мертвых" to "animate-dead",
        "благословение" to "bless",
        "цепная молния" to "chain-lightning",
        "очарование личности" to "charm-person",
        "умиротворение" to "calm-emotions",
        "приказ" to "command",
        "понимание языков" to "comprehend-languages",
        "конус холода" to "cone-of-cold",
        "смятение" to "confusion",
        "контрзаклинание" to "counterspell",
        "божественное благоволение" to "divine-favor",
        "рассеивание магии" to "dispel-magic",
        "потусторонний разряд" to "eldritch-blast",
        "увеличение/уменьшение" to "enlarge/reduce",
        "полет" to "fly",
        "наставление" to "guidance",
        "ускорение" to "haste",
        "исцеляющее слово" to "healing-word",
        "опознание" to "identify",
        "прыжок" to "jump",
        "волшебная рука" to "mage-hand",
        "туманный шаг" to "misty-step",
        "молитва исцеления" to "prayer-of-healing",
        "фокусы" to "prestidigitation",
        "защита от зла и добра" to "protection-from-evil-and-good",
        "воскрешение" to "resurrection",
        "тишина" to "silence",
        "духовное оружие" to "spiritual-weapon",
        "нашептывающее сообщение" to "sending",
        "разговор с мертвыми" to "speak-with-dead",
        "шип земли" to "spike-growth",
        "каменная стена" to "wall-of-stone",
        "антимагическое поле" to "antimagic-field",
        "изгнание" to "banishment",
        "мерцание" to "blink",
        "ясновидение" to "clairvoyance",
        "создание пищи и воды" to "create-food-and-water",
        "защита от смерти" to "death-ward",
        "дверь в иное измерение" to "dimension-door",
        "подчинение личности" to "dominate-person",
        "найти фамильяра" to "find-familiar",
        "газообразная форма" to "gaseous-form",
        "сфера неуязвимости" to "globe-of-invulnerability",
        "направляющий снаряд" to "guiding-bolt",
        "пир героев" to "heroes-feast",
        "левитация" to "levitate",
        "зеркальное отражение" to "mirror-image",
        "превращение" to "polymorph",
        "поднять мертвого" to "raise-dead",
        "снять проклятие" to "remove-curse",
        "наблюдение" to "scrying",
        "видеть невидимое" to "see-invisibility",
        "замедление" to "slow",
        "разговор с животными" to "speak-with-animals",
        "телекинез" to "telekinesis",
        "телепортация" to "teleport",
        "истинное зрение" to "true-seeing",
        "злая насмешка" to "vicious-mockery",
        "огненная стена" to "wall-of-fire",
        "силовая стена" to "wall-of-force",
        "желание" to "wish",
        "зона истины" to "zone-of-truth"
    )

    // --- СЛОВАРИ ДЛЯ ПЕРЕВОДА ДАННЫХ ---
    private val schoolDictionary = mapOf(
        "Evocation" to "Воплощение", "Conjuration" to "Сотворение", "Abjuration" to "Ограждение",
        "Divination" to "Прорицание", "Enchantment" to "Очарование", "Illusion" to "Иллюзия",
        "Necromancy" to "Некромантия", "Transmutation" to "Преобразование"
    )

    private val componentDictionary = mapOf(
        "V" to "Вербальный", "S" to "Соматический", "M" to "Материальный"
    )

    private val sizeDictionary = mapOf(
        "Tiny" to "Крошечный", "Small" to "Маленький", "Medium" to "Средний",
        "Large" to "Большой", "Huge" to "Огромный", "Gargantuan" to "Громадный"
    )
    private val creatureTypeDictionary = mapOf(
        "humanoid" to "гуманоид",
        "undead" to "нежить",
        "beast" to "зверь",
        "monstrosity" to "монстр",
        "construct" to "конструкт",
        "dragon" to "дракон",
        "fiend" to "исчадие",
        "celestial" to "небожитель",
        "aberration" to "аберрация",
        "elemental" to "элементаль",
        "fey" to "фея",
        "giant" to "великан",
        "ooze" to "слизь",
        "plant" to "растение"
    )

    private val languageDictionary = mapOf(
        "common" to "Общий",
        "dwarvish" to "Дварфский",
        "elvish" to "Эльфийский",
        "giant" to "Великаний",
        "gnomish" to "Гномий",
        "goblin" to "Гоблинский",
        "halfling" to "Полуросликов",
        "orc" to "Орочий",
        "abyssal" to "Бездны",
        "celestial" to "Небесный",
        "draconic" to "Драконий",
        "deep speech" to "Глубинная Речь",
        "infernal" to "Инфернальный",
        "primordial" to "Первичный",
        "sylvan" to "Сильван",
        "undercommon" to "Подземный",
        "telepathy" to "телепатия",
        "understands all languages it spoke in life but can't speak" to "понимает все языки, на которых говорил при жизни, но не может говорить",
        "—" to "—"
    )


    // --- ФУНКЦИИ-ПЕРЕВОДЧИКИ ---

    /** Переводит поисковый запрос с русского на английский индекс для API. */
    fun translateSearchTerm(query: String): String {
        val normalizedQuery = query.trim().lowercase()
        return searchDictionary[normalizedQuery]
            ?: normalizedQuery.replace(Regex("\\s+"), "-")
    }

    /** Переводит английское название школы магии на русский. */
    fun translateSchool(schoolName: String): String {
        return schoolDictionary[schoolName] ?: schoolName
    }

    /** Переводит английское название размера существа на русский. */
    fun translateSize(size: String): String {
        return sizeDictionary[size] ?: size
    }

    /** Переводит аббревиатуру компонента заклинания в полное название. */
    fun translateComponent(component: String): String {
        return componentDictionary[component] ?: component
    }
    fun translateCreatureType(typeString: String): String {
        // Находим первое слово в строке (например, "humanoid" из "humanoid (dwarf)")
        val mainType = typeString.split(" ").firstOrNull()?.trim() ?: typeString
        // Ищем его перевод в словаре
        val translatedType = creatureTypeDictionary[mainType] ?: mainType
        // Возвращаем переведенный тип вместе с остальной частью строки
        return typeString.replace(mainType, translatedType, ignoreCase = true)
    }
    fun translateLanguages(languageString: String?): String {
        if (languageString.isNullOrBlank()) {
            return "—" // Если данных нет, возвращаем прочерк
        }

        val lowerCaseString = languageString.lowercase()

        // 1. Сначала проверяем, не является ли вся строка особым случаем (как у зомби)
        val specialCase = languageDictionary[lowerCaseString]
        if (specialCase != null) {
            return specialCase
        }

        // 2. Если нет, то считаем, что это список языков через запятую
        return languageString
            .split(',') // Разделяем строку на части по запятой
            .map { it.trim() } // Убираем лишние пробелы у каждой части
            .map { lang ->
                // Для каждой части ищем перевод в словаре, если не находим - возвращаем как есть
                languageDictionary[lang.lowercase()] ?: lang
            }
            .joinToString(", ") // Собираем все части обратно в одну строку
    }
}
