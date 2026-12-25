<p align="center">
  <a href="https://bimwarp.com/?lang=vi">
    <img src="assets/banner.png" alt="Bimwarp SDK BIM & CAD Thuần Rust Đa Nền Tảng" width="100%" />
  </a>
</p>

<h1 align="center">Bimwarp CAD &amp; BIM SDK (v1.0.0)</h1>

<p align="center">
  <strong>Một Engine Thuần Rust Đa Nền Tảng cho 16+ Định Dạng BIM &amp; CAD Gốc.</strong><br/>
  Không cần phần mềm CAD nền. Không cần GPU máy chủ. Bản quyền Air-Gapped 100% offline. 12 ngôn ngữ lập trình.
</p>

<p align="center">
  <a href="https://bimwarp.com/?lang=vi"><strong>Trang chủ</strong></a> |
  <a href="https://bimwarp.com/docs"><strong>Tài liệu SDK</strong></a> |
  <a href="https://bimwarp.com/viewer"><strong>Trình xem 3D/2D</strong></a> |
  <a href="https://bimwarp.com/portal?mode=register"><strong>Dùng thử 60 ngày miễn phí</strong></a> |
  <a href="https://bimwarp.com/faq"><strong>FAQ (1.990+ tình huống)</strong></a> |
  <a href="https://bimwarp.com/skills/bimwarp-sdk/SKILL.md"><strong>AI Agent Skill</strong></a>
</p>

<p align="center">
  <strong>Ngôn ngữ:</strong>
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

## Vì sao các đội kỹ thuật chọn Bimwarp SDK?

Các bộ công cụ CAD/BIM truyền thống thường nặng hàng trăm MB DLL C++ cũ kỹ, chi phí bản quyền cộng dồn theo từng định dạng lên tới hàng chục nghìn USD/năm và phụ thuộc máy chủ cloud. **Bimwarp** thay thế toàn bộ bằng **1 thư viện nhị phân thuần Rust gọn nhẹ (~11 MB)** với giao diện **C-ABI v1** ổn định:

- **16+ Định dạng BIM, CAD, Hạ tầng, Cơ khí & LiDAR gốc:** Đọc trực tiếp RVT, NWD, IFC (2x3/4/4X3), DWG/DXF, Civil 3D, LandXML, DGN, STEP, IGES, Rhino 3DM, SketchUp, JT, glTF, USD, OBJ, STL, PLY, LAS/LAZ/E57 mà không cần cài Revit hay AutoCAD.
- **12 Ngôn ngữ & Nền tảng:** C, C++, C#/.NET, Python, Go, Swift (macOS/iOS/VisionOS), Kotlin (Android/JVM), **JavaScript (CDN / Vanilla JS)**, TypeScript (Node/Web/React), **React Native Zero-Copy JSI** (không qua cầu nối JSON), Delphi / Free Pascal và Borland C.
- **Custom Output Sink Hooks (`BwOutputSinkV1`):** Stream trực tiếp con trỏ vertex, normal, PBR material, bản vẽ 2D và thuộc tính BIM vào định dạng độc quyền hoặc cơ sở dữ liệu riêng của bạn với **0 tệp trung gian**.
- **Lưu trữ chuẩn `.bwpack` + `.bwpr`:** Hình học 4-byte aligned nén LZ4 + BLAKE3 CAS đọc zero-copy qua `mmap` (truy vấn không gian AABB `O(log N)`) kết hợp SQLite WAL + FTS5 tìm thuộc tính dưới 1 ms.
- **Theo dõi tiến trình & Đa ngôn ngữ `.bwdict`:** 10 ngôn ngữ dựng sẵn kèm file JSON tùy biến được băm BLAKE3 biên dịch 1 lần lúc khởi động sang bộ đệm nhị phân `.bwdict` (tra cứu `O(1)`, không ảnh hưởng hiệu năng).
- **Kích hoạt Offline Air-Gapped 100% (`BWLIC-v2`):** Chữ ký số Ed25519 gắn phần cứng, tuyệt đối không gọi mạng ra ngoài, hỗ trợ mua đứt vĩnh viễn (Perpetual) cho hạ tầng quốc phòng, chính phủ và doanh nghiệp lớn.

