# Rustite

Rustite is an **Android-only native-first app runtime**. A file ending in `.rustite.html` is a launch descriptor, not a conventional HTML website. The goal is for the Android device to open that descriptor and start its associated Rustite app.

## Current implementation

- Android project under `android/` (phones and tablets).
- Launcher screen and Android document picker.
- Reads UTF-8 descriptors, validates known fields, rejects duplicate/unknown keys, limits descriptor size, and checks relative entry paths and Android package IDs.
- Accepts a descriptor sent to Rustite through an Android `ACTION_VIEW` intent.

**Important:** This is still the launcher/descriptor foundation. It does not yet install or launch an app package, execute source, provide a Rustite UI framework, or sandbox app code. No release APK has been built or tested in this repository yet.

## Descriptor format

The descriptor is a small UTF-8 key/value manifest. Lines beginning with `#` are comments.

```ini
name = Hello Rustite
language = python
entry = app/main.py
package = dev.example.hello
version = 1
```

Allowed fields: `name`, `language`, `entry`, `package`, and `version`. Supported language labels: `java`, `cpp`, `rust`, and `python`.

## How language implementations fit Android

Android cannot directly run arbitrary desktop source files:

- **Java:** compile into Android-compatible bytecode and package it in an APK.
- **C++:** compile for Android ABIs and expose native functionality through JNI.
- **Rust:** compile for Android ABIs and expose native functionality through JNI/FFI.
- **Python:** bundle an Android-compatible interpreter and app libraries.

The descriptor must resolve to a packaged, installable Android app/runtime. It must not act as a command to compile or execute untrusted source files.

## Build

Open the `android/` directory in Android Studio with Android SDK 35 and JDK 17+. Build the `app` module. The source has not yet been verified by a successful Gradle/APK build.

## Roadmap

1. Complete and test descriptor/document handling.
2. Define Rustite app package format and signing.
3. Add a native Android app launch contract.
4. Build Java, C++/JNI, Rust/JNI, and Python runtime adapters.
5. Design the native UI API and permission model.
6. Add app isolation, package verification, and lifecycle handling.
