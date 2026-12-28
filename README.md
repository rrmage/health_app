# Health Monitor - Android Application

Health tracking app for blood pressure, blood sugar, uric acid monitoring, and medication management.

## Features
- Blood pressure, blood sugar, and uric acid tracking with history and date-range search
- Medication management with stock tracking and intake history
- Low stock, purchase, and scheduled measurement reminders
- Multi-language support (English, Russian, Ukrainian, Korean, Chinese) and theme customization
- XML data export and import with validation

## Requirements
- **JDK 17** (`sourceCompatibility = JavaVersion.VERSION_17`)
- **Android SDK**: `compileSdk = 36` (`compileSdkMinor = 1`), `buildToolsVersion = "36.1.0"`, `targetSdk = 34`, `minSdk = 26`
- Set `sdk.dir` in `local.properties` (e.g. `sdk.dir=D\:\\AndroidSdk`)

## Build & Run (Android)
```bash
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```

### Emulator Tip (Windows / Intel Iris Xe)
If the Android emulator hangs on a black screen or splash screen with the default `gfxstream` backend, start it with ANGLE/auto fallback or restart it cleanly:
```bash
emulator -avd <avd_name> -gpu angle_indirect -no-snapshot-load
```

## Web Prototype (Optional)
The repository root also contains a Vite + React web prototype (`package.json`):
```bash
npm install
npm run dev
```
