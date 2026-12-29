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

## Высокий приоритет (функциональные баги / UX)

1. **Единый источник состояния фильтра**  
   На 3 экранах истории (BP, Sugar, Uric Acid) `periodFilter` (чип Week/Month/All) и ручной Search/Reset по датам живут независимо. Может получиться разнобой: чип "All", а запрос по диапазону. Нужно свести к одному объекту фильтра.

2. **Локализация тела PDF**  
   В `HealthReportGenerator.generatePdf` заголовки ("1. Blood Pressure Measurements", "No data", "Fasting/Before meal/After meal/Random", "No data") хардкодом на английском. Перенести в `context.getString(...)` + добавить переводы во все 5 локалей.

3. **Узкий путь в `filepaths.xml`**  
   Сейчас `<cache-path name="cache" path="." />` открывает весь корень кэша. Лучше создать подпапку `reports/` и дать FileProvider доступ только к ней.

4. **Удаление временного PDF после share**  
   Сейчас файл не удаляется сразу после шаринга (верно, т.к. приёмник читает асинхронно), но со временем кэш засорит. Нужно откладывать удаление (например, при следующем запуске экрана экспорта или через таймер).

## Средний приоритет (рефакторинг / дублирование)

5. **Общий компонент `PeriodFilterChips`**  
   Одинаковая строка с 3 чипами дублируется в 3 экранах. Вынести в отдельный `@Composable` с параметром `selected: String` / `onChange: (String) -> Unit`.

6. **Хелпер загрузки данных `loadAllData()`**  
   В `ExportImportScreen` 4× повторяется блок:
   ```kotlin
   database.bloodPressureDao().getAllMeasurements().first()
   database.bloodSugarDao().getAllMeasurements().first()
   database.medicationDao().getAllMedications().first()
   database.uricAcidDao().getAllMeasurements().first()
   ```
   Вынести в одну функцию, возвращающую данные или data class.

7. **Убрать дублирование `paddingValues`**  
   После фикса layout (`Column(Modifier.fillMaxSize().padding(paddingValues))`) внутренние `Box(Modifier.padding(paddingValues)...)` уже убраны, но стоит проверить все ветки `when` на отсутствие двойных отступов.

## Низкий приоритет (качество кода / тесты)

8. **Юнит-тесты**  
   `HealthReportGenerator.calculateBloodPressureStats`, `HealthDataDeduplicator.deduplicate`, CSV-escaping — без тестов. Добавить `src/test` для ключевой логики.

9. **Проверка темной темы**  
   Проверить контраст цветов карточек и текста в тёмной теме (особенно на экранах истории и экспорта).

10. **Отслеживание импорта**  
    Добавить индикатор прогресса при импорте (сейчас работает в фоновом корутине без обратной связи, кроме финального Text-сообщения).

---

Если запустишь из другого агента — начни с раздела **2** (эмулятор с `-gpu swiftshader_indirect`), затем **3–4**. Это сэкономит время на поиск путей и параметров.