# Rustite on Tablets

Rustite's first tablet target is **Android tablets**. The current Rust launcher is a desktop prototype; it does not yet run as an Android app. This document defines the tablet port so we do not mistake a command-line demo for tablet support.

## Tablet experience

- Design for landscape and portrait, including split-screen and resizable windows.
- Use touch-sized controls (at least 48 dp), visible focus, and keyboard support.
- Keep the app library and launch action simple: browse, open, back, and app details.
- Support stylus and external keyboard without requiring either.
- Respect system insets, display cutouts, and Android back navigation.
- Use adaptive layouts: compact navigation on narrow widths, persistent side navigation on wide screens.

## Architecture

1. **Android shell:** a native Android application owns the screen, app library, file picker, lifecycle, and permissions.
2. **Rustite descriptor:** keep the existing UTF-8 `.rustite.html` key/value descriptor format as a manifest-like file, not a web page.
3. **Runtime boundary:** replace desktop process launching with a platform runtime interface. Android cannot assume that `c++`, `rustc`, `python`, or `javac` are installed or can be launched like desktop tools.
4. **Packaged apps:** tablet builds should use signed, packaged runtime components and explicit capabilities. Do not execute arbitrary downloaded code.
5. **Rendering:** choose a native Android UI/rendering backend first; add a cross-platform graphics API behind an interface later.

## Build status

This is a design/implementation checklist, not a claim that an Android APK exists. The current `src/main.rs` launcher remains desktop-only and is not sandboxed. Tablet support is complete only after an Android project can build, install, and pass touch/layout tests on an emulator and a physical tablet.

## Suggested milestones

- [ ] Create Android app shell and Gradle build
- [ ] Add adaptive tablet navigation and app library
- [ ] Open/import Rustite descriptors using Android's document picker
- [ ] Define packaged runtime and capability permissions
- [ ] Add safe execution model (no unrestricted downloaded code)
- [ ] Test portrait, landscape, split-screen, keyboard, and stylus
