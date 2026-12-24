# QSP Editor для Android

Нативный редактор игр **QSP** (Quest Soft Player) для телефона: пишите, редактируйте и **запускайте** QSP-игры прямо на Android.

- **Подсветка синтаксиса QSP** — ключевые слова, функции, строки, комментарии `!`, метки, заголовки локаций
- **Автодополнение** — подсказки ключевых слов по мере набора
- **Поиск по тексту** — с переходом по совпадениям
- **Отмена/повтор** (undo/redo)
- **Сниппеты** — act, loc, if, loop, msg и др. в один тап
- **Справочник QSP** внутри приложения
- **Режим игры** — официальный QSP-движок (`@qsp/wasm-engine`, C → WASM) внутри WebView: откройте файл, меню → **Играть**
- **Тёмная/светлая тема**, размер шрифта
- Открытие/сохранение `.qsp` через системный файловый диалог (SAF)

## Формат файлов

Файлы — текстовый формат **qsps** (тот же, что принимает `txt2gam` и официальный плеер `qspider`):

```
# start
*pl 'Привет!'
act 'Начать': gt 'main'
---

# main
*pl 'Ты в главной локации.'
act 'Назад': gt 'start'
---
```

Локация начинается со строки `# имя` и заканчивается строкой `---`.
Комментарий — `!` до конца строки. Справочный список операторов — в приложении (меню → Справочник QSP).

## Сборка APK (GitHub Actions)

CI собирает APK на каждый пуш в ветку:

1. Откройте **Actions** → workflow **Build APK**;
2. Дождитесь зелёного прогона → внизу страницы **Artifacts**;
3. Скачайте `qsp-editor-debug-apk` → внутри `app-debug.apk`, установите на устройство
   (разрешите установку «неизвестных источников»).

Release-артефакт `qsp-editor-release-apk` появляется, если настроена подпись (см. ниже).

### Локальная сборка

Нужен Android Studio (или SDK + JDK 17):

```bash
gradle assembleDebug          # debug
gradle assembleRelease        # release (подписанный, если есть keystore.properties)
```

## Подпись release-сборки

В репозитории должны лежать 4 секрета (Settings → Secrets and variables → Actions):

| Секрет | Содержимое |
|---|---|
| `QSP_KEYSTORE_B64` | base64-строка файла keystore (`.p12`/`.jks`) |
| `QSP_KEYSTORE_PASSWORD` | пароль keystore |
| `QSP_KEY_ALIAS` | имя ключа (например `qsp-editor`) |
| `QSP_KEY_PASSWORD` | пароль ключа |

Быстрая установка через `gh` (файл и пароль уже сгенерированы — `release-keystore.p12` в корне репозитория, в Git не попадает):

```bash
gh secret set QSP_KEYSTORE_B64 < <(base64 -w0 release-keystore.p12)
gh secret set QSP_KEYSTORE_PASSWORD -b'<пароль из выданного файла>'
gh secret set QSP_KEY_ALIAS -b'qsp-editor'
gh secret set QSP_KEY_PASSWORD -b'<тот же пароль>'
```

Без секретов CI собирает release без подписи (debug-подпись).

## Технологии

Kotlin · Jetpack Compose (Material 3) · SAF · WebView + `WebViewAssetLoader` ·
официальный движок [QSPFoundation/qsp](https://github.com/QSPFoundation/qsp) (WASM) ·
конвертеры [QSPFoundation/converters](https://github.com/QSPFoundation/converters).

Лицензии движка и конвертеров лежат рядом с ними: `app/src/main/assets/qsp/LICENSE*`.

## Структура

```
app/src/main/java/com/qsp/editor/
├── qsp/            # ключевые слова и подсветка
├── file/           # чтение/запись через SAF
├── viewmodel/      # состояние редактора, undo/redo, шаблон
├── ui/components/  # поле кода с подсветкой
├── ui/screens/     # редактор, справочник, настройки, игра
└── ui/theme/       # тема и настройки (SharedPreferences)
app/src/main/assets/qsp/  # движок WASM, конвертер, игровая оболочка
```

## Планы

- Сохранение/загрузка состояния игры (save_game/load_save)
- Звук (`play`) и картинки (`view`)
- Автодополнение с приоритетом по контексту, поиск по всему проекту
- Release на Google Play / F-Droid
