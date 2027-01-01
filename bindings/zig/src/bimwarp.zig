// Bimwarp Commercial SDK v1.2.3 - Native Zig FFI Binding (zero-overhead `extern "c"`, Zig 0.13–0.16+)
const std = @import("std");

pub const BW_SDK_ABI_VERSION: u32 = 1;
pub const BW_EXPORT_FORMAT_BWPACK: u32 = 0;
pub const BW_EXPORT_FORMAT_GLB: u32 = 1;
pub const BW_EXPORT_FORMAT_OBJ: u32 = 2;
pub const BW_EXPORT_FORMAT_STL: u32 = 3;
pub const BW_EXPORT_FORMAT_JSON_MANIFEST: u32 = 4;
pub const BW_EXPORT_FORMAT_PDF: u32 = 5;
pub const BW_CONVERT_FLAG_ALL_VIEWS: u32 = 0x0000_0001;
pub const BW_STATUS_OK: i32 = 0;
pub const BW_STATUS_LICENSE_REQUIRED: i32 = 3;

pub const BwSession = opaque {};
pub const BwPackageReader = opaque {};

pub const BwAabb3 = extern struct {
    min: [3]f64,
    max: [3]f64,
};

pub const BwSessionConfigV1 = extern struct {
    struct_size: u32,
    abi_version: u32,
    max_threads: u32,
    strict_air_gapped: u32,
    state_dir_utf8: ?[*:0]const u8,
    license_key_or_path_utf8: ?[*:0]const u8,
    _reserved: [4]u64,
};

pub const BwLicenseInfoV1 = extern struct {
    struct_size: u32,
    abi_version: u32,
    permitted: u32,
    air_gapped: u32,
    days_remaining: i64,
    expires_at_unix: i64,
    allowed_formats_mask: u64,
    max_major_version: u32,
    seats: u32,
};

pub extern "c" fn bw_sdk_version() u32;
pub extern "c" fn bw_sdk_build_number() u32;
pub extern "c" fn bw_sdk_abi_version() u32;
pub extern "c" fn bw_string_free(ptr: ?[*:0]u8) void;
pub extern "c" fn bw_license_generate_request() ?[*:0]u8;
pub extern "c" fn bw_session_create(cfg: ?*const BwSessionConfigV1, out_session: *?*BwSession) i32;
pub extern "c" fn bw_session_destroy(session: *BwSession) void;
pub extern "c" fn bw_session_license_info(session: *const BwSession, out_info: *BwLicenseInfoV1) i32;
pub extern "c" fn bw_convert_file_ex(
    session: *const BwSession,
    input_path_utf8: [*:0]const u8,
    output_path_utf8: [*:0]const u8,
    export_format: u32,
    convert_flags: u32,
    progress_cb: ?*const anyopaque,
    user_data: ?*anyopaque,
) i32;
pub extern "c" fn bw_export_boq_file(
    session: *const BwSession,
    input_path_utf8: [*:0]const u8,
    output_path_utf8: [*:0]const u8,
    format_code: u32,
) i32;

pub const ExportFormat = enum(u32) {
    bwpack = BW_EXPORT_FORMAT_BWPACK,
    glb = BW_EXPORT_FORMAT_GLB,
    obj = BW_EXPORT_FORMAT_OBJ,
    stl = BW_EXPORT_FORMAT_STL,
    json_manifest = BW_EXPORT_FORMAT_JSON_MANIFEST,
    pdf = BW_EXPORT_FORMAT_PDF,
};

pub const Session = struct {
    handle: *BwSession,

    pub fn init(license_key_or_path: ?[*:0]const u8, state_dir: ?[*:0]const u8, air_gapped: bool) !Session {
        var cfg = BwSessionConfigV1{
            .struct_size = @sizeOf(BwSessionConfigV1),
            .abi_version = BW_SDK_ABI_VERSION,
            .max_threads = 0,
            .strict_air_gapped = if (air_gapped) 1 else 0,
            .state_dir_utf8 = state_dir,
            .license_key_or_path_utf8 = license_key_or_path,
            ._reserved = .{ 0, 0, 0, 0 },
        };
        var raw: ?*BwSession = null;
        const rc = bw_session_create(&cfg, &raw);
        if (rc != BW_STATUS_OK or raw == null) return error.SessionCreateFailed;
        return Session{ .handle = raw.? };
    }

    pub fn deinit(self: *Session) void {
        bw_session_destroy(self.handle);
    }

    pub fn licenseInfo(self: *const Session) struct { status: i32, info: BwLicenseInfoV1 } {
        var info: BwLicenseInfoV1 = std.mem.zeroes(BwLicenseInfoV1);
        const rc = bw_session_license_info(self.handle, &info);
        return .{ .status = rc, .info = info };
    }

    pub fn convertFile(
        self: *const Session,
        input_path: [*:0]const u8,
        output_path: [*:0]const u8,
        format: ExportFormat,
        all_views: bool,
    ) i32 {
        const flags: u32 = if (all_views) BW_CONVERT_FLAG_ALL_VIEWS else 0;
        return bw_convert_file_ex(
            self.handle,
            input_path,
            output_path,
            @intFromEnum(format),
            flags,
            null,
            null,
        );
    }
};

pub fn sdkAbiVersion() u32 {
    return bw_sdk_abi_version();
}

pub fn sdkVersion() u32 {
    return bw_sdk_version();
}

pub fn sdkBuildNumber() u32 {
    return bw_sdk_build_number();
}
