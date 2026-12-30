# Архитектура Health Monitor

Health Monitor — офлайн-приложение для ведения дневника здоровья на Android (Kotlin, Jetpack Compose, Material 3, MVVM, Hilt, Room). Приложение не отправляет данные на серверы: все измерения и настройки хранятся локально в SQLite, экспорт доступен в XML, CSV и PDF.

## 1. Высокоуровневая схема

```mermaid
flowchart LR
    UI[Compose Screens] --> VM[ViewModels / StateFlow]
    VM --> Repo[HealthRepository]
    Repo --> DB[Room / SQLite]
    Repo --> HC[Health Connect]
    VM --> BG[AlarmScheduler / WorkManager]
    BG --> NM[Notifications]
    UI --> EXP[Export / Import / Reports]
    EXP --> Repo
    WIDGET[App Widget] --> Repo
```

- **UI-слой:** Compose-экраны и ViewModel-ы. Экраны не работают с базой напрямую.
- **Слой данных:** интерфейс `HealthRepository` и реализация `DefaultHealthRepository`; ниже — Room DAO и SQLite.
- **Фоновый слой:** будильники через `AlarmScheduler`/`AlarmManager`, фоновые задачи через WorkManager, уведомления через системный `NotificationManager`.
- **Интеграции:** Health Connect (чтение/запись давления, сахара, веса), виджет, экспорт/импорт и отчёты.

## 2. Карта пакетов

| Пакет / путь | Назначение |
|---|---|
| `com.healthmonitor` | `HealthMonitorApp` (Hilt-приложение, конфиг WorkManager), `MainActivity` (вход, тема, PIN-блокировка, deep-link) |
| `data/model` | Room-сущности: показатели, лекарства, приёмы, цикл, настройки |
| `data/local` | `AppDatabase`, DAO, миграции, типовые конвертеры |
| `data/repository` | `HealthRepository` / `DefaultHealthRepository` |
| `data/export` | XML-экспорт/импорт, дедупликация, CSV/PDF-отчёты, прогноз цикла |
| `data/healthconnect` | `HealthConnectManager`: маппинг и обмен с Health Connect |
| `di` | Hilt-модули: база данных, репозиторий |
| `security` | `AppLockPreferences`: PIN, соль, хеш, биометрия |
| `worker` | `AlarmScheduler`, `AlarmReceiver`, `BootReceiver`, `ReminderWorker`, `AutoBackupWorker`, `AutoBackupScheduler`/`AutoBackupPreferences` |
| `widget` | `HealthSummaryWidgetProvider` |
| `ui/navigation` | `AppNavGraph` (маршруты) |
| `ui/screens` | экраны и ViewModel-ы разделов |
| `ui/model` | `MetricStatus` / `MetricStatusRules` (пороги статусов) |
| `ui/theme` | палитра, типографика, темы, фоны |
| `ui/utils` | валидаторы, утилиты даты/форматирования |

## 3. UI и навигация

- UI: Jetpack Compose + Material 3 (BOM `2023.10.01`), Navigation Compose, Hilt для ViewModel-ов (`hiltViewModel()`).
- Архитектура экрана: одноразовый ViewModel на маршрут, состояние `StateFlow<UiState>`, события через функции/колбэки. Прямых обращений к DAO из Composable-ов нет.
- Основные маршруты:

| Маршрут | Экран |
|---|---|
| `home` | Главный экран, сетка метрик, быстрые действия `+` |
| `analytics` | Аналитика и графики |
| `today` | «Сегодня»: приёмы и запланированные измерения |
| `blood_pressure`, `add_blood_pressure` | История и добавление давления |
| `blood_sugar`, `add_blood_sugar` | История и добавление сахара |
| `uric_acid`, `add_uric_acid` | История и добавление мочевой кислоты |
| `weight`, `add_weight` | История и добавление веса |
| `body_temperature`, `add_body_temperature` | История и добавление температуры |
| `blood_oxygen`, `add_blood_oxygen` | История и добавление SpO₂ |
| `cholesterol`, `add_cholesterol` | История и добавление холестерина |
| `medications`, `add_medication`, `edit_medication/{id}` | Лекарства, создание и редактирование |
| `medication_intake_history` | История приёмов |
| `cycle_tracker` | Трекер цикла |
| `settings` | Настройки |
| `export_import` | Экспорт, импорт, автобэкап, Health Connect |

- Deep-link: `MainActivity` читает extra `start_route` (и `onNewIntent`) и открывает маршрут. Виджет использует такие deep-link-и для быстрого добавления замера.
- На главном экране плитки метрик показывают последнее значение, дату, индикатор нормы и кнопку быстрого добавления.

### Статусы метрик

Пороги вынесены в `ui/model/MetricStatus.kt` (`MetricStatus` + `MetricStatusRules`), `HomeScreen` только мапит статус в цвет. Это делает правила тестируемыми без Compose.

