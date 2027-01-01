/// Bimwarp Commercial SDK v1.2.3 - Flutter Zero-Copy Dart FFI Plugin.
///
/// Calls `libbimwarp_sdk` directly via `dart:ffi` across Android, iOS, macOS,
/// Windows, and Linux with zero MethodChannel JSON serialization overhead.
library bimwarp_flutter;

import 'dart:ffi';
import 'dart:io';
import 'dart:typed_data';
import 'package:ffi/ffi.dart';

const int bwSdkAbiVersion = 1;
const int bwExportFormatBwpack = 0;
const int bwExportFormatGlb = 1;
const int bwExportFormatObj = 2;
const int bwExportFormatStl = 3;
const int bwExportFormatJsonManifest = 4;
const int bwExportFormatPdf = 5;
const int bwConvertFlagAllViews = 0x00000001;

final class BwSessionConfigV1 extends Struct {
  @Uint32()
  external int structSize;

  @Uint32()
  external int abiVersion;

  @Uint32()
  external int maxThreads;

  @Uint32()
  external int strictAirGapped;

  external Pointer<Utf8> stateDirUtf8;
  external Pointer<Utf8> licenseKeyOrPathUtf8;

  @Array(4)
  external Array<Uint64> reserved;
}

final class BwLicenseInfoV1 extends Struct {
  @Uint32()
  external int structSize;
  @Uint32()
  external int abiVersion;
  @Uint32()
  external int permitted;
  @Uint32()
  external int airGapped;
  @Int64()
  external int daysRemaining;
  @Int64()
  external int expiresAtUnix;
  @Uint64()
  external int allowedFormatsMask;
  @Uint32()
  external int maxMajorVersion;
  @Uint32()
  external int seats;
}

DynamicLibrary _openBimwarpLibrary() {
  if (Platform.isIOS) {
    return DynamicLibrary.process();
  }
  if (Platform.isMacOS) {
    return DynamicLibrary.open('libbimwarp_sdk.dylib');
  }
  if (Platform.isWindows) {
    return DynamicLibrary.open('bimwarp_sdk.dll');
  }
  return DynamicLibrary.open('libbimwarp_sdk.so');
}

class BimwarpFlutterSdk {
  final DynamicLibrary _lib;

  late final int Function() _sdkVersion =
      _lib.lookupFunction<Uint32 Function(), int Function()>('bw_sdk_version');
  late final int Function() _sdkAbiVersion =
      _lib.lookupFunction<Uint32 Function(), int Function()>('bw_sdk_abi_version');
  late final Pointer<Utf8> Function() _genRequest =
      _lib.lookupFunction<Pointer<Utf8> Function(), Pointer<Utf8> Function()>(
          'bw_license_generate_request');
  late final void Function(Pointer<Utf8>) _stringFree =
      _lib.lookupFunction<Void Function(Pointer<Utf8>), void Function(Pointer<Utf8>)>(
          'bw_string_free');
  late final int Function(Pointer<BwSessionConfigV1>, Pointer<Pointer<Void>>) _sessionCreate =
      _lib.lookupFunction<
          Int32 Function(Pointer<BwSessionConfigV1>, Pointer<Pointer<Void>>),
          int Function(Pointer<BwSessionConfigV1>, Pointer<Pointer<Void>>)>('bw_session_create');
  late final void Function(Pointer<Void>) _sessionDestroy =
      _lib.lookupFunction<Void Function(Pointer<Void>), void Function(Pointer<Void>)>(
          'bw_session_destroy');
  late final int Function(Pointer<Void>, Pointer<BwLicenseInfoV1>) _licenseInfo =
      _lib.lookupFunction<
          Int32 Function(Pointer<Void>, Pointer<BwLicenseInfoV1>),
          int Function(Pointer<Void>, Pointer<BwLicenseInfoV1>)>('bw_session_license_info');
  late final int Function(Pointer<Void>, Pointer<Utf8>, Pointer<Utf8>, int) _convertFile =
      _lib.lookupFunction<
          Int32 Function(Pointer<Void>, Pointer<Utf8>, Pointer<Utf8>, Uint32),
          int Function(Pointer<Void>, Pointer<Utf8>, Pointer<Utf8>, int)>('bw_convert_file');
  late final int Function(Pointer<Utf8>, Pointer<Pointer<Void>>) _pkgOpen =
      _lib.lookupFunction<
          Int32 Function(Pointer<Utf8>, Pointer<Pointer<Void>>),
          int Function(Pointer<Utf8>, Pointer<Pointer<Void>>)>('bw_pkg_open');
  late final void Function(Pointer<Void>) _pkgClose =
      _lib.lookupFunction<Void Function(Pointer<Void>), void Function(Pointer<Void>)>(
          'bw_pkg_close');
  late final Pointer<Utf8> Function(Pointer<Void>, Pointer<Utf8>, int) _pkgSearchProps =
      _lib.lookupFunction<
          Pointer<Utf8> Function(Pointer<Void>, Pointer<Utf8>, Uint32),
          Pointer<Utf8> Function(Pointer<Void>, Pointer<Utf8>, int)>('bw_pkg_search_props_json');
  late final Pointer<Utf8> Function(Pointer<Void>, int) _pkgElementProps =
      _lib.lookupFunction<
          Pointer<Utf8> Function(Pointer<Void>, Uint32),
          Pointer<Utf8> Function(Pointer<Void>, int)>('bw_pkg_get_element_props_json');

