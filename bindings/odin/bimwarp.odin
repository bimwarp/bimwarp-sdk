// Bimwarp Commercial SDK v1.2.3 - Odin Data-Oriented Native Binding
package bimwarp

import "core:c"

when ODIN_OS == .Windows {
    foreign import lib "bimwarp_sdk.lib"
} else when ODIN_OS == .Darwin {
    foreign import lib "system:bimwarp_sdk"
} else {
    foreign import lib "system:bimwarp_sdk"
}

BW_SDK_ABI_VERSION        :: u32(1)
BW_EXPORT_FORMAT_BWPACK   :: u32(0)
BW_EXPORT_FORMAT_GLB      :: u32(1)
BW_EXPORT_FORMAT_OBJ      :: u32(2)
BW_EXPORT_FORMAT_STL      :: u32(3)
BW_EXPORT_FORMAT_JSON     :: u32(4)
BW_EXPORT_FORMAT_PDF      :: u32(5)
BW_CONVERT_FLAG_ALL_VIEWS :: u32(1)

BwSession       :: struct {}
BwPackageReader :: struct {}

BwAabb3 :: struct {
    min: [3]f64,
    max: [3]f64,
}

BwSessionConfigV1 :: struct {
    struct_size:              u32,
    abi_version:              u32,
    max_threads:              u32,
    strict_air_gapped:        u32,
    state_dir_utf8:           cstring,
    license_key_or_path_utf8: cstring,
    _reserved:                [4]u64,
}

BwLicenseInfoV1 :: struct {
    struct_size:          u32,
    abi_version:          u32,
    permitted:            u32,
    air_gapped:           u32,
    days_remaining:       i64,
    expires_at_unix:      i64,
    allowed_formats_mask: u64,
    max_major_version:    u32,
    seats:                u32,
}

@(default_calling_convention = "c")
foreign lib {
    bw_sdk_version              :: proc() -> u32 ---
    bw_sdk_build_number         :: proc() -> u32 ---
    bw_sdk_abi_version          :: proc() -> u32 ---
    bw_string_free              :: proc(ptr: cstring) ---
    bw_license_generate_request :: proc() -> cstring ---
    bw_session_create           :: proc(cfg: ^BwSessionConfigV1, out_session: ^^BwSession) -> i32 ---
    bw_session_destroy          :: proc(session: ^BwSession) ---
    bw_session_license_info     :: proc(session: ^BwSession, out_info: ^BwLicenseInfoV1) -> i32 ---
    bw_convert_file_ex          :: proc(
        session: ^BwSession,
        input_path_utf8: cstring,
        output_path_utf8: cstring,
        export_format: u32,
        convert_flags: u32,
        progress_cb: rawptr,
        user_data: rawptr,
    ) -> i32 ---
    bw_clash_files_json         :: proc(
        session: ^BwSession,
        file_a: cstring,
        file_b: cstring,
        tolerance_mm: f64,
        grouping_mode: u32,
        out_json: ^cstring,
    ) -> i32 ---
    bw_diff_files_json          :: proc(
        session: ^BwSession,
        base_file: cstring,
        target_file: cstring,
        out_json: ^cstring,
    ) -> i32 ---
    bw_export_boq_file          :: proc(
        session: ^BwSession,
        input_path: cstring,
        output_path: cstring,
        format_code: u32,
    ) -> i32 ---
}