---

## Bắt đầu trong 3 phút

### 1. Nhận khóa dùng thử 60 ngày miễn phí
Đăng ký nhanh tại **[bimwarp.com/portal](https://bimwarp.com/portal?mode=register)** để nhận ngay khóa `BWLIC-v2` mở đủ 16+ định dạng (không cần thẻ tín dụng).

### 2. Cài đặt & Kích hoạt Offline
```bash
bwarp init --sdk v1.0.0
bwarp activate --key ./license.bwlic --air-gapped
bwarp convert Tower.rvt -o out/Tower.bwpack --format bwpack --locale vi
```

---

## Ví dụ Tích hợp Nhanh

### C++ (Custom Output Sink Hook Zero-Copy)
```cpp
#include "bimwarp.hpp"

int main() {
  bimwarp::Session sdk("./acme_airgap.bwlic", "/var/lib/bimwarp", true);
  auto stats = sdk.convert_file("Tower.rvt", "out/Tower.bwpack", BW_EXPORT_BWPACK);

  sdk.stream_with_sink("Assembly.stp", [](const BwMeshViewV1& mesh) {
    write_to_proprietary_engine(mesh.element_id, mesh.positions_xyz, mesh.vertex_count);
    return true;
  });
}
```

### JavaScript / CDN & Nhúng Iframe xác thực
```html
<script src="https://downloads.bimwarp.com/cdn/v1.0.0/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://your-bimwarp-server.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless",
    onSelection: (sel) => console.log("Đã chọn:", sel),
  });
</script>
```

### React Native Zero-Copy JSI
```tsx
import { getBimwarpJsi } from "@bimwarp/react-native-jsi";

const bw = getBimwarpJsi();
bw.setLocale("vi", "/data/custom_vi.json", "/data/bw_cache");
bw.streamMeshesZeroCopy("/data/tower.rvt", (mesh) => {
  const positions = new Float32Array(mesh.positionsBuffer);
  const indices = new Uint32Array(mesh.indicesBuffer);
  uploadGpuBuffer(mesh.geometryId, positions, indices);
  return true;
});
```

---

## Kết nối AI Coding Agent (Skill URL)

Chỉ cần copy 1 đường dẫn sau thả vào **Claude Code, Cursor, Antigravity, Codex hoặc ChatGPT** để AI tự đọc và viết mã tích hợp Bimwarp chính xác:

- **Skill URL:** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **`llms.txt`:** `https://bimwarp.com/llms.txt`
- **Tài liệu Markdown Offline:** `https://bimwarp.com/docs/bimwarp-sdk-docs.md`

---

## Phân phối Binary tin cậy (Cloudflare R2 CDN)

Toàn bộ gói SDK đa nền tảng (Windows, Linux x86_64/ARM64, macOS Universal, iOS/VisionOS, Android, Web) và ứng dụng **Bwarp Native Viewer** được phân phối qua **`https://downloads.bimwarp.com`** kèm tệp kiểm tra toàn vẹn `SHA256SUMS.txt`.

## Bản quyền & Liên hệ
- **Dùng thử 60 ngày:** Miễn phí phi thương mại ([`LICENSE-TRIAL-NONCOMMERCIAL.md`](LICENSE-TRIAL-NONCOMMERCIAL.md)).
- **Gói Sinh viên (`$0 / 12 tháng`):** Xác thực `.edu` / GitHub Student Pack (chỉ học tập cá nhân, không chạy dịch vụ SaaS).
- **Thương mại:** Starter (`$83/tháng`), SaaS Commercial (`$249/tháng`), Pro Multi-Platform (`$415/tháng`), Enterprise Perpetual (`$12,900` mua đứt), Lifetime OEM (`$24,900` trọn đời) ([`LICENSE-COMMERCIAL.md`](LICENSE-COMMERCIAL.md)).
- **Liên hệ:** `hi@bimwarp.com` | `support@bimwarp.com` | `sales@bimwarp.com`
