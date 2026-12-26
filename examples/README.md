# Bimwarp SDK Sample Projects

Ready-to-run starter projects verified against the public **Bimwarp SDK v1.0.0** C-ABI (`include/bimwarp.h`) and language bindings (`bindings/`).

> Need a license key? Claim an instant **60-day free trial (`BWLIC-v2`)** with zero credit card at [https://bimwarp.com/portal](https://bimwarp.com/portal).

| Sample Project | Platform / Language | Highlights |
| :--- | :--- | :--- |
| [`web-cdn`](./web-cdn/) | Vanilla HTML + JS CDN | Zero-bundler 3D viewer, `uiMode: "studio" / "headless"`, custom Context Menu, custom i18n |
| [`python-cli`](./python-cli/) | Python 3.9+ (`ctypes`) | Convert `.rvt`/`.nwd`/`.ifc`/`.dwg`, zero-copy mesh streaming, property JSON search |
| [`go-server`](./go-server/) | Go (`cgo`) | High-throughput air-gapped BIM conversion worker with `BWLIC-v2` |
| [`csharp-dotnet`](./csharp-dotnet/) | C# / .NET 8 | Native P/Invoke conversion & offline `BWREQ-v2` hardware request |
| [`c-zerocopy-hook`](./c-zerocopy-hook/) | C99 (`BwOutputSinkV1`) | Stream vertex/index/material/property pointers directly into your own engine |
| [`flutter`](./flutter/) | Flutter / Dart FFI | Direct `dart:ffi` native mobile & desktop integration (zero MethodChannel overhead) |
| [`react-native`](./react-native/) | React Native (JSI) | Zero-copy `ArrayBuffer` geometry streaming via `global.__BimwarpJSI` |
| [`unity`](./unity/) | Unity C# (IL2CPP / Mono) | Native plugin loader for building Unity Digital Twin & AEC apps |
| [`mobile-ios`](./mobile-ios/) | iOS Swift (SceneKit / Metal) | Complete native iPhone/iPad viewer with multi-touch, ViewCube, Inspector & Settings |
| [`mobile-android`](./mobile-android/) | Android Java/Kotlin (OpenGL ES) | Complete native Android viewer with multi-touch, ViewCube, Inspector & Settings |

## Quick Setup

1. Download the prebuilt native library for your OS:
   ```bash
   curl -fsSL https://raw.githubusercontent.com/bimwarp/bimwarp-sdk/main/install.sh | bash
   ```
2. Export your 60-day trial or commercial key:
   ```bash
   export BIMWARP_LICENSE_KEY="BWLIC-v2...."
   ```
3. Open any folder above and follow its quickstart steps.
