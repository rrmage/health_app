# План улучшений и развития Health Monitor

Последнее обновление: 2026-12-29.

## ✅ Выполнено
- **Окружение и сборка**: установлен JDK 17 и Android SDK (`D:\AndroidSdk`), создан AVD `health_pixel`, устранены ошибки компиляции Kotlin и недостающие ресурсы в `strings.xml`.
- **Дизайн-система и UI/UX**:
  - `Color.kt`, `Theme.kt`, `Type.kt`: спокойная медицинская палитра `Teal / Slate` (светлая и тёмная темы), семантические цвета метрик, моноширинные цифры (`tnum`), исправлена инверсия иконок статус-бара (`isAppearanceLightStatusBars = !darkTheme`).
  - `HomeScreen.kt`: убран `LogoCard`, `NavigationBar` сокращён до 5 вкладок, `QuickStatsCard` заменён на сетку **2×2 кликабельных плиток** с индикатором нормы и датой, полная локализация.
  - `MetricLineChartCard.kt`: добавлен полупрозрачный зелёный коридор нормы (`normalMin..normalMax`), подписи min/max и дат, подсветка точек вне нормы.
  - Быстрый ввод: чипы быстрых заметок на `AddBloodPressureScreen.kt` (плюс фикс возврата `onSaveClick`), компактная сетка 2×2 `FilterChip` на `AddBloodSugarScreen.kt`.
- **Локализация**: синхронизированы все ключи (включая `pdf_*`, `notification_action_*`, `weight_*`, `med_schedule_*`, `day_*`, `home_*`, `bp_preset_*`, `auto_backup_*`, `lock_*`, `widget_*`) во всех 5 локалях (`values`, `values-ru`, `values-uk`, `values-ko`, `values-zh`).
- **Экспорт CSV/PDF и автобэкап XML**:
  - `HealthReportGenerator.kt` (CSV + локализованный PDF), Share PDF (`FileProvider`, суженный путь `reports/`, удаление старых PDF > 24 ч), `loadAllHealthData()` во всех 4 операциях `ExportImportScreen.kt`.
  - Ежедневный автобэкап XML через WorkManager + SAF (`AutoBackupPreferences`, `AutoBackupWorker`, `AutoBackupScheduler`, карточка в `ExportImportScreen.kt`).
- **Безопасность (PIN + биометрия)**:
  - `AppLockPreferences.kt` (солёный SHA-256 хэш PIN-кода без хранения в открытом виде).
  - `AppLockScreen.kt` (цифровая клавиатура + системный `BiometricPrompt` на Android 9+).
  - Блокировка в `MainActivity.kt` (с автоблокировкой в `onStop()`), управление PIN и биометрией в `SettingsScreen.kt`.
- **Виджет на рабочий стол (`AppWidgetProvider`)**:
  - `HealthSummaryWidgetProvider.kt` + `widget_health_summary.xml` + `widget_health_summary_info.xml`: показывает последние показания давления, сахара и веса, кнопки быстрого перехода к добавлению BP/сахара (`start_route` в `MainActivity`).
- **Вес и ИМТ (полный цикл)**:
  - `WeightMeasurement` + `WeightMeasurementDao` + `MIGRATION_11_12`, `AddWeightViewModel`, `AddWeightScreen`, `WeightHistoryViewModel`, `WeightHistoryScreen` (график с расчётом целевого диапазона по ИМТ), интеграция на `HomeScreen`.
- **Гибкие графики приёма лекарств**:
  - Поля `scheduleType`, `scheduleDaysOfWeek`, `courseDays` в `Medication`, `MIGRATION_12_13` (зарегистрирована в `AppDatabase` и `DatabaseModule`), UI выбора расписания в `AddEditMedicationScreen`, логика `AlarmScheduler.isAllowedToday()`.
- **Интерактивные уведомления**:
  - `MEDICATION_TAKEN` и `MEDICATION_SNOOZE` с `goAsync()`, закрытием уведомления и локализацией в `AlarmReceiver.kt` и `ReminderWorker.kt`.
