# OneWhoCares — Health Monitor 🩺

**OneWhoCares (Health Monitor)** — Android-приложение для ведения дневника здоровья: артериальное давление, уровень сахара в крови, мочевая кислота, вес и ИМТ, температура тела, насыщение крови кислородом (SpO₂), холестерин, а также учёт лекарств с расписанием приёма, остатками и напоминаниями, трекер менструального цикла с прогнозом.

Приложение полностью работает офлайн: все данные хранятся локально в базе Room, не отправляются на серверы и могут быть выгружены в XML, CSV или PDF.

---

## ✨ Возможности

### 📊 Показатели здоровья
- **Артериальное давление** — систолическое, диастолическое, пульс, заметки, быстрые шаблоны значений, история с фильтром по дате и графиком.
- **Сахар в крови** — уровень в ммоль/л, тип замера (`fasting`, `before_meal`, `after_meal`, `random`), хлебные единицы, заметки о еде и лекарствах, история и график.
- **Мочевая кислота** — значения, заметки, история и график.
- **Вес и ИМТ** — вес, рост, автоматический расчёт ИМТ, целевой диапазон по ИМТ на графике, история измерений.
- **Температура тела** — значения в °C, заметки, график с коридором нормы 36.0–37.3 °C, история и удаление записей.
- **SpO₂** — насыщение крови кислородом (%), опциональный пульс, график с нормой 95–100%, история.
- **Холестерин** — общий холестерин и липидная панель (LDL, HDL, триглицериды) в ммоль/л, график, история.
- **Трекер цикла** — календарь цикла, отметки начала/окончания, длительность, прогноз следующего цикла, окна фертильности и овуляции, список записей с редактированием.
- **Главный экран** — сетка быстрых плиток с последними показателями всех метрик, индикаторами нормы и переходом к нужному разделу.
- **Экран «Сегодня»** — сводка приёмов лекарств и запланированных измерений на текущий день.

### 💊 Лекарства и напоминания
- Учёт лекарств: название, дозировка, количество приёмов в день, остаток на складе, минимальный порог, дата покупки и интервал пополнения.
- Гибкие расписания приёма: **ежедневно**, **по дням недели**, **через день**, **курсом** с заданной длительностью.
- История приёмов с отметками о выполнении.
- Уведомления о приёмах с действиями **«Принял»** и **«Отложить»**.
- Напоминания о низком остатке и необходимости покупки.
- Напоминания об измерении давления и сахара с несколькими временами в день.
- Восстановление всех будильников после перезагрузки устройства, смены времени или часового пояса (`BootReceiver`).
- Уникальные ID будильников для каждого лекарства, слота приёма и времени измерения; fallback на неточные будильники при отсутствии разрешения на точные.

### 🔄 Экспорт, импорт и отчёты
- **Полный экспорт/импорт XML** всех данных: давление, сахар, лекарства, приёмы, мочевая кислота, вес, температура, SpO₂, холестерин, расписания лекарств (формат v1.2).
- Валидация импортируемых значений, нормализация дней недели, поддержка старых файлов версий 1.0/1.1 без новых полей.
- **Дедупликация** записей при импорте — существующие данные не дублируются.
- **CSV-отчёт** для таблиц и врача (включая новые метрики).
- **PDF-отчёт** с разделами по давлению, сахару, мочевой кислоте, лекарствам, весу/ИМТ, температуре, SpO₂ и холестерину; отправка через `FileProvider`.
- **Ежедневный автобэкап XML** через WorkManager и Storage Access Framework (SAF) с ротацией последних 7 копий.

### ❤️ Health Connect
- Экспорт и импорт измерений давления, сахара и веса через **Health Connect**.
- Запрос разрешений чтения/записи через `PermissionController`.
- Rationale-экран (`HealthConnectRationaleActivity`) для Android 13 и Android 14+.
- Импорт из Health Connect проходит через дедупликацию.
- Примечание: Health Connect не хранит пульс в записи давления и не сохраняет пользовательские заметки — при импорте эти поля будут пустыми/нулевыми.

### 🔐 Безопасность и приватность
- Блокировка входа по **PIN-коду** (4 цифры) с автоблокировкой при уходе в фон.
- Хранение PIN через **PBKDF2-HMAC-SHA256** (120 000 итераций, случайная соль) и сравнение за постоянное время; прозрачная миграция старых SHA-256 хешей.
- Разблокировка по **биометрии** (`BiometricPrompt`, Android 9+).
- Исключение локальной БД и security/backup-настроек из облачного бэкапа и переноса между устройствами (`backup_rules.xml`, `data_extraction_rules.xml`).
- Нет сетевых запросов и облачной синхронизации — данные остаются на устройстве.

