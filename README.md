<p align="center">
  <img src="assets/banner.png" alt="Bimwarp Pure-Rust Multi-Platform BIM & CAD SDK" width="100%" />
</p>

<h1 align="center">Bimwarp Multi-Platform BIM &amp; CAD SDK (v1.0.0)</h1>

<p align="center">
  <strong>One Compact Pure-Rust Engine. 16+ Native BIM &amp; CAD Formats. Zero-Copy Custom Hooks. Toggleable Responsive UI &amp; Air-Gapped Ed25519 Licensing.</strong>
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

---

## Why Engineering Teams Choose Bimwarp

Traditional CAD and BIM interoperability toolkits rely on multi-hundred-megabyte legacy C++ DLLs, expensive per-format add-on contracts, cloud token lock-in, and fragile license daemons. **Bimwarp** replaces that stack with **one compact (~7–11 MB), memory-safe Pure-Rust binary** and a stable **C-ABI v1** surface:

- **16+ Native BIM, CAD, Civil, MCAD & LiDAR Formats** parsed natively with zero desktop CAD software required.
- **14 Language & Platform Bindings:** C, C++, C#/.NET, Unity, Python, Go, Swift (macOS/iOS/VisionOS), Kotlin/Java JNI (Android/JVM), Flutter/Dart FFI, JavaScript CDN, TypeScript/React, **React Native Zero-Copy JSI**, Delphi / Free Pascal, and Borland C.
- **Toggleable Responsive UI + 100% Custom Component Freedom:** Ship with Bimwarp's responsive default Studio UI (`uiMode: "studio"`), toggle individual panels/toolbars via `uiVisibility`, or switch to zero-chrome `uiMode: "headless"` to build 100% bespoke UI backed by complete typed events.
- **Full Custom Context Menu API:** Add, edit, remove, or replace context menu items at exact positions (`start`, `end`, `index`, `before:<id>`, `after:<id>`) across Web, Android, and iOS.
- **Thorough Custom Localization:** 10 built-in locales plus runtime `customStrings` overrides and O(1) BLAKE3-cached `.bwdict` binary dictionaries (`< 100 µs` load).
- **Zero-Copy Custom Output Sink Hooks (`BwOutputSinkV1`):** Stream vertex, normal, index, PBR material, 2D sheet, and BIM property pointers directly into your own file format, game engine, or database.
- **100% Air-Gapped Offline Licensing (`BWLIC-v2`) & Graceful Suspension Notices:** Hardware-bound Ed25519 signatures with optional signed online status checks (`BWSTAT-v1`) that render a polite branded lock notice on app restart if a license is suspended, never a crash or cryptic error code.

---

## Verified 1-Command Public Installers

Every command below is tested directly against this public repository and GitHub Releases (`v1.0.0`) with mandatory SHA-256 verification:

### macOS (Apple Silicon) & Linux (`x86_64`) Native C-ABI SDK
```bash
curl -fsSL https://raw.githubusercontent.com/bimwarp/bimwarp-sdk/main/install.sh | bash
```
Or pin a target explicitly (`macos-arm64`, `macos-universal`, `linux-x86_64`, `android-arm64-v8a-gradle`, `android-multiabi-gradle`, `ios-arm64`, `ios-xcframework`):
```bash
BIMWARP_TARGET=macos-universal BIMWARP_DEST=./bimwarp-sdk \
  curl -fsSL https://raw.githubusercontent.com/bimwarp/bimwarp-sdk/main/install.sh | bash
```

### Windows (`x86_64` & `ARM64` MSVC)
```powershell
# Windows x86_64
Invoke-WebRequest -Uri "https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.0.0/bimwarp-sdk-v1.0.0-windows-x86_64.zip" -OutFile "bimwarp-sdk-win64.zip"
Expand-Archive -Path "bimwarp-sdk-win64.zip" -DestinationPath ".\bimwarp-sdk" -Force

# Windows ARM64 (Snapdragon X / Win11 ARM)
Invoke-WebRequest -Uri "https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.0.0/bimwarp-sdk-v1.0.0-windows-arm64.zip" -OutFile "bimwarp-sdk-win-arm64.zip"
Expand-Archive -Path "bimwarp-sdk-win-arm64.zip" -DestinationPath ".\bimwarp-sdk" -Force
```

### Python (`pip` Direct from GitHub)
```bash
pip install "git+https://github.com/bimwarp/bimwarp-sdk.git@main#subdirectory=bindings/python"
```

### Go (`go get` Direct from GitHub)
```bash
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
    customStrings: { en: { "ctx.zoomTo": "Focus Element" } },
    contextMenu: {
      add: [{ item: { id: "create-rfi", label: "Create RFI" }, position: { at: "before", targetId: "hide-object" } }],
      remove: ["toggle-ghost"],
    },
    onSelection: (sel) => console.log("Selected:", sel),
    onContextMenuAction: (ev) => console.log("Menu action:", ev),
    onLicenseStatusChange: (notice) => console.log("License status:", notice),
  });
</script>
```

### Unity (Package Manager Git URL)
Add this Git URL in **Unity Package Manager > Add package from git URL**:
```text
https://github.com/bimwarp/bimwarp-sdk.git?path=/bindings/unity
```