| Метрика | Норма | Внимание | Высоко/низко |
|---|---|---|---|
| Давление (мм рт. ст.) | `< 130` и `< 85` | `< 140` и `< 90` | иначе |
| Глюкоза (ммоль/л) | `3.9..6.1` | `6.1..7.8` | иначе |
| Мочевая кислота | `<= 7.0` мг/дл или `<= 420` мкмоль/л | выше порога в выбранной единице | — |
| ИМТ | `18.5..24.9` | `25.0..29.9` | `<= 0` — нет статуса |
| Температура, °C | `36.0..37.3` | `37.3..38.0` | иначе |
| SpO₂, % | `>= 95` | `>= 90` | ниже 90 |
| Холестерин общий, ммоль/л | `<= 5.2` | `<= 6.2` | выше 6.2 |

Мочевая кислота: единица выбирается по значению (`> 20` — мкмоль/л, иначе мг/дл); порог `7.0` мг/дл соответствует примерно `420` мкмоль/л. Границы в правилах намеренно совпадают с существующим поведением (например, `6.1` для глюкозы относится к норме).

## 4. Слой данных

### Сущности (11)

| Сущность | Таблица | Назначение |
|---|---|---|
| `AppSettings` | `settings` | тема, звук, фон, напоминания, флаг трекера цикла и др. |
| `BloodPressureMeasurement` | `blood_pressure_measurements` | систолическое/диастолическое, пульс, заметки, тип |
| `BloodSugarMeasurement` | `blood_sugar_measurements` | глюкоза, тип замера, хлебные единицы, заметки |
| `UricAcidMeasurement` | `uric_acid_measurements` | мочевая кислота, заметки |
| `WeightMeasurement` | `weight_measurements` | вес, рост, расчёт ИМТ |
| `BodyTemperatureMeasurement` | `body_temperature_measurements` | температура |
| `BloodOxygenMeasurement` | `blood_oxygen_measurements` | SpO₂, пульс (опционально) |
| `CholesterolMeasurement` | `cholesterol_measurements` | общий холестерин, LDL, HDL, триглицериды |
| `Medication` | `medications` | лекарство, доза, остатки, порог, дата покупки, интервал |
| `MedicationIntake` | `medication_intakes` | факт приёма/пропуска |
| `CycleRecord` | `cycle_records` | записи трекера цикла |

### DAO

`BloodPressureDao`, `BloodSugarDao`, `UricAcidDao`, `WeightMeasurementDao`, `BodyTemperatureDao`, `BloodOxygenDao`, `CholesterolDao`, `MedicationDao`, `MedicationIntakeDao`, `CycleRecordDao`, `SettingsDao` — в `data/local`. Запросы используют Flow/корутины; сортировка и фильтры по дате выполняются в SQL.

### Room и миграции

- `AppDatabase` (версия **16**, `exportSchema = false`), имя БД `health_monitor_database`.
- Зарегистрированы 11 миграций: `5→6`, `6→7`, `7→8`, `8→9`, `9→10`, `10→11`, `11→12`, `12→13`, `13→14`, `14→15`, `15→16`.
- `MIGRATION_12_13` добавляет колонки расписания лекарств; `13→14` — температуру, SpO₂, холестерин; `14→15` — трекер цикла; `15→16` — `cycleTrackerEnabled` в таблице `settings`.
- Часть миграций идемпотентна (`addColumnIfNotExists`), чтобы повторный запуск не падал; `MIGRATION_8_9` — только смена версии из-за хеша схемы.
- `DatabaseModule` предоставляет `AppDatabase`, DAO и репозиторий; Hilt собирает граф через KSP.
- Схема не экспортируется в `schemas/`; snapshot-тесты миграций в проекте нет (требуется `room-testing`/Robolectric).

### Репозиторий

`HealthRepository` — контракт; `DefaultHealthRepository` объединяет DAO, маппинг моделей и побочные операции. Экспорт/импорт и Health Connect проходят через него (или напрямую в соответствующих слоях), чтобы экраны не зависели от реализации хранилища. Дедупликация применяется при импорте и загрузке из Health Connect.

## 5. Фоновые задачи, будильники и уведомления

