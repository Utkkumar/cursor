# DiceLock for iOS

DiceLock iOS is an App Store–compliant companion app that brings the DiceLock experience to iPhone and iPad. Because iOS does not allow third-party apps to intercept or block other apps like Android’s Accessibility Service, the iOS version uses an **intentional companion flow**: open DiceLock, roll the dice, then launch your selected app.

## Features

- Onboarding and notification permissions
- App selection from popular social apps catalog
- Automatic multi-dice assignment (unlimited apps)
- Daily time allocation with midnight reset
- Home dashboard with remaining time and progress ring
- Secure dice roll flow with mismatch handling
- Session timer while using a selected app
- Statistics, achievements, settings, and Challenge Mode
- SwiftUI + Material-inspired dark UI

## Requirements

- macOS with **Xcode 15+**
- iOS **17.0+** (SwiftData)
- iPhone or iPad simulator, or a physical device

## How to test on iOS

### 1. Open in Xcode

```bash
open DiceLockiOS/DiceLock.xcodeproj
```

Or in Xcode: **File → Open** → select the `DiceLockiOS` folder.

### 2. Select a run destination

- Choose an **iPhone simulator** (e.g. iPhone 16), or
- Connect your iPhone and select it (enable Developer Mode on device if prompted)

### 3. Configure signing

1. Select the **DiceLock** target
2. Open **Signing & Capabilities**
3. Choose your **Team** (Apple ID / developer account)
4. Xcode will manage provisioning automatically for local testing

### 4. Run

Press **⌘R** or click the **Run** button.

### 5. First launch

1. Complete onboarding
2. Allow notifications
3. Select apps → review dice assignment → set daily minutes
4. From Home, tap an app to roll the dice
5. Tap **Start** to open the app via URL scheme (if installed)

## Run unit tests

In Xcode: **⌘U**

Or from Terminal:

```bash
xcodebuild test \
  -project DiceLockiOS/DiceLock.xcodeproj \
  -scheme DiceLock \
  -destination 'platform=iOS Simulator,name=iPhone 16'
```

## iOS vs Android differences

| Feature | Android | iOS |
|---------|---------|-----|
| Auto-intercept apps | ✅ Accessibility Service | ❌ Not allowed |
| Overlay lock | ✅ | ❌ Not allowed |
| Companion dice roll | ✅ | ✅ |
| Daily limits & stats | ✅ | ✅ |
| Challenge Mode | ✅ | ✅ |
| Open target app | Direct launch | URL scheme if installed |

For strict blocking on iOS, Apple’s **Screen Time / Family Controls** APIs require a special entitlement from Apple and are not included in this companion build.

## Project structure

```
DiceLockiOS/
├── DiceLock.xcodeproj
├── DiceLock/
│   ├── DiceLockApp.swift
│   ├── Models/
│   ├── Services/
│   ├── ViewModels/
│   ├── Views/
│   ├── Theme/
│   └── Resources/
├── DiceLockTests/
└── docs/
```

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for architecture notes.

## Build for device / TestFlight

1. Set signing team and bundle ID
2. **Product → Archive**
3. Upload via **Organizer → Distribute App**

## Troubleshooting

| Issue | Fix |
|-------|-----|
| Signing errors | Select a valid Team in Signing & Capabilities |
| App won't open Instagram etc. | Target app must be installed; URL scheme must be registered in Info.plist |
| SwiftData errors on older iOS | Requires iOS 17+ |
| Tests fail to launch | Ensure simulator name exists or use a connected device |
