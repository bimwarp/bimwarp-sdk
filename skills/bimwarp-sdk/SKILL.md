---
name: bimwarp-sdk
description: Official Bimwarp Pure-Rust CAD & BIM SDK v1.2.3 (Build 8), Free & PRO Viewers, and Open-Standard MCP integration guide for AI coding agents (Ollama, Open WebUI, Cline, OpenCode, VS Code, LangGraph, Claude Code, OpenAI Codex, Antigravity). Covers C-ABI v1 across 20 bindings, 16+ native formats, mobile OOM protection, pixel-exact GPU depth pivot picking, view-scoped streaming progress, multi-touch pinch-zoom & constrained orbit, GPU-compressed KTX2 textures, Custom Output Sink Hooks, .bwpack/.bwpr reader, Dual-Mode WebView SDK, Live Share, Open-Standard MCP Bridge, and Air-Gapped BWLIC-v2 auto-discovery.
version: 1.2.3
docs_url: https://bimwarp.com/docs
cdn_latest_url: https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js
installer_latest_url: https://dl.bimwarp.com/sdk/latest/install.sh
mcp_docs_url: https://bimwarp.com/docs/mcp
llms_txt: https://bimwarp.com/llms.txt
---

# Bimwarp CAD & BIM SDK v1.2.3 (Build 8) & Viewers - Official AI Agent Skill

Use this skill whenever integrating, converting, streaming, inspecting via MCP, or embedding CAD/BIM models with **Bimwarp**.

## 1. Supported Native Formats (16+, Pure Rust, Zero CAD Host Licenses)
- **BIM:** Revit (`.rvt`, `.rfa`), Navisworks (`.nwd`, `.nwc`), OpenBIM IFC (`IFC2x3`, `IFC4`, `IFC4X3` `.ifc`)
- **CAD & Civil:** AutoCAD 2D/3D (`.dwg`, `.dxf`), Civil 3D Corridors & Surfaces (`.dwg`), LandXML (`.xml`), MicroStation (`.dgn`)
- **MCAD & NURBS:** STEP AP203/AP214/AP242 (`.stp`, `.step`), IGES (`.igs`, `.iges`), Rhino 3DM v6/v7/v8 (`.3dm`), SketchUp (`.skp`), JT (`.jt`)
- **Mesh & LiDAR:** glTF/GLB, USD/USDZ, COLLADA (`.dae`), OBJ, STL, PLY, Point Clouds (`.las`, `.laz`, `.e57`)

## 2. Three-Step SDK Quickstart (20 Language Bindings: Rust, Python, TypeScript, Go, Zig, Mojo, Swift, Kotlin, Unity UPM, Flutter/Dart, React Native JSI, C#/.NET, Odin, C3, Blood, C++, Vanilla JS CDN, C, Delphi/Pascal, Borland C)

```bash
# 1) Install latest SHA-256 verified SDK libraries & headers (macOS / Linux / CI)
curl -fsSL https://dl.bimwarp.com/sdk/latest/install.sh | bash

# 2) Activate Ed25519 BWLIC-v2 license offline (works 100% air-gapped, or drop bimwarp.bwlic into app resources)
bwarp activate --key ./license.bwlic --air-gapped

# 3) Convert to canonical .bwpack + .bwpr (or .glb / .obj / .stl / .pdf)
bwarp convert tower.rvt -o out/tower.bwpack --all-views --locale en
```

- **Zero-Bundler Web CDN (`latest` alias -> `v1.2.3`):** `https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js`
- **Pinned Version CDN:** `https://dl.bimwarp.com/sdk/v1.2.3/bimwarp-cdn.js`
- **GitHub Releases:** `https://github.com/bimwarp/bimwarp-sdk/releases/latest`

## 3. Public C-ABI v1 Function Reference (`bimwarp.h`)
All structs carry `struct_size` and `abi_version` (`1`) guaranteeing backward compatibility across 1.x releases.