  BimwarpFlutterSdk({DynamicLibrary? library}) : _lib = library ?? _openBimwarpLibrary();

  int get sdkVersionPacked => _sdkVersion();
  int get abiVersion => _sdkAbiVersion();

  /// Generates an offline `BWREQ-v2.*` hardware token for air-gapped activation.
  String generateOfflineRequest() {
    final ptr = _genRequest();
    try {
      return ptr.toDartString();
    } finally {
      _stringFree(ptr);
    }
  }

  /// Firebase-style zero-config session creation across iOS, Android, macOS, Windows, and Linux.
  ///
  /// Resolves your `BWLIC-v2` license automatically in deterministic fallback order:
  /// 1. Explicit [licenseKeyOrPath] (raw `BWLIC-v2.*` token or file path)
  /// 2. [bundledAssetText] loaded from `rootBundle.loadString('assets/bimwarp.bwlic')`
  /// 3. Environment variables `BIMWARP_LICENSE_KEY` / `BIMWARP_LICENSE_PATH`
  /// 4. `./bimwarp.bwlic` (current working directory on Windows/macOS/Linux)
  /// 5. Standard OS config directory (`~/.config/bimwarp/bimwarp.bwlic` or `%ProgramData%\Bimwarp\bimwarp.bwlic`)
  ///
  /// Note: For Flutter Web builds (`kIsWeb`), use `@bimwarp/engine` / `bimwarp-cdn.js` with
  /// an origin-locked `BWEMB-v1` embed token instead of native `dart:ffi`.
  Pointer<Void> autoInitSession({
    String? licenseKeyOrPath,
    String? bundledAssetText,
    String? stateDir,
    bool airGapped = true,
  }) {
    final searched = <String>[];
    String? resolved = licenseKeyOrPath?.trim();
    if (resolved != null && resolved.isEmpty) resolved = null;

    if (resolved == null) {
      searched.add("Flutter asset 'assets/bimwarp.bwlic' (pass via bundledAssetText)");
      final asset = bundledAssetText?.trim();
      if (asset != null && asset.isNotEmpty) resolved = asset;
    }
    if (resolved == null) {
      searched.add('ENV[BIMWARP_LICENSE_KEY / BIMWARP_LICENSE_PATH]');
      final envKey = Platform.environment['BIMWARP_LICENSE_KEY']?.trim();
      final envPath = Platform.environment['BIMWARP_LICENSE_PATH']?.trim();
      if (envKey != null && envKey.isNotEmpty) {
        resolved = envKey;
      } else if (envPath != null && envPath.isNotEmpty && File(envPath).existsSync()) {
        resolved = envPath;
      }
    }
    if (resolved == null) {
      final cwdFile = File('bimwarp.bwlic');
      searched.add(cwdFile.path);
      if (cwdFile.existsSync()) resolved = cwdFile.path;
    }
    if (resolved == null) {
      final osDefault = Platform.isWindows
          ? '${Platform.environment['ProgramData'] ?? r'C:\ProgramData'}\\Bimwarp\\bimwarp.bwlic'
          : '${Platform.environment['XDG_CONFIG_HOME'] ?? '${Platform.environment['HOME'] ?? ''}/.config'}/bimwarp/bimwarp.bwlic';
      searched.add(osDefault);
      if (File(osDefault).existsSync()) resolved = osDefault;
    }
    if (resolved == null) {
      throw StateError(
        'Bimwarp license not found (BW_STATUS_LICENSE_REQUIRED). '
        'Add assets/bimwarp.bwlic to pubspec.yaml (like Firebase config) or set BIMWARP_LICENSE_KEY. '
        'Searched: ${searched.join(' -> ')}',
      );
    }
    return createSession(
      licenseKeyOrPath: resolved,
      stateDir: stateDir,
      airGapped: airGapped,
    );
  }

