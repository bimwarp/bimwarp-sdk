#!/usr/bin/env python3
"""
Reproducible Linux x86_64 `.rvt` Quickstart & CI Verifier for Bimwarp Commercial SDK.

Demonstrates CPU-only server conversion (zero GPU servers, zero Windows VMs, zero X11)
using stock Python 3.9+ ctypes against `libbimwarp_sdk.so`:
  1. Verifies SHA-256 of the downloaded public `.rvt` sample.
  2. Verifies clean missing-license handling (`BW_STATUS_LICENSE_REQUIRED = 3`) and
     structured JSON diagnostics (`bw_session_license_notice_json`).
  3. When a valid trial/commercial license is provided via `--license` or
     `BIMWARP_LICENSE_KEY` / `BIMWARP_LICENSE_PATH`, performs read-only `.rvt`
     conversion to JSON manifest + `.bwpack`, reads package statistics and element
     properties, prints deterministic JSON output, and optionally validates against
     `expected-output.json`.
"""

from __future__ import annotations

import argparse
import ctypes
import hashlib
import json
import os
import sys
import tempfile
import time
from pathlib import Path

BW_SDK_ABI_VERSION = 1
BW_EXPORT_FORMAT_BWPACK = 0
BW_EXPORT_FORMAT_JSON_MANIFEST = 4
BW_STATUS_OK = 0
BW_STATUS_LICENSE_REQUIRED = 3
WORLD_BOUNDS_TOLERANCE_M = 0.01


class BwSessionConfigV1(ctypes.Structure):
    _fields_ = [
        ("struct_size", ctypes.c_uint32),
        ("abi_version", ctypes.c_uint32),
        ("max_threads", ctypes.c_uint32),
        ("strict_air_gapped", ctypes.c_uint32),
        ("state_dir_utf8", ctypes.c_char_p),
        ("license_key_or_path_utf8", ctypes.c_char_p),
        ("_reserved", ctypes.c_uint64 * 4),
    ]


class BwAabb3(ctypes.Structure):
    _fields_ = [
        ("min", ctypes.c_double * 3),
        ("max", ctypes.c_double * 3),
    ]


class BwPackageStatsV1(ctypes.Structure):
    _fields_ = [
        ("struct_size", ctypes.c_uint32),
        ("abi_version", ctypes.c_uint32),
        ("geometry_shards", ctypes.c_uint32),
        ("instance_count", ctypes.c_uint32),
        ("element_count", ctypes.c_uint32),
        ("pack_file_count", ctypes.c_uint32),
        ("total_compressed_bytes", ctypes.c_uint64),
        ("world_bounds", BwAabb3),
    ]


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def load_sdk(lib_path: Path) -> ctypes.CDLL:
    lib = ctypes.CDLL(str(lib_path))
    lib.bw_sdk_version.restype = ctypes.c_uint32
    lib.bw_sdk_abi_version.restype = ctypes.c_uint32
    lib.bw_sdk_build_number.restype = ctypes.c_uint32
    lib.bw_session_license_notice_json.restype = ctypes.c_void_p
    lib.bw_session_license_notice_json.argtypes = [ctypes.c_void_p, ctypes.c_char_p]
    lib.bw_pkg_search_props_json.restype = ctypes.c_void_p
    lib.bw_pkg_search_props_json.argtypes = [ctypes.c_void_p, ctypes.c_char_p, ctypes.c_uint32]
    lib.bw_string_free.argtypes = [ctypes.c_void_p]
    return lib


def format_version(packed: int) -> str:
    return f"{(packed >> 16) & 0xFF}.{(packed >> 8) & 0xFF}.{packed & 0xFF}"


