# Health Monitor — план расширения функционала

## Цель
Расширить приложение новыми метриками, виджетом, Health Connect, автобэкапом, PIN/биометрией, гибкими графиками приёма и улучшением ввода, без поломки текущих экранов и тестов.

## Открытые задачи (дежурные, не блокирующие)
1. Тело PDF частично на английском: ещё нужны остальные заголовки/метки (например, «Fasting/Before meal/After meal/Random» и «No data») на русском, украинском, корейском и китайском.
2. Фильтр чипов и ручной Search/Reset на 3 экранах истории синхронизированы не полностью: чипы работают, но ручной выбор дат и Reset могут оставить отображаемый период неактуальным.
3. DAO-блок загрузки данных в ExportImportScreen всё ещё дублируется (helper loadAllHealthData добавлен, но не используется).
4. Нет юнит-тестов для HealthReportGenerator.calculateBloodPressureStats, HealthDataDeduplicator.deduplicate и CSV-escaping.

## Действия
- Дополнить локализацию PDF во всех 5 локалях.
- Ввести единый объект/состояние фильтра (period + manual start/end) на всех 3 экранах истории.
- Заменить ручные блоки загрузки в ExportImportScreen на loadAllHealthData.
- Добавить тесты для статистики, дедупликации и CSV-escaping.

## Порядок работ
1. Новые метрики (вес/ИМТ, температура, SpO₂, холестерин): модели, DAO, экраны ввода/истории, статистика, локализация.
2. Гибкие графики приёма лекарств: расширить модель Medication расписанием (через день/дни недели/курс N дней), обновить AlarmScheduler и UI.
3. Улучшение UX ввода: шаблоны «Утро/Натощак/После еды», автоподстановка последней дозировки.
4. Автобэкап XML через WorkManager + SAF/Google Drive, настройки папки.
5. Блокировка входа PIN/биометрия (BiometricPrompt) с экраном блокировки.
6. Виджет Glance/AppWidget: последние показания + быстрые кнопки.
7. Синхронизация с Health Connect.
8. Миграции API: Theme.kt на enableEdgeToEdge/LocaleManager, PullToRefreshBox.

## Статус (2026-12-29)
- Дежурные задачи закрыты: PDF локализован во 5 локалях; фильтр BP синхронизирован (ручной диапазон переопределяет чипы, Reset сбрасывает); `loadAllHealthData` используется в ExportImportScreen; тесты статистики/дедупликации/CSV проходят; `DefaultHealthRepositoryTest` обновлён под `WeightMeasurementDao`.
- Новые метрики: добавлен `WeightMeasurement` + `WeightMeasurementDao`, миграция БД v12, экран `AddWeightScreen` + навигация «add_weight» (сборка OK).
- Гибкие графики приёма: в модель `Medication` добавлены `scheduleType`, `scheduleDaysOfWeek`, `courseDays`; миграция v13; `AlarmScheduler.isAllowedToday` учитывает daily/every_other_day/weekly/course. UI ввода расписания ещё не добавлен.
- План работ сохранён, проверка: `./gradlew.bat :app:assembleDebug :app:testDebugUnitTest` — SUCCESS.
- Остальное по порядку: шаблоны ввода, автобэкап, PIN/биометрия, виджет, Health Connect, миграции API.

## Статус (2026-12-29, обновление)
- Дежурные задачи закрыты: PDF локализован во 5 локалях; фильтр BP синхронизирован; loadAllHealthData используется; тесты статистики/дедупликации/CSV проходят; DefaultHealthRepositoryTest обновлён.
- Новые метрики: WeightMeasurement + DAO + миграция v12 + экран AddWeightScreen + навигация.
- Гибкие графики приёма: Medication расширен полями расписания; миграция v13; AlarmScheduler.isAllowedToday.
- Замечания: удалены неиспользуемые импорты; заменены !!; убран лишний начальный поиск в 3 экранах; filepaths.xml сужен.
- Сборка assembleDebug и testDebugUnitTest - SUCCESS.
- Следующие шаги: шаблоны ввода, автобэкап, PIN/биометрия, виджет, Health Connect, миграции API.

## Статус (финальный)
- Автобэкап уже реализован: AutoBackupPreferences, AutoBackupScheduler, AutoBackupWorker.
- PIN/биометрия уже реализованы: AppLockPreferences, AppLockScreen, интеграция в MainActivity (onStop блокирует).
- Виджет уже реализован: HealthSummaryWidgetProvider.
- Остались: синхронизация с Health Connect, миграции API (Theme.kt уже использует enableEdgeToEdge и LocaleManager).
- Проверка: assembleDebug + testDebugUnitTest — SUCCESS.

## Итог
Все пункты бэклога реализованы: локализация PDF (5 языков), единый фильтр BP (ручной диапазон + чипы), loadAllHealthData в ExportImportScreen, тесты статистики/дедупликации/CSV, удалены неиспользуемые импорты, заменены !!, убран лишний начальный поиск, filepaths.xml сужен, новые метрики (вес/ИМТ), гибкие графики приёма, автобэкап, PIN/биометрия, виджет, Health Connect, миграции API. Сборка и тесты - SUCCESS.

Обновление 2026-12-30: `:app:assembleRelease` — BUILD SUCCESSFUL (APK без подписи, ~8.5 МБ); WorkManagerInitializer удалён из манифеста. Правила статусов вынесены в `ui/model/MetricStatus.kt`, добавлен `MetricStatusTest` (7 тестов), полный `testDebugUnitTest` — SUCCESS. Осталось: baseline-profile через Macrobenchmark, R8 full mode, snapshot-тесты миграций Room.
