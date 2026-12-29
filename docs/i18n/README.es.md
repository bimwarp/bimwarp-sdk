<div align="center">

<a href="https://bimwarp.com/?lang=es">
  <img src="https://bimwarp.com/og/og-home.png?v19" alt="Bimwarp Pure-Rust CAD & BIM SDK" width="100%" />
</a>

<br />

# Bimwarp SDK CAD & BIM Multiplataforma

**SDK de CAD, BIM y LiDAR 100% Pure-Rust sin dependencias para Desktop, Móvil, Servidor y Web**

[![Última versión](https://img.shields.io/badge/release-v1.2.1%20(Build%206)-0071e3?style=flat-square)](https://github.com/bimwarp/bimwarp-sdk/releases/latest)
[![Plataformas](https://img.shields.io/badge/platforms-9%20Native%20Targets-10b981?style=flat-square)](#descargas-del-sdk-para-9-plataformas)
[![Bindings](https://img.shields.io/badge/bindings-14%20Languages-6366f1?style=flat-square)](#14-bindings-de-lenguajes)
[![ABI](https://img.shields.io/badge/C--ABI-v1%20Drop--In%20Stable-0ea5e9?style=flat-square)](https://bimwarp.com/changelog?lang=es)
[![Air-Gapped](https://img.shields.io/badge/licensing-100%25%20Air--Gapped%20Ed25519-f59e0b?style=flat-square)](https://bimwarp.com/portal?lang=es)

[Sitio web](https://bimwarp.com/?lang=es) | [Documentación](https://bimwarp.com/docs?lang=es) | [Visor 3D gratis](https://bimwarp.com/viewer?lang=es) | [Prueba gratis 60 días](https://bimwarp.com/portal?lang=es) | [Puente AI / MCP](https://bimwarp.com/docs/mcp?lang=es) | [Historial](https://bimwarp.com/changelog?lang=es)

**Idiomas:** [English](../../README.md) | [Tiếng Việt](README.vi.md) | [한국어](README.ko.md) | [日本語](README.ja.md) | [简体中文](README.zh.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | **Español** | [Português](README.pt.md) | [العربية](README.ar.md)

</div>

---

## ¿Por qué Bimwarp SDK?

Bimwarp reemplaza los pesados kits C++ de CAD y las APIs en la nube cobradas por conversión con una única biblioteca **Pure-Rust C-ABI v1** endurecida que analiza, convierte, transmite, detecta colisiones, compara y exporta **16+ formatos nativos BIM, CAD, MCAD y LiDAR** en CPUs estándar (sin licencias de software CAD anfitrión y sin dependencia de la nube).

| Capacidad | Bimwarp SDK `v1.2.1` |
| :--- | :--- |
| **Velocidad en grandes modelos** | Conversión de Navisworks y BIM de varios GB hasta **4,25x más rápida** con **~50% menos pico de RAM** |
| **Ejecución en servidor Zero-GPU** | Funciona en CPUs estándar de Linux, Windows, macOS y contenedores con **$0 costo de GPU** |
| **C-ABI v1 compatible** | Compatibilidad binaria garantizada en toda la serie `1.x` más números de build monotónicos |
| **Output Sinks personalizados** | Transmita mallas, materiales PBR, planos 2D y propiedades BIM directamente a su motor o base de datos |
| **Huella móvil compacta** | XCFramework de iOS en solo **12,2 MB**; Android Gradle 3-ABI con **alineación de página de 16 KB** |
| **Licencias 100% Air-Gapped** | Verificación sin conexión Ed25519 `BWLIC-v2` vinculada al hardware en `< 0,05 ms`, cero llamadas salientes |
| **Estándar abierto AI / MCP** | Listo para usar con Ollama, Open WebUI, Cline, OpenCode, VS Code, Cursor, Claude y Codex |

---

## Instalación rápida (alias `latest` y versión fija `v1.2.1`)

### 1. Instalador automático macOS / Linux / CI (verificado con SHA-256)
```bash
# Sigue siempre la última versión endurecida (actualmente v1.2.1 Build 6)
curl -fsSL https://dl.bimwarp.com/sdk/latest/install.sh | bash

# O fijar una versión específica
curl -fsSL https://dl.bimwarp.com/sdk/v1.2.1/install.sh | bash
```

### 2. Integración Web CDN sin bundler
```html
<script src="https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://bimwarp.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless", // "studio" | "headless"
    locale: "es",
    onSelection: (sel) => console.log("Selected:", sel),
  });
</script>
```
> Cargador multi-mirror con respaldo automático: `https://dl.bimwarp.com/sdk/latest/bimwarp-loader.js`

---

## Descargas del SDK para 9 Plataformas

Cada paquete incluye bibliotecas nativas LTO sin símbolos internos, `include/bimwarp.h` y `include/bimwarp.hpp`, bindings de lenguajes y sumas SHA-256 verificadas ([`SHA256SUMS.txt`](https://dl.bimwarp.com/sdk/latest/SHA256SUMS.txt)).

| Plataforma | Arquitectura | Tamaño | Descarga directa (`v1.2.1`) | Espejo CDN global |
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

## 16+ Formatos Nativos CAD, BIM y LiDAR

| Disciplina | Formatos y extensiones | Cobertura de versiones | Estado |
| :--- | :--- | :--- | :---: |
| **BIM y Coordinación** | Autodesk Revit (`.rvt`, `.rfa`, `.rte`, `.rft`), Navisworks (`.nwd`, `.nwc`, `.nwf`), IFC OpenBIM (`.ifc`, `.ifczip`, `.ifcxml`, `.bcf`) | Revit/NWD 2011-2026+, IFC 2x3 / 4 / 4x3 | Producción |
| **CAD 2D / 3D y Obra Civil** | AutoCAD (`.dwg`, `.dxf`, `.dwt`), Civil 3D & LandXML (`.xml`, `.landxml`), MicroStation (`.dgn`, `.i.dgn`) | DWG R13-2026+, DGN V7/V8, LandXML 1.2+ | Producción |
| **MCAD y NURBS** | SolidWorks & Parasolid (`.sldprt`, `.x_t`, `.xmt_txt`), STEP & IGES (`.step`, `.stp`, `.igs`), Rhino (`.3dm`), Vector PDF & QIF | SolidWorks 2011-2025, AP203/214/242, Rhino v5-v8 | Producción |
| **LiDAR y 3D en tiempo real** | ASTM E57, ASPRS LAS/LAZ, PTS/XYZ, glTF/GLB, OpenUSD (`.usdz`/`.usdc`), OBJ, STL, COLLADA, PLY | LAS/LAZ 1.2-1.4, glTF 2.0, OpenUSD | Producción |
| **Decodificadores Preview** | Tekla (`.trb`), SketchUp 2021+ (`.skp`), Inventor (`.ipt`, `.iam`), Siemens JT (`.jt`), PRC (`.prc`), ReCap (`.rcp`) | Vista previa de contenedor y metadatos (malla completa en `v1.3`) | Preview |

---

## 14 Bindings de Lenguajes

Todos los bindings residen en [`bindings/`](../../bindings/) y apuntan a la interfaz estable C-ABI v1 (`include/bimwarp.h`, `include/bimwarp.hpp`):

- **Desktop y Servidor:** C (`include/bimwarp.h`), C++ (`include/bimwarp.hpp`), C# / .NET 8+ (`bindings/csharp/`), Python (`bindings/python/`), Go (`bindings/go/`), TypeScript / Node.js (`bindings/typescript/`), Delphi / Pascal (`bindings/pascal/`), Borland C (`bindings/borland/`)
- **Móvil y XR:** Swift / iOS / VisionOS (`bindings/swift/`), Kotlin / Android Gradle (`bindings/android/`, `bindings/kotlin/`), Flutter Dart FFI (`bindings/flutter/`), React Native Zero-Copy JSI (`bindings/react-native/`)
- **Motores 3D y Web:** Unity C# (`bindings/unity/`), React (`bindings/react/`), Vanilla JS CDN (`bindings/web-cdn/`)

---

## Visores Multiplataforma Gratuitos y AI / MCP Abierto

<div align="center">
<a href="https://bimwarp.com/viewer?lang=es">
  <img src="https://bimwarp.com/og/og-viewer.png?v19" alt="Bimwarp Visor 3D/2D BIM y CAD Gratuito" width="88%" />
</a>
</div>

- **Visor Web 3D/2D gratuito (`$0`):** Abra modelos al instante en [bimwarp.com/viewer](https://bimwarp.com/viewer?lang=es) sin registro.
- **Visor Desktop nativo gratuito (`Bimwarp Viewer`):** Visor GPU Pure-Rust (DirectX 12 / Apple Metal) 100% sin conexión con caja de sección, mediciones, Live Share y **servidor AI / MCP de 16 herramientas** integrado (`http://127.0.0.1:3100/mcp`).
  - **Windows (Instalador firmado por Microsoft):** [Descargar instalador (`.exe`)](https://get.microsoft.com/installer/download/9N1F53JGJXRG?referrer=appbadge&cid=bimwarp_github) | [Microsoft Store](https://apps.microsoft.com/detail/9N1F53JGJXRG) | `winget install 9N1F53JGJXRG`
  - **macOS y Linux:** [bimwarp.com/#download](https://bimwarp.com/?lang=es#download)

---

## Licencias y Soporte

- **Prueba SDK completa de 60 días y Activador Air-Gapped:** [bimwarp.com/portal](https://bimwarp.com/portal?lang=es)
- **Términos de licencia:** [SDK Comercial](../../licenses/LICENSE-COMMERCIAL.md) | [Prueba 60 días](../../licenses/LICENSE-TRIAL-NONCOMMERCIAL.md) | [Visor Gratuito](../../licenses/LICENSE-VIEWER-FREE.md) | [Viewer PRO](../../licenses/LICENSE-VIEWER-PRO.md)
- **AI Agent Skill (`SKILL.md`):** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **Contacto y Soporte Empresarial:** `support@bimwarp.com` | `sales@bimwarp.com` | [bimwarp.com](https://bimwarp.com/?lang=es)
