# Rustite Android

Rustite is an Android-only project. Its phones/tablets app currently provides a launcher and descriptor reader; it is not yet the complete app runtime.

## Build and validate

Requirements: Android Studio or Android SDK, JDK 17, and Gradle 8.9 compatible with Android Gradle Plugin 8.7.3.

From this directory, run:

```sh
gradle :app:assembleDebug
```

The debug APK output is `app/build/outputs/apk/debug/app-debug.apk`.

## Current behavior

- Opens the file picker and accepts a selected `.rustite.html` descriptor.
- Can receive a descriptor through a content-URI `ACTION_VIEW` intent.
- Parses UTF-8 key/value data, with a 64 KiB limit and basic field/path/package validation.
- Shows descriptor details and explicitly reports that runtime launch is not implemented.

## Descriptor example

```ini
name = Hello Rustite
language = java
entry = src/MainActivity.java
package = dev.example.hello
version = 1
```

Fields: `name`, `language`, `entry`, `package`, `version`. Supported language labels are Java, C++, Rust, and Python. A future package resolver must verify a signed/installed Android app package; the descriptor must never cause arbitrary source execution.

## Runtime architecture required

- Java sources: compile against Android APIs into DEX/APK.
- C++: Android NDK-built shared libraries, JNI bridge.
- Rust: Android-targeted shared libraries, JNI/FFI bridge.
- Python: embedded Android-compatible interpreter and controlled app API.

Still outstanding: app bundle format/signing, package installation/launch resolution, runtime bridges, native UI API, permissions, process isolation, and end-to-end device testing. The source tree currently does not include a tested release APK.
