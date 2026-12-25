<p align="center">
  <a href="https://bimwarp.com/?lang=es">
    <img src="assets/banner.png" alt="Bimwarp CAD & BIM SDK" width="100%" />
  </a>
</p>

<h1 align="center">Bimwarp CAD &amp; BIM SDK (v1.0.0)</h1>

<p align="center">
  <strong>Un motor multiplataforma 100% Rust para más de 16 formatos BIM y CAD nativos</strong><br/>
  Sin licencias CAD externas · Cero GPU en servidor · 100% Air-Gapped · 12 lenguajes
</p>

<p align="center">
  <a href="https://bimwarp.com/?lang=es"><strong>Sitio web</strong></a> |
  <a href="https://bimwarp.com/docs"><strong>Documentación</strong></a> |
  <a href="https://bimwarp.com/viewer"><strong>Visor 3D/2D</strong></a> |
  <a href="https://bimwarp.com/portal?mode=register"><strong>Prueba gratuita de 60 días</strong></a> |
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
  <a href="README-fr.md">Français</a> |
  <a href="README-es.md"><strong>Español</strong></a> |
  <a href="README-pt.md">Português</a> |
  <a href="README-ar.md">العربية</a>
</p>

---

## Por qué los equipos eligen Bimwarp SDK

- **16+ formatos nativos BIM/CAD/LiDAR:** Revit (.rvt), Navisworks (.nwd), IFC (2x3/4/4X3), DWG/DXF, Civil 3D, LandXML, DGN, STEP, IGES, Rhino 3DM, SketchUp, JT, glTF, USD, LAS/LAZ/E57.
- **12 bindings de lenguaje:** C, C++, C#/.NET, Python, Go, Swift, Kotlin, JavaScript (CDN), TypeScript, React Native Zero-Copy JSI, Delphi/Pascal y Borland C.
- **Hooks de salida Zero-Copy (`BwOutputSinkV1`):** Transmite mallas, materiales PBR, planos 2D y propiedades BIM directamente a tu motor o base de datos.
- **Almacenamiento canónico (`.bwpack` + `.bwpr`):** Geometría LZ4 + BLAKE3 CAS vía `mmap` y búsqueda FTS5 en menos de 1 ms.
- **Licencias 100% Air-Gapped (`BWLIC-v2`):** Activación offline Ed25519 vinculada a hardware sin ninguna conexión a Internet.

---

## Inicio rápido en 3 minutos

```bash
bwarp init --sdk v1.0.0
bwarp activate --key ./license.bwlic --air-gapped
bwarp convert Tower.rvt -o out/Tower.bwpack --format bwpack --locale es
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

## Skill oficial para agentes de IA (`SKILL.md`)

Pega esta URL en Claude Code, Cursor, Antigravity o ChatGPT:

- **Skill URL:** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **`llms.txt`:** `https://bimwarp.com/llms.txt`
- **Offline Markdown:** `https://bimwarp.com/docs/bimwarp-sdk-docs.md`

---

## Licencias y Contacto

Prueba gratuita de 60 días en [bimwarp.com/portal](https://bimwarp.com/portal?mode=register). Contacto: `hi@bimwarp.com` | `sales@bimwarp.com`
