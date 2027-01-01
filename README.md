<div align="center">

<a href="https://bimwarp.com">
  <img src="docs/assets/banner-sdk-2x.png" alt="Bimwarp Pure-Rust CAD & BIM SDK" width="100%" />
</a>

<br />

# Bimwarp Multi-Platform CAD & BIM SDK

**Zero-dependency, 100% Pure-Rust CAD, BIM & LiDAR SDK for Desktop, Mobile, Server & Web**

[![Latest Release](https://img.shields.io/badge/release-v1.2.3%20(Build%208)-0071e3?style=flat-square)](https://github.com/bimwarp/bimwarp-sdk/releases/latest)
[![Linux RVT Quickstart CI](https://github.com/bimwarp/bimwarp-sdk/actions/workflows/linux-rvt-quickstart-ci.yml/badge.svg)](https://github.com/bimwarp/bimwarp-sdk/actions/workflows/linux-rvt-quickstart-ci.yml)
[![Platforms](https://img.shields.io/badge/platforms-9%20Native%20Targets-10b981?style=flat-square)](#9-platform-sdk-downloads)
[![Bindings](https://img.shields.io/badge/bindings-20%20Languages-6366f1?style=flat-square)](#20-language-bindings)
[![ABI](https://img.shields.io/badge/C--ABI-v1%20Drop--In%20Stable-0ea5e9?style=flat-square)](https://bimwarp.com/changelog)
[![Air-Gapped](https://img.shields.io/badge/licensing-100%25%20Air--Gapped%20Ed25519-f59e0b?style=flat-square)](https://bimwarp.com/portal)

[Website](https://bimwarp.com) | [Pricing](https://bimwarp.com/pricing) | [Linux .RVT Quickstart (CI Verified)](examples/linux-rvt-quickstart/README.md) | [Documentation](https://bimwarp.com/docs) | [Free 3D Viewer](https://bimwarp.com/viewer) | [60-Day Free Trial](https://bimwarp.com/portal) | [AI / MCP Bridge](https://bimwarp.com/docs/mcp) | [Changelog](https://bimwarp.com/changelog)

**Languages:** **English** | [Tiếng Việt](docs/i18n/README.vi.md) | [한국어](docs/i18n/README.ko.md) | [日本語](docs/i18n/README.ja.md) | [简体中文](docs/i18n/README.zh.md) | [Deutsch](docs/i18n/README.de.md) | [Français](docs/i18n/README.fr.md) | [Español](docs/i18n/README.es.md) | [Português](docs/i18n/README.pt.md) | [العربية](docs/i18n/README.ar.md)

</div>

---

## Why Bimwarp SDK?

Bimwarp replaces heavy legacy C++ CAD toolkits and metered cloud-conversion APIs with a single, hardened **Pure-Rust C-ABI v1** library that parses, converts, streams, clashes, diffs, and exports **16+ native BIM, CAD, MCAD, and LiDAR formats** on standard CPUs (with zero host CAD software licenses and zero cloud lock-in).

| Capability | Bimwarp SDK `v1.2.3` |
| :--- | :--- |
| **Mobile & iOS Safari Reliability** | Adaptive mobile memory budgets + pixel-exact surface pivot picking keep 4 GB phones smooth on 4 GB+ models |
| **Multi-Touch & View-Scoped Streaming** | Coupled 1:1 two-finger pan & midpoint pinch-zoom, upright orbit mode, and real-time viewport-scoped loading progress |
| **GPU-Compressed Textures** | Built-in pure-Rust **KTX2 Basis Universal** encoder cuts viewer texture VRAM **4x-8x** with pre-baked mipmaps |
| **Progressive Sharded Streaming** | Up to **295x smaller** slim manifests + CDN-cacheable spatial shards reopen 4 GB+ corridors in seconds |
| **Large-Model Speed** | Up to **4.25x faster** conversion & **2x faster** Navisworks parsing with **~50% lower peak RAM** |
| **CPU-Only Server Conversion** | Runs conversion & extraction on standard Linux/Windows/macOS CPUs and containers with **zero GPU servers** |
| **Drop-In C-ABI v1** | Guaranteed binary backward compatibility across all `1.x` releases + monotonic build numbers |
| **Custom Output Sink Hooks** | Stream meshes, PBR materials, 2D sheets & BIM properties directly into your engine or database |
| **Compact Mobile Footprint** | iOS XCFramework in just **13.0 MB**; Android 3-ABI Gradle (**13.1 MB**) with **16 KB page alignment** |
| **100% Air-Gapped Licensing** | Offline hardware-bound Ed25519 `BWLIC-v2` verification in `< 0.05 ms` with automatic drop-in license discovery |
| **Open-Standard AI / MCP** | Works out of the box with Ollama, Open WebUI, Cline, OpenCode, VS Code, Cursor, Claude & Codex |

---

## Quick Install (`latest` Alias & Pinned `v1.2.3`)

### 1. macOS / Linux / CI Auto-Installer (SHA-256 Verified)
```bash
# Always tracks the latest hardened release (currently v1.2.3 Build 8)
curl -fsSL https://dl.bimwarp.com/sdk/latest/install.sh | bash

# Or pin a specific release version
curl -fsSL https://dl.bimwarp.com/sdk/v1.2.3/install.sh | bash
```

### 2. Zero-Bundler Web CDN Embed
```html
<script src="https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://bimwarp.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless", // "studio" | "headless"
    locale: "en",
    constrainedOrbit: false,
    onSelection: (sel) => console.log("Selected:", sel),
    onViewStreamProgress: (p) => console.log("View progress:", Math.round(p.progress * 100) + "%"),
  });
</script>
```
> Multi-mirror auto-fallback loader: `https://dl.bimwarp.com/sdk/latest/bimwarp-loader.js`

---

## 9-Platform SDK Downloads

Every package includes stripped LTO native libraries, `include/bimwarp.h` & `include/bimwarp.hpp`, language bindings, and verified SHA-256 checksums ([`SHA256SUMS.txt`](https://dl.bimwarp.com/sdk/latest/SHA256SUMS.txt)).

| Platform | Architecture | Size | Direct Download (`v1.2.3`) | Global CDN Mirror |
| :--- | :--- | :---: | :--- | :--- |
| **macOS Universal** | `arm64 + x86_64` | 11.0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.3/bimwarp-sdk-v1.2.3-macos-universal.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.3/bimwarp-sdk-v1.2.3-macos-universal.tar.gz) |
| **macOS Apple Silicon** | `arm64` (M1-M4) | 5.2 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.3/bimwarp-sdk-v1.2.3-macos-arm64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.3/bimwarp-sdk-v1.2.3-macos-arm64.tar.gz) |
| **Windows x64** | `x86_64 MSVC` | 5.8 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.3/bimwarp-sdk-v1.2.3-windows-x86_64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.3/bimwarp-sdk-v1.2.3-windows-x86_64.zip) |
| **Windows ARM64** | `aarch64 MSVC` | 5.3 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.3/bimwarp-sdk-v1.2.3-windows-arm64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.3/bimwarp-sdk-v1.2.3-windows-arm64.zip) |
| **Linux x86_64** | `glibc 2.36+` Server | 6.0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.3/bimwarp-sdk-v1.2.3-linux-x86_64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.3/bimwarp-sdk-v1.2.3-linux-x86_64.tar.gz) |
| **iOS / VisionOS** | `XCFramework` (Device + Sim) | 13.0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.3/bimwarp-sdk-v1.2.3-ios-xcframework.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.3/bimwarp-sdk-v1.2.3-ios-xcframework.tar.gz) |
| **Android Gradle** | `arm64-v8a + armeabi-v7a + x86_64` | 13.1 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.3/bimwarp-sdk-v1.2.3-android-multiabi-gradle.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.3/bimwarp-sdk-v1.2.3-android-multiabi-gradle.tar.gz) |
| **Web / Browser CDN** | ES Module + Auto-Fallback | 9.5 KB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.3/bimwarp-cdn.js) | [dl.bimwarp.com/sdk/latest](https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js) |

---

## 16+ Native CAD, BIM & LiDAR Formats

| Discipline | Formats & Extensions | Version Coverage | Status |
| :--- | :--- | :--- | :---: |
| **BIM & Coordination** | Autodesk Revit (`.rvt`, `.rfa`, `.rte`, `.rft`), Navisworks (`.nwd`, `.nwc`, `.nwf`), IFC OpenBIM (`.ifc`, `.ifczip`, `.ifcxml`, `.bcf`) | Revit/NWD 2011–2026+, IFC 2x3 / 4 / 4x3 | Production |
| **2D / 3D CAD & Civil** | AutoCAD (`.dwg`, `.dxf`, `.dwt`), Civil 3D & LandXML (`.xml`, `.landxml`), MicroStation (`.dgn`, `.i.dgn`) | DWG R13–2026+, DGN V7/V8, LandXML 1.2+ | Production |
| **MCAD & NURBS** | SolidWorks & Parasolid (`.sldprt`, `.x_t`, `.xmt_txt`), STEP & IGES (`.step`, `.stp`, `.igs`), Rhino (`.3dm`), Vector PDF & QIF | SolidWorks 2011–2025, AP203/214/242, Rhino v5–v8 | Production |
| **LiDAR & Real-Time 3D** | ASTM E57, ASPRS LAS/LAZ, PTS/XYZ, glTF/GLB, OpenUSD (`.usdz`/`.usdc`), OBJ, STL, COLLADA, PLY | LAS/LAZ 1.2–1.4, glTF 2.0, OpenUSD | Production |
| **Preview Decoders** | Tekla (`.trb`), SketchUp 2021+ (`.skp`), Inventor (`.ipt`, `.iam`), Siemens JT (`.jt`), PRC (`.prc`), ReCap (`.rcp`) | Container & metadata preview (full mesh in `v1.3`) | Preview |

---

## 20 Language Bindings

All bindings live under [`bindings/`](bindings/) and target the stable C-ABI v1 surface (`include/bimwarp.h`, `include/bimwarp.hpp`):

- **Desktop, Systems & Server:** Rust (`bindings/rust/`), Zig (`bindings/zig/`), Blood (`bindings/blood/`), Odin (`bindings/odin/`), Mojo (`bindings/mojo/`), C3 (`bindings/c3/`), C (`include/bimwarp.h`), C++ (`include/bimwarp.hpp`), C# / .NET 8+ (`bindings/csharp/`), Python (`bindings/python/`), Go (`bindings/go/`), TypeScript / Node.js (`bindings/typescript/`), Delphi / Pascal (`bindings/pascal/`), Borland C (`bindings/borland/`)
- **Mobile & XR:** Swift / iOS / VisionOS (`bindings/swift/`), Kotlin / Android Gradle (`bindings/android/`, `bindings/kotlin/`), Flutter Dart FFI (`bindings/flutter/`), React Native Zero-Copy JSI (`bindings/react-native/`)
- **3D Engines & Web:** Unity C# (`bindings/unity/`), React (`bindings/react/`), Vanilla JS CDN (`bindings/web-cdn/`)

---

## Free Multi-Platform Viewers & Open-Standard AI / MCP

<div align="center">
<a href="https://bimwarp.com/viewer">
  <img src="docs/assets/banner-viewer-2x.png" alt="Bimwarp Free 3D/2D BIM & CAD Viewer" width="88%" />
</a>
</div>

- **Free Browser 3D/2D Viewer (`$0`):** Open models immediately at [bimwarp.com/viewer](https://bimwarp.com/viewer) with no sign-in required.
- **Free Native Desktop Viewer (`Bimwarp Viewer`):** Pure-Rust GPU viewer (DirectX 12 / Apple Metal) with offline viewing, Section Box, Measurements, Live Share, and built-in **16-Tool AI / MCP Server** (`http://127.0.0.1:3100/mcp`).
  - **Windows (Microsoft-Signed Installer):** [Download Installer (`.exe`)](https://get.microsoft.com/installer/download/9N1F53JGJXRG?referrer=appbadge&cid=bimwarp_github) | [Microsoft Store](https://apps.microsoft.com/detail/9N1F53JGJXRG) | `winget install 9N1F53JGJXRG`
  - **macOS & Linux:** [bimwarp.com/#download](https://bimwarp.com/#download)

---

## Licensing & Support

- **Free 60-Day Full SDK Trial & Air-Gapped Activator:** [bimwarp.com/portal](https://bimwarp.com/portal)
- **License Terms:** [Commercial SDK](licenses/LICENSE-COMMERCIAL.md) | [60-Day Trial](licenses/LICENSE-TRIAL-NONCOMMERCIAL.md) | [Free Viewer](licenses/LICENSE-VIEWER-FREE.md) | [Viewer PRO](licenses/LICENSE-VIEWER-PRO.md)
- **AI Agent Skill (`SKILL.md`):** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **Contact & Enterprise Support:** `support@bimwarp.com` | `sales@bimwarp.com` | [bimwarp.com](https://bimwarp.com)