def run_unlicensed_check(lib: ctypes.CDLL, rvt_path: Path) -> dict:
    # Temporarily unset auto-discovery env vars so we strictly test the unlicensed code path
    saved_env = {}
    for k in ("BIMWARP_LICENSE_KEY", "BIMWARP_LICENSE_PATH"):
        if k in os.environ:
            saved_env[k] = os.environ.pop(k)
    try:
        with tempfile.TemporaryDirectory(prefix="bw_unlic_") as tmp_dir:
            cfg = BwSessionConfigV1()
            cfg.struct_size = ctypes.sizeof(BwSessionConfigV1)
            cfg.abi_version = BW_SDK_ABI_VERSION
            cfg.strict_air_gapped = 1
            cfg.state_dir_utf8 = os.path.join(tmp_dir, "state").encode("utf-8")

            sess = ctypes.c_void_p()
            sess_rc = int(lib.bw_session_create(ctypes.byref(cfg), ctypes.byref(sess)))
            if sess_rc != BW_STATUS_OK:
                raise RuntimeError(f"bw_session_create failed unexpectedly: rc={sess_rc}")

            try:
                out_path = os.path.join(tmp_dir, "should_not_exist.json").encode("utf-8")
                conv_rc = int(
                    lib.bw_convert_file(
                        sess,
                        str(rvt_path).encode("utf-8"),
                        out_path,
                        ctypes.c_uint32(BW_EXPORT_FORMAT_JSON_MANIFEST),
                    )
                )
                notice_ptr = lib.bw_session_license_notice_json(sess, b"en")
                notice = {}
                if notice_ptr:
                    try:
                        notice = json.loads(ctypes.string_at(notice_ptr).decode("utf-8"))
                    finally:
                        lib.bw_string_free(notice_ptr)
            finally:
                lib.bw_session_destroy(sess)
    finally:
        for k, v in saved_env.items():
            os.environ[k] = v

    if conv_rc != BW_STATUS_LICENSE_REQUIRED:
        raise AssertionError(
            f"Expected BW_STATUS_LICENSE_REQUIRED ({BW_STATUS_LICENSE_REQUIRED}), got {conv_rc}"
        )

    return {
        "session_rc": sess_rc,
        "convert_rc": conv_rc,
        "convert_status": "BW_STATUS_LICENSE_REQUIRED",
        "permitted": bool(notice.get("permitted", False)),
        "notice_title": notice.get("title"),
        "support_url": notice.get("support_url"),
    }


