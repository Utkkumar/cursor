# DiceLock Installation Guide

## Android Studio

1. Install [Android Studio](https://developer.android.com/studio) with SDK Platform 35
2. Open **File → Open** and select the `DiceLock` directory
3. Wait for Gradle sync to finish
4. Connect a physical device with USB debugging enabled, or create an emulator (API 26+)
5. Click **Run ▶**

## Command Line

Ensure `ANDROID_HOME` is set and platform-tools are on your PATH.

```bash
cd DiceLock
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Required Device Setup

After install, grant all permissions during onboarding:

1. **Accessibility** — Settings → Accessibility → DiceLock → Enable
2. **Usage Access** — Settings → Special app access → Usage access → DiceLock
3. **Display over other apps** — Allow overlay permission
4. **Notifications** — Allow on Android 13+

Without these permissions the app will not proceed past onboarding.

## Troubleshooting

| Issue | Fix |
|-------|-----|
| Gradle sync fails | Use JDK 17 and Android Gradle Plugin 8.7+ |
| Accessibility not detected | Toggle service off/on; verify service name in settings |
| Overlay not showing | Re-grant "Display over other apps" |
| Build fails on icons | Sync project; adaptive icons require API 26+ (matches minSdk) |

## Play Store Checklist

- Replace demo premium toggle with Play Billing
- Add privacy policy for usage/accessibility data
- Provide accessibility service justification in store listing
- Test on multiple OEM devices (Samsung, Pixel, Xiaomi)
