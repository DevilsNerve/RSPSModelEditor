# Xyren Model Editor

Reviewed and repaired source for Xyren Model Editor, derived from the Suics RSPS model editor, decompiled with Vineflower 1.12, and rebuilt for Java 17.

## Changes in this build

- Uses the product title `Xyren Model Editor - by DevilsNerve`.
- Loads standard Trinity/317 textures without the startup crash.
- Decodes Trinity item definitions with the correct opcode widths.
- Searches item, object, and NPC names and resolves their referenced model IDs.
- Remembers the last valid cache directory.
- Wires every File menu action:
  - **Load cache** validates and switches caches while closing old file handles.
  - **Settings** opens the embedded Preferences panel.
  - **Save** accepts an optional model ID, writes the cache, creates a model backup, and reports success or failure.
- Runs on Java 17+ through the included launcher.

## Repository layout

- `src/main/java/editor` — 181 decompiled application source files.
- `src/main/resources` — FXML, CSS, and texture resources.
- `diagnostics` — startup, cache, search, menu, and isolated-save probes.
- `build.ps1` — compiles the intentionally modified classes and overlays them on an original JAR.
- `build-java17.ps1` — normalizes the original Java 15 preview marker for Java 17 compatibility.
- `run-xyren.cmd` — Java 17 launcher with persistent logs.

## Build

Requirements:

- Windows PowerShell 5.1 or newer.
- A JDK containing `java.exe`, `jar.exe`, and `javap.exe`.
- A locally supplied original `Suics Editor.jar`. The original binary is deliberately not committed.

Download and verify the pinned Eclipse compiler:

```powershell
.\setup-tools.ps1
```

Then build with an explicit original JAR path:

```powershell
.\build.cmd -OriginalJar "C:\path\to\Suics Editor.jar"
```

Alternatively, place it at `original\Suics Editor.jar` and run `build.cmd` without arguments.

The Java 17-compatible output is:

```text
dist\Xyren Model Editor - DevilsNerve Java17.jar
```

Launch it with:

```powershell
.\run-xyren.cmd
```

## Decompiler limitation

The complete source tree is retained for review, but it is not treated as a clean full-source build. A full compilation probe found 48 decompiler-induced source errors. The build therefore recompiles only the nine reviewed classes that were intentionally changed and preserves the remaining original application bytecode.

## Security and provenance

The application classes were manually and statically reviewed. No process execution, network connection, credential access, persistence, dynamic class loading, or encrypted payload behavior was found. The verified rebuilt artifact also passed Microsoft Defender with no threats detected. See [SECURITY.md](SECURITY.md) for scope and limitations.

The upstream JAR was unsigned and carried cracked-build provenance. A clean review and antivirus result reduce risk but do not prove that a binary is trustworthy. Build from a copy and keep backups of any cache you edit.
