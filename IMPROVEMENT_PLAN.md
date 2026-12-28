# План улучшений и развития Health Monitor

Последнее обновление: 2026-12-28.

## ✅ Выполнено
- **Окружение и сборка**: установлен JDK 17 и Android SDK (`D:\AndroidSdk`), создан AVD `health_pixel`, устранены ошибки компиляции Kotlin и недостающие ресурсы в `strings.xml`.
- **Локализация**: синхронизированы ключи `ua_*`, `common_*`, `bp_search_by_date_time`, `med_*`, `export_import_*` во всех локалях (`values`, `values-ru`, `values-uk`, `values-ko`, `values-zh`); вынесены захардкоженные строки из `ExportImportScreen.kt`.
- **Pull-to-Refresh и ViewModel**: исправлено направление жеста (`dragAmount > 0`) в `PullToRefreshContainer.kt`, исправлен сброс `isRefreshing = false` во всех 4 history ViewModel.
- **Предупреждения и устаревшие API**: заменено `ExistingPeriodicWorkPolicy.REPLACE` → `UPDATE` в `NotificationScheduler.kt`, убран лишний `?: return` в `AppDatabase.kt`, удалены неиспользуемые переменные в `MainActivity.kt` и `SettingsScreen.kt`.
- **Документация**: обновлён `README.md` (требования JDK 17 / SDK, команды сборки, заметка по `-gpu angle_indirect`).
- **Unit-тесты и XML-импорт**:
  - `HealthDataImporter.kt`: переход на `KXmlParser`, исправлен баг цикла в `readHealthData` / `validate` (пропускался `</HealthData>`).
  - Починены и проходят все 58 unit-тестов (`HealthDataImporterTest`, `DefaultHealthRepositoryTest`, `SettingsViewModelTest`, `HomeViewModelTest` + новые тесты).
- **Защита от дублей при импорте XML**: добавлен `HealthDataDeduplicator.kt` (+ тест) и интегрирован в `ExportImportScreen.kt`.
- **Экспорт CSV-отчёта для врача**: добавлен `HealthReportGenerator.kt` (+ тест) и кнопка `Export CSV Report` в `ExportImportScreen.kt`.
- **График и статистика давления**: добавлен `BloodPressureStatsCard.kt` (Compose `Canvas`, среднее АД, % нормы, min/max, пульс, утро/вечер) в `BloodPressureHistoryScreen.kt`.

## 🔜 Ближайшие задачи (небольшой объём — 1–2 сессии)
1. **Графики и статистика для сахара и мочевой кислоты** (по аналогии с `BloodPressureStatsCard.kt`, с фильтром периода: неделя / месяц / всё время).
2. **Локализация новых строк** в `BloodPressureStatsCard.kt` и кнопки `Export CSV Report` / сообщений CSV и дублей в `ExportImportScreen.kt`.
3. **Экспорт PDF-отчёта для врача** через встроенный `android.graphics.pdf.PdfDocument` + кнопка «Поделиться» (`Intent.ACTION_SEND` + `FileProvider`).
4. **Интерактивные уведомления** («Принято» — списание со склада + запись в историю, «Отложить на 15 мин»).

## 🗂 Средние и крупные задачи (отдельными этапами)
5. **Улучшение UX ввода**: быстрые шаблоны («Утро / Натощак / После еды»), автоподстановка последней дозировки.
6. **Гибкие графики приёма лекарств**: «через день», «по дням недели», «курс на N дней».
7. **Автобэкап XML** в выбранную папку (SAF / Google Drive) через WorkManager.
8. **Блокировка входа**: PIN-код / биометрия (`BiometricPrompt`).
9. **Виджет на рабочий стол** (Glance / AppWidgetProvider): последние показания и быстрые кнопки.
10. **Новые метрики**: вес / ИМТ, температура, SpO₂, холестерин.
11. **Миграции API**: `Theme.kt` (уйти от `Locale(String)`, `updateConfiguration`, `statusBarColor` на `enableEdgeToEdge()` / `LocaleManager`), переход на `PullToRefreshBox` из Material 3.
12. **Синхронизация с Health Connect**.
