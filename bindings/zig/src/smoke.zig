const std = @import("std");
const bw = @import("bimwarp.zig");

pub fn main() !void {
    if (bw.sdkAbiVersion() != 1) return error.AbiMismatch;
    if (bw.sdkBuildNumber() < 7) return error.BuildMismatch;

    const req_ptr = bw.bw_license_generate_request() orelse return error.NullRequest;
    defer bw.bw_string_free(req_ptr);
    const req_slice = std.mem.span(req_ptr);
    if (!std.mem.startsWith(u8, req_slice, "BWREQ-v2.")) return error.InvalidRequestPrefix;

    var sess = try bw.Session.init(null, null, true);
    defer sess.deinit();

    const lic = sess.licenseInfo();
    if (lic.status != bw.BW_STATUS_LICENSE_REQUIRED or lic.info.permitted != 0) {
        return error.ExpectedDefaultDeny;
    }

    const rc = sess.convertFile("missing.rvt", "out", .bwpack, true);
    if (rc != bw.BW_STATUS_LICENSE_REQUIRED) return error.ExpectedConvertDeny;

    std.debug.print("[PASS] Zig extern-C ABI v{d} ver=0x{X:0>6} build={d} default_deny={d}\n", .{
        bw.sdkAbiVersion(),
        bw.sdkVersion(),
        bw.sdkBuildNumber(),
        rc,
    });
}
