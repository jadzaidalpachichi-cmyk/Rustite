# Rustite

Rustite is an **Android-only native-first app runtime**. A `.rustite.html` file is a launch descriptor, not a conventional HTML website. The intended experience is to open the descriptor and launch its associated native Android app.

## What is implemented now

- Android launcher screen and document picker.
- UTF-8 descriptor parser with a 64 KiB limit, known-field/duplicate checks, language validation, relative-entry validation, and Android package-ID validation.
- Android content-URI `ACTION_VIEW` support for the descriptor extension.
- If the descriptor contains a `package` field, Rustite attempts to launch that installed Android app.

This is an early launcher prototype. It does **not** yet create/install app packages, compile source code, provide a Rustite native UI framework, or sandbox app code. A successful APK build/device test has not yet been confirmed; a GitHub Actions build workflow has been added.

## Descriptor and package contract

The current descriptor is a UTF-8 key/value file despite the `.rustite.html` suffix. The format and security boundary are documented in [App Package Format Draft 0.1](docs/APP_PACKAGE_FORMAT.md); the proposed native app requirements are in [Android App API Draft](docs/ANDROID_APP_API_DRAFT.md). These are design drafts, not a finalized executable bundle specification.


```ini
name = Hello Rustite
language = python
entry = app/main.py
package = dev.example.hello
version = 1
```

Allowed keys: `name`, `language`, `entry`, `package`, `version`. Languages: `java`, `cpp`, `rust`, `python`.

## Language support on Android

The app source must be packaged for Android:

- Java: Android-compatible bytecode in an APK.
- C++: Android NDK library with JNI.
- Rust: Android-targeted native library with JNI/FFI.
- Python: bundled Android-compatible interpreter/runtime.

A descriptor is a manifest for an installed package; it must not compile or execute arbitrary source code from the file.

## Build

Open `android/` in Android Studio with Android SDK 35 and JDK 17. See [Android instructions](android/README.md). The CI workflow builds a debug APK and uploads it as an artifact when the workflow completes successfully.

See [Android example descriptor](examples/hello/Hello.rustite.html).

## Roadmap

App bundle/signing format, robust package resolution, language adapters, native UI API, permission model, isolation, and end-to-end Android testing.
