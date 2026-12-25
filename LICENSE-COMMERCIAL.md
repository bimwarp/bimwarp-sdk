# Bimwarp Commercial Software License Agreement (v1.0)

Copyright (c) 2026 Bimwarp. All rights reserved.

## 1. Commercial Distribution Grant
Subject to an active, cryptographically signed commercial `BWLIC-v2` license key (Startup, Pro, Self-Hosted, SaaS, Enterprise Perpetual, or Lifetime OEM), Bimwarp grants Licensee a non-exclusive, worldwide license to link and redistribute the opaque Bimwarp SDK runtime binaries (`libbimwarp_sdk.{dylib,so,dll,a,lib}`) as part of Licensee's commercial software products with **0% revenue royalties**.

## 2. Perpetual Fallback & Maintenance / Upgrade Entitlements
- **Subscription Plans (Startup, Pro, Self-Hosted, SaaS):** Entitle Licensee to run the SDK and receive all 1.x updates while the subscription remains active.
- **Enterprise Perpetual + Maintenance:** Entitles Licensee to run SDK binaries released on or before `upgrade_until_unix` perpetually. If Maintenance expires without renewal, newer SDK releases automatically refuse execution/upgrade (`BW_STATUS_UPGRADE_NOT_ENTITLED`), while previously licensed binaries continue running indefinitely.
- **Lifetime All-Access OEM (`lifetime_upgrades: true`):** Entitles Licensee to perpetual commercial distribution and free upgrades across all future Bimwarp releases for life.

## 3. Strict Prohibition Against Reverse Engineering & Activation Bypass
Licensee (and any automated tool or AI agent acting on Licensee's behalf) MUST NOT:
1. Decompile, disassemble, reverse engineer, or extract internal parser algorithms from Bimwarp binary libraries.
2. Bypass, patch, spoof, replay, or disable Ed25519 `BWLIC-v2` signature verification, hardware binding, or AES-256-GCM monotonic clock rollback protection.
3. Redistribute standalone unbundled Bimwarp SDK binaries as a competing general-purpose CAD/BIM translation SDK.