### Android (Kotlin JNI + UI Kit) & iOS (Swift + XCFramework)
- **Android:** Download `bimwarp-sdk-v1.0.0-android-multiabi-gradle.tar.gz` from Releases and include [`bindings/android/`](bindings/android/) (`BimwarpSdk.kt` + `BimwarpUIConfig.kt`).
- **iOS / macOS / VisionOS:** Download `bimwarp-sdk-v1.0.0-ios-xcframework.tar.gz` from Releases and include [`bindings/swift/`](bindings/swift/) (`BimwarpSDK.swift` + `BimwarpUIConfig.swift`).

---

## Supported Native Formats (16+)

| Category | Formats | Extensions | Highlights |
| :--- | :--- | :--- | :--- |
| **BIM Authoring** | Revit, Navisworks, OpenBIM IFC | `.rvt`, `.rfa`, `.nwd`, `.nwc`, `.ifc` | Native B-Rep/mesh extraction, IFC2x3 / IFC4 / IFC4X3, full Psets, levels, viewpoints, 4+ GB HLOD streaming |
| **2D / 3D CAD & Civil** | AutoCAD, Civil 3D, LandXML, MicroStation | `.dwg`, `.dxf`, `.xml`, `.dgn` | 2D sheets & modelspace separation, SHX/Unicode fonts, Civil 3D corridors/TIN surfaces, DGN V7/V8 |
| **MCAD & NURBS** | STEP, IGES, Rhino 3DM, SketchUp, JT | `.stp`, `.step`, `.igs`, `.iges`, `.3dm`, `.skp`, `.jt` | AP203/AP214/AP242 UV-trimmed NURBS CDT, IGES Type 144 trimming, Rhino v6/v7/v8 meshes |
| **3D Mesh & LiDAR** | glTF, USD, COLLADA, OBJ, STL, PLY, Point Clouds | `.glb`, `.gltf`, `.usdz`, `.dae`, `.obj`, `.stl`, `.ply`, `.las`, `.laz`, `.e57` | PBR materials, embedded/external textures, octree streaming for large LiDAR scans |

---

## Public C-ABI v1 Function Reference (`include/bimwarp.h`)

Every struct carries `struct_size` and `abi_version` (`1`), guaranteeing strict SemVer 2.0 backward compatibility across all `1.x` binaries.

| Group | Functions |
| :--- | :--- |
| **Lifecycle & Memory** | `bw_sdk_version`, `bw_sdk_abi_version`, `bw_sdk_build_timestamp`, `bw_string_free` |
| **Session, Licensing & Graceful Suspension** | `bw_session_create`, `bw_session_destroy`, `bw_session_license_info`, `bw_session_apply_status_verdict`, `bw_session_license_notice_json`, `bw_license_generate_request`, `bw_license_check_upgrade` |
| **Conversion & Hooks** | `bw_session_set_locale`, `bw_convert_file`, `bw_convert_file_with_progress`, `bw_convert_with_sink` |
| **Canonical WarpPack Storage** | `bw_pkg_open`, `bw_pkg_close`, `bw_pkg_get_stats`, `bw_pkg_query_aabb`, `bw_pkg_get_element_props_json`, `bw_pkg_search_props_json` |

---

## AI Coding Agent Skill (`SKILL.md` & `llms.txt`)

Give your AI assistant (**Claude Code, Codex, Antigravity, ChatGPT, Grok**) instant knowledge of the Bimwarp SDK:
- **Skill URL:** `https://raw.githubusercontent.com/bimwarp/bimwarp-sdk/main/skills/bimwarp-sdk/SKILL.md`
- **Website Docs & `llms.txt`:** `https://bimwarp.com/docs` and `https://bimwarp.com/llms.txt`

---

## Licensing & Commercial Plans

- **60-Day Free Evaluation:** Full-feature non-commercial trial key issued at [bimwarp.com/portal](https://bimwarp.com/portal?mode=register). See [`LICENSE-TRIAL-NONCOMMERCIAL.md`](LICENSE-TRIAL-NONCOMMERCIAL.md).
- **Student & Academic (`$0 / 12 months`):** Verified `.edu` / GitHub Student Pack for personal workstation research & coursework (non-commercial, no SaaS hosting).
- **Commercial Tiers:** Starter (`$119/mo`), SaaS Commercial (`$299/mo`), Pro Multi-Platform (`$599/mo`), Enterprise Perpetual (`$15,900` one-time), and Lifetime OEM (`$29,900` one-time). CI/CD runners and cloud autoscaling pods are unlimited & exempt from developer seat counts. See [`LICENSE-COMMERCIAL.md`](LICENSE-COMMERCIAL.md).
- **Free Native Desktop Viewer:** Free personal & evaluation viewer under [`LICENSE-VIEWER-FREE.md`](LICENSE-VIEWER-FREE.md).
- **Partner & Affiliate Program:** Referred buyers receive **10% OFF** their subscription; partners earn **20% recurring commission for 12 months**.

---

## Contact & Legal Notice

- **General & Support:** `hi@bimwarp.com` | **Customer Care Portal:** `https://bimwarp.com/portal?tab=support`
- *All third-party file format names (RVT, NWD, DWG, DXF, IFC, STEP, IGES, 3DM, SKP, DGN) are referenced strictly to describe native file-format interoperability and remain trademarks of their respective owners. Bimwarp is an independent pure-Rust implementation.*
