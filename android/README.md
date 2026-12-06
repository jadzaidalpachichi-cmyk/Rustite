# Rustite Browser for Android

Rustite is an Android-only browser for phones and tablets. It opens directly into a browser—there is no setup wizard, descriptor file, or document picker.

## Build

Requirements: JDK 17, Android SDK platform 35/build tools 35.0.0, and Gradle 8.9.

```sh
gradle :app:assembleDebug
```

The debug APK output is `app/build/outputs/apk/debug/app-debug.apk`.

## Browser behavior

- Starts on the web home page.
- Address bar accepts website addresses and search terms.
- Back, Home, and Reload controls.
- Android System WebView renders websites.
- JavaScript, DOM storage, and automatic image loading are enabled.
- Supports Android 8.0 (API 26) and newer.

## App identity

- Display name: Rustite Browser
- Android application ID: `dev.rustite.browser`

The browser does not use descriptor files or a custom document format.
