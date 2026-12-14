# Island for Android 16+

A one-switch Kotlin app for native Android Live Updates. It uses Android’s public notification APIs and **works independently of OnePlus APIs**. The installed name is OnePlus Island for historical reasons.

## Install on Android 16 or newer

**[Download Island 2.2 APK](https://github.com/sabre-code/oneplus-island/raw/refs/heads/main/downloads/Island-2.2.apk)** · [SHA-256 checksum](downloads/SHA256SUMS)

Open the downloaded APK and follow Android’s installation prompts. Keep Play Protect enabled. If installation is blocked, stop and review the warning. The installed app is called **OnePlus Island**.

This experimental APK is non-debuggable and uses the development signing certificate from the earlier 2.x builds. The private key is excluded from this repository. Future updates signed with another key will require uninstalling this build first.

![Earlier Island switch and OxygenOS Live Alert with surrounding details blurred](docs/preview.png)

*Illustration recreated from earlier screenshots with personal details blurred. Version 2.2 calls the switch “Island Live Alert” and replaces “Island is on” with a dot.*

## Compatibility

Version 2.2 requires Android 16 (API 36) or newer. A OnePlus 13R running OxygenOS displayed a camera capsule during testing of an earlier 2.x build. Other devices may show a status chip, a lock-screen notification or only an ordinary notification. The phone decides whether to promote the update, how it looks and whether swiping between alerts is available. A static switch status may be ineligible for promotion.

## Use

1. Open OnePlus Island, turn on **Island Live Alert** and allow notifications.
2. If prompted, tap the status message to check Live Updates or Live Alerts in system settings.
3. Tap the notification to reopen the switch. Turn it off to cancel the alert.

The app checks Android’s promotion flag after posting and when reopened. It cannot confirm that the phone is drawing a camera capsule. The compact title is a single dot. The animation runs inside the app. If you dismiss the notification, switch off and on to post it again. The app does not start automatically after reboot.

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
