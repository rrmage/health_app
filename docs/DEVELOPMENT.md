# Разработка и сборка: Health Monitor

Практическое руководство для разработчика: требования, команды, эмулятор, тесты, типичные проблемы и как обновлять документацию.

## 1. Требования

- **JDK 17** (Gradle 8.13, Kotlin 1.9.20, compileOptions/kotlinOptions 17).
- **Android SDK**: `compileSdk = 36`, `buildToolsVersion = "36.1.0"`, `minSdk = 26`, `targetSdk = 34`.
- **Android SDK Platform 36** и platform-tools; путь к SDK в `local.properties`:
  ```properties
  sdk.dir=D\:\\AndroidSdk
  ```
- **Android Studio** (не обязательно) или только Gradle/ADB.
- Эмулятор AVD `health_pixel` (API 34, x86_64) для ручных проверок — не обязателен для сборки/тестов.

Пакеты и версии смотрят в `app/build.gradle.kts` и `gradle/libs.versions.toml` (если есть). Ключевые: Compose BOM `2023.10.01`, Room `2.6.1`, WorkManager `2.9.0`, Hilt `2.51.1`, Health Connect `1.1.0-alpha07`, kxml2 `2.3.0`.

## 2. Структура проекта

```
health_app/
├── app/
│   ├── src/main/java/com/healthmonitor/   # основной код (Android)
│   ├── src/main/res/                      # ресурсы, локали, XML-правила
│   ├── src/main/baseline-prof.txt         # ручной baseline profile
│   ├── src/test/java/com/healthmonitor/   # unit-тесты (JVM)
│   ├── src/androidTest/                   # instrumentation (если добавляете)
│   ├── proguard-rules.pro                 # R8/ProGuard правила
│   └── build.gradle.kts
├── gradlew.bat / gradlew                  # Gradle wrapper
├── IMPROVEMENT_PLAN.md                    # backlog и статус
├── PERFORMANCE.md                         # R8/baseline/размеры
├── RUNBOOK.md                             # окружение и отладка
└── docs/                                  # ARCHITECTURE, DEVELOPMENT, RELEASE
```

Веб-прототип в корне (`src/`, Vite/React) — отдельный эксперимент, на Android-сборку не влияет; по договорённости его не меняют в этой ветке.

## 3. Команды (Windows PowerShell)

Из корня проекта (`d:\workspace\HealthMonitor\health_app`):

```powershell
# Debug APK
.\gradlew.bat :app:assembleDebug --console=plain

# Release APK (R8 + shrink, без подписи по умолчанию)
.\gradlew.bat :app:assembleRelease --console=plain

# Все unit-тесты
.\gradlew.bat :app:testDebugUnitTest --console=plain

# Тесты с перезапуском (игнорировать up-to-date)
.\gradlew.bat :app:testDebugUnitTest --rerun --console=plain

# Установка debug на устройство/эмулятор
.\gradlew.bat :app:installDebug --console=plain

# Очистка выходов
.\gradlew.bat clean --console=plain
```

Для macOS/Linux замените `.\gradlew.bat` на `./gradlew`.

Полезные флаги:
- `--console=plain` — читаемый лог без ANSI.
- `--stacktrace` / `--info` — диагностика падений (осторожно с объёмом лога).
- `--offline` — если сеть недоступна и зависимости уже в кэше; новые артефакты не скачаются.
- `--continue` — продолжить после упавших задач (для диагностики).

Полный набор проверок перед коммитом:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --console=plain
```

## 4. Эмулятор и установка

На текущей машине (Intel Iris) эмулятор должен запускаться с программной отрисовкой; `-gpu host` может вызвать зависание System UI.

```powershell
# остановить старый эмулятор
d:\AndroidSdk\platform-tools\adb.exe -s emulator-5554 emu kill
Get-Process -Name emulator -ErrorAction SilentlyContinue | Stop-Process -Force

# запуск с software GPU
Start-Process "d:\AndroidSdk\emulator\emulator.exe" `
  -ArgumentList "-avd", "health_pixel", "-no-snapshot", "-gpu", "swiftshader_indirect" `
  -WindowStyle Hidden