- **Unit-тесты**: проходят все 102 unit-теста в 12 наборах (включая `MedicationScheduleAndWeightTest`, обновлённые `HomeViewModelTest`, `DefaultHealthRepositoryTest`, тесты импорта/экспорта/дедупликации/отчётов для новых метрик).
- **Синхронизация с Health Connect**:
  - Разрешения `READ/WRITE` для давления, глюкозы и веса в манифесте, `<queries>` для Health Connect на Android 13 и ниже.
  - `HealthConnectManager`: преобразование моделей в записи Health Connect и обратно, запись/чтение с пагинацией и фильтрацией некорректных значений.
  - Карточка синхронизации в `ExportImportScreen`: запрос разрешений через `PermissionController`, экспорт и импорт BP, сахара и веса с дедупликацией.
  - `HealthConnectRationaleActivity` и activity-alias для rationale-экрана Health Connect (Android 13 и Android 14+).
- **Стабилизация по итогам ревью**: исправлены будильники лекарств/BP/сахара, `BootReceiver`, навигация после сохранения, экспорт/импорт веса и расписаний лекарств, PBKDF2 для PIN, backup-исключения, локализация уведомлений, обработка `start_route` на тёплом старте.
- **Новые метрики (полный цикл)**:
  - `BodyTemperatureMeasurement` (температура, °C), `BloodOxygenMeasurement` (SpO₂ %, пульс), `CholesterolMeasurement` (общий, LDL, HDL, триглицериды, ммоль/л) + DAO и `MIGRATION_13_14` (БД v14).
  - Экраны добавления и истории с графиком, нормальным коридором, валидацией и удалением для каждой метрики; маршруты в `AppNavGraph`.
  - Плитки «Последняя температура», «Последний SpO₂», «Последний холестерин» на `HomeScreen` с цветовым индикатором нормы.
  - Полная интеграция в XML-экспорт/импорт (версия 1.2, обратная совместимость с 1.0/1.1), дедупликацию, CSV/PDF-отчёты, автобэкап, а также строки на всех 5 языках.

## 🔜 Оставшиеся задачи (актуальный backlog)
1. **Аналитика и тренды**:
   - Недельный/месячный дайджест для врача прямо в приложении (сравнение «эта неделя vs прошлая»).
   - Определение аномалий и мягкие предупреждения (например, 3 подряд замера BP > 140/90).
   - Среднее утреннее / вечернее давление и динамика веса за 30 дней.
2. **Лекарства и приверженность терапии (adherence)**:
   - Процент выполненных приёмов за 7/30 дней на экране `Today` / `Medications`.
   - Пополнение запаса одной кнопкой («+30 шт.» с автообновлением `lastPurchaseDate`).
   - Отметка пропуска с причиной («забыл / побочный эффект / врач отменил»).
3. **UX и качество**:
   - Кнопка быстрого `+` прямо на плитках 2×2 на `HomeScreen` (добавление в 1 тап).
   - Единый `EmptyState` с кнопкой первого действия на всех экранах истории.
   - Автобэкап: показывать статус/ошибку последнего фонового запуска WorkManager и хранить максимум N последних файлов (ротация).
   - Подсказка о забытом PIN / сброс через биометрию или повторный вход (при включённой биометрии).
   - Виджет: тёмная/светлая адаптация под системную тему (`drawable-night`) и отображение времени последнего замера.
4. **Миграции API (потребует онлайн-обновления Kotlin/Compose)**:
   - Обновить Kotlin + Compose Compiler + Compose BOM → заменить `PullToRefreshContainer` на Material 3 `PullToRefreshBox`.
   - Полностью убрать fallback `updateConfiguration` после поднятия `minSdk` или через `AppCompatDelegate.setApplicationLocales`.
5. **Проверка на устройстве и тесты**:
   - Проверка тёмной темы на всех экранах (контраст карточек/текста/диалогов).
   - Unit-тесты для `AppLockPreferences.hashPin`, `AutoBackupPreferences`, и расчёта статусных цветов на `HomeScreen`.
   - Снапшот/инструментальные тесты миграций Room (v11 → v12 → v13 → v14).
