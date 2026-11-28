# TrackerApp

A small Android app (Kotlin + Jetpack Compose, Material 3) that tracks your device's location, shows live status, keeps a history, and has an SOS button that shares your last known position.

![UI preview](preview.png)

*The image is a rendered mock-up of the screens, not an emulator screenshot.*

## Features

- **Login** – enter your name to start.
- **Home** – status card with latitude, longitude, tracking status (ON/OFF) and battery level; Start/Stop tracking, History, Settings, SOS.
- **Live tracking** – uses Android's built-in `LocationManager` (GPS and network providers). Asks for location permission at runtime.
- **History** – list of recorded points (newest first, last 500 kept in memory).
- **SOS** – saves an SOS entry and opens the share sheet with a Google Maps link to your last position.
- **Settings** – update interval (5 / 15 / 30 / 60 s), clear history, log out.

## Project structure

```
app/src/main/java/com/example/trackerapp/
├── MainActivity.kt          # entry point, hosts AppNavigation
├── AppNavigation.kt         # NavHost + routes (login, home, history, settings)
├── TrackerViewModel.kt      # all state, location listener, battery, SOS
├── permisiion/LocationPermission.kt
├── components/              # TopBar, TrackerButton, StatusCard, TrackerCard
├── screens/                 # Login, Home, Tracker (history), Settings
└── ui/theme/                # Material 3 theme
```

## Requirements

- Android Studio (recent version supporting AGP 9.x) with Android SDK 36 installed
- JDK 17+ (bundled with Android Studio)
- Device or emulator running Android 8.1 (API 27) or newer

## Run it

**Android Studio:** open the `TrackerApp-master` folder, let Gradle sync, pick a device/emulator, press **Run ▶**.

**Command line:**

```bash
./gradlew assembleDebug          # APK at app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # install on a connected device/emulator
```

### Testing location on an emulator

Open the emulator's **Extended controls (⋯) → Location**, set a point or play a route, then tap **Start Tracking** in the app and grant the permission.

## Notes

- History is held in memory only and is cleared when the app process is killed. Persisting it (Room / DataStore) is a natural next step.
- Tracking runs only while the app is open; background tracking would need a foreground service and the background-location permission.
- Login is a local name entry only, with no backend.
