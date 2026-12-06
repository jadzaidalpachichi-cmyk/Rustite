# Rustite Browser

Rustite is an **Android-only web browser** built into a native Android APK. Install the app and start browsing immediately—there is no descriptor file, project file, or special HTML file to select.

## Current Android app

- Opens directly to the web.
- Includes an address/search bar, Back, Home, and Reload controls.
- Uses Android System WebView to display websites.
- Supports JavaScript and DOM storage for modern websites.
- Works on Android phones and tablets (Android 8.0 / API 26 or newer).

## Build

The Android project is in `android/`. It uses JDK 17, Android SDK 35, and Gradle 8.9.

Build a debug APK with:

```sh
gradle :app:assembleDebug
```

The APK is created at `android/app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions automatically builds the Android debug APK when Android source or the workflow changes. Download the `rustite-browser-android-apk` artifact from the successful workflow run.

## Project scope

Rustite is currently a simple embedded Android browser. It does not require or load Rustite descriptors, and it is not currently a source-code compiler or multi-language app runtime.
