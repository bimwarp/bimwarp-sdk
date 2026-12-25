<p align="center">
  <a href="https://bimwarp.com/?lang=ja">
    <img src="assets/banner.png" alt="Bimwarp CAD & BIM SDK" width="100%" />
  </a>
</p>

<h1 align="center">Bimwarp CAD &amp; BIM SDK (v1.0.0)</h1>

<p align="center">
  <strong>16種類以上のネイティブBIM・CAD形式に対応するPure-RustマルチプラットフォームSDK</strong><br/>
  CADホストライセンス不要 · サーバーGPU不要 · 100%エアギャップ対応 · 12言語バインディング
</p>

<p align="center">
  <a href="https://bimwarp.com/?lang=ja"><strong>公式サイト</strong></a> |
  <a href="https://bimwarp.com/docs"><strong>ドキュメント</strong></a> |
  <a href="https://bimwarp.com/viewer"><strong>3D/2Dビューア</strong></a> |
  <a href="https://bimwarp.com/portal?mode=register"><strong>60日間無料トライアル</strong></a> |
  <a href="https://bimwarp.com/faq"><strong>FAQ</strong></a> |
  <a href="https://bimwarp.com/skills/bimwarp-sdk/SKILL.md"><strong>AIスキル</strong></a>
</p>

<p align="center">
  <a href="README.md">English</a> |
  <a href="README-vi.md">Tiếng Việt</a> |
  <a href="README-ko.md">한국어</a> |
  <a href="README-ja.md"><strong>日本語</strong></a> |
  <a href="README-zh.md">简体中文</a> |
  <a href="README-de.md">Deutsch</a> |
  <a href="README-fr.md">Français</a> |
  <a href="README-es.md">Español</a> |
  <a href="README-pt.md">Português</a> |
  <a href="README-ar.md">العربية</a>
</p>

---

## Bimwarp SDKが選ばれる理由

- **16+ ネイティブBIM/CAD/LiDAR形式:** Revit(.rvt), Navisworks(.nwd), IFC(2x3/4/4X3), DWG/DXF, Civil 3D, LandXML, DGN, STEP, IGES, Rhino 3DM, SketchUp, JT, glTF, USD, LAS/LAZ/E57をネイティブ解析。
- **12言語・プラットフォーム対応:** C, C++, C#/.NET, Python, Go, Swift(macOS/iOS/VisionOS), Kotlin(Android), JavaScript(CDN), TypeScript, React Native Zero-Copy JSI, Delphi/Pascal, Borland C。
- **ゼロコピー出力フック (`BwOutputSinkV1`):** 中間ファイルなしでメッシュ・PBRマテリアル・2Dシート・BIM属性を独自エンジンやDBへ直接ストリーミング。
- **標準ストレージ (`.bwpack` + `.bwpr`):** LZ4 + BLAKE3 CASによる高速`mmap` AABB空間検索とSQLite WAL FTS5のサブミリ秒属性検索。
- **100%エアギャップライセンス (`BWLIC-v2`):** 外部通信一切不要のハードウェア紐付けEd25519オフライン認証と永続(Perpetual)ライセンス。

---

## 3分クイックスタート

```bash
bwarp init --sdk v1.0.0
bwarp activate --key ./license.bwlic --air-gapped
bwarp convert Tower.rvt -o out/Tower.bwpack --format bwpack --locale ja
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

## AIコーディングエージェント用スキル (`SKILL.md`)

以下のURLをClaude Code、Cursor、Antigravity、ChatGPTに貼り付けるだけで、AIがBimwarp SDK全体を自動理解します:

- **Skill URL:** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **`llms.txt`:** `https://bimwarp.com/llms.txt`
- **Offline Markdown:** `https://bimwarp.com/docs/bimwarp-sdk-docs.md`

---

## ライセンスとお問い合わせ

60日間の無料評価キーは [bimwarp.com/portal](https://bimwarp.com/portal?mode=register) で即時発行できます。学生(`.edu`)12ヶ月無料、商用Starter(`$83/月`)、SaaS(`$249/月`)、Pro(`$415/月`)、Enterprise永続(`$12,900`)。連絡先: `hi@bimwarp.com` | `sales@bimwarp.com`
