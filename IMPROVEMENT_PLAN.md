# План улучшений Health Monitor

Документ составлен по итогам сборки, запуска на эмуляторе и анализа кода проекта.

## 1. Локализация (i18n)
- **Синхронизация переводов**: в `app/src/main/res/values/strings.xml` добавлены недостающие ключи (`ua_*`, `common_*`, `bp_search_by_date_time`, `med_*`), но в проекте есть дополнительные локали (`values-ru`, `values-uk`, `values-ko`, `values-zh`). Необходимо добавить переводы этих ключей во все языковые ресурсы.
- **Вынос захардкоженных строк**: в `ExportImportScreen.kt` тексты кнопок, диалогов и сообщений результата (`"Cancel"`, `"Confirm Import"`, `"About Export/Import"`, `"Export successful!"`, `"Import successful!"` и т.д.) заданы строками в коде — их нужно перенести в `strings.xml`.

## 2. Pull-to-Refresh и списки истории
- **Направление жеста и скролл**: в `PullToRefreshContainer.kt` текущая реализация на `detectVerticalDragGestures` реагирует на отрицательный `dragAmount` (тяга вверх вместо тяги вниз) и может конфликтовать со скроллом `LazyColumn`. Рекомендуется перейти на стандартный `PullToRefreshBox` из Material 3 (при обновлении Compose BOM) или использовать `nestedScroll`.
- **Сброс индикатора обновления**: в `BloodPressureHistoryViewModel`, `BloodSugarHistoryViewModel`, `MedicationIntakeHistoryViewModel` и `UricAcidHistoryViewModel` метод `refresh()` перезапускает подписку на Room `Flow`. Если список не изменился или обновление завершилось быстро, нужно гарантированно сбрасывать `isRefreshing = false`.

## 3. Устранение предупреждений сборки и устаревших API
По результатам `gradlew assembleDebug`:
- `Theme.kt`: заменить устаревшие `Locale(String)`, `updateConfiguration(...)` и `statusBarColor` на `AppCompatDelegate.setApplicationLocales` / `LocaleManager` (Android 13+) и `enableEdgeToEdge()`.
- `NotificationScheduler.kt`: заменить устаревшую политику `ExistingPeriodicWorkPolicy.REPLACE` на `ExistingPeriodicWorkPolicy.UPDATE`.
- `AppDatabase.kt`: убрать лишний оператор `?:` на non-null `Cursor` (строка 29).
- Почистить неиспользуемые переменные и параметры в `MainActivity.kt` (`notificationSoundUri`), `AddBloodPressureScreen.kt` (`onSaveClick`), `SettingsScreen.kt` (`uiState`), `PullToRefreshContainer.kt` (`change`).

## 4. Надёжность и потоки выполнения
- **Обновление UI-состояния на Main**: в `ExportImportScreen.kt` присваивание `importResult` происходит внутри блока `withContext(Dispatchers.IO)` — лучше возвращать результат из `withContext` и обновлять Compose-состояние на главном потоке.
- **Запрос разрешения на уведомления**: в `MainActivity.kt` запрос `POST_NOTIFICATIONS` запускается сразу в `onCreate`. Для лучшего UX стоит показывать краткое пояснение (`shouldShowRequestPermissionRationale`) или запрашивать разрешение при включении напоминаний.

## 5. Документация, структура и тестирование
- **README и структура репозитория**: в корне одновременно находятся Android-приложение (`app/`, `gradlew.bat`) и веб-прототип (`package.json`, `vite.config.ts`). Стоит обновить `README.md`: указать требования (JDK 17, `compileSdk = 36`, `targetSdk = 34`), команды запуска для обеих частей и подсказку про `-gpu angle_indirect` для эмулятора на Intel Iris Xe.
- **Тесты**: добавить unit-тесты для `HealthDataExporter` / `HealthDataImporter` (проверка экспорта/импорта XML и маппинга ID) и ViewModel-тесты для экранов истории и настроек.