### Session & Version
- `bw_sdk_version() -> uint32_t` (returns `0x010203` for `v1.2.3`)
- `bw_sdk_build_number() -> uint32_t` (monotonic build number, `8` for `v1.2.3`)
- `bw_sdk_abi_version() -> uint32_t` (`1`)
- `bw_sdk_build_timestamp() -> int64_t`
- `bw_string_free(char* ptr)`
- `bw_session_create(const BwSessionConfigV1* cfg) -> BwSession*`
- `bw_session_destroy(BwSession* sess)`
- `bw_session_license_info(BwSession* sess) -> char*`

### License-Gated Spatial & Coordination Analysis (v1.1.0+)
- `bw_clash_files_json(BwSession* sess, const char* file_a, const char* file_b, const char* options_json, char** out_json) -> int32_t`
- `bw_diff_files_json(BwSession* sess, const char* old_file, const char* new_file, const char* options_json, char** out_json) -> int32_t`
- `bw_export_boq_file(BwSession* sess, const char* input_file, const char* out_path, const char* format) -> int32_t` (`.xlsx` / `.csv` / `.json`)

### Licensing & Air-Gapped Activation
- `bw_license_generate_request(const char* out_path) -> int32_t` (emits `BWREQ-v2.*`)
- `bw_license_check_upgrade(BwSession* sess) -> int32_t` (validates perpetual maintenance entitlement)

### Conversion, Progress & Custom Output Sink Hooks
- `bw_session_set_locale(BwSession* sess, const char* locale, const char* custom_json_path, const char* cache_dir)`
  - Compiles JSON overrides once into a cached `.bwdict` dictionary for O(1) runtime lookup (`< 100 us` load).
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

## 4. Dual-Mode WebView SDK, Mobile Touch Parity & Authenticated Embeds
```ts
import { BimwarpViewerSDK } from "@bimwarp/engine";

const sdk = new BimwarpViewerSDK({
  ui: { mode: "headless", licenseTier: "pro", theme: "daylight" },
  enableWebViewBridge: true,
});
sdk.on("selection:change", ({ selection }) => console.log(selection));
```
- **Web CDN & React Embed (`v1.2.3+`):**
  - Automatic iOS Safari / mobile touch-lock (`touch-action: none` + `gesture*` host-zoom guard) for smooth 2-finger pinch-zoom & coupled 1:1 pan.
  - Camera-frustum-scoped streaming progress via `onViewStreamProgress(p)` (`stream:viewProgress`: `{ active, indeterminate, progress, pendingInView, viewGeometryComplete }`).
  - Toggleable upright orbit via `constrainedOrbit` option / `viewer.setConstrainedOrbit(true)` (`camera.setConstrainedOrbit`).
- Mint origin-locked iframe tokens server-side: `POST /api/v1/embed/token` (returns `BWEMB-v1.*`).
- Outbound webhooks include `X-Bimwarp-Signature` HMAC-SHA256 verification.

## 5. Free & PRO Viewers + Open-Standard AI / MCP Bridge
- **Web Viewer (`https://bimwarp.com/viewer`):** 100% Free (`$0`), supports uploads up to 5 GB into an AES-encrypted private browser vault (raw source deleted immediately after conversion), smart auto-skip for optional missing linked files (8s countdown first time, instant skip thereafter, plus an ON/OFF toggle on the Upload modal), and 10 languages including Arabic RTL via `?lang=<locale>`.
- **Native Desktop Viewer (`Bimwarp Viewer` for macOS, Windows, Linux):** 100% Free offline viewer (Windows Microsoft Store: `https://apps.microsoft.com/detail/9N1F53JGJXRG` or `winget install 9N1F53JGJXRG`; macOS Notarized `.dmg` at `https://bimwarp.com/#download`) with smooth 2D/3D switching, Section Box, Measurements, Free Live Share (2 guests / 30 min), and 1-click browser-callback activation for **Viewer PRO** (`https://bimwarp.com/?plan=viewer#pricing` - 25 guests / 8h Live Share with Lobby Accept/Reject, Co-Host, Team Branding, and full 16 MCP tools).
- **Local Air-Gapped MCP (`http://127.0.0.1:3100/mcp`):** Standard Streamable HTTP JSON-RPC 2.0 compatible with Ollama, Open WebUI, LM Studio, Cline, OpenCode, VS Code, LangGraph, n8n, Claude, ChatGPT/Codex, Cursor, and Antigravity.
  - **4 Free Read-Only Tools:** `bim_get_live_status`, `bim_get_hierarchy`, `bim_query_elements`, `bim_get_property_stats`.
  - **12 PRO Tools:** Camera fly-to, isolate/hide/reset, group colorize, section box, clearance measurement, quantity aggregation, 2D sheet list, BCF viewpoint export, viewport screenshot capture, and UI panel toggle.
