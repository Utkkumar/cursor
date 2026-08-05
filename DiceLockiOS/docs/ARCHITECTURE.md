# DiceLock iOS Architecture

## Stack

- **SwiftUI** for UI
- **SwiftData** for persistence (`@Model` entities)
- **UserDefaults** for settings via `SettingsStore`
- **UserNotifications** for daily reminders
- **MVVM** with `AppViewModel` coordinating navigation and business logic

## Layers

```
Views (SwiftUI)
    ↓
AppViewModel
    ↓
DataRepository + SettingsStore + SessionTracker
    ↓
SwiftData (ModelContext)
```

## iOS-specific design

Unlike the Android app, iOS cannot monitor foreground apps in the background. The iOS app therefore:

1. Shows a curated catalog of popular social apps
2. Requires the user to open DiceLock and roll before launching via URL scheme
3. Tracks session time while DiceLock knows a session is active
4. Shows a time-up screen when the session expires

This is the App Store–compliant approach for digital wellness companions.

## Data models

- `ControlledAppModel` — selected apps, dice mapping, daily limits
- `UnlockRecordModel` — roll history
- `DailyUsageModel` — per-day aggregates
- `AchievementModel` — gamification badges
- `LifetimeStatsModel` — long-term stats

## Future enhancements

- Widgets (WidgetKit) showing remaining time
- Live Activities for active session countdown
- HealthKit step count for Challenge Mode
- Family Controls entitlement for deeper Screen Time integration (requires Apple approval)
