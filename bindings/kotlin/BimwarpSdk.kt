// Bimwarp Commercial SDK — Kotlin / Android / JVM Binding (`sdk/bindings/kotlin/BimwarpSdk.kt`)
package com.bimwarp.sdk

enum class ExportFormat(val code: Int) {
    BWPACK(0), GLB(1), OBJ(2), STL(3), JSON_MANIFEST(4)
}

interface BimwarpOutputSink {
    fun onGeometryChunk(geometryId: Int, positions: FloatArray, indices: IntArray)
    fun onElementProperties(elementId: Int, name: String, groupsJson: String)
}

object BimwarpNative {
    init { System.loadLibrary("bimwarp_sdk") }
    external fun sdkVersion(): Int
    external fun generateOfflineRequest(): String
    external fun sessionCreate(licenseKeyOrPath: String?, airGapped: Boolean): Long
    external fun sessionDestroy(handle: Long)
    external fun convertFile(handle: Long, inputPath: String, outputPath: String, format: Int): Int
    external fun pkgSearchPropsJson(packageDir: String, query: String, limit: Int): String
}

class BimwarpSession(licenseKeyOrPath: String? = null, airGapped: Boolean = false) : AutoCloseable {
    private var handle: Long = BimwarpNative.sessionCreate(licenseKeyOrPath, airGapped)

    fun convert(inputPath: String, outputPath: String, format: ExportFormat = ExportFormat.BWPACK) {
        val rc = BimwarpNative.convertFile(handle, inputPath, outputPath, format.code)
        check(rc == 0) { "Bimwarp convertFile failed with status $rc" }
    }

    override fun close() {
        if (handle != 0L) {
            BimwarpNative.sessionDestroy(handle)
            handle = 0L
        }
    }
}
