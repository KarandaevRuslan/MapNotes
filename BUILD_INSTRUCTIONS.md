# Инструкция по сборке APK — MapNotes

## Требования

- **JDK 17–25** (протестировано на JDK 21 из Android Studio JBR; JDK 26
  несовместим с jlink текущей версии AGP).
  Если установлен только JDK 26, используйте JBR из Android Studio:
  
  ```bash
  export JAVA_HOME=/opt/android-studio/jbr
  export PATH=$JAVA_HOME/bin:$PATH
  ```

- **Android SDK** с установленными:
  
  - Android SDK Platform 36
  - Android SDK Build-Tools 36.0.0

- Переменная окружения `ANDROID_HOME` или файл `local.properties` с путём к SDK.

- **Интернет** во время первой сборки (Gradle тянет зависимости).

## Версии инструментов

| Инструмент         | Версия               |
| ------------------ | -------------------- |
| Kotlin             | 2.3.0                |
| AGP                | 8.13.0               |
| Gradle             | 9.1.0                |
| KSP                | 2.3.6                |
| Room               | 2.7.2                |
| Compose BOM        | 2024.06.00           |
| Navigation Compose | 2.7.7                |
| Lifecycle          | 2.8.3                |
| Coroutines         | 1.8.1                |
| osmdroid           | 6.1.20               |
| Retrofit           | 2.11.0               |
| Moshi              | 1.15.1 (codegen KSP) |
| OkHttp logging     | 4.12.0               |
| Coil               | 2.7.0                |
| Min SDK            | 26 (Android 8.0)     |
| Target SDK         | 36 (Android 16)      |

Версии; актуальные значения см. в
`app/build.gradle.kts` (корневой `plugins` и `dependencies`).

**Примечания:**

- Kotlin 2.3.0 / KSP 2.3.6 — bleeding edge (могут потребовать dev-репозиторий
  `maven("https://maven.pkg.jetbrains.space/kotlin/p/kotlin/dev")` в
  `settings.gradle.kts`). При проблемах с разрешением артефакта можно
  понизиться до ближайшей стабильной (Kotlin 2.2.x + KSP 2.2.x-1.0.x).
- Compose BOM `2024.06.00` намеренно зафиксирована — при сборке с Kotlin 2.3
  возможны предупреждения совместимости compose-compiler; для production
  рекомендуется подняться до актуальной BOM.
- Compose compiler plugin подключён через `id("org.jetbrains.kotlin.plugin.compose")`
  — в root `build.gradle.kts` и в `app/build.gradle.kts` (обязательно с
  Kotlin 2.0+).

## Установка зависимостей

### JDK

**Windows:**

1. Скачать JDK 17–25 с [Adoptium](https://adoptium.net/) (JDK 26
   несовместим с текущим AGP — см. раздел «Требования»).
2. Установить, отметив галочку «Set JAVA_HOME variable».
3. Проверить: `java -version`.

**Linux:**

```bash
# Arch / CachyOS
sudo pacman -S jdk17-openjdk

# Ubuntu / Debian
sudo apt install openjdk-17-jdk
```

**macOS:**

```bash
brew install openjdk@17
```

### Android SDK

**Windows (через Android Studio):**

