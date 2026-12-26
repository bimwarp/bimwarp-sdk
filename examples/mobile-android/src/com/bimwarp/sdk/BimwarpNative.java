package com.bimwarp.sdk;

/**
 * Direct JNI binding into Bimwarp's pure-Rust `libbimwarp_sdk.so` (arm64-v8a).
 * Exposes lifecycle, offline Ed25519 licensing, multi-format conversion, full BIM element
 * parameter inspection, FTS5 search, and package stats with zero third-party JNI/JNA glue.
 */
public final class BimwarpNative {
    static {
        System.loadLibrary("bimwarp_sdk");
    }

    public static final int FORMAT_BWPACK = 0;
    public static final int FORMAT_GLB = 1;

    public static native int sdkVersion();
    public static native int sdkAbiVersion();
    public static native String generateOfflineRequest();
    public static native long sessionCreate(String licenseKeyOrPath, String stateDir, boolean airGapped);
    public static native void sessionDestroy(long handle);
    public static native int sessionLicenseStatus(long handle);
    public static native int convertFile(long handle, String inputPath, String outputPath, int format);
    public static native String pkgSearchPropsJson(String packageDir, String query, int limit);
    public static native String pkgGetElementPropsJson(String packageDir, int elementId);
    public static native String pkgGetStatsJson(String packageDir);
}
