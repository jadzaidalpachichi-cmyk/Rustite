# Rustite Android (only supported device target)

Rustite targets Android phones and tablets only. The launcher uses Android's document picker and can receive a `.rustite.html` file through an Android VIEW intent.

## Build

Install Android Studio with Android SDK 35 and JDK 17+, then open this `android/` folder and build the `app` module.

## Important runtime distinction

A descriptor may declare an app implemented in Java, C++, Rust, or Python. Android does **not** support treating arbitrary source files as desktop executables:

- Java code must be packaged into Android bytecode and use Android-compatible APIs.
- C++ and Rust code must be compiled for Android ABIs and packaged as JNI shared libraries.
- Python requires a bundled Android-compatible interpreter/runtime.
- The descriptor identifies an app/package entry; it is not a mechanism for compiling untrusted source on the tablet.

This commit establishes the Android-only shell and file-opening flow. It does not yet implement language bridges, app packaging, rendering, or a sandbox. Do not claim the full multi-language runtime is complete until those components are built and tested.
