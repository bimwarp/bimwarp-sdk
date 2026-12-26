<p align="center">
  <img src="assets/banner.png" alt="Bimwarp Pure-Rust Multi-Platform BIM & CAD SDK" width="100%" />
</p>

<h1 align="center">Bimwarp BIM &amp; CAD SDK Đa Nền Tảng (v1.0.0)</h1>

<p align="center">
  <strong>Một Engine Thuần Rust Gọn Nhẹ. 16+ Định Dạng BIM &amp; CAD Gốc. Custom Output Hooks Zero-Copy. UI Tùy Biến Toàn Diện &amp; Bản Quyền Air-Gapped Ed25519.</strong>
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

---

## Vì Sao Các Đội Ngũ Kỹ Thuật Chọn Bimwarp

Các bộ công cụ CAD/BIM C++ cũ thường nặng hàng trăm megabyte, bán lẻ từng định dạng cực đắt hoặc khóa chặt vào cloud token. **Bimwarp** thay thế toàn bộ bằng **một thư viện thuần Rust duy nhất (~7–11 MB)** với giao diện **C-ABI v1** ổn định:

- **Hỗ trợ gốc 16+ định dạng BIM, CAD, Civil, MCAD & LiDAR:** `.rvt`, `.rfa`, `.nwd`, `.nwc`, `.ifc`, `.dwg`, `.dxf`, `.xml` (LandXML/Civil 3D), `.dgn`, `.stp/.step`, `.igs/.iges`, `.3dm`, `.skp`, `.jt`, `.glb/.gltf`, `.usdz`, `.las/.laz/.e57`.
- **Đủ 14 nền tảng & ngôn ngữ:** C, C++, C#/.NET, Unity, Python, Go, Swift (macOS/iOS/VisionOS), Kotlin/Java JNI (Android/JVM), Flutter/Dart FFI, Vanilla JS CDN, TypeScript/React, **React Native Zero-Copy JSI**, Delphi/Pascal và Borland C.
- **UI Responsive Tùy Bật/Tắt & Thay Thế 100% Component:** Dùng ngay giao diện Studio responsive mặc định (`uiMode: "studio"`), bật tắt từng panel/toolbar qua `uiVisibility`, hoặc tắt hoàn toàn (`uiMode: "headless"`) để tự dựng UI riêng 100% cùng bộ sự kiện đầy đủ.
- **Tùy biến Context Menu triệt để:** Thêm, sửa, xóa hoặc thay thế toàn bộ mục menu chuột phải / nhấn giữ với vị trí chèn chính xác (`start`, `end`, `index`, `before:<id>`, `after:<id>`) trên Web, Android và iOS.
- **Đa ngôn ngữ tùy biến triệt để:** Tích hợp sẵn 10 ngôn ngữ, hỗ trợ ghi đè `customStrings` theo thời gian thực và từ điển `.bwdict` nạp cache O(1).
- **Bản quyền Air-Gapped Ed25519 & Khóa License lịch sự:** Hỗ trợ 100% offline không cần Internet; với ứng dụng online (APK/IPA/Desktop/Web), hỗ trợ xác thực trạng thái ký số `BWSTAT-v1` để khi license bị tạm ngưng sẽ khóa mượt khi mở lại app và hiện thông báo thương hiệu lịch sự thay vì báo lỗi thô.

---

## Lệnh Cài Đặt Công Khai Đã Kiểm Chứng 100%

### macOS (Apple Silicon / Universal) & Linux (`x86_64`)
```bash
curl -fsSL https://raw.githubusercontent.com/bimwarp/bimwarp-sdk/main/install.sh | bash
```

### Windows (`x86_64` & `ARM64` MSVC)
```powershell
# Windows x86_64
Invoke-WebRequest -Uri "https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.0.0/bimwarp-sdk-v1.0.0-windows-x86_64.zip" -OutFile "bimwarp-sdk-win64.zip"
Expand-Archive -Path "bimwarp-sdk-win64.zip" -DestinationPath ".\bimwarp-sdk" -Force

# Windows ARM64 (Snapdragon X / Win11 ARM)
Invoke-WebRequest -Uri "https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.0.0/bimwarp-sdk-v1.0.0-windows-arm64.zip" -OutFile "bimwarp-sdk-win-arm64.zip"
Expand-Archive -Path "bimwarp-sdk-win-arm64.zip" -DestinationPath ".\bimwarp-sdk" -Force
```

### Python (`pip` trực tiếp từ GitHub)
```bash
pip install "git+https://github.com/bimwarp/bimwarp-sdk.git@main#subdirectory=bindings/python"
```

### Go (`go get` trực tiếp từ GitHub)
```bash
go get github.com/bimwarp/bimwarp-sdk/bindings/go@main
```

### Vanilla JS / CDN (Không cần Bundler)
```html
<script src="https://cdn.jsdelivr.net/gh/bimwarp/bimwarp-sdk@main/cdn/v1.0.0/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://bimwarp.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    uiMode: "studio",
    locale: "vi",
    customStrings: { vi: { "ctx.zoomTo": "Phóng cận cấu kiện" } },
    contextMenu: {
      add: [{ item: { id: "create-rfi", label: "Tạo phiếu RFI" }, position: { at: "before", targetId: "hide-object" } }],
      remove: ["toggle-ghost"],
    },
    onSelection: (sel) => console.log("Đã chọn:", sel),
    onLicenseStatusChange: (notice) => console.log("Trạng thái bản quyền:", notice),
  });
</script>
```

### Unity Package Manager (Git URL)
```text
https://github.com/bimwarp/bimwarp-sdk.git?path=/bindings/unity
```

---

## Chính Sách Bản Quyền & Bảng Giá

- **Dùng thử 60 ngày miễn phí:** Cấp khóa `BWLIC-v2` ngay tại [bimwarp.com/portal](https://bimwarp.com/portal?mode=register). Xem [`LICENSE-TRIAL-NONCOMMERCIAL.md`](LICENSE-TRIAL-NONCOMMERCIAL.md).
- **Sinh viên & Nghiên cứu (`$0 / 12 tháng`):** Xác thực `.edu` hoặc GitHub Student Pack (chỉ dùng cá nhân học tập/nghiên cứu, không chạy SaaS thương mại).
- **Gói Thương mại:** Starter (`$119/tháng`), SaaS Commercial (`$299/tháng`), Pro Multi-Platform (`$599/tháng`), Enterprise Mua đứt (`$15,900`), Lifetime OEM (`$29,900`). CI/CD và cloud autoscaling pods không bị tính vào seat lập trình viên. Xem [`LICENSE-COMMERCIAL.md`](LICENSE-COMMERCIAL.md).
- **Liên hệ & Chăm sóc khách hàng:** `hi@bimwarp.com` | [bimwarp.com/portal?tab=support](https://bimwarp.com/portal?tab=support)
