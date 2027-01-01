// Bimwarp Commercial SDK v1.2.3 - Swift (macOS / iOS / VisionOS XCFramework) Binding
import Foundation

public enum BimwarpExportFormat: UInt32 {
    case bwpack = 0
    case glb = 1
    case obj = 2
    case stl = 3
    case jsonManifest = 4
}

/// Polite, localized end-user license status notice (rendered cleanly instead of crashing on suspension).
public struct BimwarpLicenseNotice: Codable, Sendable {
    public let status: String
    public let permitted: Bool
    public let code: Int32
    public let title: String
    public let message: String
    public let actionLabel: String
    public let supportUrl: String
    public let supportEmail: String
    public let licenseId: String
    public let tier: String

    enum CodingKeys: String, CodingKey {
        case status, permitted, code, title, message, tier
        case actionLabel = "action_label"
        case supportUrl = "support_url"
        case supportEmail = "support_email"
        case licenseId = "license_id"
    }
}

public final class BimwarpSession {
    private var handle: OpaquePointer?
    private let licenseKeyOrPath: String?
    private let airGapped: Bool

    /// Firebase-style zero-config initializer for iOS, iPadOS, macOS, and visionOS apps.
    ///
    /// Resolves your signed `BWLIC-v2` license automatically in deterministic fallback order:
    /// 1. Explicit `explicitKeyOrPath` argument (if supplied)
    /// 2. App Bundle Resource `bimwarp.bwlic` (Xcode Copy Bundle Resources, like `GoogleService-Info.plist`)
    /// 3. `Info.plist` key `BimwarpLicenseKey`
    /// 4. `Application Support/Bimwarp/bimwarp.bwlic`
    /// 5. Environment variable `BIMWARP_LICENSE_KEY`
    ///
    /// Automatically provisions `Application Support/Bimwarp/state` for anti-rollback state.
    public static func autoInit(
        bundle: Bundle = .main,
        explicitKeyOrPath: String? = nil,
        airGapped: Bool = false
    ) throws -> BimwarpSession {
        var searched: [String] = []
        var resolved = explicitKeyOrPath?.trimmingCharacters(in: .whitespacesAndNewlines)
        if resolved?.isEmpty == true { resolved = nil }

        if resolved == nil {
            searched.append("Bundle.main/bimwarp.bwlic (Xcode Copy Bundle Resources)")
            if let path = bundle.path(forResource: "bimwarp", ofType: "bwlic") {
                resolved = path
            }
        }
        if resolved == nil {
            searched.append("Info.plist[BimwarpLicenseKey]")
            if let plistKey = bundle.object(forInfoDictionaryKey: "BimwarpLicenseKey") as? String,
               !plistKey.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                resolved = plistKey.trimmingCharacters(in: .whitespacesAndNewlines)
            }
        }
        let appSupport = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask).first?
            .appendingPathComponent("Bimwarp", isDirectory: true)
        if resolved == nil, let licUrl = appSupport?.appendingPathComponent("bimwarp.bwlic") {
            searched.append(licUrl.path)
            if FileManager.default.fileExists(atPath: licUrl.path) {
                resolved = licUrl.path
            }
        }
        if resolved == nil {
            searched.append("ENV[BIMWARP_LICENSE_KEY]")
            if let envKey = ProcessInfo.processInfo.environment["BIMWARP_LICENSE_KEY"]?.trimmingCharacters(in: .whitespacesAndNewlines),
               !envKey.isEmpty {
                resolved = envKey
            }
        }
        guard let finalLicense = resolved else {
            let msg = "Bimwarp license not found (BW_STATUS_LICENSE_REQUIRED). Drop bimwarp.bwlic into your Xcode Copy Bundle Resources. Searched: \(searched.joined(separator: " -> "))"
            throw NSError(domain: "BimwarpSDK", code: 3, userInfo: [NSLocalizedDescriptionKey: msg])
        }
        var statePath: String? = nil
        if let stateUrl = appSupport?.appendingPathComponent("state", isDirectory: true) {
            try? FileManager.default.createDirectory(at: stateUrl, withIntermediateDirectories: true)
            statePath = stateUrl.path
        }
        return try BimwarpSession(licenseKeyOrPath: finalLicense, stateDir: statePath, airGapped: airGapped)
    }

    public init(licenseKeyOrPath: String? = nil, stateDir: String? = nil, airGapped: Bool = false) throws {
        self.licenseKeyOrPath = licenseKeyOrPath
        self.airGapped = airGapped
        var cfg = BwSessionConfigV1()
        cfg.struct_size = UInt32(MemoryLayout<BwSessionConfigV1>.size)
        cfg.abi_version = BW_SDK_ABI_VERSION
        cfg.strict_air_gapped = airGapped ? 1 : 0
        var sessionPtr: OpaquePointer?
        let rc: Int32 = withOptionalCString(licenseKeyOrPath) { cKey in
            withOptionalCString(stateDir) { cState in
                cfg.license_key_or_path_utf8 = cKey
                cfg.state_dir_utf8 = cState
                return bw_session_create(&cfg, &sessionPtr)
            }
        }
        guard rc == BW_STATUS_OK, let ptr = sessionPtr else {
            throw NSError(domain: "BimwarpSDK", code: Int(rc))
        }
        self.handle = ptr
    }

    deinit {
        if let h = handle { bw_session_destroy(h) }
    }

    public static func generateOfflineRequest() -> String {
        guard let raw = bw_license_generate_request() else { return "" }
        defer { bw_string_free(raw) }
        return String(cString: raw)
    }

    /// Returns a polite localized license notice for branded UI rendering on iOS/macOS.
    public func licenseNotice(locale: String = "en") -> BimwarpLicenseNotice? {
        guard let h = handle else { return nil }
        let rawPtr: UnsafeMutablePointer<CChar>? = locale.withCString { cLoc in
            bw_session_license_notice_json(h, cLoc)
        }
        guard let ptr = rawPtr else { return nil }
        defer { bw_string_free(ptr) }
        let json = String(cString: ptr)
        return try? JSONDecoder().decode(BimwarpLicenseNotice.self, from: Data(json.utf8))
    }

    /// Checks live revocation/suspension status on app restart and applies the signed `BWSTAT-v1.*`
    /// verdict to the local AEAD revocation cache so suspended keys stay locked even offline.
    public func syncLicenseStatus(
        endpointBase: String = "https://bimwarp.com",
        locale: String = "en"
    ) async -> BimwarpLicenseNotice? {
        if airGapped { return licenseNotice(locale: locale) }
        guard let h = handle else { return nil }
        let current = licenseNotice(locale: locale)
        guard let url = URL(string: "\(endpointBase.trimmingCharacters(in: CharacterSet(charactersIn: "/")))/api/v1/sdk/license/status") else {
            return current
        }
        var req = URLRequest(url: url)
        req.httpMethod = "POST"
        req.timeoutInterval = 3.5
        req.setValue("application/json", forHTTPHeaderField: "Content-Type")
        var payload: [String: String] = ["locale": locale]
        if let lid = current?.licenseId, !lid.isEmpty {
            payload["license_id"] = lid
        } else if let key = licenseKeyOrPath {
            payload["license_key"] = key
        }
        req.httpBody = try? JSONSerialization.data(withJSONObject: payload)
        if let (data, resp) = try? await URLSession.shared.data(for: req),
           let http = resp as? HTTPURLResponse, http.statusCode == 200,
           let obj = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
           let verdict = obj["signed_verdict"] as? String,
           verdict.hasPrefix("BWSTAT-v1.") {
            _ = verdict.withCString { cVerdict in
                bw_session_apply_status_verdict(h, cVerdict)
            }
        }
        return licenseNotice(locale: locale)
    }

    public func convertFile(inputPath: String, outputPath: String, format: BimwarpExportFormat = .bwpack) throws {
        let rc = inputPath.withCString { cIn in
            outputPath.withCString { cOut in
                bw_convert_file(handle, cIn, cOut, format.rawValue)
            }
        }
        if rc != BW_STATUS_OK { throw NSError(domain: "BimwarpSDK", code: Int(rc)) }
    }
}

private func withOptionalCString<R>(_ value: String?, _ body: (UnsafePointer<CChar>?) -> R) -> R {
    if let v = value {
        return v.withCString { body($0) }
    }
    return body(nil)
}
