# D&D Universe Companion

[![Android CI](https://github.com/Aiden3630/DnDUniverseCompanion/actions/workflows/android.yml/badge.svg)](https://github.com/Aiden3630/DnDUniverseCompanion/actions/workflows/android.yml)

Русскоязычный Android-справочник для игры в D&D 5e: персонажи, существа, заклинания и броски костей в одном приложении. Данные персонажей и уже открытые материалы сохраняются локально и остаются доступны без сети.

> Проект не связан с Wizards of the Coast. Данные справочника берутся из открытого [D&D 5e SRD API](https://www.dnd5eapi.co/) и относятся к редакции SRD 2014.

## Возможности

- создание и редактирование персонажей;
- лист персонажа с характеристиками, спасбросками, всеми навыками, чертами и инвентарём;
- учёт здоровья, короткого и длительного отдыха, костей здоровья и уровней 1–20;
- поиск существ и заклинаний по русскому или английскому названию;
- локальный Room-кэш найденных существ и заклинаний;
- светлая, тёмная и системная темы, пять акцентных палитр и пользовательский фон;
- встроенный бросок d4, d6, d8, d10, d12, d20 и d100 с модификатором.

## Стек

- Kotlin и Android Views/View Binding;
- Material 3 и Navigation Component/Safe Args;
- Room + Kotlin Flow;
- Retrofit, kotlinx.serialization и coroutines;
- minSdk 24, targetSdk 36.

## Сборка

Понадобятся JDK 17 и Android SDK с платформой API 36. Укажите SDK в локальном файле `local.properties` (он не попадает в Git):

```properties
sdk.dir=C\:\\path\\to\\android-sdk
```

Проверка проекта и сборка debug APK:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

В Windows используйте `gradlew.bat`. Готовый APK появится в `app/build/outputs/apk/debug/app-debug.apk`.

## Структура

```text
app/src/main/java/com/aiden3630/dduniversecompanion/
├── data/
│   ├── local/       # Room database и DAO
│   ├── model/       # сущности и API-модели
│   ├── network/     # Retrofit и D&D 5e API
│   ├── repository/  # единая точка доступа к данным
│   └── rules/       # вычисления правил 5e
├── ui/              # экраны, адаптеры и ViewModel
└── util/            # локализация терминов
```

Подробности потока данных и ключевые решения описаны в [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Ограничения

- Полная информация о ещё не открытых существах и заклинаниях требует интернет-соединения.
- Приложение использует SRD, а не весь коммерческий контент D&D.
- Синхронизации и экспорта персонажей между устройствами пока нет.

## Участие в разработке

Перед pull request прочитайте [CONTRIBUTING.md](CONTRIBUTING.md). Сообщения об уязвимостях принимаются по правилам из [SECURITY.md](SECURITY.md).

Лицензия проекта пока не указана владельцем репозитория; до её добавления стандартные права на код не предоставляются автоматически.
