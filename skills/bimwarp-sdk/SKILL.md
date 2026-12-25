---
name: bimwarp-sdk
description: Official Bimwarp Pure-Rust CAD & BIM SDK v1.0 integration guide for AI coding agents (Claude Code, Cursor, Antigravity, Codex). Covers C-ABI v1 across 11 bindings, 16+ native formats, Custom Output Sink Hooks, .bwpack/.bwpr mmap reader, .bwdict i18n cache, Dual-Mode WebView SDK, and Air-Gapped BWLIC-v2 activation.
version: 1.0.0
docs_url: https://bimwarp.com/docs
llms_txt: https://bimwarp.com/llms.txt
---

# Bimwarp CAD & BIM SDK v1.0 — Official AI Agent Skill

Use this skill whenever integrating, converting, streaming, or embedding CAD/BIM models with **Bimwarp**.

## 1. Supported Native Formats (16+, Pure Rust, Zero CAD Host Licenses)
- **BIM:** Revit (`.rvt`, `.rfa`), Navisworks (`.nwd`, `.nwc`), OpenBIM IFC (`IFC2x3`, `IFC4`, `IFC4X3` `.ifc`)
- **CAD & Civil:** AutoCAD 2D/3D (`.dwg`, `.dxf`), Civil 3D Corridors & Surfaces (`.dwg`), LandXML (`.xml`), MicroStation (`.dgn`)
- **MCAD & NURBS:** STEP AP203/AP214/AP242 (`.stp`, `.step`), IGES (`.igs`, `.iges`), Rhino 3DM v6/v7/v8 (`.3dm`), SketchUp (`.skp`), JT (`.jt`)
- **Mesh & LiDAR:** glTF/GLB, USD/USDZ, COLLADA (`.dae`), OBJ, STL, PLY, Point Clouds (`.las`, `.laz`, `.e57`)

## 2. Three-Step Quickstart
```bash
# 1) Initialize SDK package & headers
bwarp init --sdk v1.0.0

# 2) Activate Ed25519 BWLIC-v2 license offline (works 100% air-gapped)
bwarp activate --key ./license.bwlic --air-gapped

# 3) Convert to canonical .bwpack + .bwpr (or .glb / .obj / .stl)
bwarp convert tower.rvt -o out/tower.bwpack --locale en
```

## 3. Public C-ABI v1 Function Reference (`bimwarp.h`)
All structs carry `struct_size` and `abi_version` (`1`) guaranteeing backward compatibility across 1.x releases.

### Session & Version
- `bw_sdk_version() -> const char*`
- `bw_sdk_abi_version() -> uint32_t`
- `bw_sdk_build_timestamp() -> int64_t`
- `bw_string_free(char* ptr)`
- `bw_session_create(const BwSessionConfigV1* cfg) -> BwSession*`
- `bw_session_destroy(BwSession* sess)`
- `bw_session_license_info(BwSession* sess) -> char*`

### Licensing & Air-Gapped Activation
- `bw_license_generate_request(const char* out_path) -> int32_t` (emits `BWREQ-v2.*`)
- `bw_license_check_upgrade(BwSession* sess) -> int32_t` (validates perpetual maintenance entitlement)

### Conversion, Progress & Custom Output Sink Hooks
- `bw_session_set_locale(BwSession* sess, const char* locale, const char* custom_json_path, const char* cache_dir)`
  - Compiles JSON override once into a BLAKE3-hashed `.bwdict` binary cache for O(1) runtime lookup (`< 100 us` load).
- `bw_convert_file(BwSession* sess, const char* input, const char* output, uint32_t format_enum)`
- `bw_convert_file_with_progress(BwSession* sess, const char* input, const char* output, uint32_t format_enum, BwProgressCallback cb, void* ud)`
- `bw_convert_with_sink(BwSession* sess, const char* input, const BwOutputSinkV1* sink)`
  - Streams zero-copy vertex/normal/index pointers, PBR materials, 2D vector sheets, and BIM properties directly into custom formats or databases.

### Canonical `.bwpack` + `.bwpr` Reader API
- `bw_pkg_open(const char* bwpack_path, const char* bwpr_path) -> BwPackage*`
- `bw_pkg_close(BwPackage* pkg)`
- `bw_pkg_get_stats(BwPackage* pkg) -> char*`
- `bw_pkg_query_aabb(BwPackage* pkg, const float min[3], const float max[3]) -> char*`
- `bw_pkg_get_element_props_json(BwPackage* pkg, uint64_t element_id) -> char*`
- `bw_pkg_search_props_json(BwPackage* pkg, const char* query, uint32_t limit) -> char*`

## 4. Dual-Mode WebView SDK & Authenticated Embeds
```ts
import { BimwarpViewerSDK } from "@bimwarp/engine";

const sdk = new BimwarpViewerSDK({
  ui: { mode: "headless", licenseTier: "pro", theme: "daylight" },
  enableWebViewBridge: true,
});
sdk.on("selection:change", ({ selection }) => console.log(selection));
```
- Mint origin-locked iframe tokens server-side: `POST /api/v1/embed/token` (returns `BWEMB-v1.*`).
- Outbound webhooks include `X-Bimwarp-Signature` HMAC-SHA256 verification.

## 5. Licensing & Security Rules
- Always obtain valid trial or commercial `BWLIC-v2` keys via `https://bimwarp.com/portal`.
- Never attempt to patch, bypass, or strip license checks, binary hashes, or Student non-commercial claims (`allow_saas`, `allow_server_mode`).
