// Bimwarp Commercial SDK v1.2.3 - Android / JVM Kotlin JNI Binding
// Built-in Rust JNI symbols are embedded directly inside libbimwarp_sdk.so.
package com.bimwarp.sdk

import android.content.Context
import android.content.pm.PackageManager
import java.io.File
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
    /** Registers Android Context natively so Rust JNI reads packageName & noBackupFilesDir directly. */
    @JvmStatic external fun registerAndroidContext(context: Context): Int
    @JvmStatic external fun registerAndroidIdentity(
        packageName: String?,
        certSha256Hex: String?,
        noBackupDir: String?,
        assetLicenseText: String?,
    ): Int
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
    companion object {
        private const val ASSET_LICENSE_NAME = "bimwarp.bwlic"
        private const val RAW_LICENSE_NAME = "bimwarp_license"
        private const val MANIFEST_META_KEY = "com.bimwarp.LICENSE_KEY"

        /**
         * Firebase-style zero-config initializer for Android apps.
         *
         * Automatically resolves the signed `BWLIC-v2` license in deterministic fallback order:
         * 1. Explicit [explicitKeyOrPath] argument (if provided)
         * 2. `AndroidManifest.xml` `<meta-data android:name="com.bimwarp.LICENSE_KEY" .../>`
         * 3. `app/src/main/assets/bimwarp.bwlic`
         * 4. `app/src/main/res/raw/bimwarp_license`
         * 5. `context.filesDir/bimwarp.bwlic`
         *
         * Automatically persists anti-rollback & revocation cache under `context.noBackupFilesDir/bw_state`.
         * Throws an actionable [IllegalStateException] listing every searched location if missing.
         */
        @JvmStatic
        @JvmOverloads
        fun autoInit(
            context: Context,
            explicitKeyOrPath: String? = null,
            airGapped: Boolean = false,
            locale: String = "en",
        ): BimwarpSession {
            val appCtx = context.applicationContext
            // Register native Android Context identity via JNI before license verification
            try {
                BimwarpNative.registerAndroidContext(appCtx)
            } catch (_: Throwable) {
                // ignore on non-Android JVM test hosts
            }
            val searched = mutableListOf<String>()
            var resolved: String? = explicitKeyOrPath?.trim()?.takeIf { it.isNotEmpty() }

            if (resolved == null) {
                searched += "AndroidManifest.xml <meta-data name=\"$MANIFEST_META_KEY\">"
                try {
                    val appInfo = appCtx.packageManager.getApplicationInfo(
                        appCtx.packageName,
                        PackageManager.GET_META_DATA,
                    )
                    resolved = appInfo.metaData?.getString(MANIFEST_META_KEY)?.trim()?.takeIf { it.isNotEmpty() }
                } catch (_: Throwable) {
                    // ignore missing metadata
                }
            }

            if (resolved == null) {
                searched += "app/src/main/assets/$ASSET_LICENSE_NAME"
                try {
                    resolved = appCtx.assets.open(ASSET_LICENSE_NAME).bufferedReader().use { it.readText().trim() }
                        .takeIf { it.isNotEmpty() }
                } catch (_: Throwable) {
                    // asset not bundled
                }
            }

            if (resolved == null) {
                searched += "app/src/main/res/raw/$RAW_LICENSE_NAME"
                val rawId = appCtx.resources.getIdentifier(RAW_LICENSE_NAME, "raw", appCtx.packageName)
                if (rawId != 0) {
                    resolved = appCtx.resources.openRawResource(rawId).bufferedReader().use { it.readText().trim() }
                        .takeIf { it.isNotEmpty() }
                }
            }

            if (resolved == null) {
                val localFile = File(appCtx.filesDir, ASSET_LICENSE_NAME)
                searched += localFile.absolutePath
                if (localFile.isFile) {
                    resolved = localFile.absolutePath
                }
            }

            val finalLicense = resolved ?: throw IllegalStateException(
                "Bimwarp license not found (BW_STATUS_LICENSE_REQUIRED). " +
                    "Drop your signed bimwarp.bwlic into app/src/main/assets/$ASSET_LICENSE_NAME " +
                    "(similar to google-services.json). Searched: ${searched.joinToString(" -> ")}",
            )

            val stateDir = File(appCtx.noBackupFilesDir, "bw_state").apply { mkdirs() }.absolutePath
            return BimwarpSession(
                licenseKeyOrPath = finalLicense,
                stateDir = stateDir,
                airGapped = airGapped,
                locale = locale,
            )
        }
    }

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
