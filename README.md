# Rustite

Rustite is an experimental native-first app runtime. Its `.rustite.html` files are launch descriptors—not HTML pages. The runtime reads the descriptor and starts an app written in C++, Rust, Python, or Java.

## Prototype status
This is a starter launcher, not a complete browser engine. It currently launches a process using installed language tools. UI rendering, browser navigation, runtime APIs, sandboxing, and file association are future work.

## Run
Install Rust stable and Python 3, then:

```sh
cargo run -- examples/hello.rustite.html
```

Descriptor format (UTF-8 key/value, comments with #):
```ini
name = Hello Rustite
language = python
entry = hello.py
```

Paths resolve relative to the descriptor. Supported languages: python, cpp, rust, java. C++ uses c++, Rust uses rustc, Java uses javac/java. Only launch trusted apps: the prototype runs with your current OS user permissions and is not sandboxed.

## Tablet support

Rustite is being designed tablet-first, with Android tablets as the first target: adaptive portrait/landscape layouts, touch-friendly controls, split-screen support, and keyboard/stylus access. The current launcher is desktop-only; there is **not an Android APK yet**. See [Tablet Support](docs/TABLET_SUPPORT.md) for the implementation plan.

## Vision
Rustite aims to become a native application browser/runtime where a launcher file opens an app implemented outside the web stack. Roadmap: desktop shell, graphics/UI API, inter-language bridge, permissions/sandbox, packaging, and system file association.
