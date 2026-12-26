// Bimwarp Commercial SDK v1.0.0 — Android / JVM Kotlin JNI Binding
// Built-in Rust JNI symbols are embedded directly inside libbimwarp_sdk.so.
package com.bimwarp.sdk

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

enum class ExportFormat(val code: Int) {
    BWPACK(0),
    GLB(1),
    OBJ(2),
    STL(3),
    JSON_MANIFEST(4),
}

/** Graceful, localized end-user license status notice (never a raw crash or error code). */
data class BimwarpLicenseNotice(
    val status: String,
    val permitted: Boolean,
    val code: Int,
    val title: String,
    val message: String,
    val actionLabel: String,
    val supportUrl: String,
    val supportEmail: String,
    val licenseId: String,
    val tier: String,
) {
    companion object {
        fun fromJson(rawJson: String): BimwarpLicenseNotice {
            return try {
                val o = JSONObject(rawJson)
                BimwarpLicenseNotice(
                    status = o.optString("status", "license_required"),
                    permitted = o.optBoolean("permitted", false),
                    code = o.optInt("code", 3),
                    title = o.optString("title", "License Verification Needed"),
                    message = o.optString(
                        "message",
                        "Please contact your application provider or hi@bimwarp.com for support.",
                    ),
                    actionLabel = o.optString("action_label", "Contact Support"),
                    supportUrl = o.optString("support_url", "https://bimwarp.com/portal?tab=support"),
                    supportEmail = o.optString("support_email", "hi@bimwarp.com"),
                    licenseId = o.optString("license_id", ""),
                    tier = o.optString("tier", "unlicensed"),
                )
            } catch (_: Throwable) {
                BimwarpLicenseNotice(
                    status = "license_required",
                    permitted = false,
                    code = 3,
                    title = "License Verification Needed",
                    message = "Please contact your application provider or hi@bimwarp.com for support.",
                    actionLabel = "Contact Support",
                    supportUrl = "https://bimwarp.com/portal?tab=support",
                    supportEmail = "hi@bimwarp.com",
                    licenseId = "",
                    tier = "unlicensed",
                )
            }
        }
    }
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
    @JvmStatic external fun sessionApplyStatusVerdict(handle: Long, verdictToken: String): Int
    @JvmStatic external fun sessionLicenseNoticeJson(handle: Long, locale: String): String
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
    @JvmStatic external fun pkgGetElementPropsJson(
        packageDir: String,
        elementId: Int,
    ): String
    @JvmStatic external fun pkgGetStatsJson(
        packageDir: String,
    ): String
}

class BimwarpSession(
    private val licenseKeyOrPath: String,
    stateDir: String? = null,
    private val airGapped: Boolean = false,
    private val locale: String = "en",
) : AutoCloseable {
    private var handle: Long = BimwarpNative.sessionCreate(licenseKeyOrPath, stateDir, airGapped)

    init {
        check(handle != 0L) { "Failed to allocate Bimwarp native session" }
    }

    /** Returns `true` when the license is cryptographically valid and not suspended/expired. */
    fun isPermitted(): Boolean = BimwarpNative.sessionLicenseStatus(handle) == 0

    /** Returns a polite, localized notice suitable for direct rendering in mobile UI overlays. */
    fun getLicenseNotice(localeOverride: String = locale): BimwarpLicenseNotice {
        return BimwarpLicenseNotice.fromJson(
            BimwarpNative.sessionLicenseNoticeJson(handle, localeOverride),
        )
    }

    /**
     * Checks live revocation/suspension status on app restart (skipped when `airGapped == true`).
     * Applies the Ed25519-signed `BWSTAT-v1.*` verdict into the native AEAD revocation cache so
     * suspended keys remain cleanly locked even on subsequent offline launches.
     */
    fun syncLicenseStatus(
        endpointBase: String = "https://bimwarp.com",
        localeOverride: String = locale,
    ): BimwarpLicenseNotice {
        if (airGapped) return getLicenseNotice(localeOverride)
        try {
            val notice = getLicenseNotice(localeOverride)
            val body = JSONObject().apply {
                if (notice.licenseId.isNotEmpty()) put("license_id", notice.licenseId)
                else put("license_key", licenseKeyOrPath)
                put("locale", localeOverride)
            }.toString()
            val conn = (URL("${endpointBase.trimEnd('/')}/api/v1/sdk/license/status")
                .openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 3500
                readTimeout = 3500
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode == 200) {
                val resp = conn.inputStream.bufferedReader().use { it.readText() }
                val signedVerdict = JSONObject(resp).optString("signed_verdict", "")
                if (signedVerdict.startsWith("BWSTAT-v1.")) {
                    BimwarpNative.sessionApplyStatusVerdict(handle, signedVerdict)
                }
            }
            conn.disconnect()
        } catch (_: Throwable) {
            // Silent offline fallback: local AEAD revocation cache continues protecting the app.
        }
        return getLicenseNotice(localeOverride)
    }

    fun convert(inputPath: String, outputPath: String, format: ExportFormat = ExportFormat.BWPACK) {
        val rc = BimwarpNative.convertFile(handle, inputPath, outputPath, format.code)
        check(rc == 0) { "Bimwarp convertFile failed with status=$rc" }
    }

    fun searchPropertiesJson(packageDir: String, query: String, limit: Int = 50): String {
        return BimwarpNative.pkgSearchPropsJson(packageDir, query, limit)
    }

    fun getElementPropertiesJson(packageDir: String, elementId: Int): String {
        return BimwarpNative.pkgGetElementPropsJson(packageDir, elementId)
    }

    fun getPackageStatsJson(packageDir: String): String {
        return BimwarpNative.pkgGetStatsJson(packageDir)
    }

    override fun close() {
        if (handle != 0L) {
            BimwarpNative.sessionDestroy(handle)
            handle = 0L
        }
    }
}
