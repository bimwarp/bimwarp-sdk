# Security Policy & License Integrity

## Reporting a Vulnerability
Please email **`security@bimwarp.com`** or **`hi@bimwarp.com`** with reproduction details, SDK version, and platform. We acknowledge all responsible disclosures within 24 hours.

## Binary Verification
Every official Bimwarp SDK package and Bwarp Viewer installer distributed on `https://downloads.bimwarp.com` is accompanied by a signed `SHA256SUMS.txt` manifest:

```bash
shasum -a 256 -c SHA256SUMS.txt
```

## Air-Gapped & Licensing Model
- `BWLIC-v2` licenses are signed offline using Ed25519 asymmetric cryptography.
- Isolated air-gapped servers verify signatures in-process with zero outbound HTTP/DNS telemetry.
- Web embeds use short-lived, origin-locked `BWEMB-v1` tokens minted server-side (`POST /api/v1/embed/token`) paired with strict `Content-Security-Policy: frame-ancestors` headers.
