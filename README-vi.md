<p align="center">
  <a href="https://bimwarp.com">
    <img src="assets/logo.png" alt="Bimwarp" width="68" />
  </a>
</p>

<h1 align="center">Bimwarp SDK BIM & CAD Thuần Rust Đa Nền Tảng</h1>

<p align="center">
  <strong>Một Engine Thuần Rust ~7-11 MB. 16+ Định Dạng BIM & CAD Gốc. 14 Ngôn Ngữ SDK. Không Khóa Cloud. Tiết Kiệm 80%+ Chi Phí.</strong>
</p>

<p align="center">
  <a href="https://github.com/bimwarp/bimwarp-sdk/releases/latest"><img src="https://img.shields.io/github/v/release/bimwarp/bimwarp-sdk?style=flat-square&color=0071e3&label=Release" alt="Release" /></a>
  <a href="https://bimwarp.com"><img src="https://img.shields.io/badge/Formats-16%2B%20Native%20BIM%20%26%20CAD-0f766e?style=flat-square" alt="16+ Formats" /></a>
  <a href="https://bimwarp.com/docs"><img src="https://img.shields.io/badge/Bindings-14%20Languages-1d4ed8?style=flat-square" alt="14 Bindings" /></a>
  <a href="https://bimwarp.com"><img src="https://img.shields.io/badge/Engine-Pure%20Rust%20(~7--11%20MB)-1d1d1f?style=flat-square" alt="Pure Rust" /></a>
  <a href="https://bimwarp.com/portal"><img src="https://img.shields.io/badge/Licensing-Air--Gapped%20Ed25519-059669?style=flat-square" alt="Air-Gapped" /></a>
  <a href="https://bimwarp.com/portal"><img src="https://img.shields.io/badge/Free%20Trial-60%20Days%20(%240)-2563eb?style=flat-square" alt="60-Day Free Trial" /></a>
  <a href="https://bimwarp.com/#download"><img src="https://img.shields.io/badge/Desktop%20Viewer-100%25%20Free-10b981?style=flat-square" alt="Free Viewer" /></a>
</p>

<p align="center">
  <a href="https://bimwarp.com"><strong>Trang chủ</strong></a> |
  <a href="https://bimwarp.com/#download"><strong>Viewer Miễn Phí 100%</strong></a> |
  <a href="https://bimwarp.com/viewer?tour=1"><strong>Demo 3D Trực Tiếp</strong></a> |
  <a href="https://bimwarp.com/portal"><strong>Dùng Thử 60 Ngày</strong></a> |
  <a href="https://bimwarp.com/docs"><strong>Tài Liệu SDK</strong></a> |
  <a href="./examples/"><strong>10 Dự Án Mẫu</strong></a>
</p>

<p align="center">
  <a href="README.md">English</a> |
  <a href="README-vi.md"><strong>Tiếng Việt</strong></a> |
  <a href="README-ko.md">한국어</a> |
  <a href="README-ja.md">日本語</a> |
  <a href="README-zh.md">简体中文</a> |
  <a href="README-de.md">Deutsch</a> |
  <a href="README-fr.md">Français</a> |
  <a href="README-es.md">Español</a> |
  <a href="README-pt.md">Português</a> |
  <a href="README-ar.md">العربية</a>
</p>

<p align="center">
  <a href="https://bimwarp.com">
    <img src="assets/hero-banner.png" alt="Bimwarp Pure-Rust BIM & CAD SDK" width="100%" />
  </a>
</p>

