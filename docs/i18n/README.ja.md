<div align="center">

<a href="https://bimwarp.com/?lang=ja">
  <img src="https://bimwarp.com/og/og-home.png?v19" alt="Bimwarp Pure-Rust CAD & BIM SDK" width="100%" />
</a>

<br />

# Bimwarp マルチプラットフォーム CAD & BIM SDK

**デスクトップ、モバイル、サーバー、Web 向けの 100% Pure-Rust 依存ゼロ CAD / BIM / LiDAR SDK**

[![最新リリース](https://img.shields.io/badge/release-v1.2.1%20(Build%206)-0071e3?style=flat-square)](https://github.com/bimwarp/bimwarp-sdk/releases/latest)
[![プラットフォーム](https://img.shields.io/badge/platforms-9%20Native%20Targets-10b981?style=flat-square)](#9プラットフォーム-sdk-ダウンロード)
[![バインディング](https://img.shields.io/badge/bindings-14%20Languages-6366f1?style=flat-square)](#14言語バインディング)
[![ABI](https://img.shields.io/badge/C--ABI-v1%20Drop--In%20Stable-0ea5e9?style=flat-square)](https://bimwarp.com/changelog?lang=ja)
[![Air-Gapped](https://img.shields.io/badge/licensing-100%25%20Air--Gapped%20Ed25519-f59e0b?style=flat-square)](https://bimwarp.com/portal?lang=ja)

[公式サイト](https://bimwarp.com/?lang=ja) | [開発者ドキュメント](https://bimwarp.com/docs?lang=ja) | [無料 3D ビューア](https://bimwarp.com/viewer?lang=ja) | [60日間無料トライアル](https://bimwarp.com/portal?lang=ja) | [AI / MCP ブリッジ](https://bimwarp.com/docs/mcp?lang=ja) | [更新履歴](https://bimwarp.com/changelog?lang=ja)

**言語:** [English](../../README.md) | [Tiếng Việt](README.vi.md) | [한국어](README.ko.md) | **日本語** | [简体中文](README.zh.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | [Español](README.es.md) | [Português](README.pt.md) | [العربية](README.ar.md)

</div>

---

## Bimwarp SDK が選ばれる理由

Bimwarp は、重厚な従来型 C++ CAD ツールキットや従量課金のクラウド変換 API を、単一の堅牢な **Pure-Rust C-ABI v1** ライブラリで置き換えます。ホスト CAD ライセンスやクラウド依存なしで、標準 CPU 上で **16以上のネイティブ BIM / CAD / MCAD / LiDAR 形式**の解析、変換、ストリーミング、干渉チェック、差分比較、エクスポートを実行します。

| 機能 | Bimwarp SDK `v1.2.1` |
| :--- | :--- |
| **大規模モデル高速変換** | GB級の Navisworks / BIM 変換を最大 **4.25倍高速化**、ピーク RAM 使用量を **約50%削減** |
| **Zero-GPU サーバー実行** | 標準 Linux / Windows / macOS CPU およびコンテナ上で **GPU コスト $0** で稼働 |
| **ドロップイン C-ABI v1** | 全 `1.x` リリース間でバイナリ後方互換性を保証し、単調増加ビルド番号を提供 |
| **カスタム Output Sink** | メッシュ、PBR マテリアル、2D 図面、BIM 属性を独自エンジンや DB へ直接ストリーム出力 |
| **超軽量モバイル対応** | iOS XCFramework はわずか **12.2 MB**、Android 3-ABI Gradle は **16 KB ページアラインメント**準拠 |
| **100% エアギャップ認証** | 外部通信ゼロで `< 0.05 ms` にてハードウェア紐付け Ed25519 `BWLIC-v2` をオフライン検証 |
| **オープン標準 AI / MCP** | Ollama、Open WebUI、Cline、OpenCode、VS Code、Cursor、Claude、Codex へ即座に接続 |

---

## クイックインストール (`latest` エイリアス & 固定版 `v1.2.1`)

### 1. macOS / Linux / CI 自動インストーラー (SHA-256 検証済み)
```bash
# 常に最新の堅牢化リリースを追従 (現在 v1.2.1 Build 6)
curl -fsSL https://dl.bimwarp.com/sdk/latest/install.sh | bash

# 特定バージョンを固定してインストール
curl -fsSL https://dl.bimwarp.com/sdk/v1.2.1/install.sh | bash
```

### 2. バンドラー不要の Web CDN 埋め込み
```html
<script src="https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://bimwarp.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless", // "studio" | "headless"
    locale: "ja",
    onSelection: (sel) => console.log("Selected:", sel),
  });
</script>
```
> マルチミラー自動フォールバックローダー: `https://dl.bimwarp.com/sdk/latest/bimwarp-loader.js`

---

## 9プラットフォーム SDK ダウンロード

全パッケージに LTO 最適化済みネイティブライブラリ、`include/bimwarp.h` と `include/bimwarp.hpp`、各種言語バインディング、検証済み SHA-256 チェックサム ([`SHA256SUMS.txt`](https://dl.bimwarp.com/sdk/latest/SHA256SUMS.txt)) を同梱しています。

| プラットフォーム | アーキテクチャ | サイズ | 直接ダウンロード (`v1.2.1`) | グローバル CDN ミラー |
| :--- | :--- | :---: | :--- | :--- |
| **macOS Universal** | `arm64 + x86_64` | 8.3 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) |
| **macOS Apple Silicon** | `arm64` (M1-M4) | 4.0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) |
| **Windows x64** | `x86_64 MSVC` | 4.4 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) |
| **Windows ARM64** | `aarch64 MSVC` | 4.0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) |
| **Linux x86_64** | `glibc 2.36+` Server | 4.6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) |
| **iOS / VisionOS** | `XCFramework` (実機 + シミュレータ) | 12.2 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) |
| **Android Gradle** | `arm64-v8a + armeabi-v7a + x86_64` | 12.6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) |
| **Web / Browser CDN** | ES Module + Auto-Fallback | 7.4 KB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-cdn.js) | [dl.bimwarp.com/sdk/latest](https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js) |

---

## 16以上のネイティブ CAD / BIM / LiDAR 形式

| 分野 | 形式および拡張子 | 対応バージョン | ステータス |
| :--- | :--- | :--- | :---: |
| **BIM & 調整** | Autodesk Revit (`.rvt`, `.rfa`, `.rte`, `.rft`), Navisworks (`.nwd`, `.nwc`, `.nwf`), IFC OpenBIM (`.ifc`, `.ifczip`, `.ifcxml`, `.bcf`) | Revit/NWD 2011-2026+, IFC 2x3 / 4 / 4x3 | 本番対応 |
| **2D / 3D CAD & 土木** | AutoCAD (`.dwg`, `.dxf`, `.dwt`), Civil 3D & LandXML (`.xml`, `.landxml`), MicroStation (`.dgn`, `.i.dgn`) | DWG R13-2026+, DGN V7/V8, LandXML 1.2+ | 本番対応 |
| **MCAD & NURBS** | SolidWorks & Parasolid (`.sldprt`, `.x_t`, `.xmt_txt`), STEP & IGES (`.step`, `.stp`, `.igs`), Rhino (`.3dm`), Vector PDF & QIF | SolidWorks 2011-2025, AP203/214/242, Rhino v5-v8 | 本番対応 |
| **LiDAR & リアルタイム 3D** | ASTM E57, ASPRS LAS/LAZ, PTS/XYZ, glTF/GLB, OpenUSD (`.usdz`/`.usdc`), OBJ, STL, COLLADA, PLY | LAS/LAZ 1.2-1.4, glTF 2.0, OpenUSD | 本番対応 |
| **プレビューデコーダ** | Tekla (`.trb`), SketchUp 2021+ (`.skp`), Inventor (`.ipt`, `.iam`), Siemens JT (`.jt`), PRC (`.prc`), ReCap (`.rcp`) | コンテナおよびメタデータ解析 (フルメッシュは `v1.3`) | プレビュー |

---

## 14言語バインディング

全バインディングは [`bindings/`](../../bindings/) に格納されており、安定した C-ABI v1 (`include/bimwarp.h`, `include/bimwarp.hpp`) を利用します。

- **デスクトップ & サーバー:** C (`include/bimwarp.h`), C++ (`include/bimwarp.hpp`), C# / .NET 8+ (`bindings/csharp/`), Python (`bindings/python/`), Go (`bindings/go/`), TypeScript / Node.js (`bindings/typescript/`), Delphi / Pascal (`bindings/pascal/`), Borland C (`bindings/borland/`)
- **モバイル & XR:** Swift / iOS / VisionOS (`bindings/swift/`), Kotlin / Android Gradle (`bindings/android/`, `bindings/kotlin/`), Flutter Dart FFI (`bindings/flutter/`), React Native Zero-Copy JSI (`bindings/react-native/`)
- **3D エンジン & Web:** Unity C# (`bindings/unity/`), React (`bindings/react/`), Vanilla JS CDN (`bindings/web-cdn/`)

---

## 無料マルチプラットフォームビューア & オープン AI / MCP

<div align="center">
<a href="https://bimwarp.com/viewer?lang=ja">
  <img src="https://bimwarp.com/og/og-viewer.png?v19" alt="Bimwarp 無料 3D/2D BIM & CAD ビューア" width="88%" />
</a>
</div>

- **無料ブラウザ 3D/2D ビューア (`$0`):** ログイン不要で [bimwarp.com/viewer](https://bimwarp.com/viewer?lang=ja) から即座にモデルを開けます。
- **無料ネイティブデスクトップビューア (`Bimwarp Viewer`):** 完全オフライン対応の Pure-Rust GPU ビューア (DirectX 12 / Apple Metal)。断面ボックス、計測、Live Share、内蔵 **16ツール AI / MCP サーバー** (`http://127.0.0.1:3100/mcp`) を搭載。
  - **Windows (Microsoft 署名インストーラー):** [インストーラーをダウンロード (`.exe`)](https://get.microsoft.com/installer/download/9N1F53JGJXRG?referrer=appbadge&cid=bimwarp_github) | [Microsoft Store](https://apps.microsoft.com/detail/9N1F53JGJXRG) | `winget install 9N1F53JGJXRG`
  - **macOS & Linux:** [bimwarp.com/#download](https://bimwarp.com/?lang=ja#download)

---

## ライセンス & サポート

- **60日間フル SDK 無料トライアル & エアギャップ認証:** [bimwarp.com/portal](https://bimwarp.com/portal?lang=ja)
- **ライセンス規約:** [商用 SDK](../../licenses/LICENSE-COMMERCIAL.md) | [60日間トライアル](../../licenses/LICENSE-TRIAL-NONCOMMERCIAL.md) | [無料ビューア](../../licenses/LICENSE-VIEWER-FREE.md) | [Viewer PRO](../../licenses/LICENSE-VIEWER-PRO.md)
- **AI Agent Skill (`SKILL.md`):** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **お問い合わせ & エンタープライズサポート:** `support@bimwarp.com` | `sales@bimwarp.com` | [bimwarp.com](https://bimwarp.com/?lang=ja)
