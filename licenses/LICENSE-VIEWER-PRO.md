# Bimwarp Viewer PRO & Viewer Team End-User License Agreement (Evergreen, Interactive Workstation License)

Copyright (c) 2026-present Bimwarp. All rights reserved.

This End-User License Agreement ("EULA") governs all current and future versions (`MAJOR.MINOR.PATCH`) of **Bimwarp Viewer PRO** (`$19/month` or `$149/year` per named user) and **Bimwarp Viewer Team** (`$129/seat/year`, minimum 5 seats) across **Bwarp Native Viewer** (macOS, Windows, Linux) and the **Bimwarp Web Viewer** (`https://bimwarp.com/viewer`).

## 1. Interactive Workstation License Grant
Subject to active subscription payment, Bimwarp grants each named licensed engineer a worldwide, non-exclusive, non-transferable license to activate and use **Viewer PRO** on up to **two (2) personal human-operated workstations** (e.g., office desktop + field laptop, non-concurrently) for commercial AEC coordination, including:
- **Zero-Cloud Live Share PRO:** Up to **25 concurrent remote guests**, up to **8 hours continuous** per live session (hosts may reopen interactively in 1 click), custom room passcodes, Restricted email allowlists, Co-Host handoff, and white-label company branding (Free badge removed).
- **Advanced Engineering Inspection:** Multi-model overlay, 3D Revision Diff, Automated Clash Detection, 4K/8K high-resolution visual snapshots, Excel/CSV Quantity Takeoff (QTO) exports, and full BCF 2.1 / 3.0 team report generation.
- **Interactive Local MCP Bridge:** Full local AI agent integration over `127.0.0.1` for interactive human-in-the-loop sessions.

## 2. Strict Boundary Between Viewer PRO and Commercial SDK (Anti-Cannibalization)
To keep Viewer PRO radically affordable for individual engineers and BIM coordinators while preserving Commercial SDK integrity, **Viewer PRO / Viewer Team DOES NOT INCLUDE and STRICTLY PROHIBITS**:
1. **No SDK Redistribution or Embedding:** Viewer PRO does NOT grant access to `libbimwarp_sdk`, C-ABI headers, mobile/web SDK bindings, or `BWEMB-v1` authenticated iframe embedding in third-party SaaS or ERP applications. Embedding Bimwarp into your own product requires a **Bimwarp Commercial SDK** license (`https://bimwarp.com/#pricing`).
2. **No Headless Batch Servers, RPA Farms, or 24/7 Cloud VMs:** Viewer PRO may NOT be operated as an unattended CLI conversion pipeline, headless browser/RPA cluster, or 24/7 remote streaming server farm serving external SaaS tenants (enforced technically via the 8-hour interactive Live Share continuous cap and anti-headless guards).
3. **No Component Extraction or Reverse Engineering:** Extracting bundled parser binaries, shaders, or WebAssembly modules for standalone reuse, bypassing cryptographic origin locks (`BWSE v2`), or reverse engineering proprietary parsers is strictly prohibited.
4. **Live Share Invite Anti-Spam Compliance:** Hosts may only send Live Share email invitations (`POST /api/v1/live-share/invite`) to genuine project collaborators with an existing business relationship. Automated cold-emailing or spam abuse results in immediate suspension.

## 3. NOT FOR CONSTRUCTION / HIGH-RISK SAFETY DISCLAIMER
DISPLAYED 3D GEOMETRY, CLASH REPORTS, REVISION DIFFS, QUANTITY TAKEOFFS, AND MEASUREMENTS ARE PROVIDED FOR COORDINATION REVIEW ONLY AND **MUST NOT BE RELIED UPON AS THE SOLE BASIS FOR STRUCTURAL ENGINEERING, FABRICATION, CONSTRUCTION EXECUTION, AEROSPACE, MEDICAL, NUCLEAR, OR LIFE-SAFETY-CRITICAL DECISIONS**. ALWAYS VERIFY CRITICAL QUANTITIES AND DIMENSIONS IN THE NATIVE AUTHORING SYSTEM.

## 4. Evergreen Cross-Version Terms, Liability Cap & SIAC Arbitration
- **Evergreen Versioning:** Active Viewer PRO / Viewer Team subscriptions receive all minor and major Viewer updates during the paid term (`int64` 64-bit license timestamps, immune to Y2K/Y2038).
- **Liability Cap:** Bimwarp's maximum aggregate liability under this EULA shall not exceed the total Viewer PRO / Team fees actually paid by you during the twelve (12) months preceding the claim.
- **Governing Law & Dispute Resolution:** Governed by the laws of **Singapore** with binding individual arbitration under **SIAC Rules** (class-action waiver applies to the fullest extent permitted by law). The authoritative English text exclusively governs and prevails over convenience translations.

Commercial SDK & Enterprise Licensing: `https://bimwarp.com/#pricing` | Contact: `hi@bimwarp.com`
