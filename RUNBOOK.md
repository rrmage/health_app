# 📘 Runbook: Health Monitor Android App

Все пути проверены на текущей машине. Копируй как есть — не нужно искать пути заново.

## 1. Пути и параметры

| Сущность | Путь / значение |
|----------|-----------------|
| Корень проекта | `d:\workspace\HealthMonitor\health_app` |
| Android SDK | `d:\AndroidSdk` |
| Эмулятор | `d:\AndroidSdk\emulator\emulator.exe` |
| adb | `d:\AndroidSdk\platform-tools\adb.exe` |
| Имя AVD | `health_pixel` |
| Версия Android | 14 (API 34) |
| Gradle wrapper | `.\gradlew.bat` (из корня проекта) |
| Пакет приложения | `com.healthmonitor` |
| Главный Activity | `.MainActivity` |

## 2. Запуск эмулятора (обязательно с `-gpu swiftshader_indirect`)

На этой машине Intel Iris вызывает зависание System UI при `-gpu host`. Всегда используй программную отрисовку:

```powershell
# Убить старый эмулятор (если был запущен)
d:\AndroidSdk\platform-tools\adb.exe -s emulator-5554 emu kill
Get-Process -Name "emulator" -ErrorAction SilentlyContinue | Stop-Process -Force

# Запустить с software GPU
Start-Process "d:\AndroidSdk\emulator\emulator.exe" -ArgumentList "-avd", "health_pixel", "-no-snapshot", "-gpu", "swiftshader_indirect" -WindowStyle Hidden
```

Ожидание готовности:
```powershell
# Дождаться устройства
d:\AndroidSdk\platform-tools\adb.exe wait-for-device

# Проверить boot completed (должно быть "1")
d:\AndroidSdk\platform-tools\adb.exe shell getprop sys.boot_completed

# Проверить анимацию загрузки (должно быть "stopped")
d:\AndroidSdk\platform-tools\adb.exe shell getprop init.svc.bootanim
```

## 3. Сборка и установка

```powershell
cd d:\workspace\HealthMonitor\health_app
.\gradlew.bat :app:installDebug --console=plain
```

## 4. Запуск приложения

```powershell
d:\AndroidSdk\platform-tools\adb.exe shell am start -n "com.healthmonitor/.MainActivity"
```

Проверка:
```powershell
# PID приложения
d:\AndroidSdk\platform-tools\adb.exe shell pidof com.healthmonitor

# Top activity (должно быть com.healthmonitor/.MainActivity, state RESUMED)
d:\AndroidSdk\platform-tools\adb.exe shell dumpsys activity activities | Select-String -Pattern "RESUMED|com.healthmonitor"

# Посмотреть краши (FATAL/Exception)
d:\AndroidSdk\platform-tools\adb.exe logcat -d -t 50 *:E | Select-String -Pattern "AndroidRuntime|FATAL"
```

## 5. Быстрая пересборка после правок кода

```powershell
cd d:\workspace\HealthMonitor\health_app
.\gradlew.bat :app:installDebug --console=plain
d:\AndroidSdk\platform-tools\adb.exe shell am start -n "com.healthmonitor/.MainActivity"
```

## 6. Если эмулятор уже запущен

```powershell
d:\AndroidSdk\platform-tools\adb.exe devices
# emulator-5554\tdevice

cd d:\workspace\HealthMonitor\health_app
.\gradlew.bat :app:installDebug --console=plain
d:\AndroidSdk\platform-tools\adb.exe shell am start -n "com.healthmonitor/.MainActivity"
```

---

# 🗺 План улучшений (backlog)

Актуальный список задач и статус выполнения поддерживаются в [IMPROVEMENT_PLAN.md](IMPROVEMENT_PLAN.md).

Выполнено на 2026-12-29:
- Стабилизация `9721a81`: `MIGRATION_12_13` в `DatabaseModule`, `goAsync()` + закрытие уведомления + локализация в `AlarmReceiver`/`ReminderWorker`, `loadAllHealthData()` во всех 4 операциях `ExportImportScreen`, очистка PDF > 24 ч, `Pair<Long, Long>?` в `BloodPressureHistoryScreen`, фикс `onSaveClick` в `AddBloodPressureScreen`.
- Вес/ИМТ (`WeightHistoryScreen` + `AddWeightScreen` + `AddWeightViewModel` + интеграция на `HomeScreen`).
- UI гибких графиков приёма лекарств (`AddEditMedicationScreen` + `AddEditMedicationViewModel`).
- Редизайн UI/UX: палитра `Teal / Slate`, `tnum` типографика, `isAppearanceLightStatusBars = !darkTheme`, `HomeScreen` сетка 2×2 + 5 вкладок, коридор нормы и подписи осей в `MetricLineChartCard`, быстрые чипы на экранах BP и сахара.
- Ежедневный автобэкап XML через WorkManager + SAF (`AutoBackupWorker`, `AutoBackupScheduler`, UI в `ExportImportScreen`).
- Блокировка входа PIN + системный `BiometricPrompt` (`AppLockPreferences`, `AppLockScreen`, настройки в `SettingsScreen`).
- Виджет на рабочий стол (`HealthSummaryWidgetProvider` с последними BP/сахар/вес и быстрыми кнопками).
- Синхронизация с Health Connect: разрешения в манифесте, rationale-активити, `HealthConnectManager`, экспорт/импорт BP/сахара/веса в `ExportImportScreen`.
- Стабилизация: будильники и `BootReceiver`, навигация после сохранения, экспорт/импорт веса и расписаний лекарств, PBKDF2 для PIN, backup-исключения, локализация уведомлений.
- Новые метрики: температура тела, SpO₂ (с пульсом), холестерин (общий, LDL, HDL, триглицериды) — модели, DAO, `MIGRATION_13_14` (БД v14), экраны добавления/истории, плитки на `HomeScreen`, XML-экспорт/импорт (v1.2), дедупликация, CSV/PDF, 5 локалей.
- Unit-тесты: 102 теста в 12 наборах, 0 failures.

Осталось в backlog:
- Аналитика и тренды, adherence, UX-улучшения (см. `IMPROVEMENT_PLAN.md`).
- Миграции API: `Theme.kt` (`enableEdgeToEdge()`, `LocaleManager`), `PullToRefreshBox`.
- Мелкая чистка: `HealthReportGenerator.kt:272`, неиспользуемый `pdfExportLauncher` в `ExportImportScreen`, индикатор прогресса импорта XML.

---

Если запустишь из другого агента — начни с раздела **2** (эмулятор с `-gpu swiftshader_indirect`), затем **3–4**. Это сэкономит время на поиск путей и параметров.