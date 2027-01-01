//! Safe, zero-overhead Rust FFI binding for **Bimwarp Commercial SDK** (`libbimwarp_sdk` v1.2.3).
//!
//! Wraps the opaque C99 ABI (`sdk/include/bimwarp.h`) with RAII `Drop` handles (`Session`,
//! `PackageReader`), typed `BwStatus` errors, shared-index multi-view `--all-views` conversion,
//! 2D vector PDF export, clash/diff/BOQ analysis, and Ed25519 air-gapped `BWLIC-v2` licensing.

use std::ffi::{CStr, CString, c_char, c_void};
use std::path::Path;
use std::ptr;

pub const BW_SDK_ABI_VERSION: u32 = 1;
pub const BW_CONVERT_FLAG_ALL_VIEWS: u32 = 0x0000_0001;
pub const BW_SESSION_FLAG_HEADLESS_CLI: u64 = 0x0000_0000_0000_0001;

#[repr(u32)]
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum ExportFormat {
    Bwpack = 0,
    Glb = 1,
    Obj = 2,
    Stl = 3,
    JsonManifest = 4,
    Pdf = 5,
}

#[repr(u32)]
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum BoqFormat {
    Json = 0,
    Csv = 1,
    Xlsx = 2,
}

#[repr(u32)]
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum ClashGrouping {
    PrimaryElement = 0,
    Category = 1,
    SpatialProximity = 2,
}

#[repr(C)]
pub struct BwSession {
    _private: [u8; 0],
}

#[repr(C)]
pub struct BwPackageReader {
    _private: [u8; 0],
}

#[repr(C)]
#[derive(Debug, Clone, Copy, Default)]
pub struct BwAabb3 {
    pub min: [f64; 3],
    pub max: [f64; 3],
}

#[repr(C)]
#[derive(Debug, Clone, Copy)]
pub struct BwSessionConfigV1 {
    pub struct_size: u32,
    pub abi_version: u32,
    pub max_threads: u32,
    pub strict_air_gapped: u32,
    pub state_dir_utf8: *const c_char,
    pub license_key_or_path_utf8: *const c_char,
    pub _reserved: [u64; 4],
}

#[repr(C)]
#[derive(Debug, Clone, Copy, Default)]
pub struct BwLicenseInfoV1 {
    pub struct_size: u32,
    pub abi_version: u32,
    pub permitted: u32,
    pub air_gapped: u32,
    pub days_remaining: i64,
    pub expires_at_unix: i64,
    pub allowed_formats_mask: u64,
    pub max_major_version: u32,
    pub seats: u32,
}

#[repr(C)]
#[derive(Debug, Clone, Copy, Default)]
pub struct BwPackageStatsV1 {
    pub struct_size: u32,
    pub abi_version: u32,
    pub geometry_shards: u32,
    pub instance_count: u32,
    pub element_count: u32,
    pub pack_file_count: u32,
    pub total_compressed_bytes: u64,
    pub world_bounds: BwAabb3,
}

unsafe extern "C" {
    pub fn bw_sdk_version() -> u32;
    pub fn bw_sdk_build_number() -> u32;
    pub fn bw_sdk_abi_version() -> u32;
    pub fn bw_sdk_build_timestamp() -> i64;
    pub fn bw_string_free(ptr: *mut c_char);
    pub fn bw_license_generate_request() -> *mut c_char;
    pub fn bw_session_create(
        config: *const BwSessionConfigV1,
        out_session: *mut *mut BwSession,
    ) -> i32;
    pub fn bw_session_destroy(session: *mut BwSession);
    pub fn bw_session_license_info(
        session: *const BwSession,
        out_info: *mut BwLicenseInfoV1,
    ) -> i32;
    pub fn bw_session_license_notice_json(
        session: *const BwSession,
        locale_utf8: *const c_char,
    ) -> *mut c_char;
    pub fn bw_convert_file_ex(
        session: *const BwSession,
        input_path_utf8: *const c_char,
        output_path_utf8: *const c_char,
        export_format: u32,
        convert_flags: u32,
        progress_cb: Option<unsafe extern "C" fn(*mut c_void, *const c_void) -> i32>,
        user_data: *mut c_void,
    ) -> i32;
    pub fn bw_pkg_open(
        package_dir_utf8: *const c_char,
        out_reader: *mut *mut BwPackageReader,
    ) -> i32;
    pub fn bw_pkg_close(reader: *mut BwPackageReader);
    pub fn bw_pkg_get_stats(
        reader: *const BwPackageReader,
        out_stats: *mut BwPackageStatsV1,
    ) -> i32;
    pub fn bw_pkg_search_props_json(
        reader: *const BwPackageReader,
        query_utf8: *const c_char,
        limit: u32,
    ) -> *mut c_char;
    pub fn bw_pkg_get_element_props_json(
        reader: *const BwPackageReader,
        element_id: u32,
    ) -> *mut c_char;
    pub fn bw_clash_files_json(
        session: *const BwSession,
        file_a_utf8: *const c_char,
        file_b_utf8: *const c_char,
        tolerance_mm: f64,
        grouping_mode: u32,
        out_json_utf8: *mut *mut c_char,
    ) -> i32;
    pub fn bw_diff_files_json(
        session: *const BwSession,
        base_file_utf8: *const c_char,
        target_file_utf8: *const c_char,
        out_json_utf8: *mut *mut c_char,
    ) -> i32;
    pub fn bw_export_boq_file(
        session: *const BwSession,
        input_path_utf8: *const c_char,
        output_path_utf8: *const c_char,
        format_code: u32,
    ) -> i32;
}

