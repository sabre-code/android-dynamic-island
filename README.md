# Live Island • Dynamic Island for Android 16+

Turn a native Android Live Update on or off with one switch. On supported phones, the alert appears as a small capsule around the front camera. Live Island uses Android’s notification APIs and needs no overlay permission.

**[Download Live Island 2.3 APK](https://github.com/sabre-code/android-dynamic-island/raw/refs/heads/main/downloads/Live-Island-2.3.apk)** · [SHA-256 checksums](downloads/SHA256SUMS)

![Dynamic Island-style Android Live Update with a toggle icon and a single dot](docs/preview.png)

*Illustration based on a device screenshot, with surrounding details blurred for privacy. The phone controls the capsule’s appearance.*

## Will it work on my phone?

Live Island requires **Android 16 or newer** (API 36+). It uses public Android APIs across brands. Your phone decides whether to promote the notification and whether to show a camera capsule, a status bar chip or a regular notification. Support for swiping between alerts varies by device.

## Install and use

1. Download the APK and follow Android’s installation prompts. Keep Play Protect enabled. If installation is blocked, stop and review the warning.
2. Open **Live Island**, turn on **Island Live Alert** and allow notifications.
3. If prompted, tap the status message to check Live Updates or Live Alerts in system settings.
4. Tap the notification to reopen the switch. Turn it off to cancel the alert.

The app checks Android’s promotion flag after posting and on reopening. If you dismiss the notification, switch off and on to post it again. The app does not start automatically after reboot.

Version 2.3 updates the app name and retains the existing package ID for in-place upgrades. The APK is non-debuggable and uses the same development signing certificate as earlier 2.x builds. The private key is excluded from this repository.

## Build and test

Install JDK 17, Android SDK Platform 36 and Build Tools 35.0.0. Set ANDROID_HOME or add sdk.dir to local.properties.

```sh
./gradlew :live:testDebugUnitTest :live:lintDebug :live:assembleDebug
adb install -r live/build/outputs/apk/debug/live-debug.apk
```

Android requires the same signing key for in-place updates. Debug builds on another machine may use a different key.

The unit tests cover notification access, dismissal, promotion and switch state. On a phone, also check that tapping the alert opens the switch, a concurrent Clock timer keeps working and turning Island off removes only its own notification.

## Privacy

The app asks for notification posting and promotion. It uses no overlay, notification reader, camera, network access or analytics. The switch preference is stored on the device.
