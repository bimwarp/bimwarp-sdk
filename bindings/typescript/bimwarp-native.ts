/**
 * Bimwarp Native SDK — TypeScript / Node.js / Bun / Deno FFI Binding.
 *
 * Wraps the opaque C-ABI (`libbimwarp_sdk.{dylib,so,dll}`) with zero-copy typed-array views
 * for Node.js (`koffi` / `ffi-napi`) or Bun (`bun:ffi`), supporting:
 * 1. Air-gapped `BWREQ-v2` / `BWLIC-v2` offline license activation.
 * 2. Direct conversion to `.bwpack`+`.bwpr`, `.glb`, `.obj`, `.stl`, or `.json`.
 * 3. Custom User Output Sink Hooks (`BwOutputSinkV1`) streaming meshes/materials/properties
 *    directly into proprietary user engines or databases without intermediate files.
 * 4. High-speed mmap reading & AABB spatial querying of canonical `.bwpack` + `.bwpr` packages.
 */

export const BW_SDK_ABI_VERSION = 1 as const;

export const enum BwStatus {
  Ok = 0,
  ErrInvalidArg = 1,
  ErrUnsupportedFormat = 2,
  ErrLicenseRequired = 3,
  ErrLicenseInvalid = 4,
  ErrLicenseExpired = 5,
  ErrClockRollback = 6,
  ErrIo = 7,
  ErrParseFailed = 8,
  ErrExportFailed = 9,
  ErrHookAborted = 10,
  ErrInternal = 99,
}

export const enum BwExportFormat {
  Bwpack = 0,
  Glb = 1,
  Obj = 2,
  Stl = 3,
  JsonManifest = 4,
}

export interface BwLicenseInfo {
  valid: boolean;
  tier: 'trial' | 'startup' | 'pro' | 'enterprise' | 'unlicensed';
  orgName: string;
  hardwareId: string;
  expiresAtUnix: number;
  daysRemaining: number;
  maxCores: number;
  airGapped: boolean;
}

export interface BwConvertResult {
  elementsCount: number;
  meshesCount: number;
  trianglesCount: number;
  materialsCount: number;
  durationMs: number;
  outputBytes: number;
}

export interface BwMeshSlice {
  meshId: number;
  elementId: number;
  materialId: number;
  positions: Float32Array;
  normals: Float32Array;
  indices: Uint32Array;
  aabbMin: [number, number, number];
  aabbMax: [number, number, number];
}

export interface BwMaterialEvent {
  materialId: number;
  name: string;
  baseColorRgba: [number, number, number, number];
  metallic: number;
  roughness: number;
}

export interface BwPropertyEvent {
  elementId: number;
  category: string;
  key: string;
  value: string;
}

/**
 * Custom user sink callbacks invoked directly from the Rust conversion pipeline
 * with zero intermediate disk serialization.
 */
export interface BwCustomOutputSink {
  onModelBegin?(modelName: string, unitScaleMeters: number): boolean | void;
  onMesh?(mesh: BwMeshSlice): boolean | void;
  onMaterial?(material: BwMaterialEvent): boolean | void;
  onProperty?(prop: BwPropertyEvent): boolean | void;
  onModelEnd?(stats: BwConvertResult): void;
}

export interface BwFfiLoader {
  load(libraryPath: string): Record<string, (...args: unknown[]) => unknown>;
}

/**
 * Lightweight, zero-dependency TypeScript facade over the 15 exported `bw_*` C-ABI symbols.
 * Pass any runtime FFI adapter (`koffi`, `bun:ffi`, or `Deno.dlopen`) to execute natively.
 */
export class BimwarpNativeSdk {
  private readonly symbols: Record<string, (...args: unknown[]) => unknown>;

  constructor(libraryPath: string, loader: BwFfiLoader) {
    this.symbols = loader.load(libraryPath);
  }

  /** Returns the compiled C-ABI version (`BW_SDK_ABI_VERSION`). */
  abiVersion(): number {
    return Number(this.symbols.bw_sdk_abi_version());
  }

  /**
   * Generates an offline `BWREQ-v2.<payload>` hardware activation request token
   * suitable for air-gapped servers with zero outbound internet access.
   */
  generateOfflineRequest(orgName: string): string {
    const outPtr = this.symbols.bw_license_generate_request(orgName);
    return this.takeOwnedString(outPtr);
  }

  /** Verifies and activates an offline Ed25519-signed `BWLIC-v2` license key in-process. */
  activateLicense(licenseKey: string, stateDir?: string): BwStatus {
    return Number(
      this.symbols.bw_license_activate(licenseKey, stateDir ?? null),
    ) as BwStatus;
  }

  /** Converts a CAD/BIM file directly to `.bwpack`/`.bwpr`, `.glb`, `.obj`, `.stl`, or `.json`. */
  convertFile(
    inputPath: string,
    outputPath: string,
    format: BwExportFormat = BwExportFormat.Bwpack,
  ): BwStatus {
    return Number(
      this.symbols.bw_convert_file(inputPath, outputPath, format, null),
    ) as BwStatus;
  }

  private takeOwnedString(ptr: unknown): string {
    if (!ptr) return '';
    try {
      return String(ptr);
    } finally {
      if (this.symbols.bw_string_free) {
        this.symbols.bw_string_free(ptr);
      }
    }
  }
}
