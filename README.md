# ZXH Double Tap

A free, ad-free native Android utility with five selectable light themes.

## Features
- Five light themes: Ocean, Mint, Lavender, Peach, and Classic.
- Selected theme is saved locally and restored on next launch.
- Double-tap the in-app lock card to lock the device after enabling Android Device Administrator permission.
- One-tap lock button.
- Shortcut to Android Settings for the phone's built-in double-tap-to-wake gesture.
- No ads, analytics, INTERNET permission, overlay, or background service.

## Important behavior limits
- Double-tap-to-lock currently works on the in-app lock card only. It does not detect taps globally on the launcher or over other apps.
- Double-tap-to-wake is controlled by the phone firmware (such as Infinix XOS). This app only opens Settings; it cannot wake a screen while the display is off or force-enable a firmware gesture.
- Device Administrator permission is requested only to use Android's documented `DevicePolicyManager.lockNow()` API. The user can revoke it from Android settings.

## Build
Open this project in Android Studio and run:
```bash
gradle :app:assembleDebug
```
The GitHub Actions workflow also builds a debug APK on pushes to `main`.

## Verification status
Source and configuration have been committed. An APK is not considered verified until the Android build workflow succeeds and the app is tested on a physical device.
