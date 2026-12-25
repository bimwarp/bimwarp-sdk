/// Bimwarp Commercial SDK v1.0.0 — Flutter Zero-Copy Dart FFI Plugin.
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

  /// Zero-copy Dart view over native C-ABI vertex pointers (`O(1)`, zero allocation).
  static Float32List wrapVerticesZeroCopy(Pointer<Float> ptr, int floatCount) {
    return ptr.asTypedList(floatCount);
  }
}