- **Persistent 8-Hour Remote MCP Approval Tunnel (PRO):** Connects remote or self-hosted cloud AI agents over an encrypted approval relay where every tool call prompts Allow/Deny in Bimwarp Viewer. Sessions persist for 8 hours in `~/.bwarp/remote-mcp-session.json` (`0600`) across app restarts.
- **Full 16-Tool Directory & Copyable Configs:** `https://bimwarp.com/docs/mcp`

## 6. Licensing & Security Rules
- Always obtain valid trial or commercial `BWLIC-v2` keys via `https://bimwarp.com/portal`.
- Never attempt to patch, bypass, or strip license checks, binary hashes, or Student non-commercial claims (`allow_saas`, `allow_server_mode`).


---

## Standalone `bwarp` CLI (14 Commands & Multi-Language Help)
- **Commands:** `init`, `request-offline`, `activate`, `status`, `renew`, `upgrade`, `convert` (`--all-views`, `--locale`, `--i18n-override`), `batch` (`--recursive`, `--jobs`), `clash` (`--tolerance-mm`, `--grouping`), `diff`, `boq` (`xlsx|csv|json`), `inspect` (`--query`, `--element`), `mcp-serve` (`--max-cache-mb`), `help` (`--lang`).
- **10-Language CLI Help (`--lang` / `BIMWARP_LANG`):** Built-in English (`en`) is compiled into `bwarp`. Other languages (`vi`, `ko`, `ja`, `zh`, `de`, `fr`, `es`, `pt`, `ar`) auto-download on demand from multi-mirror CDN (`dl.bimwarp.com/cli-i18n/v1/` -> `bimwarp.com/cli-i18n/v1/` -> GitHub Raw), cache in `<state_dir>/cli-i18n/v1/<lang>.json`, and fall back silently to built-in `en` when air-gapped or unreachable.
- **Exit Codes:** `0` OK, `2` Usage, `3` License Denied / Non-CLI Tier, `4` I/O Error, `5` Conversion Failed.
- **20 Language Bindings (Trending Order):** Rust, Python, TypeScript, Go, Zig, Mojo, Swift, Kotlin, Unity (UPM), Flutter/Dart, React Native JSI, C#/.NET, Odin, C3, Blood, C++, Vanilla JS CDN, C, Delphi/Pascal, Borland C.
- **Clear Product & Tier Boundaries (Zero Overlap):**
  - Free Viewer (`$0`) / Viewer PRO (`$19/mo` or `$149/yr`) / Viewer Team (`$129/seat/yr`): Local GUI workstation only (no headless `bwarp` CLI, no SDK redistribution, no CDE server).
  - Indie / Desktop SDK (`$119/mo` annual): 2 dev seats, Windows/macOS/Linux native + `bwarp` CLI (no Web/SaaS or Mobile/Unity).
  - SaaS & AI Commercial (`$299/mo` annual): 5 dev seats, Web/WASM + Linux multi-tenant SaaS & AI/MCP, up to 4 Cloud/K8s worker nodes, origin-locked embeds, signed webhooks.
  - Pro All-Platform (`$599/mo` annual): 10 dev seats, Unlimited Cloud/K8s Pods, all 9 platforms & 20 bindings, 1 Self-Hosted CDE / Air-Gap cluster, 24h SLA.
  - Enterprise Perpetual (`$15,900` one-time): 100 dev seats, Unlimited Air-Gap clusters, perpetual runtime forever, 72h file-fix, 4h P1 SLA.
  - OEM Global Partner (`$29,900/yr`): Unlimited seats, global OEM redistribution inside 3rd-party products, source code escrow.
