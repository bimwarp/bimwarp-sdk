<div align="center">

<a href="https://bimwarp.com/?lang=pt">
  <img src="https://bimwarp.com/og/og-home.png?v19" alt="Bimwarp Pure-Rust CAD & BIM SDK" width="100%" />
</a>

<br />

# Bimwarp SDK CAD & BIM Multiplataforma

**SDK CAD, BIM e LiDAR 100% Pure-Rust sem dependências para Desktop, Mobile, Servidor e Web**

[![Última versão](https://img.shields.io/badge/release-v1.2.1%20(Build%206)-0071e3?style=flat-square)](https://github.com/bimwarp/bimwarp-sdk/releases/latest)
[![Plataformas](https://img.shields.io/badge/platforms-9%20Native%20Targets-10b981?style=flat-square)](#downloads-do-sdk-para-9-plataformas)
[![Bindings](https://img.shields.io/badge/bindings-14%20Languages-6366f1?style=flat-square)](#14-bindings-de-linguagens)
[![ABI](https://img.shields.io/badge/C--ABI-v1%20Drop--In%20Stable-0ea5e9?style=flat-square)](https://bimwarp.com/changelog?lang=pt)
[![Air-Gapped](https://img.shields.io/badge/licensing-100%25%20Air--Gapped%20Ed25519-f59e0b?style=flat-square)](https://bimwarp.com/portal?lang=pt)

[Site](https://bimwarp.com/?lang=pt) | [Documentação](https://bimwarp.com/docs?lang=pt) | [Visualizador 3D grátis](https://bimwarp.com/viewer?lang=pt) | [Teste grátis 60 dias](https://bimwarp.com/portal?lang=pt) | [Ponte AI / MCP](https://bimwarp.com/docs/mcp?lang=pt) | [Changelog](https://bimwarp.com/changelog?lang=pt)

**Idiomas:** [English](../../README.md) | [Tiếng Việt](README.vi.md) | [한국어](README.ko.md) | [日本語](README.ja.md) | [简体中文](README.zh.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | [Español](README.es.md) | **Português** | [العربية](README.ar.md)

</div>

---

## Por que escolher o Bimwarp SDK?

O Bimwarp substitui toolkits C++ CAD pesados e APIs em nuvem cobradas por conversão por uma única biblioteca **Pure-Rust C-ABI v1** reforçada que analisa, converte, transmite, detecta interferências, compara e exporta **16+ formatos nativos BIM, CAD, MCAD e LiDAR** em CPUs padrão (sem licenças de software CAD hospedeiro e sem dependência de nuvem).

| Capacidade | Bimwarp SDK `v1.2.1` |
| :--- | :--- |
| **Velocidade em grandes modelos** | Conversão Navisworks e BIM de vários GB até **4,25x mais rápida** com **~50% menos pico de RAM** |
| **Execução em servidor Zero-GPU** | Roda em CPUs padrão Linux, Windows, macOS e contêineres com **$0 custo de GPU** |
| **C-ABI v1 retrocompatível** | Compatibilidade binária garantida em toda a série `1.x` com números de build monotônicos |
| **Output Sinks personalizados** | Transmita malhas, materiais PBR, pranchas 2D e propriedades BIM direto para sua engine ou banco |
| **Tamanho mobile compacto** | XCFramework iOS com apenas **12,2 MB**; Android Gradle 3-ABI com **alinhamento de página de 16 KB** |
| **Licenciamento 100% Air-Gapped** | Verificação offline Ed25519 `BWLIC-v2` vinculada ao hardware em `< 0,05 ms`, zero tráfego externo |
| **Padrão aberto AI / MCP** | Pronto para Ollama, Open WebUI, Cline, OpenCode, VS Code, Cursor, Claude e Codex |

---

## Instalação rápida (alias `latest` e versão fixa `v1.2.1`)

### 1. Instalador automático macOS / Linux / CI (verificado SHA-256)
```bash
# Acompanha sempre a última versão reforçada (atualmente v1.2.1 Build 6)
curl -fsSL https://dl.bimwarp.com/sdk/latest/install.sh | bash

# Ou fixe uma versão específica
curl -fsSL https://dl.bimwarp.com/sdk/v1.2.1/install.sh | bash
```

### 2. Incorporação Web CDN sem bundler
```html
<script src="https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://bimwarp.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless", // "studio" | "headless"
    locale: "pt",
    onSelection: (sel) => console.log("Selected:", sel),
  });
</script>
```
> Carregador multi-mirror com fallback automático: `https://dl.bimwarp.com/sdk/latest/bimwarp-loader.js`

---

## Downloads do SDK para 9 Plataformas

Cada pacote inclui bibliotecas nativas LTO otimizadas, `include/bimwarp.h` e `include/bimwarp.hpp`, bindings de linguagens e somas SHA-256 verificadas ([`SHA256SUMS.txt`](https://dl.bimwarp.com/sdk/latest/SHA256SUMS.txt)).

| Plataforma | Arquitetura | Tamanho | Download direto (`v1.2.1`) | Espelho CDN global |
| :--- | :--- | :---: | :--- | :--- |
| **macOS Universal** | `arm64 + x86_64` | 8,3 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) |
| **macOS Apple Silicon** | `arm64` (M1-M4) | 4,0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) |
| **Windows x64** | `x86_64 MSVC` | 4,4 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) |
| **Windows ARM64** | `aarch64 MSVC` | 4,0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) |
| **Linux x86_64** | `glibc 2.36+` Servidor | 4,6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) |
| **iOS / VisionOS** | `XCFramework` (Dispositivo + Sim) | 12,2 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) |
| **Android Gradle** | `arm64-v8a + armeabi-v7a + x86_64` | 12,6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) |
| **Web / Browser CDN** | ES Module + Auto-Fallback | 7,4 KB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-cdn.js) | [dl.bimwarp.com/sdk/latest](https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js) |

---

## 16+ Formatos Nativos CAD, BIM e LiDAR

| Disciplina | Formatos e extensões | Cobertura de versões | Status |
| :--- | :--- | :--- | :---: |
| **BIM e Coordenação** | Autodesk Revit (`.rvt`, `.rfa`, `.rte`, `.rft`), Navisworks (`.nwd`, `.nwc`, `.nwf`), IFC OpenBIM (`.ifc`, `.ifczip`, `.ifcxml`, `.bcf`) | Revit/NWD 2011-2026+, IFC 2x3 / 4 / 4x3 | Produção |
| **CAD 2D / 3D e Infraestrutura** | AutoCAD (`.dwg`, `.dxf`, `.dwt`), Civil 3D & LandXML (`.xml`, `.landxml`), MicroStation (`.dgn`, `.i.dgn`) | DWG R13-2026+, DGN V7/V8, LandXML 1.2+ | Produção |
| **MCAD e NURBS** | SolidWorks & Parasolid (`.sldprt`, `.x_t`, `.xmt_txt`), STEP & IGES (`.step`, `.stp`, `.igs`), Rhino (`.3dm`), Vector PDF & QIF | SolidWorks 2011-2025, AP203/214/242, Rhino v5-v8 | Produção |
| **LiDAR e 3D em tempo real** | ASTM E57, ASPRS LAS/LAZ, PTS/XYZ, glTF/GLB, OpenUSD (`.usdz`/`.usdc`), OBJ, STL, COLLADA, PLY | LAS/LAZ 1.2-1.4, glTF 2.0, OpenUSD | Produção |
| **Decodificadores Preview** | Tekla (`.trb`), SketchUp 2021+ (`.skp`), Inventor (`.ipt`, `.iam`), Siemens JT (`.jt`), PRC (`.prc`), ReCap (`.rcp`) | Prévia de contêiner e metadados (malha completa em `v1.3`) | Preview |

---

## 14 Bindings de Linguagens

Todos os bindings estão em [`bindings/`](../../bindings/) sobre a interface estável C-ABI v1 (`include/bimwarp.h`, `include/bimwarp.hpp`):

- **Desktop e Servidor:** C (`include/bimwarp.h`), C++ (`include/bimwarp.hpp`), C# / .NET 8+ (`bindings/csharp/`), Python (`bindings/python/`), Go (`bindings/go/`), TypeScript / Node.js (`bindings/typescript/`), Delphi / Pascal (`bindings/pascal/`), Borland C (`bindings/borland/`)
- **Mobile e XR:** Swift / iOS / VisionOS (`bindings/swift/`), Kotlin / Android Gradle (`bindings/android/`, `bindings/kotlin/`), Flutter Dart FFI (`bindings/flutter/`), React Native Zero-Copy JSI (`bindings/react-native/`)
- **Engines 3D e Web:** Unity C# (`bindings/unity/`), React (`bindings/react/`), Vanilla JS CDN (`bindings/web-cdn/`)

---

## Visualizadores Multiplataforma Gratuitos e AI / MCP Aberto

<div align="center">
<a href="https://bimwarp.com/viewer?lang=pt">
  <img src="https://bimwarp.com/og/og-viewer.png?v19" alt="Bimwarp Visualizador 3D/2D BIM e CAD Gratuito" width="88%" />
</a>
</div>

- **Visualizador Web 3D/2D gratuito (`$0`):** Abra modelos imediatamente em [bimwarp.com/viewer](https://bimwarp.com/viewer?lang=pt) sem login.
- **Visualizador Desktop nativo gratuito (`Bimwarp Viewer`):** Visualizador GPU Pure-Rust (DirectX 12 / Apple Metal) 100% offline com caixa de corte, medições, Live Share e **servidor AI / MCP com 16 ferramentas** integrado (`http://127.0.0.1:3100/mcp`).
  - **Windows (Instalador assinado pela Microsoft):** [Baixar instalador (`.exe`)](https://get.microsoft.com/installer/download/9N1F53JGJXRG?referrer=appbadge&cid=bimwarp_github) | [Microsoft Store](https://apps.microsoft.com/detail/9N1F53JGJXRG) | `winget install 9N1F53JGJXRG`
  - **macOS e Linux:** [bimwarp.com/#download](https://bimwarp.com/?lang=pt#download)

---

## Licenciamento e Suporte

- **Teste completo de 60 dias do SDK e Ativador Air-Gapped:** [bimwarp.com/portal](https://bimwarp.com/portal?lang=pt)
- **Termos de licença:** [SDK Comercial](../../licenses/LICENSE-COMMERCIAL.md) | [Teste 60 dias](../../licenses/LICENSE-TRIAL-NONCOMMERCIAL.md) | [Visualizador Gratuito](../../licenses/LICENSE-VIEWER-FREE.md) | [Viewer PRO](../../licenses/LICENSE-VIEWER-PRO.md)
- **AI Agent Skill (`SKILL.md`):** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **Contato e Suporte Corporativo:** `support@bimwarp.com` | `sales@bimwarp.com` | [bimwarp.com](https://bimwarp.com/?lang=pt)