fn take_owned_string(ptr: *mut c_char) -> Option<String> {
    if ptr.is_null() {
        return None;
    }
    let s = unsafe { CStr::from_ptr(ptr) }.to_string_lossy().into_owned();
    unsafe { bw_string_free(ptr) };
    Some(s)
}

/// Returns `(major, minor, patch, build_number)` of the linked `libbimwarp_sdk`.
pub fn sdk_version() -> (u32, u32, u32, u32) {
    let v = unsafe { bw_sdk_version() };
    (
        (v >> 16) & 0xFF,
        (v >> 8) & 0xFF,
        v & 0xFF,
        unsafe { bw_sdk_build_number() },
    )
}

/// Generates an offline `BWREQ-v2.*` hardware activation token for air-gapped licensing.
pub fn generate_offline_request() -> String {
    take_owned_string(unsafe { bw_license_generate_request() }).unwrap_or_default()
}

/// RAII handle to a licensed Bimwarp SDK session.
pub struct Session {
    raw: *mut BwSession,
}

unsafe impl Send for Session {}
unsafe impl Sync for Session {}

impl Session {
    /// Creates a new SDK session (pass `None` for strict default-deny verification).
    pub fn create(
        license_key_or_path: Option<&str>,
        state_dir: Option<&Path>,
        strict_air_gapped: bool,
    ) -> Result<Self, i32> {
        let key_c = license_key_or_path.and_then(|s| CString::new(s).ok());
        let state_c = state_dir.and_then(|p| CString::new(p.to_string_lossy().as_ref()).ok());
        let cfg = BwSessionConfigV1 {
            struct_size: std::mem::size_of::<BwSessionConfigV1>() as u32,
            abi_version: BW_SDK_ABI_VERSION,
            max_threads: 0,
            strict_air_gapped: u32::from(strict_air_gapped),
            state_dir_utf8: state_c.as_ref().map_or(ptr::null(), |c| c.as_ptr()),
            license_key_or_path_utf8: key_c.as_ref().map_or(ptr::null(), |c| c.as_ptr()),
            _reserved: [0; 4],
        };
        let mut raw = ptr::null_mut();
        let rc = unsafe { bw_session_create(&cfg, &mut raw) };
        if rc != 0 || raw.is_null() {
            return Err(rc);
        }
        Ok(Self { raw })
    }

    pub fn license_info(&self) -> (i32, BwLicenseInfoV1) {
        let mut info = BwLicenseInfoV1::default();
        let rc = unsafe { bw_session_license_info(self.raw, &mut info) };
        (rc, info)
    }

    pub fn license_notice_json(&self, locale: &str) -> String {
        let loc_c = CString::new(locale).unwrap_or_else(|_| CString::new("en").unwrap());
        take_owned_string(unsafe { bw_session_license_notice_json(self.raw, loc_c.as_ptr()) })
            .unwrap_or_default()
    }

    pub fn convert_file(
        &self,
        input: &Path,
        output: &Path,
        format: ExportFormat,
        all_views: bool,
    ) -> Result<(), i32> {
        let in_c = CString::new(input.to_string_lossy().as_ref()).map_err(|_| 1)?;
        let out_c = CString::new(output.to_string_lossy().as_ref()).map_err(|_| 1)?;
        let flags = if all_views { BW_CONVERT_FLAG_ALL_VIEWS } else { 0 };
        let rc = unsafe {
            bw_convert_file_ex(
                self.raw,
                in_c.as_ptr(),
                out_c.as_ptr(),
                format as u32,
                flags,
                None,
                ptr::null_mut(),
            )
        };
        if rc == 0 { Ok(()) } else { Err(rc) }
    }