def run_licensed_conversion(
    lib: ctypes.CDLL,
    rvt_path: Path,
    license_source: str,
    search_query: str,
) -> dict:
    with tempfile.TemporaryDirectory(prefix="bw_rvt_qs_") as tmp_dir:
        cfg = BwSessionConfigV1()
        cfg.struct_size = ctypes.sizeof(BwSessionConfigV1)
        cfg.abi_version = BW_SDK_ABI_VERSION
        cfg.strict_air_gapped = 1
        cfg.state_dir_utf8 = os.path.join(tmp_dir, "state").encode("utf-8")
        cfg.license_key_or_path_utf8 = license_source.encode("utf-8")

        sess = ctypes.c_void_p()
        sess_rc = int(lib.bw_session_create(ctypes.byref(cfg), ctypes.byref(sess)))
        if sess_rc != BW_STATUS_OK:
            raise RuntimeError(f"bw_session_create failed: rc={sess_rc}")

        try:
            manifest_path = Path(tmp_dir) / "manifest.json"
            t0 = time.monotonic()
            rc_json = int(
                lib.bw_convert_file(
                    sess,
                    str(rvt_path).encode("utf-8"),
                    str(manifest_path).encode("utf-8"),
                    ctypes.c_uint32(BW_EXPORT_FORMAT_JSON_MANIFEST),
                )
            )
            dt_json_ms = round((time.monotonic() - t0) * 1000.0, 1)
            if rc_json != BW_STATUS_OK:
                raise RuntimeError(f"JSON manifest conversion failed: rc={rc_json}")

            pkg_dir = Path(tmp_dir) / "pack"
            t1 = time.monotonic()
            rc_pkg = int(
                lib.bw_convert_file(
                    sess,
                    str(rvt_path).encode("utf-8"),
                    str(pkg_dir).encode("utf-8"),
                    ctypes.c_uint32(BW_EXPORT_FORMAT_BWPACK),
                )
            )
            dt_pkg_ms = round((time.monotonic() - t1) * 1000.0, 1)
            if rc_pkg != BW_STATUS_OK:
                raise RuntimeError(f"WarpPack conversion failed: rc={rc_pkg}")

            manifest = json.loads(manifest_path.read_text(encoding="utf-8"))

            reader = ctypes.c_void_p()
            rc_open = int(lib.bw_pkg_open(str(pkg_dir).encode("utf-8"), ctypes.byref(reader)))
            if rc_open != BW_STATUS_OK:
                raise RuntimeError(f"bw_pkg_open failed: rc={rc_open}")

            try:
                stats = BwPackageStatsV1()
                stats.struct_size = ctypes.sizeof(BwPackageStatsV1)
                stats.abi_version = BW_SDK_ABI_VERSION
                rc_stats = int(lib.bw_pkg_get_stats(reader, ctypes.byref(stats)))
                if rc_stats != BW_STATUS_OK:
                    raise RuntimeError(f"bw_pkg_get_stats failed: rc={rc_stats}")

                hits_ptr = lib.bw_pkg_search_props_json(
                    reader, search_query.encode("utf-8"), ctypes.c_uint32(10)
                )
                hits = []
                if hits_ptr:
                    try:
                        hits = json.loads(ctypes.string_at(hits_ptr).decode("utf-8"))
                    finally:
                        lib.bw_string_free(hits_ptr)
            finally:
                lib.bw_pkg_close(reader)
        finally:
            lib.bw_session_destroy(sess)

    meta = manifest.get("metadata") or {}
    counts = manifest.get("counts") or {}
    doc_guid = hits[0].get("external_id") if hits else None

    return {
        "format_id": meta.get("format_id"),
        "detected_version": meta.get("detected_version"),
        "up_axis": meta.get("up_axis"),
        "length_unit": meta.get("length_unit"),
        "document_guid": doc_guid,
        "convert_json_ms": dt_json_ms,
        "convert_bwpack_ms": dt_pkg_ms,
        "manifest_counts": {
            "geometries": int(counts.get("geometries", 0)),
            "instances": int(counts.get("instances", 0)),
            "sheets_2d": int(counts.get("sheets_2d", 0)),
            "elements": len(manifest.get("elements") or []),
            "materials": len(manifest.get("materials") or []),
        },
        "package_stats": {
            "geometry_shards": int(stats.geometry_shards),
            "instance_count": int(stats.instance_count),
            "element_count": int(stats.element_count),
            "pack_file_count": int(stats.pack_file_count),
            "total_compressed_bytes": int(stats.total_compressed_bytes),
            "world_bounds_min_m": [round(float(x), 3) for x in stats.world_bounds.min],
            "world_bounds_max_m": [round(float(x), 3) for x in stats.world_bounds.max],
        },
        "property_search": {
            "query": search_query,
            "hits_count": len(hits),
            "first_hit_class": hits[0].get("class_name") if hits else None,
        },
    }


