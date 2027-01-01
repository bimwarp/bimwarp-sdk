# Bimwarp Unity SDK Sample (`BimwarpDemo`)

Zero-dependency native BIM/CAD loader for Unity 2022.3+ (Built-in, URP, HDRP; Mono & IL2CPP across Windows, macOS, Linux, iOS, and Android).

## Quick Start

1. Add `com.bimwarp.sdk` in Unity Package Manager (`Add package from disk...` pointing to `package.json`).
2. Copy the platform native library into `Plugins/<Platform>/`:
   - Windows x64: `bimwarp_sdk.dll`
   - macOS Universal/ARM64: `libbimwarp_sdk.dylib`
   - Linux x64/ARM64: `libbimwarp_sdk.so`
   - Android arm64-v8a: `libbimwarp_sdk.so`
   - iOS arm64: `libbimwarp_sdk.a` (statically linked via `__Internal`)
3. Import **Bimwarp 3D BIM Loader Demo** from Package Manager Samples.
4. Attach `BimwarpSceneLoader` to an empty GameObject, attach `BimwarpOrbitCamera` and `BimwarpPropertyHud` to your Main Camera.
5. Set `licenseKeyOrPath` (`BWLIC-v2.*` or `.bwlic` path) and `modelFilePath` (e.g. `sample_box.ifc`, `.rvt`, `.nwd`, `.dwg`, `.step`), then press **Play**.

## Multi-View Full Convert & Coordination APIs

```csharp
using var session = new BimwarpUnitySession(licenseKey, Application.persistentDataPath);

// Full multi-view conversion with shared-index visibility deltas (zero duplicate geometry)
session.ConvertFile("tower.rvt", "out_bwpack", BwExportFormat.Bwpack, BwConvertFlags.AllViews);

// Local clash detection, Rev1 vs Rev2 diff, and Excel BOQ export
string clashJson = session.RunClashJson("arch.rvt", "mep.rvt", toleranceMm: 10.0);
string diffJson  = session.RunDiffJson("rev1.ifc", "rev2.ifc");
session.ExportBoq("tower.rvt", "boq.xlsx", BwBoqFormat.Xlsx);
```

## Running Automated Unity NUnit Tests

Open **Window > General > Test Runner > PlayMode / EditMode** and run `Bimwarp.Unity.Tests.BimwarpSdkTests` to verify C-ABI struct alignment, strict default-deny licensing, and 50-cycle leak-free handle disposal.
