<div align="center">

<a href="https://bimwarp.com/?lang=de">
  <img src="https://bimwarp.com/og/og-home.png?v19" alt="Bimwarp Pure-Rust CAD & BIM SDK" width="100%" />
</a>

<br />

# Bimwarp Multi-Plattform CAD & BIM SDK

**Abhängigkeitsfreies, 100% Pure-Rust CAD-, BIM- & LiDAR-SDK für Desktop, Mobile, Server & Web**

[![Aktuelles Release](https://img.shields.io/badge/release-v1.2.1%20(Build%206)-0071e3?style=flat-square)](https://github.com/bimwarp/bimwarp-sdk/releases/latest)
[![Plattformen](https://img.shields.io/badge/platforms-9%20Native%20Targets-10b981?style=flat-square)](#9-plattform-sdk-downloads)
[![Bindings](https://img.shields.io/badge/bindings-14%20Languages-6366f1?style=flat-square)](#14-sprach-bindings)
[![ABI](https://img.shields.io/badge/C--ABI-v1%20Drop--In%20Stable-0ea5e9?style=flat-square)](https://bimwarp.com/changelog?lang=de)
[![Air-Gapped](https://img.shields.io/badge/licensing-100%25%20Air--Gapped%20Ed25519-f59e0b?style=flat-square)](https://bimwarp.com/portal?lang=de)

[Website](https://bimwarp.com/?lang=de) | [Dokumentation](https://bimwarp.com/docs?lang=de) | [Kostenloser 3D-Viewer](https://bimwarp.com/viewer?lang=de) | [60 Tage kostenlos testen](https://bimwarp.com/portal?lang=de) | [AI / MCP Bridge](https://bimwarp.com/docs/mcp?lang=de) | [Changelog](https://bimwarp.com/changelog?lang=de)

**Sprachen:** [English](../../README.md) | [Tiếng Việt](README.vi.md) | [한국어](README.ko.md) | [日本語](README.ja.md) | [简体中文](README.zh.md) | **Deutsch** | [Français](README.fr.md) | [Español](README.es.md) | [Português](README.pt.md) | [العربية](README.ar.md)

</div>

---

## Warum Bimwarp SDK?

Bimwarp ersetzt schwerfällige C++-CAD-Toolkits und kostenpflichtige Cloud-Konvertierungs-APIs durch eine einzige, gehärtete **Pure-Rust C-ABI v1**-Bibliothek, die **16+ native BIM-, CAD-, MCAD- und LiDAR-Formate** direkt auf Standard-CPUs parst, konvertiert, streamt, auf Kollisionen prüft, vergleicht und exportiert (ohne CAD-Host-Lizenzen und ohne Cloud-Bindung).

| Stärke | Bimwarp SDK `v1.2.1` |
| :--- | :--- |
| **Geschwindigkeit bei Großmodellen** | Bis zu **4,25x schnellere** Navisworks- & BIM-Konvertierung im Gigabyte-Bereich bei **~50% weniger Spitzen-RAM** |
| **Zero-GPU Serverbetrieb** | Läuft auf Standard-Linux-, Windows- und macOS-CPUs sowie Containern bei **$0 GPU-Kosten** |
| **Drop-In C-ABI v1** | Garantierte Binär-Abwärtskompatibilität über alle `1.x`-Releases mit monotoner Build-Nummer |
| **Benutzerdefinierte Output-Sinks** | Streamen Sie Meshes, PBR-Materialien, 2D-Pläne & BIM-Eigenschaften direkt in Ihre Engine oder Datenbank |
| **Kompakte Mobile-Größe** | iOS XCFramework in nur **12,2 MB**; Android 3-ABI Gradle mit **16-KB-Speicherseiten-Ausrichtung** |
| **100% Air-Gapped Lizenzierung** | Offline hardwaregebundene Ed25519 `BWLIC-v2`-Verifikation in `< 0,05 ms` ohne ausgehende Netzwerkaufrufe |
| **Offener AI / MCP Standard** | Direkt einsatzbereit mit Ollama, Open WebUI, Cline, OpenCode, VS Code, Cursor, Claude & Codex |

---

## Schnellinstallation (`latest`-Alias & fixiertes `v1.2.1`)

### 1. macOS / Linux / CI Auto-Installer (SHA-256 verifiziert)
```bash
# Folgt automatisch dem neuesten gehärteten Release (aktuell v1.2.1 Build 6)
curl -fsSL https://dl.bimwarp.com/sdk/latest/install.sh | bash

# Oder eine bestimmte Version fixieren
curl -fsSL https://dl.bimwarp.com/sdk/v1.2.1/install.sh | bash
```

### 2. Zero-Bundler Web-CDN-Einbettung
```html
<script src="https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://bimwarp.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless", // "studio" | "headless"
    locale: "de",
    onSelection: (sel) => console.log("Selected:", sel),
  });
</script>
```
> Multi-Mirror Auto-Fallback-Loader: `https://dl.bimwarp.com/sdk/latest/bimwarp-loader.js`

---

## 9-Plattform SDK-Downloads

Jedes Paket enthält gestrippte LTO-Native-Bibliotheken, `include/bimwarp.h` & `include/bimwarp.hpp`, Sprach-Bindings sowie verifizierte SHA-256-Prüfsummen ([`SHA256SUMS.txt`](https://dl.bimwarp.com/sdk/latest/SHA256SUMS.txt)).

| Plattform | Architektur | Größe | Direktdownload (`v1.2.1`) | Globaler CDN-Mirror |
| :--- | :--- | :---: | :--- | :--- |
| **macOS Universal** | `arm64 + x86_64` | 8,3 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) |
| **macOS Apple Silicon** | `arm64` (M1-M4) | 4,0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) |
| **Windows x64** | `x86_64 MSVC` | 4,4 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) |
| **Windows ARM64** | `aarch64 MSVC` | 4,0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) |
| **Linux x86_64** | `glibc 2.36+` Server | 4,6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) |
| **iOS / VisionOS** | `XCFramework` (Gerät + Sim) | 12,2 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) |
| **Android Gradle** | `arm64-v8a + armeabi-v7a + x86_64` | 12,6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) |
| **Web / Browser CDN** | ES Module + Auto-Fallback | 7,4 KB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-cdn.js) | [dl.bimwarp.com/sdk/latest](https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js) |

---

## 16+ Native CAD-, BIM- & LiDAR-Formate

| Fachbereich | Formate & Erweiterungen | Versionsabdeckung | Status |
| :--- | :--- | :--- | :---: |
| **BIM & Koordination** | Autodesk Revit (`.rvt`, `.rfa`, `.rte`, `.rft`), Navisworks (`.nwd`, `.nwc`, `.nwf`), IFC OpenBIM (`.ifc`, `.ifczip`, `.ifcxml`, `.bcf`) | Revit/NWD 2011-2026+, IFC 2x3 / 4 / 4x3 | Produktion |
| **2D / 3D CAD & Tiefbau** | AutoCAD (`.dwg`, `.dxf`, `.dwt`), Civil 3D & LandXML (`.xml`, `.landxml`), MicroStation (`.dgn`, `.i.dgn`) | DWG R13-2026+, DGN V7/V8, LandXML 1.2+ | Produktion |
| **MCAD & NURBS** | SolidWorks & Parasolid (`.sldprt`, `.x_t`, `.xmt_txt`), STEP & IGES (`.step`, `.stp`, `.igs`), Rhino (`.3dm`), Vector PDF & QIF | SolidWorks 2011-2025, AP203/214/242, Rhino v5-v8 | Produktion |
| **LiDAR & Echtzeit-3D** | ASTM E57, ASPRS LAS/LAZ, PTS/XYZ, glTF/GLB, OpenUSD (`.usdz`/`.usdc`), OBJ, STL, COLLADA, PLY | LAS/LAZ 1.2-1.4, glTF 2.0, OpenUSD | Produktion |
| **Preview-Decoder** | Tekla (`.trb`), SketchUp 2021+ (`.skp`), Inventor (`.ipt`, `.iam`), Siemens JT (`.jt`), PRC (`.prc`), ReCap (`.rcp`) | Container- & Metadaten-Vorschau (vollständiges Mesh in `v1.3`) | Preview |

---

## 14 Sprach-Bindings

Alle Bindings befinden sich unter [`bindings/`](../../bindings/) und nutzen die stabile C-ABI v1-Schnittstelle (`include/bimwarp.h`, `include/bimwarp.hpp`):

- **Desktop & Server:** C (`include/bimwarp.h`), C++ (`include/bimwarp.hpp`), C# / .NET 8+ (`bindings/csharp/`), Python (`bindings/python/`), Go (`bindings/go/`), TypeScript / Node.js (`bindings/typescript/`), Delphi / Pascal (`bindings/pascal/`), Borland C (`bindings/borland/`)
- **Mobile & XR:** Swift / iOS / VisionOS (`bindings/swift/`), Kotlin / Android Gradle (`bindings/android/`, `bindings/kotlin/`), Flutter Dart FFI (`bindings/flutter/`), React Native Zero-Copy JSI (`bindings/react-native/`)
- **3D-Engines & Web:** Unity C# (`bindings/unity/`), React (`bindings/react/`), Vanilla JS CDN (`bindings/web-cdn/`)

---

## Kostenlose Multi-Plattform Viewer & Offener AI / MCP Standard

<div align="center">
<a href="https://bimwarp.com/viewer?lang=de">
  <img src="https://bimwarp.com/og/og-viewer.png?v19" alt="Bimwarp Kostenloser 3D/2D BIM & CAD Viewer" width="88%" />
</a>
</div>

- **Kostenloser Browser-3D/2D-Viewer (`$0`):** Modelle sofort unter [bimwarp.com/viewer](https://bimwarp.com/viewer?lang=de) öffnen (keine Anmeldung erforderlich).
- **Kostenloser nativer Desktop-Viewer (`Bimwarp Viewer`):** Pure-Rust GPU-Viewer (DirectX 12 / Apple Metal) mit 100% Offline-Betrieb, Schnittbox, Messungen, Live Share und integriertem **16-Tool AI / MCP Server** (`http://127.0.0.1:3100/mcp`).
  - **Windows (Microsoft-signierter Installer):** [Installer herunterladen (`.exe`)](https://get.microsoft.com/installer/download/9N1F53JGJXRG?referrer=appbadge&cid=bimwarp_github) | [Microsoft Store](https://apps.microsoft.com/detail/9N1F53JGJXRG) | `winget install 9N1F53JGJXRG`
  - **macOS & Linux:** [bimwarp.com/#download](https://bimwarp.com/?lang=de#download)

---

## Lizenzierung & Support

- **Kostenlose 60-Tage-SDK-Vollversion & Air-Gapped Aktivator:** [bimwarp.com/portal](https://bimwarp.com/portal?lang=de)
- **Lizenzbedingungen:** [Kommerzielles SDK](../../licenses/LICENSE-COMMERCIAL.md) | [60-Tage-Testlizenz](../../licenses/LICENSE-TRIAL-NONCOMMERCIAL.md) | [Kostenloser Viewer](../../licenses/LICENSE-VIEWER-FREE.md) | [Viewer PRO](../../licenses/LICENSE-VIEWER-PRO.md)
- **AI Agent Skill (`SKILL.md`):** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **Kontakt & Enterprise-Support:** `support@bimwarp.com` | `sales@bimwarp.com` | [bimwarp.com](https://bimwarp.com/?lang=de)
