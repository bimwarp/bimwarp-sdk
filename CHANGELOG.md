# Changelog

All notable releases of the **Bimwarp CAD & BIM SDK** follow [SemVer 2.0](https://semver.org/) with strict **C-ABI v1** binary backward compatibility across all `1.x` releases.

## v1.0.0 (2026-12-25) — Commercial GA
- **Added — Multi-Platform Native SDK:** Prebuilt dynamic and static libraries for Windows (`x86_64`), Linux (`x86_64` & `ARM64`), macOS Universal, iOS/VisionOS (`XCFramework`), Android (`.aar`), and Web (`WASM32` + WebGL2).
- **Added — 12 Language Bindings:** C, C++, C#/.NET, Python, Go, Swift, Kotlin, JavaScript (CDN), TypeScript, React Native Zero-Copy JSI, Delphi / Free Pascal, and Borland C.
- **Added — Custom Output Sink Hooks:** Zero-copy `BwOutputSinkV1` streaming directly into custom formats or databases.
- **Added — Canonical `.bwpack` + `.bwpr` Storage API:** Memory-mapped AABB spatial queries and SQLite WAL FTS5 sub-millisecond property search.
- **Added — Progress & `.bwdict` Localization:** 10 built-in languages + BLAKE3-hashed binary cache for custom JSON overrides.
- **Added — Offline Air-Gapped Licensing (`BWLIC-v2`):** Hardware-bound Ed25519 activation with zero outbound network access.
- **Improved — CAD & BIM Precision:** Upgraded STEP UV-trimmed NURBS CDT, IGES Type 144 trimming, Rhino 3DM v6/v7/v8 meshes, MicroStation DGN V8 graphics, SketchUp scenes, and Civil 3D corridors.
