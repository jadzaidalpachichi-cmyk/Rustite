# Rustite

Rustite is an Android-only native-first app runtime concept. Its `.rustite.html` files are launch descriptors—not ordinary HTML pages. The goal is to open an app descriptor and launch an Android-packaged app whose implementation can use Java, C++, Rust, or Python through platform-compatible runtimes.

## Prototype status
This is a starter launcher, not a complete browser engine. It currently launches a process using installed language tools. UI rendering, browser navigation, runtime APIs, sandboxing, and file association are future work.

## Android target
The supported device family is Android only (phones and tablets). The Android app shell lives in `android/`; see [Android build and runtime notes](android/README.md). The old Rust command-line launcher is a prototype, not a supported device runtime.

Descriptor format (UTF-8 key/value, comments with #):
```ini
name = Hello Rustite
language = python
entry = hello.py
```

On Android, source code must be compiled and packaged for Android: Java as Android bytecode, C++/Rust as ABI-specific JNI libraries, and Python with a bundled Android-compatible runtime. The descriptor itself does not compile or run arbitrary source.

## Tablet support

Rustite is being designed tablet-first, with Android tablets as the first target: adaptive portrait/landscape layouts, touch-friendly controls, split-screen support, and keyboard/stylus access. The current launcher is desktop-only; there is **not an Android APK yet**. See [Tablet Support](docs/TABLET_SUPPORT.md) for the implementation plan.

## Vision
Rustite aims to become a native application browser/runtime where a launcher file opens an app implemented outside the web stack. Roadmap: Android shell, graphics/UI API, language bridges, permission model/sandbox, app packaging, and Android file association.
