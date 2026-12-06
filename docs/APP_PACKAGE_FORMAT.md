# Rustite Android App Package Contract (Draft 0.1)

## Scope
Rustite targets Android phones and tablets only. A `.rustite.html` file is a **launch descriptor**, not a browser page and not executable HTML. In this draft it uses a simple UTF-8 `key = value` format.

## Descriptor
Required fields:
- `name`: display name
- `version`: descriptor format version; currently `1`
- `package`: Android application ID of an installed, launchable app

Optional fields:
- `language`: `java`, `cpp`, `rust`, or `python` (informational in 0.1)
- `entry`: relative source entry path (informational in 0.1)

Example:
```ini
name = Hello Rustite
version = 1
language = java
entry = src/MainActivity.java
package = dev.example.hello
```

## Runtime behavior in 0.1
The Rustite launcher validates the descriptor and asks Android to launch the named installed package. It does not install APKs, compile code, interpret source, or run commands from a descriptor. If the package is absent or has no launch activity, Rustite reports that clearly.

## Future package archive
A future `.rustite` archive may contain a descriptor, resources, language-specific build output, and metadata. It must have a defined manifest, content hashes, signing identity, Android permission declarations, and compatibility requirements before installation or execution is implemented. The extension and archive layout are not finalized in 0.1.

## Security requirements
- Never evaluate descriptor text as HTML, JavaScript, shell commands, or source code.
- Resolve only normalized paths contained within the package root.
- Require explicit Android permissions and user consent where applicable.
- Verify package signatures and artifact integrity before install/launch integration.
- Treat language and entry values as metadata until a compiler/runtime pipeline exists.

## Compatibility
Unknown keys, duplicate keys, malformed values, invalid package IDs, and path traversal entries should be rejected. `version = 1` describes this descriptor contract; future incompatible formats must use a new version.