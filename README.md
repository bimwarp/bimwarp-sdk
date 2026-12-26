<p align="center">
  <a href="https://bimwarp.com">
    <img src="assets/logo.png" alt="Bimwarp" width="68" />
  </a>
</p>

<h1 align="center">Bimwarp Pure-Rust BIM & CAD SDK</h1>

<p align="center">
  <strong>One ~7-11 MB Pure-Rust Engine. 16+ Native BIM & CAD Formats. 14 Language Bindings. Zero Cloud Lock-In. Save 80%+ TCO.</strong>
</p>

<p align="center">
  <a href="https://github.com/bimwarp/bimwarp-sdk/releases/latest"><img src="https://img.shields.io/github/v/release/bimwarp/bimwarp-sdk?style=flat-square&color=0071e3&label=Release" alt="Release" /></a>
  <a href="https://bimwarp.com"><img src="https://img.shields.io/badge/Formats-16%2B%20Native%20BIM%20%26%20CAD-0f766e?style=flat-square" alt="16+ Formats" /></a>
  <a href="https://bimwarp.com/docs"><img src="https://img.shields.io/badge/Bindings-14%20Languages-1d4ed8?style=flat-square" alt="14 Bindings" /></a>
  <a href="https://bimwarp.com"><img src="https://img.shields.io/badge/Engine-Pure%20Rust%20(~7--11%20MB)-1d1d1f?style=flat-square" alt="Pure Rust" /></a>
  <a href="https://bimwarp.com/portal"><img src="https://img.shields.io/badge/Licensing-Air--Gapped%20Ed25519-059669?style=flat-square" alt="Air-Gapped" /></a>
  <a href="https://bimwarp.com/portal"><img src="https://img.shields.io/badge/Free%20Trial-60%20Days%20(%240)-2563eb?style=flat-square" alt="60-Day Free Trial" /></a>
  <a href="https://bimwarp.com/#download"><img src="https://img.shields.io/badge/Desktop%20Viewer-100%25%20Free-10b981?style=flat-square" alt="Free Viewer" /></a>
</p>

<p align="center">
  <a href="https://bimwarp.com"><strong>Website</strong></a> |
  <a href="https://bimwarp.com/#download"><strong>Free Desktop & Web Viewer</strong></a> |
  <a href="https://bimwarp.com/viewer?tour=1"><strong>Live 3D Demo</strong></a> |
  <a href="https://bimwarp.com/portal"><strong>60-Day Free Trial</strong></a> |
  <a href="https://bimwarp.com/docs"><strong>Docs</strong></a> |
  <a href="./examples/"><strong>10 Sample Projects</strong></a>
</p>

<p align="center">
  <a href="README.md"><strong>English</strong></a> |
  <a href="README-vi.md">Tiếng Việt</a> |
  <a href="README-ko.md">한국어</a> |
  <a href="README-ja.md">日本語</a> |
  <a href="README-zh.md">简体中文</a> |
  <a href="README-de.md">Deutsch</a> |
  <a href="README-fr.md">Français</a> |
  <a href="README-es.md">Español</a> |
  <a href="README-pt.md">Português</a> |
  <a href="README-ar.md">العربية</a>
</p>

<p align="center">
  <a href="https://bimwarp.com">
    <img src="assets/hero-banner.png" alt="Bimwarp Pure-Rust BIM & CAD SDK" width="100%" />
  </a>
</p>

