<div align="center" dir="rtl">

<a href="https://bimwarp.com/?lang=ar">
  <img src="https://bimwarp.com/og/og-home.png?v19" alt="Bimwarp Pure-Rust CAD & BIM SDK" width="100%" />
</a>

<br />

# حزمة Bimwarp SDK متعددة المنصات لـ CAD و BIM

**حزمة تطوير CAD و BIM و LiDAR بلغة Rust خالصة 100% بدون أي تبعيات لسطح المكتب والهواتف والخوادم والويب**

[![أحدث إصدار](https://img.shields.io/badge/release-v1.2.1%20(Build%206)-0071e3?style=flat-square)](https://github.com/bimwarp/bimwarp-sdk/releases/latest)
[![المنصات](https://img.shields.io/badge/platforms-9%20Native%20Targets-10b981?style=flat-square)](https://github.com/bimwarp/bimwarp-sdk/releases/latest)
[![اللغات](https://img.shields.io/badge/bindings-14%20Languages-6366f1?style=flat-square)](../../bindings/)
[![ABI](https://img.shields.io/badge/C--ABI-v1%20Drop--In%20Stable-0ea5e9?style=flat-square)](https://bimwarp.com/changelog?lang=ar)
[![Air-Gapped](https://img.shields.io/badge/licensing-100%25%20Air--Gapped%20Ed25519-f59e0b?style=flat-square)](https://bimwarp.com/portal?lang=ar)

[الموقع الرسمي](https://bimwarp.com/?lang=ar) | [التوثيق](https://bimwarp.com/docs?lang=ar) | [عارض ثلاثي الأبعاد مجاني](https://bimwarp.com/viewer?lang=ar) | [تجربة مجانية 60 يوماً](https://bimwarp.com/portal?lang=ar) | [جسر AI / MCP](https://bimwarp.com/docs/mcp?lang=ar) | [سجل التغييرات](https://bimwarp.com/changelog?lang=ar)

**اللغات:** [English](../../README.md) | [Tiếng Việt](README.vi.md) | [한국어](README.ko.md) | [日本語](README.ja.md) | [简体中文](README.zh.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | [Español](README.es.md) | [Português](README.pt.md) | **العربية**

</div>

---

<div dir="rtl">

## لماذا حزمة Bimwarp SDK؟

تستبدل Bimwarp مكتبات C++ الثقيلة وواجهات التحويل السحابية المكلفة بمكتبة **Pure-Rust C-ABI v1** محصنة واحدة تقوم بقراءة وتحويل وبث وكشف التعارضات ومقارنة وتصدير **أكثر من 16 صيغة أصلية لـ BIM و CAD و MCAD و LiDAR** مباشرة على المعالجات العادية بدون الحاجة لتراخيص برامج CAD أو ارتباط سحابي.

| الميزة | Bimwarp SDK `v1.2.1` |
| :--- | :--- |
| **سرعة النماذج الضخمة** | تحويل أسرع حتى **4.25x** لملفات Navisworks و BIM بحجم الجيجابايت مع **تقليل ذروة الذاكرة بنحو 50%** |
| **تشغيل الخادم بدون GPU** | يعمل على معالجات Linux و Windows و macOS القياسية والحاويات بتكلفة **$0 لبطاقات GPU** |
| **توافق C-ABI v1 المستقر** | توافق ثنائي مضمون عبر جميع إصدارات `1.x` مع أرقام بناء تصاعدية ثابتة |
| **مخارج بيانات مخصصة** | بث مباشر للشبكات الهندسية ومواد PBR واللوحات ثنائية الأبعاد وخصائص BIM إلى محركك أو قاعدة بياناتك |
| **حجم مضغوط للهواتف** | حزمة iOS XCFramework بحجم **12.2 MB** فقط؛ وحزمة Android 3-ABI بمحاذاة صفحات **16 KB** |
| **ترخيص معزول 100% Air-Gapped** | تحقق غير متصل بتوقيع Ed25519 `BWLIC-v2` خلال أقل من `0.05 ms` بدون أي اتصالات شبكية خارجية |
| **معيار AI / MCP مفتوح** | جاهز فوراً مع Ollama و Open WebUI و Cline و OpenCode و VS Code و Cursor و Claude و Codex |

---

## التثبيت السريع (الاسم المستعار `latest` والإصدار المحدد `v1.2.1`)

### 1. التثبيت التلقائي على macOS / Linux / CI (مع التحقق عبر SHA-256)

</div>

```bash
# Always tracks the latest hardened release (currently v1.2.1 Build 6)
curl -fsSL https://dl.bimwarp.com/sdk/latest/install.sh | bash

# Or pin a specific release version
curl -fsSL https://dl.bimwarp.com/sdk/v1.2.1/install.sh | bash
```

<div dir="rtl">

### 2. تضمين الويب عبر CDN بدون أدوات بناء

</div>

```html
<script src="https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js"></script>
<div id="viewer" style="height: 640px;"></div>
<script>
  const viewer = Bimwarp.mount("#viewer", {
    serverUrl: "https://bimwarp.com",
    embedToken: window.__SERVER_MINTED_EMBED_TOKEN__,
    modelId: "STEP-DEMO-CAXIF-AS1",
    uiMode: "headless", // "studio" | "headless"
    locale: "ar",
    onSelection: (sel) => console.log("Selected:", sel),
  });
</script>
```

<div dir="rtl">

> محمل متعدد المرايا مع تحويل تلقائي: `https://dl.bimwarp.com/sdk/latest/bimwarp-loader.js`

---

## تنزيلات الحزمة لـ 9 منصات أصلية

تشمل كل حزمة مكتبات أصلية محسّنة بـ LTO، وملفات الترويسة `include/bimwarp.h` و `include/bimwarp.hpp`، وواجهات اللغات، وقيم التحقق SHA-256 ([`SHA256SUMS.txt`](https://dl.bimwarp.com/sdk/latest/SHA256SUMS.txt)).

| المنصة | المعمارية | الحجم | تنزيل مباشر (`v1.2.1`) | مرآة CDN العالمية |
| :--- | :--- | :---: | :--- | :--- |
| **macOS Universal** | `arm64 + x86_64` | 8.3 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-universal.tar.gz) |
| **macOS Apple Silicon** | `arm64` (M1-M4) | 4.0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-macos-arm64.tar.gz) |
| **Windows x64** | `x86_64 MSVC` | 4.4 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-x86_64.zip) |
| **Windows ARM64** | `aarch64 MSVC` | 4.0 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-windows-arm64.zip) |
| **Linux x86_64** | `glibc 2.36+` Server | 4.6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-linux-x86_64.tar.gz) |
| **iOS / VisionOS** | `XCFramework` (Device + Sim) | 12.2 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-ios-xcframework.tar.gz) |
| **Android Gradle** | `arm64-v8a + armeabi-v7a + x86_64` | 12.6 MB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) | [dl.bimwarp.com](https://dl.bimwarp.com/sdk/v1.2.1/bimwarp-sdk-v1.2.1-android-multiabi-gradle.tar.gz) |
| **Web / Browser CDN** | ES Module + Auto-Fallback | 7.4 KB | [GitHub Release](https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.1/bimwarp-cdn.js) | [dl.bimwarp.com/sdk/latest](https://dl.bimwarp.com/sdk/latest/bimwarp-cdn.js) |

---

## أكثر من 16 صيغة أصلية لـ CAD و BIM و LiDAR

| المجال | الصيغ والامتدادات | تغطية الإصدارات | الحالة |
| :--- | :--- | :--- | :---: |
| **BIM والتنسيق** | Autodesk Revit (`.rvt`, `.rfa`, `.rte`, `.rft`), Navisworks (`.nwd`, `.nwc`, `.nwf`), IFC OpenBIM (`.ifc`, `.ifczip`, `.ifcxml`, `.bcf`) | Revit/NWD 2011-2026+, IFC 2x3 / 4 / 4x3 | إنتاجي |
| **CAD 2D/3D والهندسة المدنية** | AutoCAD (`.dwg`, `.dxf`, `.dwt`), Civil 3D & LandXML (`.xml`, `.landxml`), MicroStation (`.dgn`, `.i.dgn`) | DWG R13-2026+, DGN V7/V8, LandXML 1.2+ | إنتاجي |
| **MCAD و NURBS** | SolidWorks & Parasolid (`.sldprt`, `.x_t`, `.xmt_txt`), STEP & IGES (`.step`, `.stp`, `.igs`), Rhino (`.3dm`), Vector PDF & QIF | SolidWorks 2011-2025, AP203/214/242, Rhino v5-v8 | إنتاجي |
| **LiDAR وثلاثي الأبعاد الفوري** | ASTM E57, ASPRS LAS/LAZ, PTS/XYZ, glTF/GLB, OpenUSD (`.usdz`/`.usdc`), OBJ, STL, COLLADA, PLY | LAS/LAZ 1.2-1.4, glTF 2.0, OpenUSD | إنتاجي |
| **مفككات المعاينة** | Tekla (`.trb`), SketchUp 2021+ (`.skp`), Inventor (`.ipt`, `.iam`), Siemens JT (`.jt`), PRC (`.prc`), ReCap (`.rcp`) | معاينة الحاوية والبيانات الوصفية (هندسة كاملة في `v1.3`) | معاينة |

---

## 14 واجهة ربط لغوية

تقع جميع واجهات الربط تحت [`bindings/`](../../bindings/) فوق الواجهة المستقرة C-ABI v1 (`include/bimwarp.h` و `include/bimwarp.hpp`):

- **سطح المكتب والخادم:** C (`include/bimwarp.h`), C++ (`include/bimwarp.hpp`), C# / .NET 8+ (`bindings/csharp/`), Python (`bindings/python/`), Go (`bindings/go/`), TypeScript / Node.js (`bindings/typescript/`), Delphi / Pascal (`bindings/pascal/`), Borland C (`bindings/borland/`)
- **الهواتف والواقع الممتد:** Swift / iOS / VisionOS (`bindings/swift/`), Kotlin / Android Gradle (`bindings/android/`, `bindings/kotlin/`), Flutter Dart FFI (`bindings/flutter/`), React Native Zero-Copy JSI (`bindings/react-native/`)
- **محركات 3D والويب:** Unity C# (`bindings/unity/`), React (`bindings/react/`), Vanilla JS CDN (`bindings/web-cdn/`)

---

## عارض مجاني متعدد المنصات وجسر AI / MCP مفتوح

<div align="center">
<a href="https://bimwarp.com/viewer?lang=ar">
  <img src="https://bimwarp.com/og/og-viewer.png?v19" alt="عارض Bimwarp المجاني لـ BIM و CAD" width="88%" />
</a>
</div>

- **عارض الويب 3D/2D المجاني (`$0`):** افتح النماذج فوراً عبر [bimwarp.com/viewer](https://bimwarp.com/viewer?lang=ar) بدون تسجيل دخول.
- **عارض سطح المكتب الأصلي المجاني (`Bimwarp Viewer`):** عارض GPU بلغة Rust خالصة (DirectX 12 / Apple Metal) يعمل بدون إنترنت مع صندوق القطع والقياسات والمشاركة المباشرة و**خادم AI / MCP مدمج بـ 16 أداة** (`http://127.0.0.1:3100/mcp`).
  - **Windows (مثبت موقع من Microsoft):** [تنزيل المثبت (`.exe`)](https://get.microsoft.com/installer/download/9N1F53JGJXRG?referrer=appbadge&cid=bimwarp_github) | [Microsoft Store](https://apps.microsoft.com/detail/9N1F53JGJXRG) | `winget install 9N1F53JGJXRG`
  - **macOS و Linux:** [bimwarp.com/#download](https://bimwarp.com/?lang=ar#download)

---

## التراخيص والدعم الفني

- **تجربة SDK كاملة لمدة 60 يوماً وتفعيل معزول Air-Gapped:** [bimwarp.com/portal](https://bimwarp.com/portal?lang=ar)
- **شروط الترخيص:** [SDK التجاري](../../licenses/LICENSE-COMMERCIAL.md) | [تجربة 60 يوماً](../../licenses/LICENSE-TRIAL-NONCOMMERCIAL.md) | [العارض المجاني](../../licenses/LICENSE-VIEWER-FREE.md) | [Viewer PRO](../../licenses/LICENSE-VIEWER-PRO.md)
- **مهارة وكيل الذكاء الاصطناعي (`SKILL.md`):** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **التواصل ودعم المؤسسات:** `support@bimwarp.com` | `sales@bimwarp.com` | [bimwarp.com](https://bimwarp.com/?lang=ar)

</div>
