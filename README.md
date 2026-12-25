<p align="center">
  <a href="https://bimwarp.com">
    <img src="assets/banner.png" alt="Bimwarp Pure-Rust Multi-Platform CAD & BIM SDK" width="100%" />
  </a>
</p>

<h1 align="center">Bimwarp CAD &amp; BIM SDK (v1.0.0)</h1>

<p align="center">
  <strong>One Pure-Rust Multi-Platform Engine for 16+ Native BIM &amp; CAD Formats.</strong><br/>
  Zero CAD host licenses. Zero server GPUs. 100% Air-Gapped offline licensing. 12 language bindings.
</p>

<p align="center">
  <a href="https://bimwarp.com"><strong>Website</strong></a> |
  <a href="https://bimwarp.com/docs"><strong>Documentation</strong></a> |
  <a href="https://bimwarp.com/viewer"><strong>Live 3D/2D Viewer</strong></a> |
  <a href="https://bimwarp.com/portal?mode=register"><strong>60-Day Free Trial</strong></a> |
  <a href="https://bimwarp.com/faq"><strong>FAQ (1,990+ Scenarios)</strong></a> |
  <a href="https://bimwarp.com/skills/bimwarp-sdk/SKILL.md"><strong>AI Agent Skill</strong></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/SDK-v1.0.0%20GA-0071e3?style=flat-square" alt="SDK v1.0.0" />
  <img src="https://img.shields.io/badge/ABI-C--ABI%20v1%20Stable-10b981?style=flat-square" alt="C-ABI v1" />
  <img src="https://img.shields.io/badge/Core-100%25%20Pure%20Rust-ea580c?style=flat-square" alt="Pure Rust" />
  <img src="https://img.shields.io/badge/Platforms-Win%20%7C%20Linux%20%7C%20macOS%20%7C%20iOS%20%7C%20Android%20%7C%20Web-6366f1?style=flat-square" alt="Platforms" />
  <img src="https://img.shields.io/badge/Licensing-Air--Gapped%20Ed25519-0284c7?style=flat-square" alt="Air-Gapped" />
</p>

<p align="center">
  <strong>Languages:</strong>
  <a href="README.md">English</a> |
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

Traditional CAD and BIM interoperability toolkits rely on multi-hundred-megabyte legacy C++ DLLs, expensive per-format add-on contracts, cloud token lock-in, and fragile license daemons. **Bimwarp** replaces that entire stack with **one compact (~11 MB), memory-safe Pure-Rust binary** and a clean **C-ABI v1** surface:

- **16+ Native BIM, CAD, Civil, MCAD & LiDAR Formats** parsed natively with zero desktop CAD software required.
- **12 Language & Platform Bindings:** C, C++, C#/.NET, Python, Go, Swift (macOS/iOS/VisionOS), Kotlin (Android/JVM), JavaScript (CDN / Vanilla JS), TypeScript (Node/Web/React), **React Native Zero-Copy JSI** (no JSON bridge overhead), Delphi / Free Pascal, and Borland C.
- **Zero-Copy Custom Output Sink Hooks (`BwOutputSinkV1`):** Stream vertex, normal, index, PBR material, 2D sheet, and BIM property pointers directly into your own proprietary file format, game engine, or database with **zero intermediate files**.
- **Canonical Storage Engine (`.bwpack` + `.bwpr`):** 4-byte aligned LZ4 geometry deduplicated by BLAKE3 CAS for instant memory-mapped (`mmap`) O(log N) AABB spatial queries, paired with SQLite WAL FTS5 sub-millisecond property search.
- **Live Progress & Zero-Overhead Localization (`.bwdict`):** 10 built-in locales plus custom UTF-8 JSON overrides compiled once at startup via BLAKE3 into an O(1) flat binary cache (`< 100 µs` load).
- **100% Air-Gapped Offline Licensing (`BWLIC-v2`):** Hardware-bound Ed25519 signatures with zero outbound network or DNS calls, perpetual fallback ownership, and maintenance-aware upgrade checks.
- **Dual-Mode WebView SDK & Authenticated Embeds:** Drop in full Studio UI or pure Headless No-UI WebView (`?ui=headless`), swap any icon/theme, gate plugins by license tier, and mint origin-locked `BWEMB-v1` iframe tokens.

