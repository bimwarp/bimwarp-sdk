// Bimwarp Commercial SDK v1.0.0 — Android / JVM Kotlin JNI Binding
// Drop-in Gradle dependency: implementation("com.bimwarp:bimwarp-sdk:1.0.0")
// Built-in Rust JNI symbols are embedded directly inside libbimwarp_sdk.so.
package com.bimwarp.sdk

enum class ExportFormat(val code: Int) {
    BWPACK(0),
    GLB(1),
    OBJ(2),
    STL(3),
    JSON_MANIFEST(4),
}

object BimwarpNative {
    init {
        System.loadLibrary("bimwarp_sdk")
    }

    @JvmStatic external fun sdkVersion(): Int
    @JvmStatic external fun sdkAbiVersion(): Int
    @JvmStatic external fun generateOfflineRequest(): String
    @JvmStatic external fun sessionCreate(
        licenseKeyOrPath: String?,
        stateDir: String?,
        airGapped: Boolean,
    ): Long
    @JvmStatic external fun sessionDestroy(handle: Long)
    @JvmStatic external fun sessionLicenseStatus(handle: Long): Int
    @JvmStatic external fun convertFile(
        handle: Long,
        inputPath: String,
        outputPath: String,
        format: Int,
    ): Int
    @JvmStatic external fun pkgSearchPropsJson(
        packageDir: String,
        query: String,
        limit: Int,
    ): String
}

class BimwarpSession(
    licenseKeyOrPath: String,
    stateDir: String? = null,
    airGapped: Boolean = true,
) : AutoCloseable {
    private var handle: Long = BimwarpNative.sessionCreate(licenseKeyOrPath, stateDir, airGapped)

    init {
        check(handle != 0L) { "Failed to allocate Bimwarp native session" }
        val rc = BimwarpNative.sessionLicenseStatus(handle)
        if (rc != 0) {
            close()
            error("Bimwarp BWLIC-v2 license rejected (status=$rc). Activate at https://bimwarp.com/portal")
        }
    }

    fun convert(inputPath: String, outputPath: String, format: ExportFormat = ExportFormat.BWPACK) {
        val rc = BimwarpNative.convertFile(handle, inputPath, outputPath, format.code)
        check(rc == 0) { "Bimwarp convertFile failed with status=$rc" }
    }

    fun searchPropertiesJson(packageDir: String, query: String, limit: Int = 50): String {
        return BimwarpNative.pkgSearchPropsJson(packageDir, query, limit)
    }

    override fun close() {
        if (handle != 0L) {
            BimwarpNative.sessionDestroy(handle)
            handle = 0L
        }
    }
}
