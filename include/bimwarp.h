/* ============================================================================
 * Bimwarp Commercial Multi-Platform SDK - Public C99/C11 ABI Header (v1.2.3, Build 8)
 *
 * Copyright (c) 2026 Bimwarp. All rights reserved.
 * Minimal opaque public surface: ONLY `bw_*` C-ABI entry points are exported.
 * Binary ABI Compatibility Guarantee: All minor releases (1.x) preserve exact
 * struct layouts via `struct_size` and `abi_version` framing.
 * ============================================================================ */

#ifndef BIMWARP_SDK_H
#define BIMWARP_SDK_H

#include <stdint.h>
#include <stddef.h>

#ifdef __cplusplus
extern "C" {
#endif

#if defined(_WIN32) || defined(__CYGWIN__)
  #ifdef BIMWARP_SDK_STATIC
    #define BW_API
  #else
    #define BW_API __declspec(dllimport)
  #endif
#elif defined(__GNUC__) || defined(__clang__)
  #define BW_API __attribute__((visibility("default")))
#else
  #define BW_API
#endif

/* ---- ABI & Semantic Versioning ------------------------------------------ */
#define BW_SDK_ABI_VERSION          1u
#define BW_SDK_VERSION_MAJOR        1u
#define BW_SDK_VERSION_MINOR        2u
#define BW_SDK_VERSION_PATCH        3u
#define BW_SDK_BUILD_NUMBER         8u

/* ---- Built-in Export Target Formats ------------------------------------- */
#define BW_EXPORT_FORMAT_BWPACK         0u  /* Canonical .bwpack + .bwpr (default) */
#define BW_EXPORT_FORMAT_GLB            1u  /* Binary glTF 2.0 (.glb)              */
#define BW_EXPORT_FORMAT_OBJ            2u  /* Wavefront .obj + .mtl               */
#define BW_EXPORT_FORMAT_STL            3u  /* Binary IEEE-754 .stl                */
#define BW_EXPORT_FORMAT_JSON_MANIFEST  4u  /* Scene graph & property manifest     */
#define BW_EXPORT_FORMAT_PDF            5u  /* Multi-page 2D vector drawing (.pdf) */

/* ---- Conversion Flags & Session Flags ----------------------------------- */
#define BW_CONVERT_FLAG_ALL_VIEWS       0x00000001u  /* Full multi-view shared-index convert */
#define BW_SESSION_FLAG_HEADLESS_CLI    0x00000001ULL /* Headless CLI/batch mode (in _reserved[0]) */

/* ---- BOQ Takeoff Export Formats & Clash Grouping Modes ------------------ */
#define BW_BOQ_FORMAT_JSON              0u  /* Structured BoqTakeoffReport .json   */
#define BW_BOQ_FORMAT_CSV               1u  /* OWASP-sanitized UTF-8 BOM .csv      */
#define BW_BOQ_FORMAT_XLSX              2u  /* Zero-GPL ECMA-376 OOXML .xlsx       */

#define BW_CLASH_GROUPING_PRIMARY       0u  /* Group by primary element in model A */
#define BW_CLASH_GROUPING_CATEGORY      1u  /* Group by category pair (A x B)      */
#define BW_CLASH_GROUPING_PROXIMITY     2u  /* Group by spatial proximity zones    */

/* ---- Status Codes ------------------------------------------------------- */
#define BW_STATUS_OK                         0
#define BW_STATUS_INVALID_ARG                1
#define BW_STATUS_ABI_MISMATCH               2
#define BW_STATUS_LICENSE_REQUIRED           3
#define BW_STATUS_LICENSE_EXPIRED            4
#define BW_STATUS_LICENSE_HARDWARE_MISMATCH  5
#define BW_STATUS_LICENSE_CLOCK_TAMPER       6
#define BW_STATUS_UNSUPPORTED_FORMAT         7
#define BW_STATUS_IO_ERROR                   8
#define BW_STATUS_DECODE_ERROR               9
#define BW_STATUS_CALLBACK_ABORTED          10
#define BW_STATUS_UPGRADE_NOT_ENTITLED      11
#define BW_STATUS_NON_COMMERCIAL_RESTRICTED 12
#define BW_STATUS_BINARY_TAMPERED           13
#define BW_STATUS_STUDENT_COMMERCIAL_VIOLATION 14
#define BW_STATUS_LICENSE_SUSPENDED         15
#define BW_STATUS_LICENSE_APP_ID_MISMATCH   16
#define BW_STATUS_INTERNAL_ERROR            99

/* ---- Opaque Handles ----------------------------------------------------- */
typedef struct BwSession       BwSession;
typedef struct BwPackageReader BwPackageReader;

/* ---- Value & Zero-Copy View Structs ------------------------------------- */
typedef struct BwAabb3 {
    double min[3];
    double max[3];
} BwAabb3;

typedef struct BwSessionConfigV1 {
    uint32_t    struct_size;
    uint32_t    abi_version;
    uint32_t    max_threads;              /* 0 = auto-detect CPU cores */
    uint32_t    strict_air_gapped;        /* 1 = forbid all outbound network */
    const char* state_dir_utf8;           /* Optional path for offline monotonic clock guard */
    const char* license_key_or_path_utf8; /* Optional BWLIC-v2.* string or .bwlic file path */
    uint64_t    _reserved[4];
} BwSessionConfigV1;

typedef struct BwDocInfoV1 {
    uint32_t    struct_size;
    uint32_t    abi_version;
    const char* format_id_utf8;
    const char* detected_version_utf8;
    const char* source_file_name_utf8;
    uint32_t    material_count;
    uint32_t    geometry_count;
    uint32_t    instance_count;
    uint32_t    element_count;
    uint32_t    sheet_2d_count;
    BwAabb3     world_bounds;
} BwDocInfoV1;

typedef struct BwMaterialViewV1 {
    uint32_t    struct_size;
    uint32_t    abi_version;
    uint32_t    material_id;
    const char* name_utf8;
    float       base_color_rgba[4];       /* sRGB normalized [0..1] */
    float       metallic;
    float       roughness;
    uint32_t    double_sided;
    const char* texture_uri_utf8;         /* NULL when untextured */
} BwMaterialViewV1;

typedef struct BwMeshViewV1 {
    uint32_t        struct_size;
    uint32_t        abi_version;
    uint32_t        geometry_id;
    const float*    positions_ptr;        /* vertex_count * 3 floats (Z-up meters) */
    uint32_t        vertex_count;
    const float*    normals_ptr;          /* normal_count * 3 floats (NULL if 0) */
    uint32_t        normal_count;
    const float*    uvs_ptr;              /* uv_count * 2 floats (NULL if 0) */
    uint32_t        uv_count;
    const uint32_t* indices_ptr;          /* index_count uint32 triangle indices */
    uint32_t        index_count;
    const float*    edge_positions_ptr;   /* Native B-Rep edge segments (edge_float_count floats) */
    uint32_t        edge_float_count;
    BwAabb3         local_bounds;
} BwMeshViewV1;

typedef struct BwInstanceViewV1 {
    uint32_t    struct_size;
    uint32_t    abi_version;
    uint32_t    element_id;
    uint32_t    parent_element_id;
    uint32_t    geometry_id;
    uint32_t    material_id;
    double      world_transform_col_major[16];
    BwAabb3     world_bounds;
    const char* name_utf8;
    const char* category_utf8;
    const char* external_guid_utf8;
} BwInstanceViewV1;

typedef struct BwElementPropsViewV1 {
    uint32_t    struct_size;
    uint32_t    abi_version;
    uint32_t    element_id;
    const char* name_utf8;
    const char* class_name_utf8;
    const char* external_id_utf8;
    const char* groups_json_utf8;
} BwElementPropsViewV1;

typedef struct BwSheet2DViewV1 {
    uint32_t    struct_size;
    uint32_t    abi_version;
    const char* sheet_id_utf8;
    const char* name_utf8;
    double      paper_width_mm;
    double      paper_height_mm;
    double      bounds_min_xy[2];
    double      bounds_max_xy[2];
    const char* vector_json_utf8;
} BwSheet2DViewV1;

/* ---- Custom Streaming Output Sink Hook Vtable --------------------------- */
typedef struct BwOutputSinkV1 {
    uint32_t struct_size;
    uint32_t abi_version;
    void*    user_data;
    int32_t (*on_document_begin)(void* ud, const BwDocInfoV1* info);
    int32_t (*on_material)(void* ud, const BwMaterialViewV1* mat);
    int32_t (*on_geometry_chunk)(void* ud, const BwMeshViewV1* mesh);
    int32_t (*on_instance)(void* ud, const BwInstanceViewV1* inst);
    int32_t (*on_sheet_2d)(void* ud, const BwSheet2DViewV1* sheet);
    int32_t (*on_element_properties)(void* ud, const BwElementPropsViewV1* props);
    int32_t (*on_progress)(void* ud, float ratio, const char* stage_utf8);
    int32_t (*on_document_end)(void* ud);
    size_t  _reserved[4];
} BwOutputSinkV1;

typedef struct BwPackageStatsV1 {
    uint32_t struct_size;
    uint32_t abi_version;
    uint32_t geometry_shards;
    uint32_t instance_count;
    uint32_t element_count;
    uint32_t pack_file_count;
    uint64_t total_compressed_bytes;
    BwAabb3  world_bounds;
} BwPackageStatsV1;

typedef struct BwProgressEventV1 {
    uint32_t    struct_size;
    uint32_t    abi_version;
    uint32_t    stage;           /* 0..=11 canonical pipeline stage */
    float       progress_0_to_1; /* [0.0, 1.0] */
    uint64_t    current_item;
    uint64_t    total_items;
    const char* status_utf8;     /* O(1) pre-compiled localized status text */
    const char* locale_utf8;     /* Active BCP-47 locale code */
} BwProgressEventV1;

typedef int32_t (*BwProgressCallback)(void* user_data, const BwProgressEventV1* event);

typedef struct BwLicenseInfoV1 {
    uint32_t struct_size;
    uint32_t abi_version;
    uint32_t permitted;
    uint32_t air_gapped;
    int64_t  days_remaining;
    int64_t  expires_at_unix;
    uint64_t allowed_formats_mask;
    uint32_t max_major_version;
    uint32_t seats;
} BwLicenseInfoV1;

/* ---- Public Exported Functions (ONLY 23 bw_* symbols exported) ---------- */
BW_API uint32_t bw_sdk_version(void);
BW_API uint32_t bw_sdk_build_number(void);
BW_API uint32_t bw_sdk_abi_version(void);
BW_API int64_t  bw_sdk_build_timestamp(void);
BW_API void     bw_string_free(char* ptr);

/* Offline Air-Gapped Activation Request (`BWREQ-v2.*`) & Maintenance Check */
BW_API char*    bw_license_generate_request(void);
BW_API int32_t  bw_license_check_upgrade(const BwSession* session, int64_t target_build_unix);

/* Session Lifecycle, Localization Cache (.bwdict) & Entitlements */
BW_API int32_t  bw_session_create(const BwSessionConfigV1* config, BwSession** out_session);
BW_API void     bw_session_destroy(BwSession* session);
BW_API int32_t  bw_session_license_info(const BwSession* session, BwLicenseInfoV1* out_info);
BW_API int32_t  bw_session_apply_status_verdict(
                    const BwSession* session,
                    const char*      verdict_utf8);
BW_API char*    bw_session_license_notice_json(
                    const BwSession* session,
                    const char*      locale_utf8);
BW_API int32_t  bw_session_set_locale(
                    const BwSession* session,
                    const char*      locale_utf8,
                    const char*      custom_json_path_utf8,
                    const char*      cache_dir_utf8);

/* Universal Conversion (Built-In Target Formats, Progress Hook + Custom Sink Hooks) */
BW_API int32_t  bw_convert_file(
                    const BwSession* session,
                    const char*      input_path_utf8,
                    const char*      output_path_utf8,
                    uint32_t         export_format);
BW_API int32_t  bw_convert_file_with_progress(
                    const BwSession*   session,
                    const char*        input_path_utf8,
                    const char*        output_path_utf8,
                    uint32_t           export_format,
                    BwProgressCallback progress_cb,
                    void*              user_data);
BW_API int32_t  bw_convert_file_ex(
                    const BwSession*   session,
                    const char*        input_path_utf8,
                    const char*        output_path_utf8,
                    uint32_t           export_format,
                    uint32_t           convert_flags,
                    BwProgressCallback progress_cb,
                    void*              user_data);
BW_API int32_t  bw_convert_with_sink(
                    const BwSession*     session,
                    const char*          input_path_utf8,
                    const BwOutputSinkV1* sink);

/* Canonical .bwpack + .bwpr Zero-Copy mmap Package Reader */
BW_API int32_t  bw_pkg_open(const char* package_dir_utf8, BwPackageReader** out_reader);
BW_API void     bw_pkg_close(BwPackageReader* reader);
BW_API int32_t  bw_pkg_get_stats(const BwPackageReader* reader, BwPackageStatsV1* out_stats);
BW_API int32_t  bw_pkg_query_aabb(
                    const BwPackageReader* reader,
                    const BwAabb3*         query_box,
                    uint32_t*              out_element_ids,
                    uint32_t               max_out,
                    uint32_t*              out_written);
BW_API char*    bw_pkg_get_element_props_json(const BwPackageReader* reader, uint32_t element_id);
BW_API char*    bw_pkg_search_props_json(
                    const BwPackageReader* reader,
                    const char*            query_utf8,
                    uint32_t               limit);

/* Local Coordination Analysis (Clash, Rev1/Rev2 3D Diff, BOQ JSON/CSV/XLSX) */
BW_API int32_t  bw_clash_files_json(
                    const BwSession* session,
                    const char*      file_a_utf8,
                    const char*      file_b_utf8,
                    double           tolerance_mm,
                    uint32_t         grouping_mode,
                    char**           out_json_utf8);
BW_API int32_t  bw_diff_files_json(
                    const BwSession* session,
                    const char*      base_file_utf8,
                    const char*      target_file_utf8,
                    char**           out_json_utf8);
BW_API int32_t  bw_export_boq_file(
                    const BwSession* session,
                    const char*      input_path_utf8,
                    const char*      output_path_utf8,
                    uint32_t         format_code);

#ifdef __cplusplus
}
#endif
#endif /* BIMWARP_SDK_H */
