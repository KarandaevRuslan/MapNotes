# Средства обеспечения безопасности — Map Notes

## 1. Разрешения и принцип минимальных прав

### Запрошенные разрешения

`app/src/main/AndroidManifest.xml`:

| Разрешение                                  | Зачем                                                                                                                                                                                                 | Когда запрашивается               |
| ------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------- |
| `INTERNET`                                  | HTTPS-запросы в OpenWeatherMap, загрузка тайлов OSM.                                                                                                                                                  | На старте (install-time).         |
| `ACCESS_NETWORK_STATE`                      | Проверка наличия интернета перед запросом погоды (graceful-поведение в офлайне).                                                                                                                      | Install-time.                     |
| `ACCESS_FINE_LOCATION`                      | FAB «моё местоположение» на карте — центрировать карту на пользователе.                                                                                                                               | **Runtime**, только при тапе FAB. |
| `ACCESS_COARSE_LOCATION`                    | Fallback, если устройство не даёт FINE.                                                                                                                                                               | Runtime, вместе с FINE.           |
| `WRITE_EXTERNAL_STORAGE` (maxSdkVersion=28) | Кэш тайлов osmdroid на старых API. На Android 10+ (API 29+) **не запрашивается** (ограничено через `maxSdkVersion="28"`); osmdroid пишет кэш во внутреннее хранилище приложения, разрешение не нужно. | Install-time на API ≤ 28.         |

**Принцип минимальных прав:**

- Не запрашиваются `READ_PHONE_STATE`, `CAMERA`, `RECORD_AUDIO`,
  `READ_CONTACTS`, фоновая локация (`ACCESS_BACKGROUND_LOCATION`),
  `POST_NOTIFICATIONS`, рекламный ID — они не нужны и увеличили бы
  поверхность атаки и отказов модерации.
- `ACCESS_FINE_LOCATION` запрашивается **только по явному действию
  пользователя** (FAB), а не на старте — это важно для Data Safety в
  Google Play и модерации RuStore.
- Если пользователь отказал — приложение работает без поиска моей геолокации,
  показывает объяснение почему FAB не работает.

### `allowBackup="false"`

```xml
<application android:allowBackup="false" ...>
```

Отключён автоматический бэкап Android Auto Backup. Причины:

- База Room (заметки) и кэш osmdroid могут быть чувствительны в
  корпоративной среде или содержать приватные данные пользователя.
- Предотвращает утечку заметок через `adb backup` / Google Drive Backup.
- Для Pro-версии с синком — синхронизация будет на уровне приложения, не
  через системный бэкап.

## 2. Сетевая безопасность

### HTTPS везде

- **OpenWeatherMap**: `https://api.openweathermap.org/...` (см. блок
  `BASE_URL` и `OkHttpClient.Builder` в `network/RetrofitClient.kt`).
  HTTP-запросы запрещены самим API-провайдером.
- **Тайлы osmdroid**: дефолтный `TileSourceFactory.MAPNIK` c URL
  `https://tile.openstreetmap.org/` (osmdroid 6.1.x). Для надёжности
  рекомендуется явно задать `config.tileSource = TileSourceFactory.MAPNIK`
  в `mapnotesApplication.initOsmdroid()`, чтобы обновление библиотеки не
  сменило источник незаметно.

### Таймауты OkHttp

В `RetrofitClient.kt` выставлены:

- `connectTimeout = 10 с`
- `readTimeout = 10 с`
- `writeTimeout = 10 с`

Защищает от «зависаний» на медленной или атакующей сети, от amplification-атак
через медленный ответ.

### Логирование и утечка ключа

```kotlin
if (BuildConfig.DEBUG) {
    addInterceptor(HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    })
}
```

В **release**-сборке `HttpLoggingInterceptor` не регистрируется — в logcat
production из сетевого слоя не попадает ничего.

В **debug**-сборке уровень `BASIC` логирует метод, URL и код ответа.
**URL содержит query-параметр `?appid=<OWM_API_KEY>` — ключ виден в logcat**.
Debug-логи нельзя передавать наружу (скриншоты Android Studio, отправка в чат
разработки, публичные отчёты об ошибках). Перед публичной демонстрацией
debug-сборки рекомендуется:

- либо временно понизить уровень до `Level.NONE`,
- либо добавить редактирующий `Interceptor`, который заменяет значение
  `appid=` в URL на `***` перед логированием.

### Рекомендация: `network_security_config.xml`

Добавить `res/xml/network_security_config.xml` и подключить в манифесте:

