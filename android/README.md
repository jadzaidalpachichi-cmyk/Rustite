# Rustite Android

Rustite is Android-only (phones and tablets). The Android app currently provides a descriptor inspector and launcher; it is not yet a complete multi-language runtime.

## Build
Requirements: JDK 17, Android SDK platform 35/build tools 35.0.0, and Gradle 8.9 compatible with Android Gradle Plugin 8.7.3.
```sh
gradle :app:assembleDebug
```
The debug APK output is `app/build/outputs/apk/debug/app-debug.apk`.

## Current behavior
- Opens a document picker for `.rustite.html` descriptors and accepts Android `ACTION_VIEW` content URIs.
- Reads UTF-8 descriptor text with a 64 KiB size limit.
- Validates supported language labels, relative entry paths, and Android package IDs.
- Displays descriptor metadata and launches the matching **already-installed** Android package when a launch activity is available.
- Does not compile, install, or execute source code from the descriptor.

## Package specification
See [`docs/APP_PACKAGE_FORMAT.md`](../docs/APP_PACKAGE_FORMAT.md) for descriptor format 0.1 and security requirements, and [`docs/ANDROID_APP_API_DRAFT.md`](../docs/ANDROID_APP_API_DRAFT.md) for the native app contract.

An example descriptor is in `examples/hello/Hello.rustite.html`. Despite the extension, the current file is key/value metadata, not an HTML document.

## Planned backend work
Java-to-DEX/APK packaging, C++ NDK/JNI, Rust Android JNI/FFI, embedded Python, permission handling, signed package verification, and end-to-end device tests remain future work. The repository does not yet contain a tested release APK.