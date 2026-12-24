# QSP Editor (Android)

Редактор кода для игр на движке **QSP** под Android. Позволяет писать,
открывать и сохранять `.qsp`-файлы прямо на телефоне, с подсветкой
синтаксиса, сниппетами и встроенным справочником по языку.

> QSP (Quest Soft Player) — движок интерактивных текстовых квестов.
> Игры описываются локациями (`loc`), действиями игрока (`act`) и
> встроенными командами (`msg`, `gt`, `gs`, `kill`, …).

## Возможности

- 🎨 **Подсветка синтаксиса QSP**: ключевые слова (`act`, `loc`, `if`, `while`,
  `func`…), встроенные функции (`gs`, `gt`, `msg`, `kill`, `inv`…), строки,
  числа, комментарии (`'`), метки (`*`) и операторы.
- 📂 **Открытие/сохранение файлов** через Storage Access Framework —
  работает с любой папкой (включая SD-карту и облачные провайдеры).
- ✂️ **Сниппеты** — быстрая вставка типовых конструкций (`act`, `loc`, `msg`,
  `if`, `while`, `func` и т.д.).
- 📖 **Справочник QSP** внутри приложения.
- ⚙️ **Настройки**: тёмная/светлая/системная тема и размер шрифта.

## Сборка

### Вариант 1 — GitHub Actions (APK как artefact)
Просто запушьте код в репозиторий. Воркфлоу
[`.github/workflows/build.yml`](.github/workflows/build.yml) сам установит
JDK, Android SDK и Gradle, соберёт `debug`-APK и выложит его на вкладке
**Actions → Build APK → Artifacts** (`qsp-editor-debug-apk`). Скачайте и
установите на телефон (разрешите установку из неизвестных источников).

### Вариант 2 — Android Studio (локально)
1. Откройте проект в Android Studio (она сама подтянет Gradle 8.9 и SDK).
2. `Build → Build Bundle(s) / APK(s) → Build APK(s)`.
3. Либо запустите на подключённом устройстве через `Run → Run 'app'`.

Для сборки из командной строки понадобятся JDK 17, Android SDK (platform 34,
build-tools 34.0.0) и Gradle 8.9. При необходимости сгенерируйте wrapper
командой `gradle wrapper` и собирайте `./gradlew assembleDebug`.

## Структура проекта

```
app/src/main/java/com/qsp/editor/
├── MainActivity.kt            # точка входа, навигация между экранами
├── qsp/
│   ├── QspKeywords.kt         # набор ключевых слов QSP
│   └── QspHighlight.kt        # лексер + подсветка (AnnotatedString)
├── file/Storage.kt            # чтение/запись через SAF
├── ui/
│   ├── theme/                 # Material3-тема и настройки (SharedPreferences)
│   ├── components/CodeEditor.kt  # BasicTextField + VisualTransformation
│   └── screens/               # Editor / Reference / Settings
└── viewmodel/EditorViewModel.kt
```

## Планы

- Запуск/превью игр через движок QSP (интеграция `libqsp` через JNI/NDK).
- Автодополнение по Ctrl+Space с контекстом.
- Поиск/замена и множественные вкладки файлов.
- Экспорт/импорт проекта в `.zip`.
