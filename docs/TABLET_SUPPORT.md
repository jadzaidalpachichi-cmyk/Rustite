# Android-only Rustite target

Rustite supports **Android devices only**. Android phones and tablets are the intended hardware; no desktop, iOS, or web runtime is a supported target.

## Original Rustite idea

A `.rustite.html` file is a Rustite launch descriptor, not a normal web page. Opening it should select and launch a Rustite app whose implementation can be authored in Java, C++, Rust, or Python.

Android's platform constraints mean the language implementation must be packaged for Android:
- Java: Android-compatible bytecode and APIs
- C++: NDK-built shared libraries (JNI)
- Rust: Android-targeted shared libraries (JNI/FFI)
- Python: bundled Android-compatible interpreter/runtime

The descriptor is an app entry/manifest, not a way to compile arbitrary source code on the device. Rustite should run packaged, permission-declared apps, not downloaded code with unrestricted access.

## Current implementation

The `android/` directory contains an Android app shell, launcher activity, document picker, and descriptor reader. It can receive/open a descriptor and display its name/language/entry.

**Not yet implemented:** launching packaged language modules, a native graphics/app UI API, app packaging, runtime isolation, and a complete `.rustite.html` file association. The Android project has not been built and tested into an APK in this session.

## Adaptive device UI

- Android phones and tablets, portrait and landscape
- Split-screen and resizable windows
- Touch-first controls with keyboard and stylus support
- Adaptive navigation and system insets
- Android back navigation and document picker