### 🎨 Интерфейс и локализация
- Material 3 / Jetpack Compose, тёплая матовая палитра OneWhoCares (молочно-бумажный фон #F6F3EE, графитово-сланцевый primary #3F4649, оливково-серый secondaryContainer #E5E6DF, текст #2A2D2E), светлая/тёмная/системная тема, выбор фонового градиента.
- Светлая, тёмная или системная тема, выбор фонового градиента.
- Локализация на **5 языках**: English, Русский, Українська, 한국어, 中文.
- Выбор звука уведомлений.
- **Виджет на рабочий стол**: последние давление, сахар и вес, быстрые кнопки добавления замера с deep-link в приложение (работает и на холодном, и на тёплом старте).

---

## 📸 Скриншоты

| Главный экран | Трекер цикла |
|:---:|:---:|
| ![Home](docs/screenshots/01_home.png) | ![Cycle Tracker](docs/screenshots/02_cycle_tracker.png) |

| Сегодня | Настройки |
|:---:|:---:|
| ![Today](docs/screenshots/03_today.png) | ![Settings](docs/screenshots/04_settings.png) |

| Давление | Лекарства |
|:---:|:---:|
| ![Blood Pressure](docs/screenshots/05_blood_pressure.png) | ![Medications](docs/screenshots/06_medications.png) |

| Вес и ИМТ | Аналитика |
|:---:|:---:|
| ![Weight](docs/screenshots/07_weight.png) | ![Analytics](docs/screenshots/08_analytics.png) |

---

## 🛠 Технологический стек

| Слой | Технологии |
|------|------------|
| Язык | Kotlin 1.9.20 |
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Архитектура | MVVM, StateFlow, Hilt DI |
| Хранилище | Room 2.6.1 (SQLite), схема v16, 11 миграций v5→16 |
| Фон | WorkManager 2.9, AlarmManager, BroadcastReceiver |
| Health Connect | `androidx.health.connect:connect-client:1.1.0-alpha07` |
| Криптография | PBKDF2-HMAC-SHA256 (`javax.crypto`) |
| XML | KXmlSerializer / KXmlParser (`kxml2`) |
| Тесты | JUnit 4, Mockito-Kotlin, kotlinx-coroutines-test |
| Сборка | Android Gradle Plugin 8.13.2, KSP |

**Параметры сборки:** `minSdk = 26`, `targetSdk = 34`, `compileSdk = 36`, JDK 17.

---

## 🏗 Архитектура и структура проекта

```
app/src/main/java/com/healthmonitor/
├── HealthMonitorApp.kt          # Application, инициализация WorkManager
├── MainActivity.kt              # Точка входа, тема, PIN-блокировка, deep-link
├── HealthConnectRationaleActivity.kt
├── data/
│   ├── model/                   # Room-сущности: BP, сахар, мочевая кислота, вес, температура, SpO₂, холестерин, лекарства, приёмы, настройки
│   ├── local/                   # AppDatabase, DAO, миграции
│   ├── repository/              # HealthRepository / DefaultHealthRepository
│   ├── export/                  # XML-экспорт/импорт, дедупликация, CSV/PDF-отчёты
│   └── healthconnect/           # HealthConnectManager: маппинг, чтение/запись
├── di/                          # Hilt-модули (Room, репозиторий)
├── security/                    # AppLockPreferences (PIN, биометрия)
├── worker/                      # AlarmScheduler, AlarmReceiver, BootReceiver, ReminderWorker, AutoBackupWorker
├── widget/                      # HealthSummaryWidgetProvider
├── ui/
│   ├── navigation/              # AppNavGraph
│   ├── screens/                 # Экраны и ViewModel для всех разделов
│   ├── theme/                   # Цвета, типографика, темы, фоны
│   └── utils/                   # Валидаторы
└── res/
    ├── values/                  # Строки EN
    ├── values-ru|uk|ko|zh/      # Локализации
    └── xml/                     # Backup rules, FileProvider, виджет
```

Поток данных: `Compose Screen → ViewModel (StateFlow) → HealthRepository → Room DAO`; уведомления и фоновые задачи работают через `AlarmScheduler` / `WorkManager`, а экспорт/импорт — через `HealthDataExporter`, `HealthDataImporter`, `HealthDataDeduplicator` и `HealthReportGenerator`.

---

## 🚀 Сборка и запуск

### Требования
- **JDK 17**
- **Android SDK** с `compileSdk = 36` и `buildToolsVersion = "36.1.0"`
- Укажите путь к SDK в `local.properties`:
  ```properties
  sdk.dir=D\:\\AndroidSdk
  ```

### Команды (Windows PowerShell)

```powershell
# Сборка debug APK
.\gradlew.bat :app:assembleDebug

# Сборка release APK (без подписи; R8 minify + shrink)
.\gradlew.bat :app:assembleRelease

# Запуск unit-тестов
.\gradlew.bat :app:testDebugUnitTest --rerun --console=plain

# Установка на подключённое устройство/эмулятор
.\gradlew.bat :app:installDebug
```

Для macOS/Linux используйте `./gradlew` вместо `.\gradlew.bat`.

### Запуск на эмуляторе
```powershell
adb devices
adb shell am start -n "com.healthmonitor/.MainActivity"
```

Deep-link на конкретный экран (используется виджетом):
```powershell
adb shell am start -n "com.healthmonitor/.MainActivity" --es start_route add_blood_sugar
```

### Совет для эмулятора (Windows / Intel Iris Xe)
Если эмулятор зависает на чёрном экране или splash с backend `gfxstream`, запустите его с программной отрисовкой:
```powershell
emulator -avd <avd_name> -gpu swiftshader_indirect -no-snapshot-load
```

Подробные заметки по окружению и отладке — в [RUNBOOK.md](RUNBOOK.md).

---

## ✅ Тестирование

В проекте **144 JUnit-теста** в 18 наборах (0 failures/errors):

| Набор | Что проверяет |
|-------|---------------|
| `DefaultHealthRepositoryTest` | CRUD и выборки репозитория (включая новые метрики) |
| `MedicationScheduleAndWeightTest` | расписания лекарств, расчёт ИМТ, уникальность ID будильников, расчёт следующего времени, валидация `HH:mm` |
| `HealthConnectManagerTest` | разрешения, маппинг записей BP/сахара/веса, чтение, запись, фильтрация |
| `HealthDataImporterTest` | импорт XML, вес, расписания, новые метрики, старые файлы, валидация |
| `HealthDataExporterTest` | экспорт XML (v1.2) и новые метрики |
| `HealthDataDeduplicatorTest` | дедупликация всех типов записей, включая вес и новые метрики |
| `HealthReportGeneratorTest` | CSV/PDF-отчёты, включая вес и новые метрики |
| `AddViewModelsValidationTest`, `ValidatorTest` | валидация ввода (включая температуру, SpO₂, холестерин) |
| `AddScreenViewModelStateTest` | состояния `Idle/Saved/Error`, сохранение, удаление лекарства |
| `SettingsViewModelTest`, `HomeViewModelTest` | настройки и главный экран (включая новые метрики) |

Запуск:
```powershell
.\gradlew.bat :app:testDebugUnitTest --rerun --console=plain
```

---

## 📱 Разрешения приложения

| Разрешение | Назначение |
|------------|------------|
| `POST_NOTIFICATIONS` | напоминания о лекарствах и измерениях (Android 13+) |
| `SCHEDULE_EXACT_ALARM`, `USE_EXACT_ALARM` | точные будильники напоминаний |
| `RECEIVE_BOOT_COMPLETED` | восстановление расписаний после перезагрузки |
| `VIBRATE`, `WAKE_LOCK` | вибрация и пробуждение для уведомлений |
| `USE_BIOMETRIC` | разблокировка по отпечатку/лицу |
| `health.READ/WRITE_BLOOD_PRESSURE` | Health Connect: давление |
| `health.READ/WRITE_BLOOD_GLUCOSE` | Health Connect: сахар |
| `health.READ/WRITE_WEIGHT` | Health Connect: вес |

---

## 🌐 Веб-прототип (опционально)

В корне репозитория находится экспериментальный прототип на Vite + React:

```bash
npm install
npm run dev
```

Он не является основной версией приложения; основной продукт — Android-приложение в каталоге `app/`.

---

## 🗺 План развития

Актуальный backlog и статус выполнения ведутся в [IMPROVEMENT_PLAN.md](IMPROVEMENT_PLAN.md). Основные направления:

- Аналитика: недельный/месячный дайджест, тренды «эта неделя vs прошлая», предупреждения об аномалиях.
- Приверженность терапии: процент выполненных приёмов за 7/30 дней, быстрое пополнение запаса, причины пропусков.
- UX: быстрый `+` на плитках главного экрана, единый `EmptyState`, статус последнего автобэкапа, тёмная тема для виджета.
- Миграции API: обновление Kotlin/Compose BOM, `PullToRefreshBox`, `AppCompatDelegate.setApplicationLocales`.
- Расширение тестов: `AppLockPreferences`, `AutoBackupPreferences`, миграции Room.

---

## ⚠️ Дисклеймер

Health Monitor предназначен для личного учёта показателей и напоминаний. Приложение не является медицинским изделием и не заменяет консультацию врача; не используйте его для постановки диагноза или коррекции лечения без специалиста.
