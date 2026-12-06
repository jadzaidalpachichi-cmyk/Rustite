# Rustite Android App API — Draft

Rustite applications should be native Android applications. The initial runtime target is an ordinary signed Android APK with a launchable Activity; the Rustite descriptor points to its application ID.

## Minimum app contract
- A unique Android application ID (for example `dev.example.hello`).
- A launcher Activity.
- Standard Android lifecycle behavior and native Android UI.
- A signed installable APK built with Android Gradle Plugin.

## Language backends (planned)
- **Java:** compile Java/Kotlin to DEX and package as APK.
- **C++:** compile Android NDK shared libraries and expose a documented JNI boundary.
- **Rust:** compile for Android ABIs and expose a documented JNI/FFI boundary.
- **Python:** bundle a maintained Android-compatible interpreter; provide a restricted bridge to native app APIs.

## Not yet implemented
No Rustite SDK artifact, source-to-APK compiler, Python embedding, C++/Rust bridge, custom app installer, or runtime sandbox is present yet. These are separate milestones and must be built and device-tested before being described as supported.