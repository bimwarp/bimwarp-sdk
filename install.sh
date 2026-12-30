#!/usr/bin/env bash
# Bimwarp SDK Multi-Mirror Firewall-Resilient Installer (macOS / Linux / CI)
#
# Automatic mirror failover with mandatory SHA-256 checksum verification:
#   1. $BIMWARP_MIRROR_URL (optional air-gapped intranet mirror)
#   2. https://dl.bimwarp.com/v1.2.2               (Primary Cloudflare R2 / Edge CDN, $0 egress)
#   3. https://dl-direct.bimwarp.com/v1.2.2        (Direct non-Cloudflare fallback origin)
#   4. https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.2
#
# Usage:
#   curl -fsSL https://dl-direct.bimwarp.com/v1.2.2/install.sh | bash
#   BIMWARP_TARGET=macos-arm64 BIMWARP_DEST=./bimwarp-sdk bash install.sh

set -euo pipefail

VERSION="${BIMWARP_VERSION:-v1.2.2}"
DEST="${BIMWARP_DEST:-./bimwarp-sdk}"

detect_target() {
  if [[ -n "${BIMWARP_TARGET:-}" ]]; then
    echo "$BIMWARP_TARGET"
    return
  fi
  local os arch
  os="$(uname -s | tr '[:upper:]' '[:lower:]')"
  arch="$(uname -m)"
  case "${os}:${arch}" in
    darwin:arm64) echo "macos-arm64" ;;
    linux:x86_64) echo "linux-x86_64" ;;
    *)
      echo "Unsupported auto-detected platform ${os}/${arch}. Set BIMWARP_TARGET explicitly (macos-arm64, linux-x86_64, android-arm64-v8a-gradle, ios-arm64)." >&2
      exit 1
      ;;
  esac
}

TARGET="$(detect_target)"
ARCHIVE="bimwarp-sdk-${VERSION}-${TARGET}.tar.gz"

MIRRORS=()
if [[ -n "${BIMWARP_MIRROR_URL:-}" ]]; then
  MIRRORS+=("${BIMWARP_MIRROR_URL%/}")
fi
MIRRORS+=(
  "https://dl.bimwarp.com/${VERSION}"
  "https://dl-direct.bimwarp.com/${VERSION}"
  "https://github.com/bimwarp/bimwarp-sdk/releases/download/${VERSION}"
)

TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

download_with_fallback() {
  local rel="$1"
  local out="$2"
  for base in "${MIRRORS[@]}"; do
    echo "[bimwarp] Trying ${base}/${rel} ..."
    if curl -fsSL --connect-timeout 5 --max-time 120 -o "$out" "${base}/${rel}"; then
      echo "[bimwarp] Downloaded from ${base}"
      return 0
    fi
    echo "[bimwarp] Mirror unreachable or blocked: ${base}, failing over..." >&2
  done
  echo "[bimwarp] ERROR: All mirrors failed for ${rel}" >&2
  return 1
}

download_with_fallback "SHA256SUMS.txt" "${TMP_DIR}/SHA256SUMS.txt"
download_with_fallback "${ARCHIVE}" "${TMP_DIR}/${ARCHIVE}"

EXPECTED_SHA="$(grep " ${ARCHIVE}\$" "${TMP_DIR}/SHA256SUMS.txt" | awk '{print $1}' | head -n 1 || true)"
if [[ -z "$EXPECTED_SHA" ]]; then
  echo "[bimwarp] ERROR: No SHA-256 entry found for ${ARCHIVE} in SHA256SUMS.txt" >&2
  exit 1
fi

if command -v shasum >/dev/null 2>&1; then
  ACTUAL_SHA="$(shasum -a 256 "${TMP_DIR}/${ARCHIVE}" | awk '{print $1}')"
else
  ACTUAL_SHA="$(sha256sum "${TMP_DIR}/${ARCHIVE}" | awk '{print $1}')"
fi

if [[ "$ACTUAL_SHA" != "$EXPECTED_SHA" ]]; then
  echo "[bimwarp] SECURITY ERROR: SHA-256 mismatch! Expected ${EXPECTED_SHA}, got ${ACTUAL_SHA}" >&2
  exit 1
fi

mkdir -p "$DEST"
tar -xzf "${TMP_DIR}/${ARCHIVE}" -C "$DEST"
echo "[bimwarp] Verified SHA-256 (${ACTUAL_SHA:0:16}...) and extracted ${ARCHIVE} -> ${DEST}"
