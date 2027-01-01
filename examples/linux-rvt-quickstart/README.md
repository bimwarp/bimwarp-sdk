# Reproducible Linux `.rvt` Quickstart (Ubuntu `x86_64`, CPU-Only)

Run a deterministic, headless `.rvt` parsing and property extraction pipeline on **clean Ubuntu Linux `x86_64`** with **CPU-only server conversion** (zero GPU servers, zero Windows VMs, zero X11/Xvfb) using the official `libbimwarp_sdk.so` C-ABI library.

This exact example runs automatically on GitHub Actions CI ([`linux-rvt-quickstart-ci.yml`](../../.github/workflows/linux-rvt-quickstart-ci.yml)).

## Scope & Limitations (Read Carefully)

- **Read-only `.rvt` / `.rfa` processing:** Bimwarp SDK parses native `.rvt` geometry, 2D sheets, materials, spatial hierarchy, and element properties for conversion (`.bwpack`, `.glb`, `.obj`, `.stl`, JSON manifest, 2D vector PDF), BOQ export, clash checks, and 3D/2D diffing.
- **No `.rvt` write-back:** Bimwarp does **not** edit or write native `.rvt` authoring files back to disk.
- **CPU-only server conversion vs client rendering:** Server conversion and property extraction require **zero GPUs**. Browser WebGL2 or Desktop Metal/DX12 rendering uses the client device GPU.

## 1. Download Verified Linux SDK (`v1.2.3`) & Check SHA-256

```bash
mkdir -p /tmp/bimwarp-quickstart && cd /tmp/bimwarp-quickstart

# Fetch official Linux x86_64 release archive + signed checksum manifest
curl -fsSL https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.3/SHA256SUMS.txt -o SHA256SUMS.txt
curl -fsSL https://github.com/bimwarp/bimwarp-sdk/releases/download/v1.2.3/bimwarp-sdk-v1.2.3-linux-x86_64.tar.gz \
  -o bimwarp-sdk-v1.2.3-linux-x86_64.tar.gz

# Verify SHA-256 integrity before extracting
grep "bimwarp-sdk-v1.2.3-linux-x86_64.tar.gz" SHA256SUMS.txt | sha256sum -c -
mkdir -p sdk && tar -xzf bimwarp-sdk-v1.2.3-linux-x86_64.tar.gz -C sdk
```

## 2. Download Official Public `.rvt` Sample & Check SHA-256

Bimwarp does not redistribute third-party sample files. Download the public 2024 structural `.rvt` sample directly from its canonical publisher URL and verify its exact checksum:

```bash
curl -fsSL "https://revit.downloads.autodesk.com/download/2024RVT_RTM/Docs/InProd/rstbasicsampleproject.rvt" \
  -o rstbasicsampleproject.rvt

echo "aab838f861e0473be1cbb00e3ec57a20bc53fc16e1cec4c5d049bb401fcc616e  rstbasicsampleproject.rvt" | sha256sum -c -
```

## 3. Verify C99 ABI Linking & Missing-License Handling (No Key Required)

Every developer can run these two checks immediately with `$0` and zero account setup:

```bash
# 3a. Compile & run C99 ABI smoke check against include/bimwarp.h + libbimwarp_sdk.so
gcc -std=c99 -O2 -Wall -Wextra -Werror \
  -I/tmp/bimwarp-quickstart/sdk/include \
  examples/linux-rvt-quickstart/verify_abi.c \
  -L/tmp/bimwarp-quickstart/sdk/lib -Wl,-rpath,/tmp/bimwarp-quickstart/sdk/lib -lbimwarp_sdk \
  -o /tmp/bimwarp-quickstart/verify_abi
/tmp/bimwarp-quickstart/verify_abi

# 3b. Verify clean missing-license error path (returns BW_STATUS_LICENSE_REQUIRED = 3)
python3 examples/linux-rvt-quickstart/quickstart.py \
  --lib /tmp/bimwarp-quickstart/sdk/lib/libbimwarp_sdk.so \
  --input /tmp/bimwarp-quickstart/rstbasicsampleproject.rvt \
  --verify-unlicensed-only \
  --assert-expected examples/linux-rvt-quickstart/expected-output.json
```

### Handling Missing License Errors

When no valid `.bwlic` key is supplied, `bw_session_create()` succeeds (allowing offline diagnostics and `bw_license_generate_request()`), and `bw_convert_file()` returns `BW_STATUS_LICENSE_REQUIRED` (`3`) without crashing. Call `bw_session_license_notice_json(session, "en")` to obtain structured JSON diagnostics and exact searched paths.

Start a free SDK trial at [bimwarp.com/portal](https://bimwarp.com/portal) (60-day trial with 2 developer seats for verified work emails, or 30-day trial with 1 seat for personal webmail).

## 4. Run Full Read-Only `.rvt` Conversion & Verify Output

Pass your trial or commercial license via `--license` or `BIMWARP_LICENSE_PATH` / `BIMWARP_LICENSE_KEY`:

```bash
export BIMWARP_LICENSE_PATH="$PWD/your-trial.bwlic"

python3 examples/linux-rvt-quickstart/quickstart.py \
  --lib /tmp/bimwarp-quickstart/sdk/lib/libbimwarp_sdk.so \
  --input /tmp/bimwarp-quickstart/rstbasicsampleproject.rvt \
  --assert-expected examples/linux-rvt-quickstart/expected-output.json
```

## Expected Deterministic Output (`rstbasicsampleproject.rvt`)

Compare your stdout JSON against [`expected-output.json`](./expected-output.json):

```json
{
  "sdk_version": "1.2.3",
  "abi_version": 1,
  "scope": "read_only_parse_and_extract",
  "writes_back_rvt": false,
  "sample": {
    "filename": "rstbasicsampleproject.rvt",
    "size_bytes": 6574080,
    "sha256": "aab838f861e0473be1cbb00e3ec57a20bc53fc16e1cec4c5d049bb401fcc616e"
  },
  "unlicensed_check": {
    "session_rc": 0,
    "convert_rc": 3,
    "convert_status": "BW_STATUS_LICENSE_REQUIRED",
    "permitted": false
  },
  "conversion": {
    "format_id": "rvt",
    "detected_version": "Revit 2024",
    "up_axis": "ZUp",
    "length_unit": "Feet",
    "document_guid": "badabcab-cff7-4b43-8935-d6520041e7ca",
    "manifest_counts": {
      "geometries": 164,
      "instances": 579,
      "sheets_2d": 5,
      "elements": 548,
      "materials": 179
    },
    "package_stats": {
      "geometry_shards": 347,
      "instance_count": 579,
      "element_count": 579,
      "pack_file_count": 1,
      "world_bounds_min_m": [-11.938, -18.252, -7.352],
      "world_bounds_max_m": [23.185, 6.905, 9.044]
    },
    "property_search": {
      "query": "Column",
      "hits_count": 2,
      "first_hit_class": "RvtDocument"
    }
  }
}
```
