# Security review

## Scope

The review covered all 216 `editor.*` application classes from the supplied JAR. Vineflower 1.12 generated 181 Java source files for manual and pattern-based inspection. Bundled third-party libraries were inventoried but were not exhaustively source-audited.

## Findings

No application-class indicators were found for:

- process, shell, PowerShell, or command execution;
- sockets, HTTP clients, or outbound network connections;
- credential, browser, clipboard, or token access;
- startup persistence or scheduled tasks;
- dynamic class loading or embedded encrypted payloads.

Observed file access was consistent with model, texture, cache, image, preference, backup, and log handling. `System.exit(0)` is used by the normal JavaFX close handler.

## Rebuilt artifact verification

The repaired Java 17 JAR was checked for duplicate archive entries, unexpected application class versions, stale cracked-build branding, and process/network/dynamic-loader strings. Microsoft Defender engine `1.1.26060.3008`, signature `1.455.182.0`, reported no threats on July 17, 2026.

Verified artifact SHA-256:

```text
7A80FADBB432B64535E3AFD48A3AC6F35946EF8A95C8EFD1D75F5453A6AC402D
```

## Limitations

The supplied upstream JAR was unsigned and had cracked-build provenance. Static review and antivirus scanning cannot guarantee that software is safe. The original JAR and rebuilt binaries are intentionally excluded from this repository. Build from a copy, retain cache backups, and review changes before using Save against valuable data.
