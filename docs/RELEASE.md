# Релиз Health Monitor

Порядок подготовки и публикации release-сборки. По умолчанию release APK **не подписан** — для распространения нужна подпись (раздел 4).

## 1. Версия

В `app/build.gradle.kts`:

```kotlin
versionCode = 1
versionName = "1.0"
```

- `versionCode` — целое, увеличивайте на каждое публичное обновление (Android/Play требуют уникальное значение).
- `versionName` — человекочитаемое (например, `1.0.1`).
- Обновляйте также `README`/`IMPROVEMENT_PLAN` при заметном изменении функциональности.
- БД версия — 16 (`AppDatabase`); миграции v5→16 должны работать для существующих данных. Перед релизом проверьте апгрейд с тестовой базы v15/v16.

## 2. Сборка

```powershell
cd d:\workspace\HealthMonitor\health_app
.\gradlew.bat clean :app:assembleRelease --console=plain
```

Результат:

```
app/build/outputs/apk/release/app-release-unsigned.apk
app/build/outputs/apk/release/output-metadata.json
app/build/outputs/apk/release/baselineProfiles/...   # если генерируются профили
```

- Release: `isMinifyEnabled = true`, `isShrinkResources = true`, ProGuard-правила из `app/proguard-rules.pro`.
- Lint по release-сборке отключён (`checkReleaseBuilds = false`, `abortOnError = false`) — это осознанное решение для скорости; отдельно можно запустить `lint` для отчёта.
- Сборка на 4 ядрах занимает ~13 мин, основное время — R8. При параллельных сборках возможны ошибки удаления каталогов/«Missing class»; делайте одну сборку после `clean`.

Проверка артефакта:

```powershell
Get-Item app\build\outputs\apk\release\app-release-unsigned.apk | Select-Object Name,Length,LastWriteTime
```

## 3. Подпись (для распространения)

Актуальная сборка не имеет `signingConfigs`, поэтому APK unsigned. Варианты:

1. **Локальная подпись ключом отладки** (только для тестов, не для продакшена):
   ```powershell
   $key = "$env:ANDROID_HOME\..\..\debug.keystore" # если существует
   jarsigner -verbose -sigalg SHA256withRSA -digestalg SHA-256 -keystore $key app-release-unsigned.apk alias
   ```
   Точный путь/алиас зависит от среды; для постоянных сборок лучше свой ключ.

2. **Свой keystore** (рекомендуется):
   - создать/хранить keystore вне репозитория (не коммитить пароли и `.jks`);
   - добавить в `app/build.gradle.kts` `signingConfigs` (читать пароли из `local.properties`/переменных окружения, не в git);
   - указать `signingConfig` для `release`;
   - собрать `assembleRelease` — на выходе будет `app-release.apk` (подписанный).

Проверка подписи:

```powershell
# APK должен быть подписан; для release-сборки после zipalign
apksigner verify --print-certs app-release.apk
```

Не подписанный APK нельзя устанавливать поверх подписанной версии и опубликовать в Play.

## 4. zipalign и окончательный APK

- Если используете `zipalign`/`apksigner` вручную: сначала `zipalign -p -f 4 unsigned.apk aligned.apk`, затем `apksigner sign` (порядок важен: align → sign).
- AGP обычно выполняет zipalign/packaging сам; при ручной обработке следите за порядком.
- Проверьте, что в APK нужны разрешения, манифест, виджет, Health Connect-метаданные и baseline-профиль (если применяется).

## 5. Baseline Profile

- Сейчас `app/src/main/baseline-prof.txt` ручной; release-сборка может включать профили из `baselineProfiles` (сгенерированные AGP/плагином, если настроены).
- Полноценная генерация — через Macrobenchmark/`androidx.baselineprofile` (отдельный модуль/зависимости). После генерации замените/обновите `baseline-prof.txt` и проверьте размер/старт на устройстве.
- Рекомендации: R8 full mode (опционально), проверка размера release-APK, замер холодного старта.

## 6. Чексуммы и публикация

После сборки/подписи:

```powershell
Get-FileHash app\build\outputs\apk\release\app-release.apk -Algorithm SHA256
```

- Укажите хеш/размер/версию (`versionCode`/`versionName`) в заметках релиза.
- Для GitHub Releases прикрепите подписанный APK (и, если нужно, mapping-файл/ProGuard-отчёт отдельно, не в публичный релиз).
- Проверьте установку на чистом устройстве/эмуляторе: первый запуск, миграция БД (если есть обновление схемы), вход/PIN, экспорт/импорт, автобэкап, виджет.

## 7. Чеклист релиза

- [ ] Версия обновлена (`versionCode`/`versionName`).
- [ ] `:app:assembleRelease` — BUILD SUCCESSFUL на чистой сборке.
- [ ] `:app:testDebugUnitTest` — 0 failures/errors.
- [ ] Миграция БД (если изменилась схема) проверена на реальных/тестовых данных.
- [ ] Release APK подписан нужным ключом (или явно указано, что это внутренняя unsigned-сборка).
- [ ] Проверены: установка, первый запуск, PIN/биометрия, экспорт/импорт, автобэкап, виджет, Health Connect (если менялось).
- [ ] Чексумма/размер/версия зафиксированы.
- [ ] `IMPROVEMENT_PLAN.md`/документация обновлены.

## 8. Откат/миграции

- Откат ПО на старую версию возможен только при совместимой схеме БД: Room миграции однонаправленные (v16 → v15 не выполняются). Для пользователей с обновлённой БД нужна новая версия либо резервная копия/экспорт.
- Перед крупным обновлением схемы делайте резервную копию данных (XML-экспорт) и проверяйте миграцию.
- Если релиз сломан, публикуйте исправленную версию с увеличенным `versionCode`; не переиспользуйте тот же `versionCode` с другим APK.

Смежные документы: [DEVELOPMENT.md](DEVELOPMENT.md), [ARCHITECTURE.md](ARCHITECTURE.md), [PERFORMANCE.md](../PERFORMANCE.md), [README.md](../README.md).