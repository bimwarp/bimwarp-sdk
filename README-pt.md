<p align="center">
  <a href="https://bimwarp.com/?lang=pt">
    <img src="assets/banner.png" alt="Bimwarp CAD & BIM SDK" width="100%" />
  </a>
</p>

<h1 align="center">Bimwarp CAD &amp; BIM SDK (v1.0.0)</h1>

<p align="center">
  <strong>Um motor multiplataforma 100% Rust para 16+ formatos nativos de BIM e CAD</strong><br/>
  Zero licenças CAD externas · Zero GPU no servidor · 100% Air-Gapped · 12 linguagens
</p>

<p align="center">
  <a href="https://bimwarp.com/?lang=pt"><strong>Site</strong></a> |
  <a href="https://bimwarp.com/docs"><strong>Documentação</strong></a> |
  <a href="https://bimwarp.com/viewer"><strong>Visualizador 3D/2D</strong></a> |
  <a href="https://bimwarp.com/portal?mode=register"><strong>Teste grátis de 60 dias</strong></a> |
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
  <a href="README-es.md">Español</a> |
  <a href="README-pt.md"><strong>Português</strong></a> |
  <a href="README-ar.md">العربية</a>
</p>

---

## Por que escolher o Bimwarp SDK

- **16+ formatos nativos BIM/CAD/LiDAR:** Revit (.rvt), Navisworks (.nwd), IFC (2x3/4/4X3), DWG/DXF, Civil 3D, LandXML, DGN, STEP, IGES, Rhino 3DM, SketchUp, JT, glTF, USD, LAS/LAZ/E57.
- **12 bindings:** C, C++, C#/.NET, Python, Go, Swift, Kotlin, JavaScript (CDN), TypeScript, React Native Zero-Copy JSI, Delphi/Pascal e Borland C.
- **Hooks Zero-Copy (`BwOutputSinkV1`):** Envie malhas, materiais PBR, pranchas 2D e propriedades diretamente para seu motor ou banco de dados.
- **Armazenamento canônico (`.bwpack` + `.bwpr`):** Geometria LZ4 + BLAKE3 CAS com `mmap` e busca SQLite WAL FTS5 em menos de 1 ms.
- **Licenciamento 100% Air-Gapped (`BWLIC-v2`):** Ativação offline Ed25519 vinculada ao hardware, sem chamadas externas.

---

## Início rápido em 3 minutos

```bash
bwarp init --sdk v1.0.0
bwarp activate --key ./license.bwlic --air-gapped
bwarp convert Tower.rvt -o out/Tower.bwpack --format bwpack --locale pt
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

## Skill oficial para Agentes de IA (`SKILL.md`)

Cole esta URL no Claude Code, Cursor, Antigravity ou ChatGPT:

- **Skill URL:** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **`llms.txt`:** `https://bimwarp.com/llms.txt`
- **Offline Markdown:** `https://bimwarp.com/docs/bimwarp-sdk-docs.md`

---

## Licenciamento e Contato

Teste grátis de 60 dias em [bimwarp.com/portal](https://bimwarp.com/portal?mode=register). Contato: `hi@bimwarp.com` | `sales@bimwarp.com`
