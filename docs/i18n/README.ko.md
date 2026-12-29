<div align="center">

<a href="https://bimwarp.com/?lang=ko">
  <img src="https://bimwarp.com/og/og-home.png?v19" alt="Bimwarp Pure-Rust CAD & BIM SDK" width="100%" />
</a>

<br />

# Bimwarp 멀티플랫폼 CAD & BIM SDK

**데스크톱, 모바일, 서버, 웹을 위한 100% 순수 Rust 기반 무의존성 CAD, BIM, LiDAR SDK**

[![최신 릴리스](https://img.shields.io/badge/release-v1.2.1%20(Build%206)-0071e3?style=flat-square)](https://github.com/bimwarp/bimwarp-sdk/releases/latest)
[![플랫폼](https://img.shields.io/badge/platforms-9%20Native%20Targets-10b981?style=flat-square)](#9개-플랫폼-sdk-다운로드)
[![바인딩](https://img.shields.io/badge/bindings-14%20Languages-6366f1?style=flat-square)](#14개-언어-바인딩)
[![ABI](https://img.shields.io/badge/C--ABI-v1%20Drop--In%20Stable-0ea5e9?style=flat-square)](https://bimwarp.com/changelog?lang=ko)
[![Air-Gapped](https://img.shields.io/badge/licensing-100%25%20Air--Gapped%20Ed25519-f59e0b?style=flat-square)](https://bimwarp.com/portal?lang=ko)

[웹사이트](https://bimwarp.com/?lang=ko) | [개발자 문서](https://bimwarp.com/docs?lang=ko) | [무료 3D 뷰어](https://bimwarp.com/viewer?lang=ko) | [60일 무료 체험](https://bimwarp.com/portal?lang=ko) | [AI / MCP 브리지](https://bimwarp.com/docs/mcp?lang=ko) | [변경 이력](https://bimwarp.com/changelog?lang=ko)

**언어:** [English](../../README.md) | [Tiếng Việt](README.vi.md) | **한국어** | [日本語](README.ja.md) | [简体中文](README.zh.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | [Español](README.es.md) | [Português](README.pt.md) | [العربية](README.ar.md)

</div>

---

## 왜 Bimwarp SDK인가?

Bimwarp는 무거운 레거시 C++ CAD 툴킷과 종량제 클라우드 변환 API를 단 하나의 강화된 **Pure-Rust C-ABI v1** 라이브러리로 대체합니다. 별도의 CAD 호스트 라이선스나 클라우드 종속성 없이 일반 CPU에서 **16개 이상의 네이티브 BIM, CAD, MCAD, LiDAR 포맷**을 파싱, 변환, 스트리밍, 간섭 검토, 비교, 내보내기까지 처리합니다.

| 핵심 역량 | Bimwarp SDK `v1.2.1` |
| :--- | :--- |
| **대용량 모델 고속 처리** | GB급 Navisworks 및 BIM 변환 최대 **4.25배 가속**, 피크 RAM 사용량 **~50% 절감** |
| **Zero-GPU 서버 실행** | 표준 Linux, Windows, macOS CPU 및 컨테이너 환경에서 **GPU 비용 $0**으로 동작 |
| **드롭인 C-ABI v1 호환** | 모든 `1.x` 릴리스 간 바이너리 하위 호환성 보장 및 단조 증가 빌드 번호 제공 |
| **커스텀 Output Sink 훅** | 메시, PBR 재질, 2D 도면, BIM 속성을 엔진이나 데이터베이스로 직접 스트리밍 |
| **초경량 모바일 패키지** | iOS XCFramework 단 **12.2 MB**, Android 3-ABI Gradle **16 KB 페이지 정렬** 지원 |
| **100% 에어갭 오프라인 라이선스** | 외부 네트워크 호출 없이 `< 0.05 ms`로 하드웨어 바인딩 Ed25519 `BWLIC-v2` 검증 |
| **개방형 AI / MCP 표준** | Ollama, Open WebUI, Cline, OpenCode, VS Code, Cursor, Claude, Codex 즉시 연동 |

---

## 빠른 설치 (`latest` 별칭 및 고정 버전 `v1.2.1`)

### 1. macOS / Linux / CI 자동 설치 (SHA-256 무결성 검증)
```bash
# 항상 최신 보안 강화 릴리스 추적 (현재 v1.2.1 Build 6)
curl -fsSL https://dl.bimwarp.com/sdk/latest/install.sh | bash

# 특정 릴리스 버전 고정 설치
curl -fsSL https://dl.bimwarp.com/sdk/v1.2.1/install.sh | bash
```

### 2. 번들러 없는 Web CDN 임베드
```html
<script src="https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://bimwarp.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless", // "studio" | "headless"
    locale: "ko",
    onSelection: (sel) => console.log("Selected:", sel),
  });
</script>
```
> 멀티 미러 자동 폴백 로더: `https://dl.bimwarp.com/sdk/latest/bimwarp-loader.js`

---

## 9개 플랫폼 SDK 다운로드

모든 패키지에는 LTO 최적화 네이티브 라이브러리, `include/bimwarp.h` 및 `include/bimwarp.hpp`, 언어 바인딩, 검증된 SHA-256 체크섬([`SHA256SUMS.txt`](https://dl.bimwarp.com/sdk/latest/SHA256SUMS.txt))이 포함되어 있습니다.

| 플랫폼 | 아키텍처 | 크기 | 직접 다운로드 (`v1.2.1`) | 글로벌 CDN 미러 |
| :--- | :--- | :---: | :--- | :--- |
| **macOS Universal** | `arm64 + x86_64` | 8.3 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) |
| **macOS Apple Silicon** | `arm64` (M1-M4) | 4.0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) |
| **Windows x64** | `x86_64 MSVC` | 4.4 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) |
| **Windows ARM64** | `aarch64 MSVC` | 4.0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) |
| **Linux x86_64** | `glibc 2.36+` Server | 4.6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) |
| **iOS / VisionOS** | `XCFramework` (기기 + 시뮬레이터) | 12.2 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) |
| **Android Gradle** | `arm64-v8a + armeabi-v7a + x86_64` | 12.6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) |
| **Web / Browser CDN** | ES Module + Auto-Fallback | 7.4 KB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-cdn.js) | [dl.bimwarp.com/sdk/latest](https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js) |

---

## 16개 이상 네이티브 CAD, BIM & LiDAR 포맷

| 분야 | 지원 포맷 및 확장자 | 버전 지원 범위 | 상태 |
| :--- | :--- | :--- | :---: |
| **BIM 및 코디네이션** | Autodesk Revit (`.rvt`, `.rfa`, `.rte`, `.rft`), Navisworks (`.nwd`, `.nwc`, `.nwf`), IFC OpenBIM (`.ifc`, `.ifczip`, `.ifcxml`, `.bcf`) | Revit/NWD 2011-2026+, IFC 2x3 / 4 / 4x3 | 프로덕션 |
| **2D / 3D CAD 및 토목** | AutoCAD (`.dwg`, `.dxf`, `.dwt`), Civil 3D & LandXML (`.xml`, `.landxml`), MicroStation (`.dgn`, `.i.dgn`) | DWG R13-2026+, DGN V7/V8, LandXML 1.2+ | 프로덕션 |
| **MCAD 및 NURBS** | SolidWorks & Parasolid (`.sldprt`, `.x_t`, `.xmt_txt`), STEP & IGES (`.step`, `.stp`, `.igs`), Rhino (`.3dm`), Vector PDF & QIF | SolidWorks 2011-2025, AP203/214/242, Rhino v5-v8 | 프로덕션 |
| **LiDAR 및 실시간 3D** | ASTM E57, ASPRS LAS/LAZ, PTS/XYZ, glTF/GLB, OpenUSD (`.usdz`/`.usdc`), OBJ, STL, COLLADA, PLY | LAS/LAZ 1.2-1.4, glTF 2.0, OpenUSD | 프로덕션 |
| **프리뷰 디코더** | Tekla (`.trb`), SketchUp 2021+ (`.skp`), Inventor (`.ipt`, `.iam`), Siemens JT (`.jt`), PRC (`.prc`), ReCap (`.rcp`) | 컨테이너 및 메타데이터 프리뷰 (전체 메시 `v1.3` 예정) | 프리뷰 |

---

## 14개 언어 바인딩

모든 바인딩은 [`bindings/`](../../bindings/)에 위치하며 안정적인 C-ABI v1(`include/bimwarp.h`, `include/bimwarp.hpp`)을 대상으로 합니다.

- **데스크톱 및 서버:** C (`include/bimwarp.h`), C++ (`include/bimwarp.hpp`), C# / .NET 8+ (`bindings/csharp/`), Python (`bindings/python/`), Go (`bindings/go/`), TypeScript / Node.js (`bindings/typescript/`), Delphi / Pascal (`bindings/pascal/`), Borland C (`bindings/borland/`)
- **모바일 및 XR:** Swift / iOS / VisionOS (`bindings/swift/`), Kotlin / Android Gradle (`bindings/android/`, `bindings/kotlin/`), Flutter Dart FFI (`bindings/flutter/`), React Native Zero-Copy JSI (`bindings/react-native/`)
- **3D 엔진 및 웹:** Unity C# (`bindings/unity/`), React (`bindings/react/`), Vanilla JS CDN (`bindings/web-cdn/`)

---

## 무료 멀티플랫폼 뷰어 및 개방형 AI / MCP

<div align="center">
<a href="https://bimwarp.com/viewer?lang=ko">
  <img src="https://bimwarp.com/og/og-viewer.png?v19" alt="Bimwarp 무료 3D/2D BIM & CAD 뷰어" width="88%" />
</a>
</div>

- **무료 웹 3D/2D 뷰어 (`$0`):** 로그인 없이 [bimwarp.com/viewer](https://bimwarp.com/viewer?lang=ko)에서 모델을 즉시 열 수 있습니다.
- **무료 네이티브 데스크톱 뷰어 (`Bimwarp Viewer`):** 100% 오프라인 Pure-Rust GPU 뷰어(DirectX 12 / Apple Metal)로 단면 박스, 측정, Live Share 및 내장 **16개 도구 AI / MCP 서버**(`http://127.0.0.1:3100/mcp`)를 제공합니다.
  - **Windows (Microsoft 서명 설치 프로그램):** [설치 프로그램 다운로드 (`.exe`)](https://get.microsoft.com/installer/download/9N1F53JGJXRG?referrer=appbadge&cid=bimwarp_github) | [Microsoft Store](https://apps.microsoft.com/detail/9N1F53JGJXRG) | `winget install 9N1F53JGJXRG`
  - **macOS 및 Linux:** [bimwarp.com/#download](https://bimwarp.com/?lang=ko#download)

---

## 라이선스 및 지원

- **60일 전체 SDK 무료 체험 및 에어갭 활성화:** [bimwarp.com/portal](https://bimwarp.com/portal?lang=ko)
- **라이선스 약관:** [상용 SDK](../../licenses/LICENSE-COMMERCIAL.md) | [60일 체험](../../licenses/LICENSE-TRIAL-NONCOMMERCIAL.md) | [무료 뷰어](../../licenses/LICENSE-VIEWER-FREE.md) | [Viewer PRO](../../licenses/LICENSE-VIEWER-PRO.md)
- **AI Agent Skill (`SKILL.md`):** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **문의 및 엔터프라이즈 지원:** `support@bimwarp.com` | `sales@bimwarp.com` | [bimwarp.com](https://bimwarp.com/?lang=ko)
