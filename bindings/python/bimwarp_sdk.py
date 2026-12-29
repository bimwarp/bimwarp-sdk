"""Bimwarp Commercial SDK — Python 3.9+ Zero-Copy ctypes Binding (`sdk/bindings/python/bimwarp_sdk.py`)."""
from __future__ import annotations

import ctypes
import json
import platform
from pathlib import Path
from typing import Callable, Optional

BW_SDK_ABI_VERSION = 1
BW_EXPORT_BWPACK = 0
BW_EXPORT_GLB = 1
BW_EXPORT_OBJ = 2
BW_EXPORT_STL = 3
BW_EXPORT_JSON_MANIFEST = 4


class BwAabb3(ctypes.Structure):
    _fields_ = [("min", ctypes.c_double * 3), ("max", ctypes.c_double * 3)]


class BwMeshViewV1(ctypes.Structure):
    _fields_ = [
        ("struct_size", ctypes.c_uint32),
        ("abi_version", ctypes.c_uint32),
        ("geometry_id", ctypes.c_uint32),
        ("positions_ptr", ctypes.POINTER(ctypes.c_float)),
        ("vertex_count", ctypes.c_uint32),
        ("normals_ptr", ctypes.POINTER(ctypes.c_float)),
        ("normal_count", ctypes.c_uint32),
        ("uvs_ptr", ctypes.POINTER(ctypes.c_float)),
        ("uv_count", ctypes.c_uint32),
        ("indices_ptr", ctypes.POINTER(ctypes.c_uint32)),
        ("index_count", ctypes.c_uint32),
        ("edge_positions_ptr", ctypes.POINTER(ctypes.c_float)),
        ("edge_float_count", ctypes.c_uint32),
        ("local_bounds", BwAabb3),
    ]


class BwOutputSinkV1(ctypes.Structure):
    _fields_ = [
        ("struct_size", ctypes.c_uint32),
        ("abi_version", ctypes.c_uint32),
        ("user_data", ctypes.c_void_p),
        ("on_document_begin", ctypes.c_void_p),
        ("on_material", ctypes.c_void_p),
        ("on_geometry_chunk", ctypes.CFUNCTYPE(ctypes.c_int32, ctypes.c_void_p, ctypes.POINTER(BwMeshViewV1))),
        ("on_instance", ctypes.c_void_p),
        ("on_sheet_2d", ctypes.c_void_p),
        ("on_element_properties", ctypes.c_void_p),
        ("on_progress", ctypes.c_void_p),
        ("on_document_end", ctypes.c_void_p),
        ("_reserved", ctypes.c_size_t * 4),
    ]


def _default_lib_name() -> str:
    sys = platform.system()
    if sys == "Darwin":
        return "libbimwarp_sdk.dylib"
    if sys == "Windows":
        return "bimwarp_sdk.dll"
    return "libbimwarp_sdk.so"


class BimwarpSdk:
    def __init__(self, lib_path: Optional[str | Path] = None) -> None:
        self._lib = ctypes.CDLL(str(lib_path or _default_lib_name()))
        self._lib.bw_license_generate_request.restype = ctypes.c_void_p
        self._lib.bw_pkg_search_props_json.restype = ctypes.c_void_p
        self._lib.bw_string_free.argtypes = [ctypes.c_void_p]
        self._session = ctypes.c_void_p()
        rc = self._lib.bw_session_create(None, ctypes.byref(self._session))
        if rc != 0:
            raise RuntimeError(f"bw_session_create failed ({rc})")

    def generate_offline_request(self) -> str:
        ptr = self._lib.bw_license_generate_request()
        try:
            return ctypes.string_at(ptr).decode("utf-8") if ptr else ""
        finally:
            self._lib.bw_string_free(ptr)

    def convert_file(self, input_path: str, output_path: str, export_format: int = BW_EXPORT_BWPACK) -> None:
        rc = self._lib.bw_convert_file(
            self._session, input_path.encode("utf-8"), output_path.encode("utf-8"), ctypes.c_uint32(export_format)
        )
        if rc != 0:
            raise RuntimeError(f"bw_convert_file failed ({rc})")

    def stream_meshes(self, input_path: str, on_mesh: Callable[[BwMeshViewV1], None]) -> None:
        cb_type = ctypes.CFUNCTYPE(ctypes.c_int32, ctypes.c_void_p, ctypes.POINTER(BwMeshViewV1))

        def _trampoline(_ud: int, mesh_ptr: ctypes.POINTER(BwMeshViewV1)) -> int:
            on_mesh(mesh_ptr.contents)
            return 0

        cb = cb_type(_trampoline)
        sink = BwOutputSinkV1()
        sink.struct_size = ctypes.sizeof(BwOutputSinkV1)
        sink.abi_version = BW_SDK_ABI_VERSION
        sink.on_geometry_chunk = cb
        rc = self._lib.bw_convert_with_sink(self._session, input_path.encode("utf-8"), ctypes.byref(sink))
        if rc != 0:
            raise RuntimeError(f"bw_convert_with_sink failed ({rc})")

    def search_package_props(self, pkg_dir: str, query: str, limit: int = 50) -> list[dict]:
        reader = ctypes.c_void_p()
        if self._lib.bw_pkg_open(pkg_dir.encode("utf-8"), ctypes.byref(reader)) != 0:
            raise RuntimeError(f"Failed to open Bimwarp package: {pkg_dir}")
        try:
            ptr = self._lib.bw_pkg_search_props_json(reader, query.encode("utf-8"), ctypes.c_uint32(limit))
            try:
                return json.loads(ctypes.string_at(ptr).decode("utf-8")) if ptr else []
            finally:
                self._lib.bw_string_free(ptr)
        finally:
            self._lib.bw_pkg_close(reader)

    def close(self) -> None:
        if self._session:
            self._lib.bw_session_destroy(self._session)
            self._session = ctypes.c_void_p()
