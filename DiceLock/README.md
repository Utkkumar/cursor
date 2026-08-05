# DiceLock

DiceLock is a production-ready Android application that reduces social media addiction through gamified dice rolls, daily time limits, and behavior-change challenges.

## Features

- Onboarding with required permissions (Accessibility, Usage Access, Overlay, Notifications)
- App selection, automatic multi-dice assignment, and daily time allocation
- Dice roll intercept flow with mismatch handling and premium Roll Again
- Accessibility-based foreground app monitoring and overlay lock when time expires
- Daily midnight reset via WorkManager
- Statistics, achievements, smart weighted rolls, and Challenge Mode
- Material Design 3 UI with Material You, glassmorphism cards, and splash screen

## Tech Stack

| Layer | Technology |
|-------|------------|
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt |
| Database | Room |
| Preferences | DataStore |
| Background | WorkManager |
| Async | Coroutines + Flow |

## Project Structure

```
app/src/main/java/com/dicelock/
├── data/           # Room, DataStore, repository implementations
├── domain/         # Models, repository interfaces, use cases
├── presentation/   # Compose UI, ViewModels, navigation, theme
├── service/        # Accessibility service, overlay controller
├── worker/         # Daily reset and notification workers
├── di/             # Hilt modules
└── util/           # Dice logic, permissions, formatting
```

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for detailed architecture notes.

## Requirements

- Android Studio Ladybug (2024.2+) or newer
- JDK 17
- Android SDK 35
- Physical device or emulator running Android 8.0 (API 26)+

## Installation

1. Clone the repository
2. Open the `DiceLock` folder in Android Studio
3. Sync Gradle
4. Run on a device or emulator

```bash
cd DiceLock
./gradlew assembleDebug
```

Install the debug APK:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Release APK

```bash
./gradlew assembleRelease
```

Sign the release build with your keystore before publishing to Google Play.

## First-Run Setup

1. Complete onboarding
2. Grant Accessibility, Usage Access, Overlay, and Notification permissions
3. Select apps to control
4. Review dice assignments (auto-generated, supports unlimited apps)
5. Set daily minute limits per app

## Testing

```bash
./gradlew test
./gradlew connectedAndroidTest
```

## Permissions

| Permission | Purpose |
|------------|---------|
| Accessibility Service | Detect foreground app launches |
| Usage Access | Track screen time |
| Overlay | Show time-up lock screen |
| Notifications | Daily wellness reminders |

## Premium Features (Demo Toggle in Settings)

- Roll Again once per day
- Custom dice themes
- Cloud sync and multiple profiles
- AI productivity insights

## License

MIT
