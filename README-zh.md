<p align="center">
  <a href="https://bimwarp.com/?lang=zh">
    <img src="assets/banner.png" alt="Bimwarp CAD & BIM SDK" width="100%" />
  </a>
</p>

<h1 align="center">Bimwarp CAD &amp; BIM SDK (v1.0.0)</h1>

<p align="center">
  <strong>一套纯 Rust 跨平台引擎，原生解析 16+ 种 BIM 与 CAD 格式</strong><br/>
  无需 CAD 宿主软件 · 零服务器 GPU · 100% 离线隔离授权 · 支持 12 种语言绑定
</p>

<p align="center">
  <a href="https://bimwarp.com/?lang=zh"><strong>官网</strong></a> |
  <a href="https://bimwarp.com/docs"><strong>开发文档</strong></a> |
  <a href="https://bimwarp.com/viewer"><strong>在线 3D/2D 浏览器</strong></a> |
  <a href="https://bimwarp.com/portal?mode=register"><strong>60天免费试用</strong></a> |
  <a href="https://bimwarp.com/faq"><strong>常见问题</strong></a> |
  <a href="https://bimwarp.com/skills/bimwarp-sdk/SKILL.md"><strong>AI Skill</strong></a>
</p>

<p align="center">
  <a href="README.md">English</a> |
  <a href="README-vi.md">Tiếng Việt</a> |
  <a href="README-ko.md">한국어</a> |
  <a href="README-ja.md">日本語</a> |
  <a href="README-zh.md"><strong>简体中文</strong></a> |
  <a href="README-de.md">Deutsch</a> |
  <a href="README-fr.md">Français</a> |
  <a href="README-es.md">Español</a> |
  <a href="README-pt.md">Português</a> |
  <a href="README-ar.md">العربية</a>
</p>

---

## 为什么选择 Bimwarp SDK？

- **16+ 原生 BIM/CAD/点云格式：** 原生解析 Revit(.rvt)、Navisworks(.nwd)、IFC(2x3/4/4X3)、DWG/DXF、Civil 3D、LandXML、DGN、STEP、IGES、Rhino 3DM、SketchUp、JT、glTF、USD、LAS/LAZ/E57。
- **12 种语言与平台绑定：** C、C++、C#/.NET、Python、Go、Swift(macOS/iOS/VisionOS)、Kotlin(Android)、JavaScript(CDN)、TypeScript、React Native 零拷贝 JSI、Delphi/Free Pascal、Borland C。
- **零拷贝自定义输出钩子 (`BwOutputSinkV1`)：** 无需中间文件，直接将网格、PBR 材质、2D 图纸与 BIM 属性流式写入自有引擎或数据库。
- **标准高性能存储 (`.bwpack` + `.bwpr`)：** 4字节对齐 LZ4 + BLAKE3 CAS 实现 `mmap` 空间索引查询，搭配 SQLite WAL FTS5 毫秒级属性检索。
- **100% 物理隔离离线授权 (`BWLIC-v2`)：** 硬件绑定 Ed25519 离线签名验证，零外网访问，支持买断永久运行（Perpetual）。

---

## 3 分钟快速上手

```bash
bwarp init --sdk v1.0.0
bwarp activate --key ./license.bwlic --air-gapped
bwarp convert Tower.rvt -o out/Tower.bwpack --format bwpack --locale zh
```

### C++ & JavaScript / CDN
```cpp
#include "bimwarp.hpp"
bimwarp::Session sdk("./license.bwlic", "/var/lib/bimwarp", true);
sdk.convert_file("Tower.rvt", "out/Tower.bwpack", BW_EXPORT_BWPACK);
```

```html
<script src="https://downloads.bimwarp.com/cdn/v1.0.0/bimwarp-cdn.js"></script>
<div id="viewer" style="height:640px"></div>
<script>
  Bimwarp.mount("#viewer", {
    serverUrl: "https://your-bimwarp-server.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless"
  });
</script>
```

---

## AI 编程助手 Skill (`SKILL.md`)

直接复制以下链接粘贴到 Claude Code、Cursor、Antigravity 或 ChatGPT，AI 将自动拉取并理解完整 SDK 接口：

- **Skill URL:** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **`llms.txt`:** `https://bimwarp.com/llms.txt`
- **Offline Markdown:** `https://bimwarp.com/docs/bimwarp-sdk-docs.md`

---

## 授权与联系

前往 [bimwarp.com/portal](https://bimwarp.com/portal?mode=register) 立即领取 60 天全功能免费试用密钥。学生(`.edu`)免费 12 个月；商业版 Starter(`$83/月`)、SaaS(`$249/月`)、Pro(`$415/月`)、Enterprise 买断(`$12,900`)。联系邮箱：`hi@bimwarp.com` | `sales@bimwarp.com`