---

## Architecture Pipeline

```mermaid
flowchart LR
  A["16+ Native Formats<br/>RVT, NWD, IFC, DWG, Civil 3D,<br/>STEP, IGES, 3DM, SKP, DGN, LiDAR"] --> B["Bimwarp Pure-Rust Kernel<br/>Multi-Core CPU, Zero Server GPU<br/>Ed25519 Offline Licensing"]
  B --> C1["Custom Output Sink Hook<br/>Zero-Copy BwOutputSinkV1"]
  B --> C2["Canonical .bwpack + .bwpr<br/>mmap AABB + SQLite FTS5"]
  B --> C3["Standard Exports<br/>glTF/GLB, OBJ, STL, JSON"]
  B --> C4["WebGL2 / Native Metal Viewer<br/>Studio UI or Headless WebView"]
```

---

## Supported Native Formats (16+)

| Category | Formats | Extensions | Highlights |
| :--- | :--- | :--- | :--- |
| **BIM Authoring** | Revit, Navisworks, OpenBIM IFC | `.rvt`, `.rfa`, `.nwd`, `.nwc`, `.ifc` | Native B-Rep/mesh extraction, IFC2x3 / IFC4 / IFC4X3, full Psets, levels, viewpoints, 4+ GB HLOD streaming |
| **2D / 3D CAD & Civil** | AutoCAD, Civil 3D, LandXML, MicroStation | `.dwg`, `.dxf`, `.xml`, `.dgn` | 2D sheets & modelspace separation, SHX/Unicode fonts, Civil 3D corridors/TIN surfaces, DGN V7/V8 |
| **MCAD & NURBS** | STEP, IGES, Rhino 3DM, SketchUp, JT | `.stp`, `.step`, `.igs`, `.iges`, `.3dm`, `.skp`, `.jt` | AP203/AP214/AP242 UV-trimmed NURBS CDT, IGES Type 144 trimming, Rhino v6/v7/v8 meshes |
| **3D Mesh & LiDAR** | glTF, USD, COLLADA, OBJ, STL, PLY, Point Clouds | `.glb`, `.gltf`, `.usdz`, `.dae`, `.obj`, `.stl`, `.ply`, `.las`, `.laz`, `.e57` | PBR materials, embedded/external textures, octree streaming for large LiDAR scans |

---

## 3-Minute Quickstart

