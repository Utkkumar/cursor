# DiceLock Architecture

## Overview

DiceLock follows **Clean Architecture** with **MVVM** on the presentation layer. Dependencies point inward: UI → Domain → Data.

```
┌─────────────────────────────────────────────┐
│              Presentation                    │
│  Compose Screens · ViewModels · Navigation │
└─────────────────────┬───────────────────────┘
                      │
┌─────────────────────▼───────────────────────┐
│                  Domain                      │
│     Use Cases · Models · Repository IF     │
└─────────────────────┬───────────────────────┘
                      │
┌─────────────────────▼───────────────────────┐
│                   Data                       │
│  Room · DataStore · Repository Impl · Utils  │
└─────────────────────────────────────────────┘
```

## Layers

### Presentation

- **Compose screens** for onboarding, setup, home, dice roll, statistics, achievements, settings, and challenge mode
- **ViewModels** expose `StateFlow` to UI and delegate business logic to use cases
- **Navigation** uses a single `NavHost` with route-based flow control

### Domain

- **Use cases** encapsulate single responsibilities (`RollDiceUseCase`, `ResetDailyDataUseCase`, etc.)
- **Repository interfaces** define contracts without Android dependencies
- **Models** are immutable Kotlin data classes

### Data

- **Room** stores controlled apps, unlock history, daily usage, achievements, lifetime stats, and skip stats
- **DataStore** stores user settings and onboarding state
- **Repositories** map entities ↔ domain models

## Key Flows

### App Intercept Flow

1. `DiceLockAccessibilityService` detects foreground package change
2. If package is controlled, launch `MainActivity` with dice roll route
3. `RollDiceUseCase` performs cryptographically secure roll (optionally weighted)
4. On match, user taps Start and app launches via `OverlayController`
5. On mismatch, user can open selected app, roll again (premium), or exit

### Time Tracking Flow

1. Accessibility service calls `SessionRepository.onAppForeground()` when controlled app opens
2. On background switch, elapsed time is persisted to Room
3. When remaining minutes reach zero, overlay shows "Time's Up"

### Daily Reset Flow

1. `DailyResetWorker` runs every 24 hours aligned to midnight
2. Resets remaining minutes and roll-again flag
3. Lifetime statistics are preserved

## Dependency Injection

Hilt modules in `di/AppModule.kt`:

- `DatabaseModule` — Room database singleton
- `AppModule` — `SecureDiceRoller`
- `RepositoryModule` — Binds repository interfaces to implementations

## Security & Randomness

- Dice rolls use `SecureRandom` via `SecureDiceRoller`
- Smart mode applies weighted selection based on remaining time while preserving fairness

## Testing Strategy

| Type | Target |
|------|--------|
| Unit | Dice assignment, secure roller, time formatter, ViewModels |
| Repository | Room DAO integration (extend with in-memory DB tests) |
| UI | Compose `MainActivity` launch smoke test |
| Accessibility | Manual verification on device with service enabled |

## Extension Points

- Add billing module for real premium unlock
- Replace step simulation with `Health Connect` or `SensorManager` step counter
- Add Firebase/cloud sync repository implementation behind existing interfaces
- Widgets via Glance using `DashboardRepository`
