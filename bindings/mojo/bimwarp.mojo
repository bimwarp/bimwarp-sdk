# Bimwarp Commercial SDK v1.2.3 - Mojo (Modular) Native C-ABI Binding
from sys.ffi import DLHandle, c_char
from memory import UnsafePointer

alias BW_SDK_ABI_VERSION: UInt32 = 1
alias BW_EXPORT_FORMAT_BWPACK: UInt32 = 0
alias BW_EXPORT_FORMAT_GLB: UInt32 = 1
alias BW_EXPORT_FORMAT_PDF: UInt32 = 5
alias BW_CONVERT_FLAG_ALL_VIEWS: UInt32 = 1


struct BimwarpSdk:
    """Zero-overhead Mojo FFI wrapper over `libbimwarp_sdk` for AI/GPU CAD pipelines."""
    var lib: DLHandle

    fn __init__(out self, lib_path: String = "libbimwarp_sdk.so") raises:
        self.lib = DLHandle(lib_path)

    fn abi_version(self) -> UInt32:
        var f = self.lib.get_function[fn () -> UInt32]("bw_sdk_abi_version")
        return f()

    fn version(self) -> UInt32:
        var f = self.lib.get_function[fn () -> UInt32]("bw_sdk_version")
        return f()

    fn build_number(self) -> UInt32:
        var f = self.lib.get_function[fn () -> UInt32]("bw_sdk_build_number")
        return f()

    fn create_unlicensed_session(self) -> UnsafePointer[NoneType]:
        var f = self.lib.get_function[
            fn (UnsafePointer[NoneType], UnsafePointer[UnsafePointer[NoneType]]) -> Int32
        ]("bw_session_create")
        var out = UnsafePointer[NoneType]()
        _ = f(UnsafePointer[NoneType](), UnsafePointer.address_of(out))
        return out

    fn destroy_session(self, sess: UnsafePointer[NoneType]):
        var f = self.lib.get_function[fn (UnsafePointer[NoneType]) -> None]("bw_session_destroy")
        f(sess)

    fn convert_file_ex(
        self,
        sess: UnsafePointer[NoneType],
        input_path: String,
        output_path: String,
        export_format: UInt32 = BW_EXPORT_FORMAT_BWPACK,
        all_views: Bool = False,
    ) -> Int32:
        var f = self.lib.get_function[
            fn (
                UnsafePointer[NoneType],
                UnsafePointer[c_char],
                UnsafePointer[c_char],
                UInt32,
                UInt32,
                UnsafePointer[NoneType],
                UnsafePointer[NoneType],
            ) -> Int32
        ]("bw_convert_file_ex")
        var flags: UInt32 = BW_CONVERT_FLAG_ALL_VIEWS if all_views else 0
        var in_c = input_path
        var out_c = output_path
        return f(
            sess,
            in_c.unsafe_cstr_ptr(),
            out_c.unsafe_cstr_ptr(),
            export_format,
            flags,
            UnsafePointer[NoneType](),
            UnsafePointer[NoneType](),
        )
