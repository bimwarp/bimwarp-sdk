# Bimwarp Free Viewer End-User License Agreement (Evergreen, Anti-SaaS / Anti-Extraction)

Copyright (c) 2026-present Bimwarp. All rights reserved.

This End-User License Agreement ("EULA") governs all current and future versions (`MAJOR.MINOR.PATCH`) of **Bwarp Viewer** (native desktop applications for macOS, Windows, and Linux) and the **Bimwarp Public Web Viewer** (`https://bimwarp.com/viewer`) (collectively, the "Free Viewer").

## 1. 100% Free Forever Interactive Viewing Grant (Personal, Academic & Internal Corporate)
Bimwarp grants you a worldwide, royalty-free, perpetual, non-exclusive license to download, install, and run the Free Viewer at **$0 cost** on human-operated workstations or browsers (including internal enterprise IT deployment via MDM, Intune, or Jamf for employees) strictly for **direct, interactive, human-operated visual inspection** of CAD and BIM models.

## 2. Strict Anti-Cheat, Anti-Headless-SaaS & Anti-Extraction Prohibitions
To protect Bimwarp's commercial SDK business model while keeping interactive viewing 100% free forever, you (and any employee, contractor, script, RPA tool, browser automation harness, or AI agent acting on your behalf) **MUST NOT**:
1. **No Automated / Headless / Service-Bureau SaaS Wrapping:** Drive, wrap, script, automate, or invoke the Free Viewer via CLI piping, headless browsers (Playwright, Puppeteer, Selenium), RPA/UI automation (AutoHotkey, AppleScript, PowerShell UI drivers), virtual displays (Xvfb), Citrix/VDI streaming farms, or unauthorized iframes to operate a multi-tenant web service, conversion API, thumbnail generator, or automated batch pipeline. **All automated, programmatic, server-side, or SaaS usage requires a paid Bimwarp SDK commercial license (`https://bimwarp.com/#pricing`).**
2. **No Component Separation / Unbundling:** Extract, unpack, link against, dynamically load (`dlopen`/`LoadLibrary`), invoke exported or internal symbols from, or repurpose any native library (`libbimwarp_*`, `.dylib`, `.so`, `.dll`), WebAssembly module (`.wasm`), Metal/WGSL/GLSL shader, or asset bundled inside the Free Viewer for use outside the unmodified Free Viewer application.
3. **No OEM Bundling, White-Labeling, or Adware Mirroring:** Rebrand, frame, bundle inside commercial software or hardware, sell, rent, sublicense, or redistribute modified/adware-wrapped copies of the Free Viewer without written permission.
4. **No Reverse Engineering or AI Distillation:** Decompile, disassemble, reverse engineer, fuzz binary parsers, strip or modify license/attribution notices, or train/distill any AI or ML model to replicate Bimwarp's proprietary CAD/BIM parsing or rendering algorithms.
5. **Public Web Viewer Upload Responsibility:** Do not upload ITAR, export-controlled, defense-classified, or unauthorized third-party files to the public Web Viewer (`https://bimwarp.com/viewer`); use the 100% local offline Native Desktop Viewer or Self-Hosted Air-Gapped deployment instead. You represent that you hold all necessary rights to any file you open and agree to indemnify Bimwarp against third-party claims arising from unauthorized uploads.

## 3. NOT FOR CONSTRUCTION / HIGH-RISK SAFETY DISCLAIMER
THE FREE VIEWER IS PROVIDED STRICTLY FOR VISUAL REFERENCE AND PRELIMINARY REVIEW. TESSELLATED 3D GEOMETRY, 2D SHEETS, SECTION CUTS, MEASUREMENTS, AND DISPLAYED PROPERTIES MAY DIFFER FROM AUTHORING CAD SOFTWARE AND **MUST NOT BE RELIED UPON AS THE SOLE BASIS FOR STRUCTURAL ENGINEERING, FABRICATION, CONSTRUCTION EXECUTION, AEROSPACE, MEDICAL, NUCLEAR, OR LIFE-SAFETY-CRITICAL DECISIONS**. ALWAYS VERIFY CRITICAL DIMENSIONS IN THE NATIVE AUTHORING SYSTEM.

## 4. Privacy, Local Processing & Third-Party Format Trademarks
- **Native Bwarp Viewer:** Processes your local CAD/BIM files 100% locally on your hardware with zero mandatory cloud upload.
- **Nominative Trademark Non-Affiliation Notice:** Autodesk®, Revit®, Navisworks®, AutoCAD®, Civil 3D®, and Inventor® are registered trademarks of Autodesk, Inc.; MicroStation® is a trademark of Bentley Systems, Inc.; SolidWorks® is a trademark of Dassault Systèmes SolidWorks Corp.; Siemens® and JT™ are trademarks of Siemens Industry Software; Rhino® is a trademark of Robert McNeel & Associates; SketchUp® and Tekla® are trademarks of Trimble Inc.; IFC® is a trademark of buildingSMART International. Bimwarp is an independent clean-room implementation and is not affiliated with, endorsed by, or sponsored by any trademark holder listed above.
- **Open-Source Notices:** Full attributions for all permissive third-party open-source components are published in `THIRD-PARTY-NOTICES.md` and at `https://bimwarp.com/legal/notices`.

## 5. No Warranty, Zero Liability, Arbitration & Governing Language Precedence
THE FREE VIEWER IS PROVIDED "AS IS" AND "AS AVAILABLE" WITHOUT WARRANTY OF ANY KIND. TO THE MAXIMUM EXTENT PERMITTED BY LAW, BIMWARP'S AGGREGATE LIABILITY FOR THE FREE VIEWER SHALL BE **$0 (ZERO DOLLARS)** WITH ZERO LIABILITY FOR INDIRECT, INCIDENTAL, SPECIAL, CONSEQUENTIAL, OR ENGINEERING DAMAGES. This EULA is governed by the laws of **Singapore** with disputes resolved exclusively by individual binding arbitration under **SIAC Rules** (class-action waiver applies to the fullest extent permitted by law). Translations into other languages are provided solely for convenience; **this authoritative English text exclusively governs and prevails** in any dispute.

Commercial SDK & Enterprise Licensing: `https://bimwarp.com/#pricing` | Contact: `hi@bimwarp.com`