```xml
<application android:networkSecurityConfig="@xml/network_security_config" ...>
```

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
</network-security-config>
```

Что даёт:

- **Запрет cleartext HTTP** — случайный `http://` в коде или redirect не
  сработает, защищает от MITM. Замечание: для `targetSdk = 28+` запрет
  cleartext уже является дефолтом; явная конфигурация — страховка от
  перекрытия этого дефолта сторонней библиотекой или случайным изменением
  манифеста.

- Опционально — **certificate pinning** для `api.openweathermap.org`:
  
  ```xml
  <domain-config>
      <domain includeSubdomains="true">api.openweathermap.org</domain>
      <pin-set expiration="2026-12-31">
          <pin digest="SHA-256">BASE64_OF_OWM_PUBLIC_KEY_HASH</pin>
          <pin digest="SHA-256">BASE64_OF_BACKUP_PIN</pin>
      </pin-set>
  </domain-config>
  ```
  
  Как получить пин:
  
  1. Команда `openssl`:
     
     ```bash
     echo | openssl s_client -servername api.openweathermap.org \
       -connect api.openweathermap.org:443 2>/dev/null \
       | openssl x509 -pubkey -noout \
       | openssl pkey -pubin -outform der \
       | openssl dgst -sha256 -binary | base64
     ```
  
  2. Альтернатива «через logcat»: прописать в OkHttp `CertificatePinner`
     с заведомо неверным значением пина, запустить debug-сборку — OkHttp
     выведет в logcat ожидаемый pin, скопировать его в xml.
  
  Обязательно добавить backup-pin и плановую смену перед истечением.

## 3. Работа с секретами

### OpenWeatherMap API-ключ

- Хранится в `local.properties` (вне VCS), поле `OWM_API_KEY`.
- Пробрасывается в код через `BuildConfig.OWM_API_KEY` — см. блок
  `val owmApiKey` и `buildConfigField("String", "OWM_API_KEY", ...)` в
  `app/build.gradle.kts`.
- **Не коммитится** в репозиторий (проверяется `.gitignore`).
- **Не кладётся** в итоговый архив PR5 — собирающий использует свой ключ.
- В `README` приложения описано, как получить собственный ключ, чтобы
  снизить риск утечки одного общего.

Примечание: OWM-ключ не является критическим секретом (Free-план, ротация
простая), но хардкодить его — антипаттерн: ключ вытащат декомпиляцией и
заббаннят аккаунт за перерасход квоты.

### Release keystore

- Хранится **вне репозитория** (рекомендация: `~/.android/mapnotes-release.jks`).
- Пароли — в `keystore.properties`, также вне VCS. Полный пример содержимого —
  в `BUILD_INSTRUCTIONS.md`, раздел «Подпись release APK → Вариант A».
- Рекомендуется положить в репозиторий `keystore.properties.example` —
  шаблон с заглушечными значениями и комментариями, чтобы собирающий знал
  набор ожидаемых ключей.
- `.gitignore`: `release.jks`, `keystore.properties`, `*.jks`.
- Резервная копия keystore — в **зашифрованном** облачном хранилище + на
  отдельном оффлайн-носителе.

### API-ключи рекламных сетей и биллинга

Для будущих версий (Яндекс.Реклама, AdMob):

- `YANDEX_ADS_APP_ID`, `ADMOB_APP_ID` — через `local.properties` →
  `BuildConfig.*`.
- Никогда не хранить в `strings.xml` (виден через apktool).
- Разные ключи на debug и release (флейворы).

## 4. Локальное хранилище

### Room SQLite

- Путь: `/data/data/com.mapnotes/databases/geo_notes.db` — **internal
  storage** приложения. На устройстве без root-прав доступно **только
  процессу com.mapnotes**.
- Не экспортируется через FileProvider, не лежит в `/sdcard/`.

### osmdroid-кэш

- Путь: `filesDir/osmdroid/tiles/` (`/data/data/com.mapnotes/files/osmdroid/tiles/`) —
  internal storage. См. `mapnotesApplication.initOsmdroid()`.
- Исходный выбор — `filesDir` вместо `cacheDir`, т.к. cache может быть очищен
  ОС при нехватке места, что заставляет бить по публичным OSM-тайл-серверам
  и нарушает их политику.

### Защита экрана от скриншотов (план для Pro)

Для экранов с чувствительными заметками установить `FLAG_SECURE`:

```kotlin
window.setFlags(
    WindowManager.LayoutParams.FLAG_SECURE,
    WindowManager.LayoutParams.FLAG_SECURE
)
```

