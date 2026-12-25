<p align="center">
  <a href="https://bimwarp.com/?lang=de">
    <img src="assets/banner.png" alt="Bimwarp CAD & BIM SDK" width="100%" />
  </a>
</p>

<h1 align="center">Bimwarp CAD &amp; BIM SDK (v1.0.0)</h1>

<p align="center">
  <strong>Eine reine Rust-Engine für 16+ native BIM- & CAD-Formate auf allen Plattformen</strong><br/>
  Keine CAD-Host-Lizenzen · Keine Server-GPUs · 100% Air-Gapped · 12 Sprachbindungen
</p>

<p align="center">
  <a href="https://bimwarp.com/?lang=de"><strong>Website</strong></a> |
  <a href="https://bimwarp.com/docs"><strong>Dokumentation</strong></a> |
  <a href="https://bimwarp.com/viewer"><strong>3D/2D Viewer</strong></a> |
  <a href="https://bimwarp.com/portal?mode=register"><strong>60 Tage kostenlos testen</strong></a> |
  <a href="https://bimwarp.com/faq"><strong>FAQ</strong></a> |
  <a href="https://bimwarp.com/skills/bimwarp-sdk/SKILL.md"><strong>AI Skill</strong></a>
</p>

<p align="center">
  <a href="README.md">English</a> |
  <a href="README-vi.md">Tiếng Việt</a> |
  <a href="README-ko.md">한국어</a> |
  <a href="README-ja.md">日本語</a> |
  <a href="README-zh.md">简体中文</a> |
  <a href="README-de.md"><strong>Deutsch</strong></a> |
  <a href="README-fr.md">Français</a> |
  <a href="README-es.md">Español</a> |
  <a href="README-pt.md">Português</a> |
  <a href="README-ar.md">العربية</a>
</p>

---

## Warum Entwicklerteams Bimwarp wählen

- **16+ native BIM/CAD/LiDAR-Formate:** Revit (.rvt), Navisworks (.nwd), IFC (2x3/4/4X3), DWG/DXF, Civil 3D, LandXML, DGN, STEP, IGES, Rhino 3DM, SketchUp, JT, glTF, USD, LAS/LAZ/E57.
- **12 Sprachbindungen:** C, C++, C#/.NET, Python, Go, Swift, Kotlin, JavaScript (CDN), TypeScript, React Native Zero-Copy JSI, Delphi/Free Pascal und Borland C.
- **Zero-Copy Output Sink Hooks (`BwOutputSinkV1`):** Streamen Sie Meshes, PBR-Materialien, 2D-Pläne und BIM-Eigenschaften direkt in Ihre eigene Engine oder Datenbank.
- **Kanonischer Speicher (`.bwpack` + `.bwpr`):** LZ4 + BLAKE3 CAS mit `mmap` AABB-Raumabfragen und SQLite WAL FTS5 Sub-Millisekunden-Suche.
- **100% Air-Gapped Offline-Lizenzierung (`BWLIC-v2`):** Hardware-gebundene Ed25519-Offline-Aktivierung ohne jegliche Internetverbindung.

---

## 3-Minuten-Schnellstart

```bash
bwarp init --sdk v1.0.0
bwarp activate --key ./license.bwlic --air-gapped
bwarp convert Tower.rvt -o out/Tower.bwpack --format bwpack --locale de
```

### C++ & JavaScript / CDN
```cpp
#include "bimwarp.hpp"
bimwarp::Session sdk("./license.bwlic", "/var/lib/bimwarp", true);
sdk.convert_file("Tower.rvt", "out/Tower.bwpack", BW_EXPORT_BWPACK);
```

```html
<script src="https://downloads.bimwarp.com/cdn/v1.0.0/bimwarp-cdn.js"></script>
<div id="viewer" style="height:640px"></div>
<script>
  Bimwarp.mount("#viewer", {
    serverUrl: "https://your-bimwarp-server.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless"
  });
</script>
```

---

## Offizieller AI-Agent-Skill (`SKILL.md`)

Fügen Sie diese URL in Claude Code, Cursor, Antigravity oder ChatGPT ein:

- **Skill URL:** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **`llms.txt`:** `https://bimwarp.com/llms.txt`
- **Offline Markdown:** `https://bimwarp.com/docs/bimwarp-sdk-docs.md`

---

## Lizenzierung & Kontakt

60 Tage kostenlos testen unter [bimwarp.com/portal](https://bimwarp.com/portal?mode=register). Kontakt: `hi@bimwarp.com` | `sales@bimwarp.com`