- `AlarmScheduler` — планирование уникальных будильников для приёмов лекарств и напоминаний об измерениях; учитывает расписания «ежедневно / по дням недели / через день / курсом» (`isAllowedToday`), точные будильники и fallback при отсутствии разрешения.
- `AlarmReceiver` — обработка действий «Принял»/«Отложить» (`goAsync()`), закрытие уведомления, повторное планирование следующего приёма.
- `BootReceiver` — восстановление будильников после `BOOT_COMPLETED`, смены времени и часового пояса.
- `ReminderWorker` / `NotificationScheduler` — напоминания через WorkManager/AlarmManager в зависимости от типа задачи.
- `AutoBackupScheduler` + `AutoBackupWorker` — ежедневный XML-бэкап через SAF, ротация последних 7 копий, сохранение timestamp и статуса в `AutoBackupPreferences`.
- WorkManager инициализируется on-demand: `HealthMonitorApp` реализует `Configuration.Provider`, а `androidx.work.WorkManagerInitializer` удалён из манифеста через `tools:node="remove"`.
- Уведомления: каналы, звук (настраиваемый), действия, вибрация/будильник; разрешения `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`/`USE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `VIBRATE`, `WAKE_LOCK`.

## 6. Health Connect

- Клиент `androidx.health.connect:connect-client 1.1.0-alpha07`, разрешения чтения/записи для давления, глюкозы и веса.
- `HealthConnectRationaleActivity` + `activity-alias` для Android 13 и для Android 14+ (`VIEW_PERMISSION_USAGE`).
- Экспорт/импорт через `HealthConnectManager`; импорт проходит дедупликацию.
- Ограничение: Health Connect не хранит пульс в записи давления и не сохраняет пользовательские заметки — эти поля будут пустыми/нулевыми при импорте.

## 7. Экспорт, импорт и отчёты

- XML-формат версии **1.2**; импорт поддерживает старые версии 1.0/1.1 и нормализует дни недели/значения.
- `HealthDataExporter` / `HealthDataImporter` / `HealthDataDeduplicator`; импорт валидирует данные и не дублирует существующие записи.
- CSV/PDF — `HealthReportGenerator` (разделы по давлению, сахару, мочевой кислоте, лекарствам, весу/ИМТ, температуре, SpO₂, холестерину), отправка через `FileProvider`.
- Автобэкап XML — через WorkManager + SAF; статус и время последнего бэкапа показываются в `ExportImportScreen`.

## 8. Безопасность и приватность

- PIN (4 цифры) в `AppLockPreferences`: PBKDF2-HMAC-SHA256 (120 000 итераций, случайная соль), сравнение за постоянное время, прозрачная миграция старых SHA-256 хешей.
- Биометрия через `BiometricPrompt`; «Forgot PIN» доступен при включённой биометрии и сбрасывает PIN.
- Автоблокировка при уходе в фон; блокировка в `MainActivity`.
- Локальная БД и security/backup-настройки исключены из облачного бэкапа и переноса (`backup_rules.xml`, `data_extraction_rules.xml`).
- Нет сетевого слоя и облачной синхронизации.

## 9. Виджет

`HealthSummaryWidgetProvider` показывает последние давление, сахар и вес, время последнего обновления (`max(timestamp)` по этим метрикам, формат `dd.MM HH:mm`) и быстрые кнопки добавления через deep-link. Работает на холодном и тёплом старте; обновление — по расписанию/событиям.

## 10. Локализация

Пять локалей: `values` (English), `values-ru`, `values-uk`, `values-ko`, `values-zh`. Строки вынесены в `strings.xml`; новые тексты (включая переводы списка циклов, PIN-сброса и виджета) добавлены во все локали. Проверка полноты локализации — часть ревью; unit-тесты не заменяют проверку ресурсов.

## 11. Тестирование

- Unit-тесты: JUnit 4, Mockito-Kotlin, kotlinx-coroutines-test; без Robolectric и instrumentation в основном наборе.
- Покрытие: репозиторий/DAO-слой, импорт/экспорт/дедупликация, отчёты, Health Connect-маппинг, расписания лекарств и расчёт времени, валидация, состояния ViewModel-ов, PIN-хеши, автобэкап-настройки, правила статусов метрик.
- Не покрыто: instrumentation/UI-тесты, snapshot-тесты миграций Room, R8/full mode, генерация baseline-профиля.
- Подробности — в `docs/DEVELOPMENT.md` и `README.md` (раздел «Тестирование»).

## 12. Сборка и релизы

- Android Gradle Plugin 8.13.2, Kotlin 1.9.20, KSP 1.9.20-1.0.14, Hilt 2.51.1, JDK 17.
- Release: R8 minify + resource shrink, собственные ProGuard-правила; lint по release-сборке отключён (`checkReleaseBuilds = false`).
- Release APK по умолчанию **не подписан**; подпись добавляется отдельно (см. `docs/RELEASE.md`).
- Baseline profile пока ручной (`app/src/main/baseline-prof.txt`); генерация через Macrobenchmark — отдельный шаг.

Смежные документы: [DEVELOPMENT.md](DEVELOPMENT.md), [RELEASE.md](RELEASE.md), [README.md](../README.md), [RUNBOOK.md](../RUNBOOK.md), [PERFORMANCE.md](../PERFORMANCE.md).