/**
 * Bimwarp Native SDK — React Native Zero-Copy JSI TypeScript API.
 * Direct synchronous C++ HostObject calls (`global.__BimwarpJSI`) with zero JSON bridge serialization.
 */

export interface BwProgressEvent {
  stage: number;
  progress: number;
  currentItem: number;
  totalItems: number;
  status: string;
  locale: string;
}

export interface BwZeroCopyMesh {
  geometryId: number;
  vertexCount: number;
  indexCount: number;
  /** Direct JSI ArrayBuffer view over aligned Float32 [x,y,z,...] memory. */
  positionsBuffer: ArrayBuffer;
  /** Direct JSI ArrayBuffer view over aligned Uint32 triangle indices. */
  indicesBuffer: ArrayBuffer;
}

export interface BimwarpJsiNativeApi {
  readonly abiVersion: number;
  generateOfflineRequest(): string;
  setLocale(locale: string, customJsonPath?: string, cacheDir?: string): number;
  convertFile(
    inputPath: string,
    outputPath: string,
    exportFormat: 0 | 1 | 2 | 3 | 4,
    onProgress?: (ev: BwProgressEvent) => boolean | void,
  ): number;
  streamMeshesZeroCopy(
    inputPath: string,
    onMesh: (mesh: BwZeroCopyMesh) => boolean | void,
  ): number;
  checkUpgradeEntitlement(targetBuildUnix?: number): number;
}

declare global {
  // Installed natively by `bimwarp::rn::installBimwarpJsi` on Hermes / JSI boot
  // eslint-disable-next-line no-var
  var __BimwarpJSI: BimwarpJsiNativeApi | undefined;
}

export function getBimwarpJsi(): BimwarpJsiNativeApi {
  const api = globalThis.__BimwarpJSI;
  if (!api) {
    throw new Error(
      "Bimwarp JSI module is not installed. Link BimwarpJsiModule.cpp and call installBimwarpJsi() in your React Native TurboModule initializer.",
    );
  }
  return api;
}