  /// Creates a licensed session verified locally via Ed25519 `BWLIC-v2`.
  Pointer<Void> createSession({
    required String licenseKeyOrPath,
    String? stateDir,
    bool airGapped = true,
  }) {
    final cfg = calloc<BwSessionConfigV1>();
    final outSess = calloc<Pointer<Void>>();
    final licPtr = licenseKeyOrPath.toNativeUtf8();
    final statePtr = stateDir != null ? stateDir.toNativeUtf8() : nullptr;
    final info = calloc<BwLicenseInfoV1>();
    try {
      cfg.ref
        ..structSize = sizeOf<BwSessionConfigV1>()
        ..abiVersion = bwSdkAbiVersion
        ..maxThreads = 0
        ..strictAirGapped = airGapped ? 1 : 0
        ..stateDirUtf8 = statePtr
        ..licenseKeyOrPathUtf8 = licPtr;
      final rc = _sessionCreate(cfg, outSess);
      if (rc != 0 || outSess.value == nullptr) {
        throw StateError('bw_session_create failed with code $rc');
      }
      final licRc = _licenseInfo(outSess.value, info);
      if (licRc != 0 || info.ref.permitted == 0) {
        _sessionDestroy(outSess.value);
        throw StateError('Bimwarp BWLIC-v2 license rejected (code=$licRc)');
      }
      return outSess.value;
    } finally {
      calloc.free(licPtr);
      if (statePtr != nullptr) calloc.free(statePtr);
      calloc.free(cfg);
      calloc.free(outSess);
      calloc.free(info);
    }
  }

  void destroySession(Pointer<Void> session) => _sessionDestroy(session);

  int convertFile(
    Pointer<Void> session,
    String inputPath,
    String outputPath, {
    int format = bwExportFormatBwpack,
  }) {
    final inPtr = inputPath.toNativeUtf8();
    final outPtr = outputPath.toNativeUtf8();
    try {
      return _convertFile(session, inPtr, outPtr, format);
    } finally {
      calloc.free(inPtr);
      calloc.free(outPtr);
    }
  }

  /// Opens a converted `.bwpack` + `.bwpr` directory via zero-copy mmap.
  BimwarpPackageReader openPackage(String packageDir) {
    final dirPtr = packageDir.toNativeUtf8();
    final outReader = calloc<Pointer<Void>>();
    try {
      final rc = _pkgOpen(dirPtr, outReader);
      if (rc != 0 || outReader.value == nullptr) {
        throw StateError('bw_pkg_open failed with code $rc');
      }
      return BimwarpPackageReader._(this, outReader.value);
    } finally {
      calloc.free(dirPtr);
      calloc.free(outReader);
    }
  }

  /// Zero-copy Dart view over native C-ABI vertex pointers (`O(1)`, zero allocation).
  static Float32List wrapVerticesZeroCopy(Pointer<Float> ptr, int floatCount) {
    return ptr.asTypedList(floatCount);
  }
}

/// Memory-mapped `.bwpack` + `.bwpr` reader handle returned by [BimwarpFlutterSdk.openPackage].
class BimwarpPackageReader {
  final BimwarpFlutterSdk _sdk;
  Pointer<Void> _handle;

  BimwarpPackageReader._(this._sdk, this._handle);

  /// Full-text search across BIM element properties using SQLite FTS5 (`bw_pkg_search_props_json`).
  String searchPropsJson(String query, {int limit = 50}) {
    final qPtr = query.toNativeUtf8();
    try {
      final res = _sdk._pkgSearchProps(_handle, qPtr, limit);
      if (res == nullptr) return '[]';
      try {
        return res.toDartString();
      } finally {
        _sdk._stringFree(res);
      }
    } finally {
      calloc.free(qPtr);
    }
  }

  /// Fetches all property groups for a single BIM element ID as JSON (`bw_pkg_get_element_props_json`).
  String getElementPropsJson(int elementId) {
    final res = _sdk._pkgElementProps(_handle, elementId);
    if (res == nullptr) return '{}';
    try {
      return res.toDartString();
    } finally {
      _sdk._stringFree(res);
    }
  }

  /// Releases the underlying native `BwPackageReader` mmap handle (`bw_pkg_close`).
  void close() {
    if (_handle != nullptr) {
      _sdk._pkgClose(_handle);
      _handle = nullptr;
    }
  }
}
