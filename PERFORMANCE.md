# Производительность: R8 и Baseline Profile

## R8 (ProGuard)

### Включение
В `app/build.gradle.kts` (release):
```kotlin
buildTypes {
    release {
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}
```

### Правила (`app/proguard-rules.pro`)
- Keep-правила для Room (`@Entity`, `@Dao`, `RoomDatabase`), Hilt (`@AndroidEntryPoint`, `@HiltViewModel`), Compose, корутин, Health Connect, WorkManager, DataStore, kxml2, моделей и enum.
- `-dontwarn` для конфликта kxml2/XmlResourceParser и Compose.
- Классы моделей (`com.healthmonitor.data.model.**`) сохраняются целиком (используются Room и сериализацией).

### Известные проблемы
- kxml2: `Unexpected reference to missing service implementation class in META-INF/services/org.xmlpull.v1.XmlPullParserFactory` — предупреждение, не ошибка. Решается `-dontwarn org.xmlpull.v1.**`.
- WorkManager on-demand: приложение реализует `Configuration.Provider`, поэтому `WorkManagerInitializer` удалён из манифеста.

## Baseline Profile

### Файл
`app/src/main/baseline-prof.txt` — ручной профиль для старта приложения.

### Формат
```
HSPL<class>**->**(**)**
```
- `H` — hot (горячий метод)
- `S` — startup (стартовый)
- `P` — post-startup (после старта)
- `L` — layout (композиция)

### Рекомендации
1. Заменить ручной профиль на сгенерированный через Macrobenchmark (`androidx.benchmark:benchmark-macro-junit4` + плагин `androidx.baselineprofile`).
2. Включить R8 full mode: `android.enableR8.fullMode=true` в `gradle.properties`.
3. Проверить размер release-APK после R8.

## Lint
Отключён `checkReleaseBuilds` для ускорения сборки:
```kotlin
lint {
    checkReleaseBuilds = false
    abortOnError = false
}
```