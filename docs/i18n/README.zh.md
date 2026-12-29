<div align="center">

<a href="https://bimwarp.com/?lang=zh">
  <img src="https://bimwarp.com/og/og-home.png?v19" alt="Bimwarp Pure-Rust CAD & BIM SDK" width="100%" />
</a>

<br />

# Bimwarp 跨平台 CAD & BIM SDK

**面向桌面端、移动端、服务器与 Web 的 100% 纯 Rust 零依赖 CAD / BIM / LiDAR SDK**

[![最新版本](https://img.shields.io/badge/release-v1.2.1%20(Build%206)-0071e3?style=flat-square)](https://github.com/bimwarp/bimwarp-sdk/releases/latest)
[![支持平台](https://img.shields.io/badge/platforms-9%20Native%20Targets-10b981?style=flat-square)](#9-大原生平台-sdk-下载)
[![语言绑定](https://img.shields.io/badge/bindings-14%20Languages-6366f1?style=flat-square)](#14-种语言绑定)
[![ABI](https://img.shields.io/badge/C--ABI-v1%20Drop--In%20Stable-0ea5e9?style=flat-square)](https://bimwarp.com/changelog?lang=zh)
[![Air-Gapped](https://img.shields.io/badge/licensing-100%25%20Air--Gapped%20Ed25519-f59e0b?style=flat-square)](https://bimwarp.com/portal?lang=zh)

[官方网站](https://bimwarp.com/?lang=zh) | [开发文档](https://bimwarp.com/docs?lang=zh) | [免费 3D 查看器](https://bimwarp.com/viewer?lang=zh) | [60 天免费试用](https://bimwarp.com/portal?lang=zh) | [AI / MCP 桥接](https://bimwarp.com/docs/mcp?lang=zh) | [更新日志](https://bimwarp.com/changelog?lang=zh)

**语言:** [English](../../README.md) | [Tiếng Việt](README.vi.md) | [한국어](README.ko.md) | [日本語](README.ja.md) | **简体中文** | [Deutsch](README.de.md) | [Français](README.fr.md) | [Español](README.es.md) | [Português](README.pt.md) | [العربية](README.ar.md)

</div>

---

## 为什么选择 Bimwarp SDK？

Bimwarp 以单一加固的 **Pure-Rust C-ABI v1** 原生库，全面取代笨重的传统 C++ CAD 工具包与按次计费的云端转换 API。无需任何宿主 CAD 软件许可或云端锁定，即可在标准 CPU 上高速解析、转换、流式输出、碰撞检测、模型比对并导出 **16+ 种原生 BIM、CAD、MCAD 与 LiDAR 格式**。

| 核心优势 | Bimwarp SDK `v1.2.1` |
| :--- | :--- |
| **超大模型极速转换** | GB 级 Navisworks 与 BIM 转换提速最高 **4.25 倍**，峰值内存占用降低 **约 50%** |
| **零 GPU 服务器运行** | 直接运行于标准 Linux / Windows / macOS CPU 与容器环境，**GPU 成本 $0** |
| **C-ABI v1 无缝兼容** | 全系列 `1.x` 保证二进制向后兼容，并提供严格递增的 Build 构建号 |
| **自定义输出 Sink 回调** | 将三角网格、PBR 材质、2D 图纸与 BIM 属性实时流式写入自有引擎或数据库 |
| **超轻量移动端体积** | iOS XCFramework 仅 **12.2 MB**；Android 三架构 Gradle 原生支持 **16 KB 内存页对齐** |
| **100% 离线隔离授权** | 硬件绑定 Ed25519 `BWLIC-v2` 离线验证耗时 `< 0.05 ms`，零外网请求 |
| **开放标准 AI / MCP** | 开箱即用对接 Ollama、Open WebUI、Cline、OpenCode、VS Code、Cursor、Claude 与 Codex |

---

## 快速安装 (`latest` 别名与固定版本 `v1.2.1`)

### 1. macOS / Linux / CI 自动安装脚本 (SHA-256 校验)
```bash
# 自动跟踪最新加固版 (当前为 v1.2.1 Build 6)
curl -fsSL https://dl.bimwarp.com/sdk/latest/install.sh | bash

# 或锁定指定发布版本
curl -fsSL https://dl.bimwarp.com/sdk/v1.2.1/install.sh | bash
```

### 2. 零构建工具 Web CDN 嵌入
```html
<script src="https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://bimwarp.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless", // "studio" | "headless"
    locale: "zh",
    onSelection: (sel) => console.log("Selected:", sel),
  });
</script>
```
> 多镜像自动容灾加载器：`https://dl.bimwarp.com/sdk/latest/bimwarp-loader.js`

---

## 9 大原生平台 SDK 下载

每个发布包均包含 LTO 裁剪优化原生库、`include/bimwarp.h` 与 `include/bimwarp.hpp`、各语言绑定以及完整 SHA-256 校验清单 ([`SHA256SUMS.txt`](https://dl.bimwarp.com/sdk/latest/SHA256SUMS.txt))。

| 平台 | 架构 | 大小 | 直接下载 (`v1.2.1`) | 全球 CDN 镜像 |
| :--- | :--- | :---: | :--- | :--- |
| **macOS Universal** | `arm64 + x86_64` | 8.3 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) |
| **macOS Apple Silicon** | `arm64` (M1-M4) | 4.0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) |
| **Windows x64** | `x86_64 MSVC` | 4.4 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) |
| **Windows ARM64** | `aarch64 MSVC` | 4.0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) |
| **Linux x86_64** | `glibc 2.36+` Server | 4.6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) |
| **iOS / VisionOS** | `XCFramework` (真机 + 模拟器) | 12.2 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) |
| **Android Gradle** | `arm64-v8a + armeabi-v7a + x86_64` | 12.6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) |
| **Web / Browser CDN** | ES Module + Auto-Fallback | 7.4 KB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-cdn.js) | [dl.bimwarp.com/sdk/latest](https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js) |

---

## 16+ 种原生 CAD、BIM 与 LiDAR 格式

| 专业领域 | 支持格式与扩展名 | 版本覆盖范围 | 状态 |
| :--- | :--- | :--- | :---: |
| **BIM 与协同** | Autodesk Revit (`.rvt`, `.rfa`, `.rte`, `.rft`), Navisworks (`.nwd`, `.nwc`, `.nwf`), IFC OpenBIM (`.ifc`, `.ifczip`, `.ifcxml`, `.bcf`) | Revit/NWD 2011-2026+, IFC 2x3 / 4 / 4x3 | 正式可用 |
| **2D / 3D CAD 与市政** | AutoCAD (`.dwg`, `.dxf`, `.dwt`), Civil 3D & LandXML (`.xml`, `.landxml`), MicroStation (`.dgn`, `.i.dgn`) | DWG R13-2026+, DGN V7/V8, LandXML 1.2+ | 正式可用 |
| **机械 CAD 与曲面** | SolidWorks & Parasolid (`.sldprt`, `.x_t`, `.xmt_txt`), STEP & IGES (`.step`, `.stp`, `.igs`), Rhino (`.3dm`), Vector PDF & QIF | SolidWorks 2011-2025, AP203/214/242, Rhino v5-v8 | 正式可用 |
| **点云与实时 3D** | ASTM E57, ASPRS LAS/LAZ, PTS/XYZ, glTF/GLB, OpenUSD (`.usdz`/`.usdc`), OBJ, STL, COLLADA, PLY | LAS/LAZ 1.2-1.4, glTF 2.0, OpenUSD | 正式可用 |
| **预览解码器** | Tekla (`.trb`), SketchUp 2021+ (`.skp`), Inventor (`.ipt`, `.iam`), Siemens JT (`.jt`), PRC (`.prc`), ReCap (`.rcp`) | 容器与元数据预览 (完整网格将于 `v1.3` 推出) | 预览版 |

---

## 14 种语言绑定

全部绑定代码位于 [`bindings/`](../../bindings/) 目录，统一对接稳定的 C-ABI v1 接口 (`include/bimwarp.h`, `include/bimwarp.hpp`)：

- **桌面端与服务端:** C (`include/bimwarp.h`), C++ (`include/bimwarp.hpp`), C# / .NET 8+ (`bindings/csharp/`), Python (`bindings/python/`), Go (`bindings/go/`), TypeScript / Node.js (`bindings/typescript/`), Delphi / Pascal (`bindings/pascal/`), Borland C (`bindings/borland/`)
- **移动端与 XR:** Swift / iOS / VisionOS (`bindings/swift/`), Kotlin / Android Gradle (`bindings/android/`, `bindings/kotlin/`), Flutter Dart FFI (`bindings/flutter/`), React Native Zero-Copy JSI (`bindings/react-native/`)
- **3D 引擎与 Web:** Unity C# (`bindings/unity/`), React (`bindings/react/`), Vanilla JS CDN (`bindings/web-cdn/`)

---

## 免费跨平台查看器与开放标准 AI / MCP

<div align="center">
<a href="https://bimwarp.com/viewer?lang=zh">
  <img src="https://bimwarp.com/og/og-viewer.png?v19" alt="Bimwarp 免费 3D/2D BIM & CAD 查看器" width="88%" />
</a>
</div>

- **免费浏览器 3D/2D 查看器 (`$0`):** 访问 [bimwarp.com/viewer](https://bimwarp.com/viewer?lang=zh) 即可零登录直接打开模型。
- **免费原生桌面查看器 (`Bimwarp Viewer`):** 纯 Rust GPU 渲染引擎 (DirectX 12 / Apple Metal)，100% 离线运行，支持剖切盒、测量、Live Share 实时协作及内置 **16 工具 AI / MCP 服务器** (`http://127.0.0.1:3100/mcp`)。
  - **Windows (Microsoft 官方签名安装程序):** [下载安装程序 (`.exe`)](https://get.microsoft.com/installer/download/9N1F53JGJXRG?referrer=appbadge&cid=bimwarp_github) | [Microsoft Store](https://apps.microsoft.com/detail/9N1F53JGJXRG) | `winget install 9N1F53JGJXRG`
  - **macOS 与 Linux:** [bimwarp.com/#download](https://bimwarp.com/?lang=zh#download)

---

## 许可协议与技术支持

- **60 天完整 SDK 免费试用与离线激活:** [bimwarp.com/portal](https://bimwarp.com/portal?lang=zh)
- **许可条款:** [商业 SDK](../../licenses/LICENSE-COMMERCIAL.md) | [60 天试用](../../licenses/LICENSE-TRIAL-NONCOMMERCIAL.md) | [免费查看器](../../licenses/LICENSE-VIEWER-FREE.md) | [Viewer PRO](../../licenses/LICENSE-VIEWER-PRO.md)
- **AI Agent Skill (`SKILL.md`):** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **联系与企业支持:** `support@bimwarp.com` | `sales@bimwarp.com` | [bimwarp.com](https://bimwarp.com/?lang=zh)