    pub fn clash_json(
        &self,
        file_a: &Path,
        file_b: &Path,
        tolerance_mm: f64,
        grouping: ClashGrouping,
    ) -> Result<String, i32> {
        let a_c = CString::new(file_a.to_string_lossy().as_ref()).map_err(|_| 1)?;
        let b_c = CString::new(file_b.to_string_lossy().as_ref()).map_err(|_| 1)?;
        let mut ptr = ptr::null_mut();
        let rc = unsafe {
            bw_clash_files_json(
                self.raw,
                a_c.as_ptr(),
                b_c.as_ptr(),
                tolerance_mm,
                grouping as u32,
                &mut ptr,
            )
        };
        if rc == 0 {
            take_owned_string(ptr).ok_or(99)
        } else {
            Err(rc)
        }
    }

    pub fn diff_json(&self, base: &Path, target: &Path) -> Result<String, i32> {
        let a_c = CString::new(base.to_string_lossy().as_ref()).map_err(|_| 1)?;
        let b_c = CString::new(target.to_string_lossy().as_ref()).map_err(|_| 1)?;
        let mut ptr = ptr::null_mut();
        let rc = unsafe { bw_diff_files_json(self.raw, a_c.as_ptr(), b_c.as_ptr(), &mut ptr) };
        if rc == 0 {
            take_owned_string(ptr).ok_or(99)
        } else {
            Err(rc)
        }
    }

    pub fn export_boq(&self, input: &Path, output: &Path, fmt: BoqFormat) -> Result<(), i32> {
        let in_c = CString::new(input.to_string_lossy().as_ref()).map_err(|_| 1)?;
        let out_c = CString::new(output.to_string_lossy().as_ref()).map_err(|_| 1)?;
        let rc = unsafe { bw_export_boq_file(self.raw, in_c.as_ptr(), out_c.as_ptr(), fmt as u32) };
        if rc == 0 { Ok(()) } else { Err(rc) }
    }
}

impl Drop for Session {
    fn drop(&mut self) {
        if !self.raw.is_null() {
            unsafe { bw_session_destroy(self.raw) };
            self.raw = ptr::null_mut();
        }
    }
}

/// RAII handle to a zero-copy `mmap` `.bwpack` + `.bwpr` package reader.
pub struct PackageReader {
    raw: *mut BwPackageReader,
}

impl PackageReader {
    pub fn open(package_dir: &Path) -> Result<Self, i32> {
        let dir_c = CString::new(package_dir.to_string_lossy().as_ref()).map_err(|_| 1)?;
        let mut raw = ptr::null_mut();
        let rc = unsafe { bw_pkg_open(dir_c.as_ptr(), &mut raw) };
        if rc == 0 && !raw.is_null() {
            Ok(Self { raw })
        } else {
            Err(rc)
        }
    }

    pub fn stats(&self) -> Result<BwPackageStatsV1, i32> {
        let mut st = BwPackageStatsV1::default();
        let rc = unsafe { bw_pkg_get_stats(self.raw, &mut st) };
        if rc == 0 { Ok(st) } else { Err(rc) }
    }

    pub fn search_props_json(&self, query: &str, limit: u32) -> Option<String> {
        let q_c = CString::new(query).ok()?;
        take_owned_string(unsafe { bw_pkg_search_props_json(self.raw, q_c.as_ptr(), limit) })
    }

    pub fn element_props_json(&self, element_id: u32) -> Option<String> {
        take_owned_string(unsafe { bw_pkg_get_element_props_json(self.raw, element_id) })
    }
}

impl Drop for PackageReader {
    fn drop(&mut self) {
        if !self.raw.is_null() {
            unsafe { bw_pkg_close(self.raw) };
            self.raw = ptr::null_mut();
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn rust_ffi_abi_and_default_deny_work() {
        assert_eq!(unsafe { bw_sdk_abi_version() }, BW_SDK_ABI_VERSION);
        let (maj, _, _, build) = sdk_version();
        assert!(maj >= 1 && build >= 7);
        assert!(generate_offline_request().starts_with("BWREQ-v2."));

        let sess = Session::create(None, None, true).expect("create unlicensed session");
        let (lic_rc, info) = sess.license_info();
        assert_eq!(lic_rc, 3);
        assert_eq!(info.permitted, 0);
        assert_eq!(
            sess.convert_file(Path::new("a.rvt"), Path::new("out"), ExportFormat::Bwpack, true),
            Err(3)
        );
    }
}
