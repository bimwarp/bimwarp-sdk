<div align="center">

<a href="https://bimwarp.com/?lang=fr">
  <img src="https://bimwarp.com/og/og-home.png?v19" alt="Bimwarp Pure-Rust CAD & BIM SDK" width="100%" />
</a>

<br />

# Bimwarp SDK CAD & BIM Multiplateforme

**SDK CAD, BIM & LiDAR 100% Pure-Rust sans dépendance pour Desktop, Mobile, Serveur & Web**

[![Dernière version](https://img.shields.io/badge/release-v1.2.1%20(Build%206)-0071e3?style=flat-square)](https://github.com/bimwarp/bimwarp-sdk/releases/latest)
[![Plateformes](https://img.shields.io/badge/platforms-9%20Native%20Targets-10b981?style=flat-square)](#téléchargements-sdk-9-plateformes)
[![Bindings](https://img.shields.io/badge/bindings-14%20Languages-6366f1?style=flat-square)](#14-bindings-de-langages)
[![ABI](https://img.shields.io/badge/C--ABI-v1%20Drop--In%20Stable-0ea5e9?style=flat-square)](https://bimwarp.com/changelog?lang=fr)
[![Air-Gapped](https://img.shields.io/badge/licensing-100%25%20Air--Gapped%20Ed25519-f59e0b?style=flat-square)](https://bimwarp.com/portal?lang=fr)

[Site web](https://bimwarp.com/?lang=fr) | [Documentation](https://bimwarp.com/docs?lang=fr) | [Visionneuse 3D gratuite](https://bimwarp.com/viewer?lang=fr) | [Essai gratuit 60 jours](https://bimwarp.com/portal?lang=fr) | [Pont AI / MCP](https://bimwarp.com/docs/mcp?lang=fr) | [Journal des versions](https://bimwarp.com/changelog?lang=fr)

**Langues :** [English](../../README.md) | [Tiếng Việt](README.vi.md) | [한국어](README.ko.md) | [日本語](README.ja.md) | [简体中文](README.zh.md) | [Deutsch](README.de.md) | **Français** | [Español](README.es.md) | [Português](README.pt.md) | [العربية](README.ar.md)

</div>

---

## Pourquoi choisir Bimwarp SDK ?

Bimwarp remplace les kits C++ CAD lourds et les API cloud facturées à la conversion par une bibliothèque **Pure-Rust C-ABI v1** durcie unique qui analyse, convertit, diffuse, détecte les conflits, compare et exporte **16+ formats natifs BIM, CAD, MCAD et LiDAR** sur CPU standard (sans licence CAD hôte et sans verrouillage cloud).

| Capacité | Bimwarp SDK `v1.2.1` |
| :--- | :--- |
| **Vitesse sur grands modèles** | Conversion Navisworks & BIM multi-Go jusqu'à **4,25x plus rapide** avec **~50% de pic RAM en moins** |
| **Exécution serveur Zero-GPU** | Fonctionne sur CPU Linux, Windows, macOS et conteneurs standard avec **$0 coût GPU** |
| **C-ABI v1 rétrocompatible** | Compatibilité binaire garantie sur toute la branche `1.x` avec numéros de build monotones |
| **Sinks de sortie personnalisés** | Diffusez maillages, matériaux PBR, plans 2D et propriétés BIM directement vers votre moteur ou base |
| **Empreinte mobile ultra-compacte** | XCFramework iOS de seulement **12,2 Mo** ; Android Gradle 3-ABI avec **alignement de page 16 Ko** |
| **Licence 100% Air-Gapped** | Vérification hors ligne Ed25519 `BWLIC-v2` liée au matériel en `< 0,05 ms`, zéro appel réseau sortant |
| **Standard ouvert AI / MCP** | Prêt à l'emploi avec Ollama, Open WebUI, Cline, OpenCode, VS Code, Cursor, Claude & Codex |

---

## Installation rapide (alias `latest` et version fixe `v1.2.1`)

### 1. Installateur automatique macOS / Linux / CI (vérifié SHA-256)
```bash
# Suit toujours la dernière version durcie (actuellement v1.2.1 Build 6)
curl -fsSL https://dl.bimwarp.com/sdk/latest/install.sh | bash

# Ou figer une version précise
curl -fsSL https://dl.bimwarp.com/sdk/v1.2.1/install.sh | bash
```

### 2. Intégration Web CDN sans bundler
```html
<script src="https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://bimwarp.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless", // "studio" | "headless"
    locale: "fr",
    onSelection: (sel) => console.log("Selected:", sel),
  });
</script>
```
> Chargeur multi-miroir avec bascule automatique : `https://dl.bimwarp.com/sdk/latest/bimwarp-loader.js`

---

## Téléchargements SDK 9 Plateformes

Chaque archive inclut les bibliothèques natives LTO strippées, `include/bimwarp.h` et `include/bimwarp.hpp`, les bindings de langages et les sommes SHA-256 vérifiées ([`SHA256SUMS.txt`](https://dl.bimwarp.com/sdk/latest/SHA256SUMS.txt)).

| Plateforme | Architecture | Taille | Téléchargement direct (`v1.2.1`) | Miroir CDN mondial |
| :--- | :--- | :---: | :--- | :--- |
| **macOS Universal** | `arm64 + x86_64` | 8,3 Mo | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) |
| **macOS Apple Silicon** | `arm64` (M1-M4) | 4,0 Mo | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) |
| **Windows x64** | `x86_64 MSVC` | 4,4 Mo | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) |
| **Windows ARM64** | `aarch64 MSVC` | 4,0 Mo | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) |
| **Linux x86_64** | `glibc 2.36+` Serveur | 4,6 Mo | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) |
| **iOS / VisionOS** | `XCFramework` (Appareil + Sim) | 12,2 Mo | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) |
| **Android Gradle** | `arm64-v8a + armeabi-v7a + x86_64` | 12,6 Mo | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) |
| **Web / Browser CDN** | ES Module + Auto-Fallback | 7,4 Ko | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-cdn.js) | [dl.bimwarp.com/sdk/latest](https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js) |

---

## 16+ Formats Natifs CAD, BIM & LiDAR

| Discipline | Formats et extensions | Couverture de versions | Statut |
| :--- | :--- | :--- | :---: |
| **BIM & Coordination** | Autodesk Revit (`.rvt`, `.rfa`, `.rte`, `.rft`), Navisworks (`.nwd`, `.nwc`, `.nwf`), IFC OpenBIM (`.ifc`, `.ifczip`, `.ifcxml`, `.bcf`) | Revit/NWD 2011-2026+, IFC 2x3 / 4 / 4x3 | Production |
| **CAD 2D / 3D & Génie civil** | AutoCAD (`.dwg`, `.dxf`, `.dwt`), Civil 3D & LandXML (`.xml`, `.landxml`), MicroStation (`.dgn`, `.i.dgn`) | DWG R13-2026+, DGN V7/V8, LandXML 1.2+ | Production |
| **MCAD & NURBS** | SolidWorks & Parasolid (`.sldprt`, `.x_t`, `.xmt_txt`), STEP & IGES (`.step`, `.stp`, `.igs`), Rhino (`.3dm`), Vector PDF & QIF | SolidWorks 2011-2025, AP203/214/242, Rhino v5-v8 | Production |
| **LiDAR & 3D Temps réel** | ASTM E57, ASPRS LAS/LAZ, PTS/XYZ, glTF/GLB, OpenUSD (`.usdz`/`.usdc`), OBJ, STL, COLLADA, PLY | LAS/LAZ 1.2-1.4, glTF 2.0, OpenUSD | Production |
| **Décodeurs Aperçu** | Tekla (`.trb`), SketchUp 2021+ (`.skp`), Inventor (`.ipt`, `.iam`), Siemens JT (`.jt`), PRC (`.prc`), ReCap (`.rcp`) | Aperçu conteneur et métadonnées (maillage complet en `v1.3`) | Aperçu |

---

## 14 Bindings de Langages

Tous les bindings se trouvent dans [`bindings/`](../../bindings/) et reposent sur l'interface stable C-ABI v1 (`include/bimwarp.h`, `include/bimwarp.hpp`) :

- **Desktop & Serveur :** C (`include/bimwarp.h`), C++ (`include/bimwarp.hpp`), C# / .NET 8+ (`bindings/csharp/`), Python (`bindings/python/`), Go (`bindings/go/`), TypeScript / Node.js (`bindings/typescript/`), Delphi / Pascal (`bindings/pascal/`), Borland C (`bindings/borland/`)
- **Mobile & XR :** Swift / iOS / VisionOS (`bindings/swift/`), Kotlin / Android Gradle (`bindings/android/`, `bindings/kotlin/`), Flutter Dart FFI (`bindings/flutter/`), React Native Zero-Copy JSI (`bindings/react-native/`)
- **Moteurs 3D & Web :** Unity C# (`bindings/unity/`), React (`bindings/react/`), Vanilla JS CDN (`bindings/web-cdn/`)

---

## Visionneuses Multiplateformes Gratuites & AI / MCP Ouvert

<div align="center">
<a href="https://bimwarp.com/viewer?lang=fr">
  <img src="https://bimwarp.com/og/og-viewer.png?v19" alt="Bimwarp Visionneuse BIM & CAD 3D/2D gratuite" width="88%" />
</a>
</div>

- **Visionneuse Web 3D/2D gratuite (`$0`) :** Ouvrez vos modèles instantanément sur [bimwarp.com/viewer](https://bimwarp.com/viewer?lang=fr) sans inscription.
- **Visionneuse Desktop native gratuite (`Bimwarp Viewer`) :** Moteur GPU Pure-Rust (DirectX 12 / Apple Metal) 100% hors ligne avec boîte de coupe, mesures, Live Share et **serveur AI / MCP 16 outils** intégré (`http://127.0.0.1:3100/mcp`).
  - **Windows (Installateur signé Microsoft) :** [Télécharger l'installateur (`.exe`)](https://get.microsoft.com/installer/download/9N1F53JGJXRG?referrer=appbadge&cid=bimwarp_github) | [Microsoft Store](https://apps.microsoft.com/detail/9N1F53JGJXRG) | `winget install 9N1F53JGJXRG`
  - **macOS & Linux :** [bimwarp.com/#download](https://bimwarp.com/?lang=fr#download)

---

## Licences & Support

- **Essai SDK complet 60 jours & Activateur Air-Gapped :** [bimwarp.com/portal](https://bimwarp.com/portal?lang=fr)
- **Conditions de licence :** [SDK Commercial](../../licenses/LICENSE-COMMERCIAL.md) | [Essai 60 jours](../../licenses/LICENSE-TRIAL-NONCOMMERCIAL.md) | [Viewer Gratuit](../../licenses/LICENSE-VIEWER-FREE.md) | [Viewer PRO](../../licenses/LICENSE-VIEWER-PRO.md)
- **AI Agent Skill (`SKILL.md`) :** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **Contact & Support Entreprise :** `support@bimwarp.com` | `sales@bimwarp.com` | [bimwarp.com](https://bimwarp.com/?lang=fr)
