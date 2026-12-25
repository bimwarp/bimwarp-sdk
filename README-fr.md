<p align="center">
  <a href="https://bimwarp.com/?lang=fr">
    <img src="assets/banner.png" alt="Bimwarp CAD & BIM SDK" width="100%" />
  </a>
</p>

<h1 align="center">Bimwarp CAD &amp; BIM SDK (v1.0.0)</h1>

<p align="center">
  <strong>Un moteur 100% Rust multiplateforme pour 16+ formats BIM et CAO natifs</strong><br/>
  Zéro licence CAO hôte · Zéro GPU serveur · 100% Air-Gapped · 12 bindings de langages
</p>

<p align="center">
  <a href="https://bimwarp.com/?lang=fr"><strong>Site web</strong></a> |
  <a href="https://bimwarp.com/docs"><strong>Documentation</strong></a> |
  <a href="https://bimwarp.com/viewer"><strong>Visionneuse 3D/2D</strong></a> |
  <a href="https://bimwarp.com/portal?mode=register"><strong>Essai gratuit 60 jours</strong></a> |
  <a href="https://bimwarp.com/faq"><strong>FAQ</strong></a> |
  <a href="https://bimwarp.com/skills/bimwarp-sdk/SKILL.md"><strong>AI Skill</strong></a>
</p>

<p align="center">
  <a href="README.md">English</a> |
  <a href="README-vi.md">Tiếng Việt</a> |
  <a href="README-ko.md">한국어</a> |
  <a href="README-ja.md">日本語</a> |
  <a href="README-zh.md">简体中文</a> |
  <a href="README-de.md">Deutsch</a> |
  <a href="README-fr.md"><strong>Français</strong></a> |
  <a href="README-es.md">Español</a> |
  <a href="README-pt.md">Português</a> |
  <a href="README-ar.md">العربية</a>
</p>

---

## Pourquoi choisir le SDK Bimwarp

- **16+ formats BIM/CAO/LiDAR natifs :** Revit (.rvt), Navisworks (.nwd), IFC (2x3/4/4X3), DWG/DXF, Civil 3D, LandXML, DGN, STEP, IGES, Rhino 3DM, SketchUp, JT, glTF, USD, LAS/LAZ/E57.
- **12 bindings :** C, C++, C#/.NET, Python, Go, Swift, Kotlin, JavaScript (CDN), TypeScript, React Native Zero-Copy JSI, Delphi/Pascal et Borland C.
- **Hooks de sortie Zero-Copy (`BwOutputSinkV1`) :** Streamez maillages, matériaux PBR, plans 2D et propriétés directement vers votre moteur ou base de données.
- **Stockage canonique (`.bwpack` + `.bwpr`) :** Géométrie LZ4 + BLAKE3 CAS en `mmap` et recherche SQLite WAL FTS5 sous la milliseconde.
- **Licences Air-Gapped 100% hors ligne (`BWLIC-v2`) :** Signature Ed25519 liée au matériel, zéro appel réseau sortant.

---

## Démarrage rapide en 3 minutes

```bash
bwarp init --sdk v1.0.0
bwarp activate --key ./license.bwlic --air-gapped
bwarp convert Tower.rvt -o out/Tower.bwpack --format bwpack --locale fr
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

## Skill officiel pour agents IA (`SKILL.md`)

Collez cette URL dans Claude Code, Cursor, Antigravity ou ChatGPT :

- **Skill URL:** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **`llms.txt`:** `https://bimwarp.com/llms.txt`
- **Offline Markdown:** `https://bimwarp.com/docs/bimwarp-sdk-docs.md`

---

## Licences & Contact

Obtenez votre clé d'essai de 60 jours sur [bimwarp.com/portal](https://bimwarp.com/portal?mode=register). Contact : `hi@bimwarp.com` | `sales@bimwarp.com`