> **Why pay six-figure per-format C++ contracts or per-token cloud taxes?** Claim a **60-day full-featured evaluation key (`BWLIC-v2`) with zero credit card** at [bimwarp.com/portal](https://bimwarp.com/portal) and parse your first `.rvt`, `.nwd`, `.ifc`, or `.dwg` in under 60 seconds.

---

## Why Engineering Teams Switch in 1 Afternoon

| Capability | Bimwarp SDK v1.0 | Legacy C++ Toolkits | Cloud-Locked APIs |
| :--- | :--- | :--- | :--- |
| Binary Footprint | **~7-11 MB (Single Rust Lib)** | 300-800 MB DLLs | Cloud upload required |
| 16+ Native Formats | **All Included (0 Add-On Fees)** | Billed per format | Per-job token tax |
| Cloud / Data Privacy | **100% Local & Air-Gapped** | License daemon / dongle | Forced third-party cloud |
| Mobile, Unity & Web | **14 Native Bindings (JSI/FFI/WASM)** | Desktop-heavy / fragmented | Web-only thin viewers |
| Zero-Copy Engine Hooks | **`BwOutputSinkV1` Direct Pointers** | Heavy intermediate copies | Proprietary cloud format |
| Total Cost of Ownership | **Save 80%+ TCO (0% Royalty)** | $25K-$150K+/yr + royalties | Unpredictable usage bills |

---

## 16+ Native BIM, CAD, Civil, MCAD & LiDAR Formats

| Domain | Supported Format Icons | What Bimwarp Extracts Natively |
| :--- | :--- | :--- |
| **BIM Models** | <img src="assets/formats/rvt.svg" alt="RVT" height="22" align="absmiddle" /> <img src="assets/formats/rfa.svg" alt="RFA" height="22" align="absmiddle" /> <img src="assets/formats/nwd.svg" alt="NWD" height="22" align="absmiddle" /> <img src="assets/formats/nwc.svg" alt="NWC" height="22" align="absmiddle" /> <img src="assets/formats/ifc.svg" alt="IFC" height="22" align="absmiddle" /> | 3D B-Rep geometry, families, spatial hierarchy, levels, PBR materials, full BIM properties & 2D sheets |
| **2D/3D CAD & Civil** | <img src="assets/formats/dwg.svg" alt="DWG" height="22" align="absmiddle" /> <img src="assets/formats/dxf.svg" alt="DXF" height="22" align="absmiddle" /> <img src="assets/formats/xml.svg" alt="XML" height="22" align="absmiddle" /> <img src="assets/formats/dgn.svg" alt="DGN" height="22" align="absmiddle" /> | Vector polylines, hatches, blocks, layouts, Civil 3D corridors, LandXML alignments & infrastructure surfaces |
| **MCAD & 3D Mesh** | <img src="assets/formats/step.svg" alt="STEP" height="22" align="absmiddle" /> <img src="assets/formats/iges.svg" alt="IGES" height="22" align="absmiddle" /> <img src="assets/formats/3dm.svg" alt="3DM" height="22" align="absmiddle" /> <img src="assets/formats/skp.svg" alt="SKP" height="22" align="absmiddle" /> <img src="assets/formats/jt.svg" alt="JT" height="22" align="absmiddle" /> <img src="assets/formats/glb.svg" alt="GLB" height="22" align="absmiddle" /> <img src="assets/formats/usdz.svg" alt="USDZ" height="22" align="absmiddle" /> | Exact NURBS/B-Rep solids, assembly trees, architectural models, glTF 2.0 & Apple USDZ pipelines |
| **LiDAR Point Clouds** | <img src="assets/formats/las.svg" alt="LAS" height="22" align="absmiddle" /> <img src="assets/formats/e57.svg" alt="E57" height="22" align="absmiddle" /> | Multi-million-point RGB/intensity clouds with spatial indexing and out-of-core streaming |

---

## Everything Shipped & Production-Ready Today

- **Zero-Copy Custom Output Sink Hooks (`BwOutputSinkV1`):** Stream vertex, normal, UV, B-Rep edge, triangle index, PBR material, 2D sheet, and BIM property pointers directly into your own database, file format, or game engine.
- **14 Language & Platform Bindings:** C99/C11, C++17, C#/.NET 8, Unity (Mono/IL2CPP), Python (`ctypes`), Go (`cgo`), Swift (macOS/iOS/VisionOS), Kotlin/Java JNI (Android/JVM), Flutter (`dart:ffi`), Vanilla JS CDN, TypeScript/React, **React Native Zero-Copy JSI**, Delphi/Pascal, and Borland C.
- **Toggleable Responsive UI + 100% Headless Freedom:** Ship instantly with Bimwarp's Studio UI (`uiMode: "studio"`), toggle any toolbar/panel (`uiVisibility`), or go `uiMode: "headless"` for a 100% custom UI.
- **Full Context Menu & 10-Language `.bwdict` Localization:** Insert/remove context menu actions (`start`, `end`, `before:<id>`, `after:<id>`) and override UI copy live with O(1) BLAKE3-cached dictionaries (`< 100 us`).
- **100% Air-Gapped Ed25519 Licensing (`BWLIC-v2`) & Graceful `BWSTAT-v1`:** Offline hardware-bound activation for defense/VPC clusters plus polite branded license status notices for online apps.
- **Built-in 16-Tool AI / MCP Server & Annual Format SLA:** Connect AI coding/BIM agents safely over local MCP or approval-gated tunnels, backed by guaranteed annual CAD/BIM version updates.

---

## 100% Free Multi-Platform Viewer & Ecosystem

Want to test Bimwarp on your own multi-GB `.rvt`, `.nwd`, `.ifc`, or `.dwg` models right now before writing a single line of code? Try the official **[bimwarp.com](https://bimwarp.com)** platform and our **100% Free Forever Viewer**:

| Product | Direct Access | Highlights |
| :--- | :--- | :--- |
| **Web 3D & 2D Studio** | [bimwarp.com/viewer](https://bimwarp.com/viewer?tour=1) | Instant browser viewer (WebGL2 + Rust WASM), 0 install, guided interactive tour |
| **macOS Native Viewer** | [Download macOS (.dmg)](https://bimwarp.com/#download) | 12.9 MB Apple Silicon & 14.6 MB Intel, Pure-Rust Apple Metal (0 WebView, 100% offline) |
| **Windows Native Viewer** | [Download Windows (.zip / .exe)](https://bimwarp.com/#download) | 13.4 MB Portable instant launch (0 CMD popups, optional in-app installer, 100% offline) |
| **Customer Console & Docs** | [bimwarp.com/portal](https://bimwarp.com/portal) / [Docs](https://bimwarp.com/docs) | Self-serve 60-day trial keys, Air-Gapped activator, VAT billing & 1,990+ technical FAQs |

---

## 60-Second Verified Quickstarts

### macOS (Apple Silicon / Intel) & Linux (`x86_64`)
```bash
curl -fsSL https://raw.githubusercontent.com/bimwarp/bimwarp-sdk/main/install.sh | bash
```
Or target a specific platform (`macos-arm64`, `macos-universal`, `linux-x86_64`, `android-arm64-v8a-gradle`, `android-multiabi-gradle`, `ios-arm64`, `ios-xcframework`):
```bash
BIMWARP_TARGET=macos-universal BIMWARP_DEST=./bimwarp-sdk \
  curl -fsSL https://raw.githubusercontent.com/bimwarp/bimwarp-sdk/main/install.sh | bash
```

### Windows (`x86_64` & `ARM64` MSVC)
```powershell
Invoke-WebRequest -Uri "https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.0.0/bimwarp-sdk-v1.0.0-windows-x86_64.zip" -OutFile "bimwarp-sdk-win64.zip"
Expand-Archive -Path "bimwarp-sdk-win64.zip" -DestinationPath ".\bimwarp-sdk" -Force
```

### Python (`pip`) & Go (`go get`)
```bash
pip install "git+https://github.com/bimwarp/bimwarp-sdk.git@main#subdirectory=bindings/python"
go get github.com/bimwarp/bimwarp-sdk/bindings/go@main
```

### Vanilla JS / Direct CDN (Zero Bundler)
```html
<script src="https://cdn.jsdelivr.net/gh/bimwarp/bimwarp-sdk@main/cdn/v1.0.0/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://bimwarp.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    uiMode: "studio", // or "headless" for 100% custom UI
    locale: "en",
    customStrings: { "en": { "ctx.zoomTo": "Focus Element" } },
    contextMenu: {
      add: [{ item: { id: "create-rfi", label: "Create RFI" }, position: { at: "before", targetId: "hide-object" } }],
      remove: ["toggle-ghost"],
    },
    onSelection: (sel) => console.log("Selected:", sel),
    onLicenseStatusChange: (notice) => console.log("License:", notice),
  });
</script>
```

---

## 10 Ready-to-Run Sample Projects (`examples/`)

Clone this repository and run real tested starter projects across desktop, server, web, and physical mobile devices (all scrubbed of secrets and bound strictly to public ABI v1):

| Sample Project | Stack | What It Demonstrates |
| :--- | :--- | :--- |
| [`examples/web-cdn`](./examples/web-cdn/) | `HTML / JS CDN` | Zero-bundler 3D viewer, `studio`/`headless` UI toggle, custom Context Menu & i18n |
| [`examples/python-cli`](./examples/python-cli/) | `Python 3.9+ (`ctypes`)` | Convert `.rvt`/`.nwd`/`.ifc`/`.dwg`, zero-copy mesh streaming & property search |
| [`examples/go-server`](./examples/go-server/) | `Go (`cgo`)` | High-throughput 100% offline air-gapped server conversion worker |
| [`examples/csharp-dotnet`](./examples/csharp-dotnet/) | `C# / .NET 8` | Native P/Invoke conversion & `BWREQ-v2` hardware activation token |
| [`examples/c-zerocopy-hook`](./examples/c-zerocopy-hook/) | `C99 / C11` | `BwOutputSinkV1` zero-copy pointers straight into custom engine or DB |
| [`examples/flutter`](./examples/flutter/) | `Flutter / Dart FFI` | Direct `dart:ffi` native mobile & desktop integration (0 MethodChannel overhead) |
| [`examples/react-native`](./examples/react-native/) | `React Native JSI` | Zero-copy `ArrayBuffer` geometry streaming over Hermes JSI |
| [`examples/unity`](./examples/unity/) | `Unity C# (IL2CPP/Mono)` | Native plugin loader for Digital Twin & AEC Unity scenes |
| [`examples/mobile-ios`](./examples/mobile-ios/) | `iOS Swift (SceneKit/Metal)` | Full tested iPhone/iPad viewer with multi-touch, ViewCube, Inspector & Settings |
| [`examples/mobile-android`](./examples/mobile-android/) | `Android (OpenGL ES / JNI)` | Full tested ARM64 Android viewer with multi-touch, ViewCube, Inspector & Settings |

---

## Transparent Pricing & 60-Day Free Trial

Start free for 60 days with zero credit card at **[bimwarp.com/portal](https://bimwarp.com/portal)** (`$0` forever for verified `.edu` students & researchers):

| Tier | Price (USD) | Included |
| :--- | :--- | :--- |
| **Student & Academic** | **$0 / 12 mo** | Verified `.edu` / GitHub Student Pack, non-commercial local SDK |
| **Viewer PRO / Team** | **$19/mo** ($149/yr) / **$75/mo** (5 seats) | Live Share Pro (25 guests), 3D Clash/Diff, Excel BOQ, 16 AI/MCP tools |
| **Indie / Desktop SDK** | **$149/mo** ($1,428/yr) | 2 dev seats (CI/CD exempt), all 16+ formats, 0% royalty, offline `BWLIC-v2` |
| **SaaS & AI Commercial** | **$349/mo** ($3,588/yr) | 5 dev seats, unlimited cloud worker pods, AI/MCP ($0 token tax), origin-locked Web Embed |
| **Pro All-Platform & Air-Gap** | **$699/mo** ($7,188/yr) | 15 dev seats, all 14 bindings (iOS/Android/Flutter/RN/Unity), 5 Air-Gapped clusters |
| **Enterprise Perpetual** | **$15,900 one-time** | 100 seats, perpetual fallback forever + 1yr upgrades, optional $3,500/yr maintenance, 4h SLA |
| **OEM Global Partner** | **$29,900 / yr** | 250+ seats, unlimited worldwide OEM redistribution, 0% royalty, source escrow option |

---

## Star History & Community

If Bimwarp saves your engineering team weeks of CAD integration work, consider giving this repo a **Star** so more AEC & Digital Twin builders can discover it.

<p align="center">
  <a href="https://star-history.com/#bimwarp/bimwarp-sdk&Date">
    <img src="https://api.star-history.com/svg?repos=bimwarp/bimwarp-sdk&type=Date" alt="Bimwarp SDK Star History" width="760" />
  </a>
</p>

---

## Security, Licensing & Contact

All binaries are reproducible, stripped, fat-LTO hardened, and published exclusively via GitHub Actions with verifiable [`SHA256SUMS.txt`](./SHA256SUMS.txt). See [`SECURITY.md`](./SECURITY.md), [`LICENSE-TRIAL-NONCOMMERCIAL.md`](./LICENSE-TRIAL-NONCOMMERCIAL.md), [`LICENSE-COMMERCIAL.md`](./LICENSE-COMMERCIAL.md), and [`LICENSE-VIEWER-FREE.md`](./LICENSE-VIEWER-FREE.md). Questions or enterprise procurement: **[hi@bimwarp.com](mailto:hi@bimwarp.com)**.