# ожидание и проверка готовности
d:\AndroidSdk\platform-tools\adb.exe wait-for-device
d:\AndroidSdk\platform-tools\adb.exe shell getprop sys.boot_completed   # ожидается 1
```

Установка/запуск:

```powershell
cd d:\workspace\HealthMonitor\health_app
.\gradlew.bat :app:installDebug --console=plain
d:\AndroidSdk\platform-tools\adb.exe shell am start -n "com.healthmonitor/.MainActivity"
```

Проверка крашей:

```powershell
d:\AndroidSdk\platform-tools\adb.exe logcat -d -t 200 *:E | Select-String -Pattern "AndroidRuntime|FATAL|ANR"
```

Deep-link (используется виджетом):

```powershell
d:\AndroidSdk\platform-tools\adb.exe shell am start -n "com.healthmonitor/.MainActivity" --es start_route add_blood_sugar
```

Подробности по окружению и ADB — в [RUNBOOK.md](../RUNBOOK.md).

## 5. Тесты

- Framework: JUnit 4; моки — Mockito-Kotlin; корутины — `kotlinx-coroutines-test`; Robolectric в проекте нет.
- Текущий результат: **144 теста в 18 наборах, 0 failures/errors/skipped** (`:app:testDebugUnitTest`).
- Тесты без Android-контекста там, где возможно; для классов, которым нужен `Context`, используются моки `Context`/`SharedPreferences`/`Editor` (например, `AppLockPreferencesHashTest`, `AutoBackupPreferencesTest`).
- `mockito-kotlin 5.1.0`: `anyBoolean()/anyInt()/anyLong()/anyString()` — не top-level-функции; `Editor.apply()` возвращает `Unit`, не проверяйте возвращаемое значение.
- Композиционные функции статусов вынесены в `MetricStatusRules`, поэтому их можно тестировать без Compose.

Добавление теста:
1. Создайте файл в `app/src/test/java/com/healthmonitor/...` рядом с тестируемым слоем.
2. Используйте JUnit 4 (`org.junit.Test`, `Assert`) или `kotlin.test`, если это удобнее.
3. Для корутин — `runTest` + `StandardTestDispatcher`/курент `Dispatchers.setMain` в `@Before` и `resetMain` в `@After`.
4. Запустите `:app:testDebugUnitTest`; проверьте `app/build/test-results/testDebugUnitTest/*.xml` (failures/errors = 0).

Что сейчас **не** покрыто: UI/instrumentation-тесты, snapshot-тесты миграций Room (нужен `room-testing`/Robolectric), R8/full mode, генерация baseline-профиля.

## 6. Типичные проблемы

### Эмулятор зависает / чёрный экран
Запускайте с `-gpu swiftshader_indirect` (и `-no-snapshot-load`, если нужен чистый старт). На 4 ядрах возможен ANR `system`/приложения — запускайте эмулятор с 2 ядрами.

### Ошибки Gradle «Unable to delete directory ... after 10 attempts»
Обычно следствие параллельных сборок/зависшего daemon или файлового лока. Последовательно:
1. Убедитесь, что не запущено две сборки (`Get-Process java,javaw`).
2. `.\gradlew.bat --stop`, затем повторите сборку.
3. При необходимости удалите конкретный `app/build/intermediates/...` каталог или выполните `clean`.

### R8: «Missing class ...» во время release-сборки
Если два Gradle-процесса одновременно писали в `app/build`, промежуточные результаты могут быть испорчены: R8 видит неполный classpath. Лечение: остановить все сборки, `clean`, затем одна release-сборка. Если класс реально исчез — проверьте `app/build/outputs/mapping/release/missing_rules.txt` и правила keep в `proguard-rules.pro` (Room, Hilt, модели, enum, WorkManager).

### Новые артефакты Compose недоступны
Сеть/Maven ограничена; Compose BOM закреплён на `2023.10.01`. Не поднимайте BOM «на всякий случай»: новые material3-версии могут не скачаться. PullToRefreshBox/новые API не используются.

### Lint
`checkReleaseBuilds = false` и `abortOnError = false` в `app/build.gradle.kts` — чтобы release-сборка не падала на предупреждениях lint. Отдельные lint-проверки можно запустить вручную, если нужен полный отчёт.

### Миграции Room
Миграции регистрируются в `DatabaseModule`/`AppDatabase`. Тестов снапшота схемы нет: для `room-testing`/Robolectric нужны зависимости и (возможно) сеть для артефактов. Ручная проверка миграции на реальных данных выполнялась (v15→v16).

### Baseline profile
`app/src/main/baseline-prof.txt` ручной. Полноценная генерация — через Macrobenchmark/`androidx.baselineprofile` (отдельный модуль/зависимости); см. [PERFORMANCE.md](../PERFORMANCE.md) и [RELEASE.md](RELEASE.md).

### 0-byte APK / «не собрано»
Если процесс сборки был убит (таймаут/закрытие терминала), APK может остаться 0 байт. Пересоберите задачу (или `clean` + сборка); проверяйте `Length` и `LastWriteTime`.

## 7. Производительность и релизные артефакты

- Release (R8 + shrink) после clean: ~8.47 МБ (`app-release-unsigned.apk`), сборка ~13 мин на 4 ядрах в основном из-за R8.
- Debug: ~21.3 МБ (`app-debug.apk`).
- R8 full mode не включён; `-android.enableR8.fullMode=true` — опциональная экспериментальная настройка.
- Подробности: [PERFORMANCE.md](../PERFORMANCE.md), [RELEASE.md](RELEASE.md).

## 8. Как обновлять документацию

- `README.md` — обзор, возможности, стек, архитектура (кратко), сборка, тесты, разрешения, план.
- `docs/ARCHITECTURE.md` — слои, сущности/DAO, миграции, фон, Health Connect, экспорт, безопасность, виджет, локализация, тесты.
- `docs/DEVELOPMENT.md` — этот файл: окружение, команды, эмулятор, тесты, troubleshooting.
- `docs/RELEASE.md` — версии, подпись, артефакты, чексуммы, публикация.
- `IMPROVEMENT_PLAN.md` — бэклог и статус (обновляйте после серии изменений).
- `PERFORMANCE.md` — R8/baseline/размеры; `RUNBOOK.md` — конкретные пути/команды окружения.

Правила: не добавляйте эмодзи в новые документы (кроме устаревшего контента); указывайте фактические версии/пути; после изменения кода обновляйте статус/тесты, если это меняет поведение или команду.