def assert_matches_expected(result: dict, expected: dict, require_conversion: bool) -> None:
    if result["abi_version"] != expected["abi_version"]:
        raise AssertionError(f"ABI mismatch: {result['abi_version']} != {expected['abi_version']}")

    exp_sample = expected["sample"]
    if result["sample"]["sha256"] != exp_sample["sha256"]:
        raise AssertionError(
            f"Sample SHA-256 mismatch: {result['sample']['sha256']} != {exp_sample['sha256']}"
        )

    exp_unlic = expected["unlicensed_check"]
    got_unlic = result["unlicensed_check"]
    if got_unlic["convert_rc"] != exp_unlic["convert_rc"] or got_unlic["permitted"]:
        raise AssertionError(f"Unlicensed check mismatch: {got_unlic}")

    if not require_conversion:
        return

    exp_conv = expected["conversion"]
    got_conv = result["conversion"]
    for key in ("format_id", "detected_version", "up_axis", "length_unit", "document_guid"):
        if got_conv[key] != exp_conv[key]:
            raise AssertionError(f"Metadata field '{key}' mismatch: {got_conv[key]} != {exp_conv[key]}")

    if got_conv["manifest_counts"] != exp_conv["manifest_counts"]:
        raise AssertionError(
            f"manifest_counts mismatch: {got_conv['manifest_counts']} != {exp_conv['manifest_counts']}"
        )

    for key in ("geometry_shards", "instance_count", "element_count", "pack_file_count"):
        if got_conv["package_stats"][key] != exp_conv["package_stats"][key]:
            raise AssertionError(
                f"package_stats.{key} mismatch: {got_conv['package_stats'][key]} != {exp_conv['package_stats'][key]}"
            )

    for bound_key in ("world_bounds_min_m", "world_bounds_max_m"):
        for got_v, exp_v in zip(got_conv["package_stats"][bound_key], exp_conv["package_stats"][bound_key]):
            if abs(got_v - exp_v) > WORLD_BOUNDS_TOLERANCE_M:
                raise AssertionError(f"{bound_key} mismatch: {got_v} vs {exp_v}")

    if got_conv["property_search"]["hits_count"] < exp_conv["property_search"]["min_hits"]:
        raise AssertionError(
            f"Expected >= {exp_conv['property_search']['min_hits']} property hits, got {got_conv['property_search']['hits_count']}"
        )


def main() -> int:
    parser = argparse.ArgumentParser(description="Bimwarp Linux x86_64 .rvt Quickstart")
    parser.add_argument("--lib", required=True, type=Path, help="Path to libbimwarp_sdk.so")
    parser.add_argument("--input", required=True, type=Path, help="Path to input .rvt file")
    parser.add_argument("--license", default="", help="BWLIC-v2 token or .bwlic file path")
    parser.add_argument("--search", default="Column", help="Property search keyword")
    parser.add_argument("--verify-unlicensed-only", action="store_true", help="Only verify missing-license error path")
    parser.add_argument("--assert-expected", type=Path, default=None, help="Path to expected-output.json")
    args = parser.parse_args()

    lib = load_sdk(args.lib)
    sample_sha = sha256_file(args.input)
    license_source = (
        args.license.strip()
        or os.environ.get("BIMWARP_LICENSE_KEY", "").strip()
        or os.environ.get("BIMWARP_LICENSE_PATH", "").strip()
    )

    unlicensed_report = run_unlicensed_check(lib, args.input)

    result: dict = {
        "sdk_version": format_version(int(lib.bw_sdk_version())),
        "sdk_build": int(lib.bw_sdk_build_number()),
        "abi_version": int(lib.bw_sdk_abi_version()),
        "scope": "read_only_parse_and_extract",
        "writes_back_rvt": False,
        "sample": {
            "filename": args.input.name,
            "size_bytes": args.input.stat().st_size,
            "sha256": sample_sha,
        },
        "unlicensed_check": unlicensed_report,
    }

    ran_conversion = False
    if not args.verify_unlicensed_only and license_source:
        result["conversion"] = run_licensed_conversion(lib, args.input, license_source, args.search)
        ran_conversion = True

    print(json.dumps(result, indent=2))

    if args.assert_expected is not None:
        expected = json.loads(args.assert_expected.read_text(encoding="utf-8"))
        assert_matches_expected(result, expected, require_conversion=ran_conversion)
        mode_label = "FULL_RVT_CONVERSION_AND_UNLICENSED" if ran_conversion else "UNLICENSED_AND_CHECKSUM_ONLY"
        print(f"VERIFICATION_PASS ({mode_label})", file=sys.stderr)

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
