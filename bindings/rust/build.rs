fn main() {
    if let Ok(dir) = std::env::var("BIMWARP_SDK_LIB_DIR") {
        println!("cargo:rustc-link-search=native={dir}");
        #[cfg(any(target_os = "macos", target_os = "linux"))]
        println!("cargo:rustc-link-arg=-Wl,-rpath,{dir}");
    }
    println!("cargo:rustc-link-lib=dylib=bimwarp_sdk");
    println!("cargo:rerun-if-env-changed=BIMWARP_SDK_LIB_DIR");
}