Предотвращает попадание содержимого заметки в скриншоты, screen recording
и в recent-apps-preview. В MVP (free-тариф) не включается, потому что
большинство сценариев — публичные места без необходимости скрывать экран.

### Рекомендация для Pro-версии — SQLCipher

Если в заметках будут чувствительные данные (полевые отчёты, персональные
места), следует обёрнуть Room через [SQLCipher](https://github.com/sqlcipher/android-database-sqlcipher):

```kotlin
val factory = SupportFactory(SQLiteDatabase.getBytes(passphrase))
Room.databaseBuilder(...)
    .openHelperFactory(factory)
    .build()
```

Ключ шифрования — в Android Keystore (`KeyGenParameterSpec.Builder(...,
PURPOSES_ENCRYPT_DECRYPT)`), а не в коде.

## 5. Обфускация и минификация

### Текущее состояние (`app/build.gradle.kts`)

```kotlin
release {
    isMinifyEnabled = false
    proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
    )
}
```

**Комментарий в коде:** учебный проект — release-сборка не дистрибутируется,
поэтому minify и подпись намеренно отключены.

### План (до первой публикации в сторах)

```kotlin
release {
    signingConfig = signingConfigs.getByName("release")
    isMinifyEnabled = true
    isShrinkResources = true
    proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
    )
}
```

Что даёт:

- **`isMinifyEnabled = true`** — R8 переименовывает классы/методы, удаляет
  мёртвый код. Затрудняет reverse engineering, снижает размер APK/AAB.
- **`isShrinkResources = true`** — R8 выкидывает неиспользуемые ресурсы
  (drawable, layouts).

### Правила R8

Файл `app/proguard-rules.pro` **включён в PR5** и содержит актуальные
правила для зависимостей проекта:

```proguard
# Room — сохранить @Entity, @Dao, сгенерированные *_Impl
-keep class androidx.room.** { *; }
-keep @androidx.room.Entity class * { *; }
-keep class * extends androidx.room.RoomDatabase { <init>(...); }
-keepclassmembers class ** { @androidx.room.* <methods>; }

# Moshi (codegen через KSP) — актуальные правила из
# https://github.com/square/moshi#r8--proguard
-keepattributes Signature
-keepattributes *Annotation*
-keepclassmembers class kotlin.Metadata { public <methods>; }
-keep,allowobfuscation,allowshrinking @interface com.squareup.moshi.JsonClass
-keep @com.squareup.moshi.JsonClass class * { *; }
-keepclassmembers @com.squareup.moshi.JsonClass class * {
    @com.squareup.moshi.Json <fields>;
}
-if @com.squareup.moshi.JsonClass class *
-keep class <1>JsonAdapter { <init>(...); <fields>; }

# Retrofit — сохранить методы сервис-интерфейсов с @http.*-аннотациями,
# иначе R8 удалит аннотации и Retrofit не сможет построить запросы.
-keepattributes Exceptions
-keepattributes RuntimeVisibleAnnotations
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keepclasseswithmembers,includedescriptorclasses class * {
    @retrofit2.http.* <methods>;
}
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# osmdroid — работает через рефлексию в нескольких местах
-keep class org.osmdroid.** { *; }

# Kotlin Coroutines
-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }

# Compose — AGP обычно подтягивает сам
-dontwarn androidx.compose.**
```

Правила для Moshi взяты из официального README
([square/moshi — R8 / ProGuard](https://github.com/square/moshi#r8--proguard))
и корректно удерживают поля data-классов с `@JsonClass`, а также парные
`*JsonAdapter` из codegen KSP.

**Предупреждение:** после включения R8 **обязательно протестировать**
release-сборку — декодинг Moshi, запуск Room, инициализация osmdroid могут
упасть, если правило пропущено. Проверять через `assembleRelease` +
`installRelease`.

## 6. Подпись приложения

### Debug vs release

- **Debug APK** подписывается автоматически дефолтным debug-keystore из
  `~/.android/debug.keystore` — это делает Gradle при `assembleDebug` без
  ручной настройки.
- **Release APK сейчас не подписан** (учебный проект, `signingConfig` не
  настроен). План PR5 — добавить `signingConfigs.release` и собственный
  keystore, см. `BUILD_INSTRUCTIONS.md` раздел «Создание release-keystore».

### Базовая защита — APK Signature Scheme v2/v3

- Любой APK, устанавливаемый на Android, **должен быть подписан**
  (`apksigner sign ...`). Без подписи `pm install` откажет.
- Подпись привязывает APK к ключу разработчика — модифицированный APK не
  установится поверх официального (несовпадение подписи).
- Используется **APK Signature Scheme v2/v3** (включается автоматически
  при `apksigner sign` на современных build-tools). Защищает от модификации
  содержимого ZIP после подписи.
- Для `minSdk = 26` v1-подпись (JAR signing) не нужна — современные
  устройства её не проверяют. В команду `apksigner sign` стоит добавить
  `--v1-signing-enabled false`, чтобы уменьшить размер APK.

### Google Play App Signing и RuStore Upload Key

При публикации в Google Play и RuStore рекомендуется **разделение ключей**:

- **Upload key** — хранится у разработчика, им подписывается AAB при
  загрузке в store.
- **App signing key** — хранится в стороне (Google Play App Signing или
  RuStore аналог), именно им подписываются APK для конечного пользователя.

Преимущества:

- Если upload key утерян — восстанавливаем через поддержку стора, не теряя
  приложение.
- App signing key не покидает инфраструктуру стора — сложнее украсть.

## 7. Защита целостности и прочие меры

### Соответствие политикам тайлов OSM

В `mapnotesApplication.initOsmdroid()`:

```kotlin
config.userAgentValue = packageName
```

Тайл-серверы OSM банят клиенты с дефолтным `User-Agent` (политика
[tile.openstreetmap.org/usage-policy](https://operations.osmfoundation.org/policies/tiles/)).
`userAgentValue = "com.mapnotes"` — идентификация приложения, что
предотвращает групповую блокировку и позволяет OSM связываться с
разработчиком в случае злоупотреблений.

Для строгого соответствия OSM tile usage policy рекомендуется включить в
`userAgentValue` ещё и версию:

```kotlin
config.userAgentValue = "$packageName/${BuildConfig.VERSION_NAME}"
```

Это позволяет OSM отличать старые релизы с багами от актуальных.

### Обработка ошибок без утечек

- В приложении используется `Result<T>` (корутины) вместо необработанных
  исключений.
- В UI показываются **человекочитаемые сообщения** («Нет интернета»,
  «Ключ OpenWeatherMap не задан»), а не stack trace.
- Stack trace попадает только в `Log.e(...)` (в DEBUG) и в crash-репортер
  (AppMetrica / Crashlytics в release) — пользователь не видит внутреннюю
  структуру.

### Рекомендация: Play Integrity / RuStore Integrity API

Для защиты от модифицированных APK и эмуляторов в Pro-версии:

- **Play Integrity API** (Google Play) — проверяет, что APK оригинальный,
  устройство сертифицировано, приложение поставлено из Play. Фронт делает
  запрос → бэкенд валидирует аттестацию.
- **RuStore Integrity API** — аналог для RuStore.

Критично для любых платных функций, защиты ML-моделей или серверных вызовов —
но избыточно для MVP бесплатной части.

### Отключение отладки в release

Для release-buildType AGP автоматически выставляет `debuggable="false"` в
Merged Manifest — это стандартное поведение Android Gradle Plugin, не
зависящее от `isMinifyEnabled`. Явный `manifestPlaceholders["debuggable"]`
избыточен, но не вреден — может использоваться как fail-fast в CI.

## Сводка

| Уровень   | Мера                                                                        | Реализовано                                   |
| --------- | --------------------------------------------------------------------------- | --------------------------------------------- |
| Manifest  | Минимальные разрешения, runtime-запрос локации                              | да                                            |
| Manifest  | `allowBackup="false"`                                                       | да                                            |
| Network   | HTTPS + таймауты + логирование только в DEBUG                               | да                                            |
| Network   | `network_security_config.xml` + pinning                                     | план PR5                                      |
| Секреты   | `OWM_API_KEY` через `local.properties` → BuildConfig                        | да                                            |
| Секреты   | Release keystore вне VCS, `keystore.properties.example`                     | план PR5                                      |
| Storage   | Room и кэш osmdroid в internal storage                                      | да                                            |
| Storage   | SQLCipher для Pro                                                           | план v1.2+                                    |
| R8        | `isMinifyEnabled = true`, `isShrinkResources = true` + `proguard-rules.pro` | правила в PR5, флаг включается при публикации |
| Подпись   | Debug APK — авто; Release — собственный keystore (v2/v3)                    | debug — да, release — план PR5                |
| Подпись   | Play App Signing / RuStore upload key                                       | при публикации                                |
| Integrity | OSM userAgent, обработка ошибок без утечек                                  | да                                            |
| Integrity | Play / RuStore Integrity API                                                | план v1.2+                                    |