1. Установить [Android Studio](https://developer.android.com/studio).
2. SDK Manager → SDK Platforms → Android 16 (API 36).
3. SDK Manager → SDK Tools → Android SDK Build-Tools 36.

**Linux / macOS (через sdkmanager):**

```bash
sdkmanager "platforms;android-36" "build-tools;36.0.0"
```

### Настройка пути к SDK

Файл `local.properties` в корне проекта:

```properties
# Linux / macOS
sdk.dir=/home/<user>/Android/Sdk

# Windows
# sdk.dir=C\:\\Users\\<user>\\AppData\\Local\\Android\\Sdk
```

## Получение ключа OpenWeatherMap

1. Зарегистрироваться на [openweathermap.org](https://openweathermap.org/users/sign_up).
2. Перейти в раздел [API keys](https://home.openweathermap.org/api_keys).
   На Free-плане для endpoint `data/2.5/weather` лимит — 60 вызовов/мин,
   явного месячного cap нет, но при злоупотреблении ключ блокируется.
3. Скопировать ключ и добавить в `local.properties`:

```properties
OWM_API_KEY=ваш_32_символьный_ключ
```

**Важно:** ключ активируется **до 2 часов** после регистрации. В течение
этого времени API может возвращать HTTP 401 — приложение покажет сообщение
«Ключ ещё не активирован».

`local.properties` **не коммитится** в репозиторий и **не кладётся** в
итоговый архив — каждый собирающий прописывает свой ключ.

Если ключ не задан (пустая строка), приложение продолжит работу без
вызова OpenWeatherMap: виджет погоды на всех экранах покажет сообщение
«Ключ OpenWeatherMap не задан в local.properties».

## Сборка debug APK

**Windows (cmd / PowerShell):**

```cmd
cd proj
gradlew.bat :app:assembleDebug
```

**Linux / macOS:**

```bash
cd proj
./gradlew :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Создание release-keystore

Release-сборку нужно подписать собственным ключом. Генерируется один раз и
хранится вне репозитория (например, в `~/.android/geonotes-release.jks`).

```bash
keytool -genkey -v \
  -keystore release.jks \
  -storetype PKCS12 \
  -alias geonotes \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

Команда интерактивно спросит пароль keystore, пароль ключа и Distinguished
Name (CN/OU/O/L/C) — эти значения попадают в сертификат подписанного APK
и будут видны любому, кто проверит подпись, так что указывайте осознанно.
Для non-interactive-сборки можно добавить `-dname "CN=GeoNotes, OU=Dev,
O=Personal, L=Krasnoyarsk, C=RU" -storepass ... -keypass ...`.

Параметры:

- `-storetype PKCS12` — современный формат хранилища, без этого флага на
  JDK 9+ keytool сохранит PKCS12, но будет ругаться «JKS … proprietary
  format».
- `-validity 10000` — срок действия ~27 лет. **Срок действия ключа должен
  покрывать весь предполагаемый срок жизни приложения в сторе** — заменить
  ключ в Google Play / RuStore после публикации нетривиально.
- Пароли keystore и key — надёжные, **не совпадающие**.

**Критически важно:**

- **Не коммитить** `release.jks` и пароли в репозиторий.
- Сделать **резервную копию** keystore (облачное хранилище с шифрованием,
  оффлайн-носитель). Потеря ключа = невозможность выпускать обновления
  приложения под тем же `applicationId`.
- В `.gitignore` добавить: `release.jks`, `*.jks`, `keystore.properties`.

## Подпись release APK

### Вариант A — signing config в `app/build.gradle.kts`

Рекомендуемый способ для CI и локальной сборки. Пароли и путь к keystore
читаются из `keystore.properties` (не коммитится) или из переменных окружения.

Файл `keystore.properties` в корне проекта:

```properties
storeFile=/home/<user>/.android/geonotes-release.jks
storePassword=<store_password>
keyAlias=geonotes
keyPassword=<key_password>
```

Фрагмент `app/build.gradle.kts`:

```kotlin
import java.util.Properties
import java.io.FileInputStream

val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) FileInputStream(f).use { load(it) }
}

android {
    signingConfigs {
        create("release") {
            storeFile = keystoreProps["storeFile"]?.let { file(it as String) }
            storePassword = keystoreProps["storePassword"] as String?
            keyAlias = keystoreProps["keyAlias"] as String?
            keyPassword = keystoreProps["keyPassword"] as String?
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
```

Сборка:

```bash
./gradlew :app:assembleRelease
```

Подписанный APK: `app/build/outputs/apk/release/app-release.apk`.

### Вариант B — ручная подпись через apksigner

Когда signingConfig настраивать не хочется (например, одноразовая сборка).
`zipalign` и `apksigner` лежат в `$ANDROID_HOME/build-tools/36.0.0/`:

```bash
# 1. Собрать неподписанный release APK
./gradlew :app:assembleRelease

cd app/build/outputs/apk/release
BT="$ANDROID_HOME/build-tools/36.0.0"

# 2. Выровнять (обязательно до подписи v2+).
$BT/zipalign -v 4 app-release-unsigned.apk app-release-aligned.apk

# 3. Подписать — для minSdk 26 v1-подпись не нужна.
$BT/apksigner sign \
  --ks ~/.android/geonotes-release.jks \
  --ks-key-alias geonotes \
  --v1-signing-enabled false \
  --v2-signing-enabled true \
  --v3-signing-enabled true \
  --out app-release.apk \
  app-release-aligned.apk

# 4. Проверить подпись.
$BT/apksigner verify --print-certs app-release.apk
```

## Сборка AAB для RuStore / Google Play

**Android App Bundle (AAB)** — формат для публикации в RuStore и Google Play.
Store сам пересобирает под конкретное устройство (density, ABI, язык).

```bash
./gradlew :app:bundleRelease
```

Готовый AAB: `app/build/outputs/bundle/release/app-release.aab`.

AAB подписывается той же `signingConfigs { release }` из `build.gradle.kts`,
что и APK. **Внимание:** для Google Play этот ключ становится **upload key**
— финальные APK для устройств Google пересобирает и подписывает своим
**app signing key** (Google Play App Signing обязателен с 2021). Подробнее
про upload key vs app signing key — в `SECURITY.md` §6.

Проверка перед загрузкой:

```bash
# bundletool — тестовая установка AAB на устройство
bundletool build-apks --bundle=app-release.aab --output=app.apks --mode=universal
bundletool install-apks --apks=app.apks
```

## Установка на устройство / эмулятор

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Задать локацию на эмуляторе

`LocationManager.getLastKnownLocation` на свежем AVD возвращает `null`.
Чтобы это исправить — задайте точку:

```bash
# Москва
adb emu geo fix 37.617 55.756

# Красноярск
adb emu geo fix 92.8932 56.0153
```

Порядок аргументов — `longitude latitude`.

## Очистка

```bash
./gradlew clean
```

## Диагностика

- `BUILD FAILED ... jlink` при JDK 26 — понизить JDK до 17–25, Android Gradle
  Plugin пока не совместим с `jlink` JDK 26.
- `401 Unauthorized` от OpenWeatherMap — подождать до 2 часов после регистрации.
- Серые квадраты вместо тайлов — проверьте интернет и значение
  `userAgentValue` в `GeoNotesApplication` (должно совпадать с `applicationId`).
- Пустая локация — задать через `adb emu geo fix` (см. выше).
- `Failed to read key ... from store`: неправильный пароль или путь к
  keystore — проверьте `keystore.properties`.
- `apksigner: ERROR: Signature verification failed` — APK был изменён после
  подписи (например, повторно прогнан через zipalign). Пересобрать.
- `Please use the Compose Compiler Gradle plugin` или `This version of the
  Compose Compiler requires Kotlin version ...` — убедиться, что подключён
  `id("org.jetbrains.kotlin.plugin.compose")` в root `build.gradle.kts` и
  в `app/build.gradle.kts` (обязательно с Kotlin 2.0+).
- `Could not find org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.0` — см.
  «Примечания» в начале документа (dev-репо или откат на Kotlin 2.2.x).
- Любая непредвиденная ошибка сборки — запустить с
  `./gradlew :app:assembleDebug --stacktrace --info` и приложить вывод.
