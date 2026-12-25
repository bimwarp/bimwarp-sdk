// Bimwarp Commercial SDK — Swift (macOS / iOS XCFramework) Binding (`sdk/bindings/swift/BimwarpSDK.swift`)
import Foundation

public enum BimwarpExportFormat: UInt32 {
    case bwpack = 0
    case glb = 1
    case obj = 2
    case stl = 3
    case jsonManifest = 4
}

public final class BimwarpSession {
    private var handle: OpaquePointer?

    public init(licenseKeyOrPath: String? = nil, airGapped: Bool = false) throws {
        var cfg = BwSessionConfigV1()
        cfg.struct_size = UInt32(MemoryLayout<BwSessionConfigV1>.size)
        cfg.abi_version = BW_SDK_ABI_VERSION
        cfg.strict_air_gapped = airGapped ? 1 : 0
        var sessionPtr: OpaquePointer?
        let rc: Int32 = if let key = licenseKeyOrPath {
            key.withCString { cKey in
                cfg.license_key_or_path_utf8 = cKey
                return bw_session_create(&cfg, &sessionPtr)
            }
        } else {
            bw_session_create(&cfg, &sessionPtr)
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

    public func convertFile(inputPath: String, outputPath: String, format: BimwarpExportFormat = .bwpack) throws {
        let rc = inputPath.withCString { cIn in
            outputPath.withCString { cOut in
                bw_convert_file(handle, cIn, cOut, format.rawValue)
            }
        }
        if rc != BW_STATUS_OK { throw NSError(domain: "BimwarpSDK", code: Int(rc)) }
    }
}
