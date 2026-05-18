# Map Notes

## Исходный код

Структура проекта:

- `app/` — модуль приложения (Kotlin, Jetpack Compose).
- `gradle/`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties` — конфигурация Gradle.
- `gradlew`, `gradlew.bat` — Gradle Wrapper.

`local.properties` и `app/build/` **не включены** в архив — собирающий прописывает
свой путь к Android SDK (см. `BUILD_INSTRUCTIONS.md`).

## Быстрый старт

**Требования:** JDK 17–25 (JDK 26 несовместим с текущим AGP — см.
`BUILD_INSTRUCTIONS.md`), Android SDK Platform 36 + Build-Tools 36.0.0.

1. Создать в корне proj файл `local.properties`:
   
   ```properties
   sdk.dir=/home/<user>/Android/Sdk
   ```

2. Собрать и установить debug APK:
   
   ```bash
   ./gradlew :app:assembleDebug
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

Подробнее (release-подпись, AAB, диагностика) — в `BUILD_INSTRUCTIONS.md`.

Release-сборка с подписью и AAB — в `BUILD_INSTRUCTIONS.md` (разделы «Подпись
release APK/AAB» и «Сборка AAB»).

## Внешние ресурсы

- [RuStore Console](https://console.rustore.ru/) — основной канал публикации
  ([документация разработчика](https://www.rustore.ru/help/developers/)).
- [Google Play Console](https://play.google.com/console) — международный канал.
- [osmdroid](https://github.com/osmdroid/osmdroid) — OpenStreetMap-клиент.

## Версия приложения

`applicationId = com.geonotes`, `versionName = 1.0.0`, `versionCode = 1`,
`minSdk = 26`, `targetSdk = 36`.
