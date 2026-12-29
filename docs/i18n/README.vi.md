<div align="center">

<a href="https://bimwarp.com/?lang=vi">
  <img src="https://bimwarp.com/og/og-home.png?v19" alt="Bimwarp Pure-Rust CAD & BIM SDK" width="100%" />
</a>

<br />

# Bimwarp SDK CAD & BIM Đa Nền Tảng

**Thư viện CAD, BIM & LiDAR thuần Rust 100% không phụ thuộc cho Desktop, Mobile, Server & Web**

[![Phiên bản mới nhất](https://img.shields.io/badge/phi%C3%AAn%20b%E1%BA%A3n-v1.2.1%20(Build%206)-0071e3?style=flat-square)](https://github.com/bimwarp/bimwarp-sdk/releases/latest)
[![Nền tảng](https://img.shields.io/badge/n%E1%BB%81n%20t%E1%BA%A3ng-9%20Native%20Targets-10b981?style=flat-square)](#tải-sdk-cho-9-nền-tảng)
[![Ngôn ngữ](https://img.shields.io/badge/bindings-14%20Ng%C3%B4n%20ng%E1%BB%AF-6366f1?style=flat-square)](#14-ngôn-ngữ-lập-trình)
[![ABI](https://img.shields.io/badge/C--ABI-v1%20Drop--In%20Stable-0ea5e9?style=flat-square)](https://bimwarp.com/changelog?lang=vi)
[![Air-Gapped](https://img.shields.io/badge/b%E1%BA%A3n%20quy%E1%BB%81n-100%25%20Air--Gapped%20Ed25519-f59e0b?style=flat-square)](https://bimwarp.com/portal?lang=vi)

[Trang chủ](https://bimwarp.com/?lang=vi) | [Tài liệu SDK](https://bimwarp.com/docs?lang=vi) | [Web Viewer Miễn phí](https://bimwarp.com/viewer?lang=vi) | [Dùng thử 60 ngày](https://bimwarp.com/portal?lang=vi) | [AI / MCP Bridge](https://bimwarp.com/docs/mcp?lang=vi) | [Nhật ký phát hành](https://bimwarp.com/changelog?lang=vi)

**Ngôn ngữ:** [English](../../README.md) | **Tiếng Việt** | [한국어](README.ko.md) | [日本語](README.ja.md) | [简体中文](README.zh.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | [Español](README.es.md) | [Português](README.pt.md) | [العربية](README.ar.md)

</div>

---

## Vì sao chọn Bimwarp SDK?

Bimwarp thay thế các bộ thư viện C++ nặng nề và API đám mây tính phí theo tệp bằng một thư viện **thuần Rust C-ABI v1** duy nhất giúp đọc, chuyển đổi, truyền phát, dò va chạm, so sánh phiên bản và xuất khối lượng **16+ định dạng BIM, CAD, MCAD & LiDAR gốc** ngay trên CPU thường (không cần bản quyền phần mềm CAD nền và không bị khóa vào đám mây).

| Năng lực | Bimwarp SDK `v1.2.1` |
| :--- | :--- |
| **Tốc độ mô hình lớn** | Chuyển đổi Navisworks & BIM hàng gigabyte nhanh hơn tới **4,25 lần**, giảm **~50% RAM đỉnh** |
| **Chạy Server 0 GPU** | Xử lý đa nhân thuần Rust trên CPU Linux/Windows/macOS với **$0 chi phí GPU** |
| **Tương thích ngược C-ABI v1** | Nâng cấp thay thế trực tiếp mọi bản `1.x` không cần sửa mã nguồn + đánh số Build đơn điệu |
| **Custom Output Sink Hooks** | Truyền trực tiếp lưới 3D, vật liệu PBR, bản vẽ 2D & thuộc tính BIM vào engine hoặc CSDL riêng |
| **Gói Mobile siêu gọn** | iOS XCFramework chỉ **12,2 MB**; Android 3-ABI Gradle chuẩn căn trang **16 KB** |
| **Bản quyền cách ly 100%** | Xác thực Ed25519 `BWLIC-v2` offline dưới `0,05 ms`, không phát sinh bất kỳ kết nối mạng nào |
| **Chuẩn mở AI / MCP** | Kết nối trực tiếp Ollama, Open WebUI, Cline, OpenCode, VS Code, Cursor, Claude & Codex |

---

## Cài đặt nhanh (`latest` & `v1.2.1`)

### 1. Cài đặt tự động macOS / Linux / CI (Xác thực SHA-256)
```bash
# Luôn tải phiên bản mới nhất đã kiểm định (hiện là v1.2.1 Build 6)
curl -fsSL https://dl.bimwarp.com/sdk/latest/install.sh | bash

# Hoặc ghim cố định phiên bản
curl -fsSL https://dl.bimwarp.com/sdk/v1.2.1/install.sh | bash
```

### 2. Nhúng Web CDN tức thì (Không cần Bundler)
```html
<script src="https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://bimwarp.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless", // "studio" | "headless"
    locale: "vi",
    onSelection: (sel) => console.log("Selected:", sel),
  });
</script>
```
> Bộ tải đa máy chủ dự phòng tự động: `https://dl.bimwarp.com/sdk/latest/bimwarp-loader.js`

---

## Tải SDK cho 9 Nền tảng

Mọi gói đều kèm thư viện native LTO đã kiểm định bảo mật, header `include/bimwarp.h` / `include/bimwarp.hpp`, bindings và mã kiểm tra [`SHA256SUMS.txt`](https://dl.bimwarp.com/sdk/latest/SHA256SUMS.txt).

| Nền tảng | Kiến trúc | Dung lượng | Tải từ GitHub (`v1.2.1`) | CDN toàn cầu |
| :--- | :--- | :---: | :--- | :--- |
| **macOS Universal** | `arm64 + x86_64` | 8.3 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) |
| **macOS Apple Silicon** | `arm64` (M1-M4) | 4.0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) |
| **Windows x64** | `x86_64 MSVC` | 4.4 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) |
| **Windows ARM64** | `aarch64 MSVC` | 4.0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) |
| **Linux x86_64** | `glibc 2.36+` Server | 4.6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) |
| **iOS / VisionOS** | `XCFramework` (Thiết bị + Sim) | 12.2 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) |
| **Android Gradle** | `arm64-v8a + armeabi-v7a + x86_64` | 12.6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) |
| **Web / Browser CDN** | ES Module + Auto-Fallback | 7.4 KB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-cdn.js) | [dl.bimwarp.com/sdk/latest](https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js) |

---

## 16+ Định dạng CAD, BIM & LiDAR Gốc

| Bộ môn | Định dạng & Phần mở rộng | Phiên bản hỗ trợ | Trạng thái |
| :--- | :--- | :--- | :---: |
| **BIM & Phối hợp** | Autodesk Revit (`.rvt`, `.rfa`, `.rte`, `.rft`), Navisworks (`.nwd`, `.nwc`, `.nwf`), IFC OpenBIM (`.ifc`, `.ifczip`, `.ifcxml`, `.bcf`) | Revit/NWD 2011-2026+, IFC 2x3 / 4 / 4x3 | Ổn định |
| **CAD 2D / 3D & Hạ tầng** | AutoCAD (`.dwg`, `.dxf`, `.dwt`), Civil 3D & LandXML (`.xml`, `.landxml`), MicroStation (`.dgn`, `.i.dgn`) | DWG R13-2026+, DGN V7/V8, LandXML 1.2+ | Ổn định |
| **MCAD & NURBS** | SolidWorks & Parasolid (`.sldprt`, `.x_t`, `.xmt_txt`), STEP & IGES (`.step`, `.stp`, `.igs`), Rhino (`.3dm`), Vector PDF & QIF | SolidWorks 2011-2025, AP203/214/242, Rhino v5-v8 | Ổn định |
| **LiDAR & 3D Thời gian thực** | ASTM E57, ASPRS LAS/LAZ, PTS/XYZ, glTF/GLB, OpenUSD (`.usdz`/`.usdc`), OBJ, STL, COLLADA, PLY | LAS/LAZ 1.2-1.4, glTF 2.0, OpenUSD | Ổn định |
| **Bộ giải mã Thử nghiệm** | Tekla (`.trb`), SketchUp 2021+ (`.skp`), Inventor (`.ipt`, `.iam`), Siemens JT (`.jt`), PRC (`.prc`), ReCap (`.rcp`) | Đọc cấu trúc & thuộc tính (lưới 3D đầy đủ ở `v1.3`) | Thử nghiệm |

---

## 14 Ngôn ngữ Lập trình

Toàn bộ bindings nằm trong [`bindings/`](../../bindings/) trên nền giao diện C-ABI v1 ổn định (`include/bimwarp.h`, `include/bimwarp.hpp`):

- **Desktop & Server:** C (`include/bimwarp.h`), C++ (`include/bimwarp.hpp`), C# / .NET 8+ (`bindings/csharp/`), Python (`bindings/python/`), Go (`bindings/go/`), TypeScript / Node.js (`bindings/typescript/`), Delphi / Pascal (`bindings/pascal/`), Borland C (`bindings/borland/`)
- **Mobile & XR:** Swift / iOS / VisionOS (`bindings/swift/`), Kotlin / Android Gradle (`bindings/android/`, `bindings/kotlin/`), Flutter Dart FFI (`bindings/flutter/`), React Native Zero-Copy JSI (`bindings/react-native/`)
- **3D Engine & Web:** Unity C# (`bindings/unity/`), React (`bindings/react/`), Vanilla JS CDN (`bindings/web-cdn/`)

---

## Trình xem 3D/2D Miễn phí & Chuẩn mở AI / MCP

<div align="center">
<a href="https://bimwarp.com/viewer?lang=vi">
  <img src="https://bimwarp.com/og/og-viewer.png?v19" alt="Bimwarp Trình xem BIM & CAD 3D/2D Miễn phí" width="88%" />
</a>
</div>

- **Web Viewer 3D/2D miễn phí (`$0`):** Mở trực tiếp mô hình ngay trên trình duyệt tại [bimwarp.com/viewer](https://bimwarp.com/viewer?lang=vi) không cần đăng nhập.
- **Trình xem Desktop Native miễn phí (`Bimwarp Viewer`):** Engine GPU thuần Rust (DirectX 12 / Apple Metal) chạy offline 100%, tích hợp Mặt cắt 3D, Đo đạc, Live Share và **máy chủ AI / MCP 16 công cụ** (`http://127.0.0.1:3100/mcp`).
  - **Windows (Bộ cài ký số Microsoft):** [Tải bộ cài trực tiếp (`.exe`)](https://get.microsoft.com/installer/download/9N1F53JGJXRG?referrer=appbadge&cid=bimwarp_github) | [Microsoft Store](https://apps.microsoft.com/detail/9N1F53JGJXRG) | `winget install 9N1F53JGJXRG`
  - **macOS & Linux:** [bimwarp.com/#download](https://bimwarp.com/?lang=vi#download)

---

## Bản quyền & Hỗ trợ

- **Dùng thử SDK 60 ngày đầy đủ & Kích hoạt Air-Gapped:** [bimwarp.com/portal](https://bimwarp.com/portal?lang=vi)
- **Điều khoản bản quyền:** [SDK Thương mại](../../licenses/LICENSE-COMMERCIAL.md) | [Dùng thử 60 ngày](../../licenses/LICENSE-TRIAL-NONCOMMERCIAL.md) | [Viewer Miễn phí](../../licenses/LICENSE-VIEWER-FREE.md) | [Viewer PRO](../../licenses/LICENSE-VIEWER-PRO.md)
- **AI Agent Skill (`SKILL.md`):** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **Liên hệ & Hỗ trợ Doanh nghiệp:** `support@bimwarp.com` | `sales@bimwarp.com` | [bimwarp.com](https://bimwarp.com/?lang=vi)
