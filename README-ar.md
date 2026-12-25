<p align="center">
  <a href="https://bimwarp.com/?lang=ar">
    <img src="assets/banner.png" alt="Bimwarp CAD & BIM SDK" width="100%" />
  </a>
</p>

<h1 align="center">Bimwarp CAD &amp; BIM SDK (v1.0.0)</h1>

<p align="center">
  <strong>محرك Rust نقي متعدد المنصات لأكثر من 16 تنسيق BIM و CAD أصلي</strong><br/>
  بدون تراخيص CAD خارجية · بدون GPU للخوادم · ترخيص Air-Gapped أوفلاين 100% · 12 لغة برمجة
</p>

<p align="center">
  <a href="https://bimwarp.com/?lang=ar"><strong>الموقع</strong></a> |
  <a href="https://bimwarp.com/docs"><strong>التوثيق</strong></a> |
  <a href="https://bimwarp.com/viewer"><strong>عارض 3D/2D</strong></a> |
  <a href="https://bimwarp.com/portal?mode=register"><strong>تجربة مجانية 60 يوماً</strong></a> |
  <a href="https://bimwarp.com/faq"><strong>الأسئلة الشائعة</strong></a> |
  <a href="https://bimwarp.com/skills/bimwarp-sdk/SKILL.md"><strong>AI Skill</strong></a>
</p>

<p align="center">
  <a href="README.md">English</a> |
  <a href="README-vi.md">Tiếng Việt</a> |
  <a href="README-ko.md">한국어</a> |
  <a href="README-ja.md">日本語</a> |
  <a href="README-zh.md">简体中文</a> |
  <a href="README-de.md">Deutsch</a> |
  <a href="README-fr.md">Français</a> |
  <a href="README-es.md">Español</a> |
  <a href="README-pt.md">Português</a> |
  <a href="README-ar.md"><strong>العربية</strong></a>
</p>

---

## لماذا تختار الفرق الهندسية Bimwarp SDK؟

- **أكثر من 16 تنسيق BIM و CAD و LiDAR أصلي:** Revit (.rvt)، Navisworks (.nwd)، IFC (2x3/4/4X3)، DWG/DXF، Civil 3D، LandXML، DGN، STEP، IGES، Rhino 3DM، SketchUp، JT، glTF، USD، LAS/LAZ/E57.
- **12 لغة برمجة ومنصة:** C، C++، C#/.NET، Python، Go، Swift، Kotlin، JavaScript (CDN)، TypeScript، React Native Zero-Copy JSI، Delphi/Pascal، Borland C.
- **خطافات إخراج بدون نسخ (`BwOutputSinkV1`):** بث مباشر للهندسة والمواد والخصائص إلى محركك أو قاعدة بياناتك دون ملفات وسيطة.
- **تخزين قياسي (`.bwpack` + `.bwpr`):** استعلامات مكانية `mmap` سريعة وبحث خصائص SQLite WAL FTS5 بأقل من 1 مللي ثانية.
- **ترخيص أوفلاين 100% (`BWLIC-v2`):** توقيع Ed25519 مرتبط بالعتاد دون أي اتصال إنترنت خارجي.

---

## البداية السريعة في 3 دقائق

```bash
bwarp init --sdk v1.0.0
bwarp activate --key ./license.bwlic --air-gapped
bwarp convert Tower.rvt -o out/Tower.bwpack --format bwpack --locale ar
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

## مهارة وكيل الذكاء الاصطناعي (`SKILL.md`)

انسخ هذا الرابط والصقه في Claude Code أو Cursor أو Antigravity أو ChatGPT:

- **Skill URL:** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **`llms.txt`:** `https://bimwarp.com/llms.txt`
- **Offline Markdown:** `https://bimwarp.com/docs/bimwarp-sdk-docs.md`

---

## الترخيص والتواصل

احصل على مفتاح تجربة مجاني لمدة 60 يوماً من [bimwarp.com/portal](https://bimwarp.com/portal?mode=register). البريد: `hi@bimwarp.com` | `sales@bimwarp.com`
