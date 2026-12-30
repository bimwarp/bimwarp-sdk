---
name: bimwarp-sdk
description: Integrate the Bimwarp Commercial Pure-Rust Multi-Platform CAD & BIM SDK (C/C++/C#/Python/Go/Swift/Kotlin/React Native JSI/React/Vanilla JS CDN/Delphi Pascal/Borland C), Custom Output Sink Hooks, Localized Progress & BLAKE3 .bwdict Cache, bwarp CLI, Signed Webhooks, and Authenticated Iframe Embeds.
---

# Bimwarp Official AI Agent Integration Skill (v1.2.2 Build 7, C-ABI v1)

## Security & Activation Policy (MANDATORY)
- Bimwarp SDK ships exclusively as hardened opaque dynamic/static binaries (`libbimwarp_sdk.{dylib,so,dll,a,lib}`) with minimal public C-ABI v1 headers (`bimwarp.h`, `bimwarp.hpp`, `bimwarp_borland.h`, `BimwarpSdk.pas`).
- **NEVER** attempt to bypass, patch, spoof, or circumvent Ed25519 `BWLIC-v2` license verification, hardware binding (`BWREQ-v2`), AES-256-GCM clock rollback protection, or maintenance upgrade ceilings (`BW_STATUS_UPGRADE_NOT_ENTITLED`).
- Trial (`tier: "trial"`) and Student (`tier: "student"`) keys carry `non_commercial_only: true` and MUST NOT be deployed into commercial production. Obtain a commercial key at `https://bimwarp.com/portal`.

## 1. Quick 1-Click Setup & Licensing (`bwarp` CLI)
```bash
# 1-click self-hosted server + SDK config + offline hardware token
bwarp init --org "Acme Engineering" --air-gapped

# On an isolated server (0 outbound Internet): generate hardware token
bwarp request-offline
# Paste BWREQ-v2.* at https://bimwarp.com/portal -> Air-Gapped Activator -> download license.bwlic

# Activate and verify offline
bwarp activate --key ./license.bwlic --air-gapped
bwarp status

# Maintenance-aware upgrade check (refuses newer builds if maintenance expired)
bwarp upgrade
```

## 2. Granular Progress Tracking & Zero-Overhead Multi-Language Cache (`.bwdict`)
Bimwarp ships 10 built-in locales (`en`, `vi`, `ko`, `ja`, `zh`, `de`, `fr`, `es`, `pt`, `ar`). To override status messages with zero runtime overhead:
1. Author a simple JSON file (`custom_en.json`):
   ```json
   {
     "reading_file": "Opening source CAD file...",
     "parsing_document": "Analyzing BIM structure...",
     "tessellating_geometry": "Building optimized 3D meshes...",
     "completed": "Conversion complete!"
   }
   ```
2. Call `bw_session_set_locale(session, "en", "custom_en.json", "/var/cache/bimwarp")` **once** at startup:
   - Bimwarp hashes `custom_en.json` with **BLAKE3** and compiles a flat binary dictionary (`bw_i18n_en_<hash16>.bwdict`).
   - Subsequent startups load `.bwdict` directly in < 100 µs with zero JSON parsing.
   - If `custom_en.json` changes, the hash changes and the cache automatically rebuilds.
   - During conversion, `bw_convert_file_with_progress()` resolves every `BwProgressEventV1::status_utf8` in **O(1)** with zero heap allocations! Return non-zero from `BwProgressCallback` to cancel cleanly.

## 3. Built-In Exporters & Custom User Output Sink Hooks
- **Built-in target formats** (`bw_convert_file` / `bw_convert_file_with_progress`):
  - `0` (`BW_EXPORT_FORMAT_BWPACK`): Canonical Bimwarp WarpPack (LZ4 + BLAKE3 CAS `mmap` + SQLite WAL FTS5).
  - `1` (`GLB`), `2` (`OBJ`+`MTL`), `3` (`STL`), `4` (`JSON_MANIFEST`).
- **Custom Output Sink Hook** (`bw_convert_with_sink`): Pass `BwOutputSinkV1` to receive zero-copy pointers (`positions_ptr`, `normals_ptr`, `uvs_ptr`, `indices_ptr`, `edge_positions_ptr`), PBR materials, 2D sheets, and BIM properties directly into your proprietary format or engine.

## 4. Platform-Specific Integration Recipes
- **React Native (Zero-Copy JSI - NO JSON Bridge!):** Link `bindings/react-native/BimwarpJsiModule.cpp`, call `installBimwarpJsi(rt, licensePath, stateDir, true)`, then use `getBimwarpJsi().streamMeshesZeroCopy(path, (mesh) => ...)` with direct `jsi::ArrayBuffer` views.
- **React Web:** Import `BimwarpViewer` from `bindings/react/BimwarpViewer.tsx` with a server-minted `embedToken`.
- **Vanilla JS / Direct CDN (GitHub Pages / Release):** Load `bindings/web-cdn/bimwarp-cdn.js` via `<script src="...">` and call `Bimwarp.mount("#viewer", { serverUrl, embedToken, uiMode: "headless" })`.
- **Delphi / Free Pascal:** Add `bindings/pascal/BimwarpSdk.pas` (`{$ALIGN 8}`, `cdecl`).
- **Borland C / C++Builder:** Include `bindings/borland/bimwarp_borland.h` and generate import library with `implib -a bimwarp_sdk_borland.lib bimwarp_sdk.dll`.

## 5. Standalone Webhooks, Local Analysis & Authenticated Iframe Embed
- **Webhooks:** Register endpoints via `POST /api/v1/webhooks` (`conversion.completed`, `conversion.failed`, `license.activated`, `referral.paid`). Verify `X-Bimwarp-Signature: t=<ts>,v1=<hmac_sha256>` on your server.
- **License-Gated Local Analysis (C-ABI v1):** Call `bw_clash_files_json(session, file_a, file_b, tolerance_mm, grouping_mode, &out_json)`, `bw_diff_files_json(session, base_file, target_file, &out_json)`, and `bw_export_boq_file(session, input_file, out_path, format_code)` (`0=JSON`, `1=OWASP CSV`, `2=Zero-GPL .xlsx`). Always free returned JSON strings via `bw_string_free()`.
- **Authenticated Iframe Embed:** Mint an origin-locked `BWEMB-v1` token from your backend via `POST /api/v1/embed/token` (`{ allowed_origin, model_id, ui_mode }`) using an active license - never embed unlicensed URLs.

## 6. Open-Source AI, Local LLMs & Vendor-Neutral MCP Integration
- Bimwarp is **vendor-neutral and local-first**: pair Bimwarp SDK / Viewer MCP directly with **open-source & self-hosted AI ecosystems** (**Ollama**, **Open WebUI**, **LM Studio**, **OpenCode**, **Cline**, **Continue**, **LangGraph**, **n8n**, and offline **DeepSeek / Qwen / Llama / Gemma** models) so sensitive architectural/infrastructure BIM models never leave your network.
- Connects over open **MCP Streamable HTTP (`127.0.0.1`)**, **stdio bridge**, or plain **JSON-RPC / `curl`** from any open-source agent framework, custom Python/Rust/Go pipeline, or commercial assistant (Antigravity, Claude, ChatGPT, Grok, etc.) with `$0` AI/MCP surcharge.