> **Tại sao phải trả hàng chục nghìn USD mỗi năm cho bộ SDK C++ cồng kềnh hay thuế token cloud?** Nhận ngay **khóa dùng thử 60 ngày đầy đủ tính năng (`BWLIC-v2`) không cần thẻ tín dụng** tại [bimwarp.com/portal](https://bimwarp.com/portal) và đọc file `.rvt`, `.nwd`, `.ifc`, `.dwg` đầu tiên trong chưa đầy 60 giây.

---

## Vì Sao Các Đội Kỹ Thuật Chuyển Sang Bimwarp Chỉ Trong 1 Buổi Chiều

| Tiêu chí | Bimwarp SDK v1.0 | SDK C++ Cũ Kỹ | API Khóa Cloud |
| :--- | :--- | :--- | :--- |
| Dung lượng thư viện | **~7-11 MB (1 file Rust duy nhất)** | 300-800 MB DLL phức tạp | Bắt buộc tải file lên cloud |
| 16+ Định dạng gốc | **Gồm tất cả (0 phí mua lẻ)** | Bán lẻ từng định dạng | Thu phí token theo lượt xử lý |
| Bảo mật & Offline | **100% Nội bộ & Air-Gapped** | Cài license daemon / USB khóa | Lộ dữ liệu sang cloud bên thứ 3 |
| Mobile, Unity & Web | **Đủ 14 Binding (JSI/FFI/WASM)** | Chỉ mạnh Desktop / rời rạc | Chỉ xem mỏng trên Web |
| Hook Zero-Copy | **`BwOutputSinkV1` trỏ trực tiếp** | Tốn RAM copy trung gian | Khóa định dạng độc quyền |
| Tổng chi phí (TCO) | **Tiết kiệm 80%+ (0% Royalty)** | $25K-$150K+/năm + chiết khấu | Chi phí phình to khó dự đoán |

---

## Hỗ Trợ Gốc 16+ Định Dạng BIM, CAD, Hạ Tầng, MCAD & LiDAR

| Nhóm định dạng | Biểu tượng định dạng | Dữ liệu trích xuất trực tiếp bởi Bimwarp |
| :--- | :--- | :--- |
| **Mô hình BIM** | <img src="assets/formats/rvt.svg" alt="RVT" height="22" align="absmiddle" /> <img src="assets/formats/rfa.svg" alt="RFA" height="22" align="absmiddle" /> <img src="assets/formats/nwd.svg" alt="NWD" height="22" align="absmiddle" /> <img src="assets/formats/nwc.svg" alt="NWC" height="22" align="absmiddle" /> <img src="assets/formats/ifc.svg" alt="IFC" height="22" align="absmiddle" /> | Hình học B-Rep 3D, family, cây tầng/hệ thống, vật liệu PBR, toàn bộ thuộc tính BIM và bản vẽ 2D |
| **CAD 2D/3D & Hạ tầng** | <img src="assets/formats/dwg.svg" alt="DWG" height="22" align="absmiddle" /> <img src="assets/formats/dxf.svg" alt="DXF" height="22" align="absmiddle" /> <img src="assets/formats/xml.svg" alt="XML" height="22" align="absmiddle" /> <img src="assets/formats/dgn.svg" alt="DGN" height="22" align="absmiddle" /> | Nét vector, hatch, block, layout, hành lang tuyến Civil 3D, bình đồ LandXML và bề mặt địa hình |
| **Cơ khí MCAD & Mesh 3D** | <img src="assets/formats/step.svg" alt="STEP" height="22" align="absmiddle" /> <img src="assets/formats/iges.svg" alt="IGES" height="22" align="absmiddle" /> <img src="assets/formats/3dm.svg" alt="3DM" height="22" align="absmiddle" /> <img src="assets/formats/skp.svg" alt="SKP" height="22" align="absmiddle" /> <img src="assets/formats/jt.svg" alt="JT" height="22" align="absmiddle" /> <img src="assets/formats/glb.svg" alt="GLB" height="22" align="absmiddle" /> <img src="assets/formats/usdz.svg" alt="USDZ" height="22" align="absmiddle" /> | Khối NURBS/B-Rep chính xác, cây lắp ráp, mô hình kiến trúc, glTF 2.0 và Apple USDZ |
| **Đám mây điểm LiDAR** | <img src="assets/formats/las.svg" alt="LAS" height="22" align="absmiddle" /> <img src="assets/formats/e57.svg" alt="E57" height="22" align="absmiddle" /> | Hàng chục triệu điểm màu RGB/cường độ có lập chỉ mục không gian và stream mượt |

---

## Toàn Bộ Tính Năng Đã Hoàn Thiện & Sẵn Sàng Production

- **Zero-Copy Output Sink Hooks (`BwOutputSinkV1`):** Stream trực tiếp con trỏ đỉnh, pháp tuyến, UV, cạnh B-Rep, vật liệu PBR, bản vẽ 2D và thuộc tính BIM vào database, game engine hoặc định dạng riêng của bạn.
- **Đủ 14 Ngôn Ngữ & Nền Tảng:** C99/C11, C++17, C#/.NET 8, Unity (Mono/IL2CPP), Python (`ctypes`), Go (`cgo`), Swift (macOS/iOS/VisionOS), Kotlin/Java JNI (Android/JVM), Flutter (`dart:ffi`), Vanilla JS CDN, TypeScript/React, **React Native Zero-Copy JSI**, Delphi/Pascal và Borland C.
- **UI Responsive Tùy Biến Toàn Diện + Chế Độ Headless:** Dùng ngay giao diện Studio (`uiMode: "studio"`), bật/tắt từng panel (`uiVisibility`) hoặc tắt hoàn toàn (`uiMode: "headless"`) để tự thiết kế UI 100%.
- **Tùy Biến Context Menu & Đa Ngôn Ngữ `.bwdict` O(1):** Chèn/xóa mục menu chuột phải theo vị trí chính xác (`start`, `end`, `before:<id>`, `after:<id>`) cùng 10 ngôn ngữ dựng sẵn và từ điển nhị phân tải `< 100 us`.
- **Bản Quyền Air-Gapped Ed25519 (`BWLIC-v2`) & Thông Báo Lịch Sự (`BWSTAT-v1`):** Chạy 100% offline không cần internet cho hạ tầng bảo mật/VPC, đồng thời hỗ trợ kiểm tra trạng thái ký số lịch sự cho app online.
- **Tích Hợp 16 Công Cụ AI / MCP & Cam Kết Cập Nhật Định Dạng Hằng Năm:** Kết nối tác nhân AI an toàn qua MCP cục bộ hoặc tunnel có hộp thoại duyệt quyền, kèm SLA cập nhật phiên bản CAD/BIM mới nhất.

---

## Trình Xem 3D/2D Miễn Phí Trọn Đời & Hệ Sinh Thái Bimwarp

Muốn kiểm chứng tốc độ mở file `.rvt`, `.nwd`, `.ifc`, `.dwg` nhiều GB ngay bây giờ trước khi viết code? Trải nghiệm ngay **[bimwarp.com](https://bimwarp.com)** và bộ **Bimwarp Viewer Miễn Phí 100% Trọn Đời**:

| Sản phẩm | Truy cập nhanh | Điểm nổi bật |
| :--- | :--- | :--- |
| **Web 3D & 2D Studio** | [bimwarp.com/viewer](https://bimwarp.com/viewer?tour=1) | Mở trực tiếp trên trình duyệt (WebGL2 + Rust WASM), 0 cài đặt, có hướng dẫn tương tác |
| **macOS Native Viewer** | [Tải bản macOS (.dmg)](https://bimwarp.com/#download) | 12.9 MB Apple Silicon & 14.6 MB Intel, thuần Rust + Apple Metal (0 WebView, 100% offline) |
| **Windows Native Viewer** | [Tải bản Windows (.zip / .exe)](https://bimwarp.com/#download) | 13.4 MB Portable chạy thẳng (0 cửa sổ CMD, tùy chọn cài ngay trong app, 100% offline) |
| **Customer Console & Docs** | [bimwarp.com/portal](https://bimwarp.com/portal) / [Tài liệu](https://bimwarp.com/docs) | Tự lấy khóa dùng thử 60 ngày, kích hoạt Air-Gapped, xuất hóa đơn VAT & 1.990+ FAQ kỹ thuật |

---

## Cài Đặt & Chạy Thử Trong 60 Giây

### macOS (Apple Silicon / Intel) & Linux (`x86_64`)
```bash
curl -fsSL https://raw.githubusercontent.com/bimwarp/bimwarp-sdk/main/install.sh | bash
```
Or target a specific platform (`macos-arm64`, `macos-universal`, `linux-x86_64`, `android-arm64-v8a-gradle`, `android-multiabi-gradle`, `ios-arm64`, `ios-xcframework`):
```bash
BIMWARP_TARGET=macos-universal BIMWARP_DEST=./bimwarp-sdk \
  curl -fsSL https://raw.githubusercontent.com/bimwarp/bimwarp-sdk/main/install.sh | bash
```

### Windows (`x86_64` & `ARM64` MSVC)
```powershell
Invoke-WebRequest -Uri "https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.0.0/bimwarp-sdk-v1.0.0-windows-x86_64.zip" -OutFile "bimwarp-sdk-win64.zip"
Expand-Archive -Path "bimwarp-sdk-win64.zip" -DestinationPath ".\bimwarp-sdk" -Force
```

### Python (`pip`) & Go (`go get`)
```bash
pip install "git+https://github.com/bimwarp/bimwarp-sdk.git@main#subdirectory=bindings/python"
go get github.com/bimwarp/bimwarp-sdk/bindings/go@main
```

### Vanilla JS / Direct CDN (Zero Bundler)
```html
<script src="https://cdn.jsdelivr.net/gh/bimwarp/bimwarp-sdk@main/cdn/v1.0.0/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://bimwarp.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    uiMode: "studio", // or "headless" for 100% custom UI
    locale: "vi",
    customStrings: { "vi": { "ctx.zoomTo": "Focus Element" } },
    contextMenu: {
      add: [{ item: { id: "create-rfi", label: "Create RFI" }, position: { at: "before", targetId: "hide-object" } }],
      remove: ["toggle-ghost"],
    },
    onSelection: (sel) => console.log("Selected:", sel),
    onLicenseStatusChange: (notice) => console.log("License:", notice),
  });
</script>
```

---

## 10 Dự Án Mẫu Chạy Ngay (`examples/`)

Clone repo này để chạy ngay các dự án mẫu thực tế trên Desktop, Server, Web và điện thoại thật (đã kiểm chứng sạch 100% secret và bám sát C-ABI v1 công khai):

| Dự án mẫu | Nền tảng | Tính năng minh họa |
| :--- | :--- | :--- |
| [`examples/web-cdn`](./examples/web-cdn/) | `HTML / JS CDN` | Trình xem 3D không cần bundler, chuyển `studio`/`headless`, tùy biến Context Menu & đa ngôn ngữ |
| [`examples/python-cli`](./examples/python-cli/) | `Python 3.9+ (`ctypes`)` | Chuyển đổi `.rvt`/`.nwd`/`.ifc`/`.dwg`, stream mesh zero-copy & tìm thuộc tính BIM |
| [`examples/go-server`](./examples/go-server/) | `Go (`cgo`)` | Worker chuyển đổi hiệu năng cao chạy 100% offline air-gapped |
| [`examples/csharp-dotnet`](./examples/csharp-dotnet/) | `C# / .NET 8` | Chuyển đổi P/Invoke gốc & tạo mã phần cứng `BWREQ-v2` |
| [`examples/c-zerocopy-hook`](./examples/c-zerocopy-hook/) | `C99 / C11` | `BwOutputSinkV1` trỏ trực tiếp bộ nhớ hình học & vật liệu vào engine riêng |
| [`examples/flutter`](./examples/flutter/) | `Flutter / Dart FFI` | Gọi trực tiếp `dart:ffi` đa nền tảng (0 độ trễ MethodChannel) |
| [`examples/react-native`](./examples/react-native/) | `React Native JSI` | Stream `ArrayBuffer` không sao chép qua Hermes JSI |
| [`examples/unity`](./examples/unity/) | `Unity C# (IL2CPP/Mono)` | Plugin gốc cho dự án Digital Twin & AEC trên Unity |
| [`examples/mobile-ios`](./examples/mobile-ios/) | `iOS Swift (SceneKit/Metal)` | App mẫu iPhone/iPad đã test thực tế: đa chạm mượt, ViewCube, Inspector & Cài đặt |
| [`examples/mobile-android`](./examples/mobile-android/) | `Android (OpenGL ES / JNI)` | App mẫu Android ARM64 đã test thực tế: đa chạm mượt, ViewCube, Inspector & Cài đặt |

---

## Bảng Giá Minh Bạch & Dùng Thử Miễn Phí 60 Ngày

Dùng thử miễn phí 60 ngày không cần thẻ tín dụng tại **[bimwarp.com/portal](https://bimwarp.com/portal)** (Miễn phí `$0` cho sinh viên & giảng viên `.edu` / `.edu.vn`):

| Gói dịch vụ | Giá (USD) | Quyền lợi bao gồm |
| :--- | :--- | :--- |
| **Sinh viên & Học thuật** | **$0 / 12 tháng** | Email `.edu` / `.edu.vn` / GitHub Student Pack, SDK cục bộ phi thương mại |
| **Viewer PRO / Team** | **$19/tháng** ($149/năm) / **$75/tháng** (5 ghế) | Live Share Pro (25 khách), So sánh & Va chạm 3D, Xuất BOQ Excel, 16 công cụ AI/MCP |
| **Indie / Desktop SDK** | **$149/tháng** ($1,428/năm) | 2 dev seats (miễn phí CI/CD), đủ 16+ định dạng, 0% royalty, khóa offline `BWLIC-v2` |
| **SaaS & AI Commercial** | **$349/tháng** ($3,588/năm) | 5 dev seats, không giới hạn Cloud Worker Pods, AI/MCP ($0 thuế token), Nhúng Web khóa domain |
| **Pro All-Platform & Air-Gap** | **$699/tháng** ($7,188/năm) | 15 dev seats, đủ 14 binding (iOS/Android/Flutter/RN/Unity), 5 cụm Air-Gapped |
| **Enterprise Vĩnh Viễn** | **$15,900 thanh toán 1 lần** | 100 seats, sở hữu vĩnh viễn + 1 năm nâng cấp, tùy chọn bảo trì $3,500/năm, SLA 4 giờ |
| **OEM Toàn Cầu** | **$29,900 / năm** | 250+ seats, phân phối OEM không giới hạn, 0% royalty, tùy chọn ký quỹ mã nguồn Escrow |

---

## Lịch Sử Star & Cộng Đồng

Nếu Bimwarp giúp đội ngũ kỹ sư của bạn tiết kiệm hàng tháng tích hợp BIM/CAD, hãy tặng repo một **Star** để nhiều kỹ sư AEC & Digital Twin khác cùng biết tới!

<p align="center">
  <a href="https://star-history.com/#bimwarp/bimwarp-sdk&Date">
    <img src="https://api.star-history.com/svg?repos=bimwarp/bimwarp-sdk&type=Date" alt="Bimwarp SDK Star History" width="760" />
  </a>
</p>

---

## Bảo Mật, Bản Quyền & Liên Hệ

Mọi binary đều được biên dịch tối ưu fat-LTO, phát hành minh bạch qua GitHub Actions kèm [`SHA256SUMS.txt`](./SHA256SUMS.txt). Xem thêm [`SECURITY.md`](./SECURITY.md), [`LICENSE-TRIAL-NONCOMMERCIAL.md`](./LICENSE-TRIAL-NONCOMMERCIAL.md), [`LICENSE-COMMERCIAL.md`](./LICENSE-COMMERCIAL.md) và [`LICENSE-VIEWER-FREE.md`](./LICENSE-VIEWER-FREE.md). Liên hệ kỹ thuật & doanh nghiệp: **[hi@bimwarp.com](mailto:hi@bimwarp.com)**.
