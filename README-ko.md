<p align="center">
  <a href="https://bimwarp.com/?lang=ko">
    <img src="assets/banner.png" alt="Bimwarp CAD & BIM SDK" width="100%" />
  </a>
</p>

<h1 align="center">Bimwarp CAD &amp; BIM SDK (v1.0.0)</h1>

<p align="center">
  <strong>16+ 네이티브 BIM 및 CAD 포맷을 위한 순수 Rust 멀티플랫폼 SDK</strong><br/>
  CAD 호스트 라이선스 불필요 · 서버 GPU 0원 · 100% 에어갭 오프라인 라이선스 · 12개 언어 바인딩
</p>

<p align="center">
  <a href="https://bimwarp.com/?lang=ko"><strong>웹사이트</strong></a> |
  <a href="https://bimwarp.com/docs"><strong>문서</strong></a> |
  <a href="https://bimwarp.com/viewer"><strong>3D/2D 뷰어</strong></a> |
  <a href="https://bimwarp.com/portal?mode=register"><strong>60일 무료 체험</strong></a> |
  <a href="https://bimwarp.com/faq"><strong>FAQ</strong></a> |
  <a href="https://bimwarp.com/skills/bimwarp-sdk/SKILL.md"><strong>AI 스킬</strong></a>
</p>

<p align="center">
  <a href="README.md">English</a> |
  <a href="README-vi.md">Tiếng Việt</a> |
  <a href="README-ko.md"><strong>한국어</strong></a> |
  <a href="README-ja.md">日本語</a> |
  <a href="README-zh.md">简体中文</a> |
  <a href="README-de.md">Deutsch</a> |
  <a href="README-fr.md">Français</a> |
  <a href="README-es.md">Español</a> |
  <a href="README-pt.md">Português</a> |
  <a href="README-ar.md">العربية</a>
</p>

---

## 왜 Bimwarp SDK인가?

- **16+ 네이티브 BIM/CAD/LiDAR 포맷:** Revit(.rvt), Navisworks(.nwd), IFC(2x3/4/4X3), DWG/DXF, Civil 3D, LandXML, DGN, STEP, IGES, Rhino 3DM, SketchUp, JT, glTF, USD, LAS/LAZ/E57 지원.
- **12개 언어 및 플랫폼 바인딩:** C, C++, C#/.NET, Python, Go, Swift(macOS/iOS/VisionOS), Kotlin(Android), JavaScript(CDN), TypeScript, React Native Zero-Copy JSI, Delphi/Pascal, Borland C.
- **Zero-Copy 출력 훅(`BwOutputSinkV1`):** 중간 파일 없이 메시·재질·2D 도면·BIM 속성을 자체 엔진이나 DB로 직접 스트리밍.
- **표준 스토리지(`.bwpack` + `.bwpr`):** LZ4 + BLAKE3 CAS 기반 `mmap` AABB 공간 쿼리 및 SQLite WAL FTS5 1ms 미만 속성 검색.
- **100% 에어갭 라이선스(`BWLIC-v2`):** 외부 네트워크 호출이 전혀 없는 하드웨어 바인딩 Ed25519 오프라인 인증 및 영구(Perpetual) 소유권 지원.

---

## 3분 빠른 시작

```bash
bwarp init --sdk v1.0.0
bwarp activate --key ./license.bwlic --air-gapped
bwarp convert Tower.rvt -o out/Tower.bwpack --format bwpack --locale ko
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

## AI 코딩 에이전트 스킬 (`SKILL.md`)

아래 URL을 Claude Code, Cursor, Antigravity 또는 ChatGPT에 붙여넣으면 AI가 전체 Bimwarp SDK 명세를 자동으로 학습합니다:

- **Skill URL:** `https://bimwarp.com/skills/bimwarp-sdk/SKILL.md`
- **`llms.txt`:** `https://bimwarp.com/llms.txt`
- **Offline Markdown:** `https://bimwarp.com/docs/bimwarp-sdk-docs.md`

---

## 라이선스 및 문의

60일 무료 평가판 키는 [bimwarp.com/portal](https://bimwarp.com/portal?mode=register)에서 즉시 발급됩니다. 학생(`.edu`) 12개월 무료, 상용 Starter(`$83/월`), SaaS(`$249/월`), Pro(`$415/월`), Enterprise 영구판(`$12,900`). 문의: `hi@bimwarp.com` | `sales@bimwarp.com`
