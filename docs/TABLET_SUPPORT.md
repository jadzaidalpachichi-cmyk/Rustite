# Android phone and tablet support

Rustite Browser targets Android phones and tablets only. The app uses a native Android activity with an embedded Android System WebView.

## Current behavior

- Opens directly to the browser home page.
- Address bar supports URLs and web searches.
- Back, Home, and Reload controls.
- Website rendering is handled by Android System WebView.
- The layout uses Android views and can resize with the available screen space.

## Platform

- Minimum Android version: Android 8.0 (API 26).
- Target SDK: Android 15 (API 35).
- Java and Kotlin compilation target: JVM 17.

## Scope

Rustite is currently a browser, not a descriptor launcher, compiler, or general-purpose app runtime.
