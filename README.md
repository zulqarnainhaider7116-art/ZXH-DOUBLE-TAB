# ZXH Double Tap

A free, ad-free native Android utility by **ZXH-OFFICIAL**.

## Project
- Kotlin + Jetpack Compose (native Android; no WebView)
- Package: `com.zxh.official.doubletap`
- Min SDK: 26 (Android 8.0)
- Compile / target SDK: 35
- Java: 17
- Light white + blue interface
- No ads, analytics, network permission, or subscription SDKs

## Current functionality
1. **Double-tap to lock:** Double-tap the large lock card inside the app. Android's Device Administrator permission must first be explicitly approved by the user. The app then calls `DevicePolicyManager.lockNow()`.
2. **Double-tap to wake:** This is controlled by the phone's display firmware. The app provides a shortcut to Android Settings and explains that the XOS built-in gesture must be enabled if the firmware offers it.

## Important limitation
This version does **not** detect double taps globally on the launcher or over other apps. It deliberately avoids an always-on overlay or Accessibility Service. Wake gestures cannot be enabled by an ordinary third-party app if the phone firmware does not expose them.

## Build
Open this repository in Android Studio with JDK 17 and Android SDK Platform 35. Build with Gradle 8.9:
```bash
gradle :app:assembleDebug
```
APK output: `app/build/outputs/apk/debug/app-debug.apk`.

A GitHub Actions workflow is included to compile the debug APK automatically on pushes and pull requests.

## Verification status
The repository contains the Android source and configuration. Static source/XML checks have been performed, but a successful Gradle build and real-device test are **not yet confirmed**. Do not treat this as a release-ready APK until CI build and Infinix device testing both pass.