### 1. Get Your Free 60-Day Trial Key
Create an account at **[bimwarp.com/portal](https://bimwarp.com/portal?mode=register)** to issue an instant 60-day `BWLIC-v2` evaluation key (no credit card required).

### 2. Initialize & Activate (Works 100% Air-Gapped)
```bash
# Bootstrap config and SDK binaries
bwarp init --sdk v1.0.0

# Activate locally (zero outbound internet calls required)
bwarp activate --key ./license.bwlic --air-gapped
bwarp status

# Convert any supported BIM/CAD file to canonical .bwpack + .bwpr
bwarp convert Tower.rvt -o out/Tower.bwpack --format bwpack --locale en
```

---

## Multi-Language Examples (14 Bindings)

All thin bindings live in [`bindings/`](bindings/) and headers in [`include/`](include/):

<details open>
<summary><strong>C++ (Zero-Copy Custom Output Sink Hook)</strong></summary>

```cpp
#include "bimwarp.hpp"

int main() {
  bimwarp::Session sdk("./acme_airgap.bwlic", "/var/lib/bimwarp", /*air_gapped=*/true);

  // 1) Convert to canonical .bwpack + .bwpr (or .glb / .obj / .stl)
  auto stats = sdk.convert_file("Tower.rvt", "out/Tower.bwpack", BW_EXPORT_BWPACK);

  // 2) Or stream zero-copy pointers directly into your own engine or database
  sdk.stream_with_sink("Assembly.stp", [](const BwMeshViewV1& mesh) {
    write_to_proprietary_engine(mesh.element_id, mesh.positions_xyz, mesh.vertex_count);
    return true;
  });
}
```
</details>

<details>
<summary><strong>JavaScript / Vanilla JS CDN & Authenticated Iframe Embed</strong></summary>

```html
<script src="https://downloads.bimwarp.com/cdn/v1.0.0/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  // Mint origin-locked embedToken on your backend via POST /api/v1/embed/token
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://your-bimwarp-server.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless",
    onSelection: (sel) => console.log("Picked element:", sel),
  });
</script>
```
</details>

<details>
<summary><strong>TypeScript / WebView Studio & Headless SDK</strong></summary>

```ts
import { BimwarpViewerSDK } from "@bimwarp/engine";

const viewer = new BimwarpViewerSDK({
  ui: { mode: "studio", licenseTier: "pro", theme: "daylight" },
  enableWebViewBridge: true,
});

viewer.on("selection:change", ({ selection }) => {
  console.log("Selected BIM Element:", selection?.elementId, selection?.category);
});
```
</details>

<details>
<summary><strong>React Native Zero-Copy JSI (No JSON Bridge Overhead)</strong></summary>

```tsx
import { getBimwarpJsi } from "@bimwarp/react-native-jsi";

const bw = getBimwarpJsi();
bw.setLocale("en", "/data/custom_i18n.json", "/data/bw_cache");
bw.streamMeshesZeroCopy("/data/tower.rvt", (mesh) => {
  const positions = new Float32Array(mesh.positionsBuffer);
  const indices = new Uint32Array(mesh.indicesBuffer);
  uploadGpuBuffer(mesh.geometryId, positions, indices);
  return true;
});
```
</details>

<details>
<summary><strong>Python (AI / Data Pipelines / Backend)</strong></summary>

```python
from bimwarp_sdk import BimwarpSdk

sdk = BimwarpSdk("./libbimwarp_sdk.so")
sdk.activate_license("./trial_60d.bwlic")

sdk.convert_with_sink(
    "Bridge_Civil3D.dwg",
    on_mesh=lambda m: print(f"Mesh {m.mesh_id}: {m.triangle_count} tris") or True,
)

pkg = sdk.open_package("Bridge.bwpack", "Bridge.bwpr")
concrete = pkg.search_properties("Concrete", limit=50)
```
</details>

<details>
<summary><strong>C# / .NET 8+ / Unity</strong></summary>

```csharp
using Bimwarp.Sdk;

using var sdk = new BimwarpSession("./acme_prod.bwlic", airGapped: true);
var stats = sdk.ConvertFile("Hospital.nwd", "cache/Hospital.glb", BwExportFormat.Glb);
using var pkg = sdk.OpenPackage("cache/Hospital.bwpack", "cache/Hospital.bwpr");
var hits = pkg.QueryAabb(min: new[] { 0f, 0f, 0f }, max: new[] { 40f, 40f, 12f });
```
</details>

<details>
<summary><strong>Go, Swift, Kotlin, Delphi / Free Pascal & Borland C</strong></summary>

See ready-to-compile wrappers in:
- [`bindings/go/bimwarp.go`](bindings/go/bimwarp.go)
- [`bindings/swift/BimwarpSDK.swift`](bindings/swift/BimwarpSDK.swift)
- [`bindings/kotlin/BimwarpSdk.kt`](bindings/kotlin/BimwarpSdk.kt)
- [`bindings/pascal/BimwarpSdk.pas`](bindings/pascal/BimwarpSdk.pas)
- [`bindings/borland/bimwarp_borland.h`](bindings/borland/bimwarp_borland.h)
</details>

---

## Public C-ABI v1 Function Reference (`include/bimwarp.h`)

Every struct carries `struct_size` and `abi_version` (`1`), guaranteeing strict SemVer 2.0 backward compatibility across all `1.x` binaries.

| Group | Functions |
| :--- | :--- |
| **Lifecycle & Memory** | `bw_sdk_version`, `bw_sdk_abi_version`, `bw_sdk_build_timestamp`, `bw_string_free` |
| **Session & Licensing** | `bw_session_create`, `bw_session_destroy`, `bw_session_license_info`, `bw_license_generate_request`, `bw_license_check_upgrade` |
| **Conversion & Hooks** | `bw_session_set_locale`, `bw_convert_file`, `bw_convert_file_with_progress`, `bw_convert_with_sink` |
| **Canonical Storage** | `bw_pkg_open`, `bw_pkg_close`, `bw_pkg_get_stats`, `bw_pkg_query_aabb`, `bw_pkg_get_element_props_json`, `bw_pkg_search_props_json` |

---

## Platform Distribution (Cloudflare R2 Global CDN)

Prebuilt native SDK packages and the **Bwarp Native Desktop Viewer** are distributed over HTTPS via **`https://downloads.bimwarp.com`** with SHA-256 checksum verification (`SHA256SUMS.txt`):

| Target | Architecture | Package |
| :--- | :--- | :--- |
| **macOS** | Apple Silicon (`arm64` M1–M4) & Intel (`x86_64`) | `bimwarp-sdk-1.0.0-darwin-universal.tar.gz` |
| **Linux** | `x86_64` (glibc/musl) & `aarch64` (ARM64) | `bimwarp-sdk-1.0.0-linux-x86_64.tar.gz` / `aarch64.tar.gz` |
| **Windows** | `x86_64` MSVC (`DLL` + `.lib`) | `bimwarp-sdk-1.0.0-windows-x86_64.zip` |
| **iOS / VisionOS** | `arm64` + Simulator `XCFramework` | `BimwarpSDK-1.0.0.xcframework.zip` |
| **Android** | `arm64-v8a` + `x86_64` `.aar` | `bimwarp-sdk-android-1.0.0.aar` |
| **Web / Browser** | `WASM32` + WebGL2 + JS/TS | `@bimwarp/engine` / `bimwarp-cdn.js` |

---

## AI Coding Agent Skill (`SKILL.md` & `llms.txt`)

Paste our official Skill URL into **Claude Code, Cursor, Antigravity, Codex, or ChatGPT** so your AI assistant automatically understands the complete Bimwarp SDK:

- **Skill URL:** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md` (also included locally at [`skills/bimwarp-sdk/SKILL.md`](skills/bimwarp-sdk/SKILL.md))
- **`llms.txt`:** `https://bimwarp.com/llms.txt`
- **Offline Markdown Pack:** `https://bimwarp.com/docs/bimwarp-sdk-docs.md`

---

## Licensing & Commercial Plans

- **60-Day Free Evaluation:** Full-feature non-commercial trial key issued instantly at [bimwarp.com/portal](https://bimwarp.com/portal?mode=register) — see [`LICENSE-TRIAL-NONCOMMERCIAL.md`](LICENSE-TRIAL-NONCOMMERCIAL.md).
- **Student & Academic (`$0 / 12 months`):** Verified `.edu` / GitHub Student Pack for personal workstation study (non-commercial, no SaaS hosting).
- **Commercial Tiers:** Starter SDK (`$83/mo`), SaaS Commercial (`$249/mo`), Pro Multi-Platform (`$415/mo`), Enterprise Perpetual (`$12,900` one-time), and Lifetime OEM (`$24,900` one-time) — see [`LICENSE-COMMERCIAL.md`](LICENSE-COMMERCIAL.md).
- **Partner & Affiliate Program:** Buyers save **15% OFF**; partners earn **20% recurring commission** on paid invoices.

---

## Contact & Legal Notice

- **General & Engineering:** `hi@bimwarp.com` | **Support:** `support@bimwarp.com` | **Enterprise Sales:** `sales@bimwarp.com`
- *All third-party file format names (RVT, NWD, DWG, DXF, IFC, STEP, IGES, 3DM, SKP, DGN) are referenced strictly to describe native file-format interoperability and remain trademarks of their respective owners. Bimwarp is an independent pure-Rust implementation.*
