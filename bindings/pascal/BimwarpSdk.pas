unit BimwarpSdk;

{
  Bimwarp Commercial Multi-Platform Native SDK — Delphi & Free Pascal Binding (C-ABI v1).
  Compatible with Embarcadero Delphi (Win32/Win64/macOS/Linux) and Free Pascal (FPC/Lazarus).

  Uses explicit 8-byte record alignment and `cdecl` calling conventions matching `bimwarp.h`.
  Supports air-gapped Ed25519 `BWLIC-v2` activation, zero-copy custom Output Sink Hooks,
  O(1) localized progress callbacks with BLAKE3 `.bwdict` caching, and `.bwpack`/`.bwpr` mmap API.
}

{$IFDEF FPC}
  {$MODE DELPHI}
{$ENDIF}
{$ALIGN 8}
{$MINENUMSIZE 4}

interface

const
  {$IFDEF MSWINDOWS}
  BIMWARP_LIB = 'bimwarp_sdk.dll';
  {$ELSE}
    {$IFDEF DARWIN}
    BIMWARP_LIB = 'libbimwarp_sdk.dylib';
    {$ELSE}
    BIMWARP_LIB = 'libbimwarp_sdk.so';
    {$ENDIF}
  {$ENDIF}

  BW_SDK_ABI_VERSION                = 1;
  BW_EXPORT_FORMAT_BWPACK           = 0;
  BW_EXPORT_FORMAT_GLB              = 1;
  BW_EXPORT_FORMAT_OBJ              = 2;
  BW_EXPORT_FORMAT_STL              = 3;
  BW_EXPORT_FORMAT_JSON_MANIFEST    = 4;

  BW_STATUS_OK                      = 0;
  BW_STATUS_INVALID_ARG             = 1;
  BW_STATUS_ABI_MISMATCH            = 2;
  BW_STATUS_LICENSE_REQUIRED        = 3;
  BW_STATUS_LICENSE_EXPIRED         = 4;
  BW_STATUS_LICENSE_HARDWARE_MISMATCH = 5;
  BW_STATUS_LICENSE_CLOCK_TAMPER    = 6;
  BW_STATUS_CALLBACK_ABORTED        = 10;
  BW_STATUS_UPGRADE_NOT_ENTITLED    = 11;

type
  PBwSession = Pointer;
  PPBwSession = ^PBwSession;
  PBwPackageReader = Pointer;
  PPBwPackageReader = ^PBwPackageReader;

  TBwAabb3 = record
    Min: array[0..2] of Double;
    Max: array[0..2] of Double;
  end;
  PBwAabb3 = ^TBwAabb3;

  TBwSessionConfigV1 = record
    StructSize: Cardinal;
    AbiVersion: Cardinal;
    MaxThreads: Cardinal;
    StrictAirGapped: Cardinal;
    StateDirUtf8: PAnsiChar;
    LicenseKeyOrPathUtf8: PAnsiChar;
    Reserved: array[0..3] of UInt64;
  end;
  PBwSessionConfigV1 = ^TBwSessionConfigV1;

  TBwProgressEventV1 = record
    StructSize: Cardinal;
    AbiVersion: Cardinal;
    Stage: Cardinal;
    Progress0To1: Single;
    CurrentItem: UInt64;
    TotalItems: UInt64;
    StatusUtf8: PAnsiChar;
    LocaleUtf8: PAnsiChar;
  end;
  PBwProgressEventV1 = ^TBwProgressEventV1;

  TBwProgressCallback = function(UserData: Pointer; const Event: PBwProgressEventV1): Integer; cdecl;

  TBwLicenseInfoV1 = record
    StructSize: Cardinal;
    AbiVersion: Cardinal;
    Permitted: Cardinal;
    AirGapped: Cardinal;
    DaysRemaining: Int64;
    ExpiresAtUnix: Int64;
    AllowedFormatsMask: UInt64;
    MaxMajorVersion: Cardinal;
    Seats: Cardinal;
  end;
  PBwLicenseInfoV1 = ^TBwLicenseInfoV1;

function bw_sdk_version: Cardinal; cdecl; external BIMWARP_LIB;
function bw_sdk_abi_version: Cardinal; cdecl; external BIMWARP_LIB;
function bw_sdk_build_timestamp: Int64; cdecl; external BIMWARP_LIB;
procedure bw_string_free(Ptr: PAnsiChar); cdecl; external BIMWARP_LIB;

function bw_license_generate_request: PAnsiChar; cdecl; external BIMWARP_LIB;
function bw_license_check_upgrade(Session: PBwSession; TargetBuildUnix: Int64): Integer; cdecl; external BIMWARP_LIB;

function bw_session_create(const Config: PBwSessionConfigV1; OutSession: PPBwSession): Integer; cdecl; external BIMWARP_LIB;
procedure bw_session_destroy(Session: PBwSession); cdecl; external BIMWARP_LIB;
function bw_session_license_info(Session: PBwSession; OutInfo: PBwLicenseInfoV1): Integer; cdecl; external BIMWARP_LIB;
function bw_session_set_locale(
  Session: PBwSession;
  LocaleUtf8: PAnsiChar;
  CustomJsonPathUtf8: PAnsiChar;
  CacheDirUtf8: PAnsiChar
): Integer; cdecl; external BIMWARP_LIB;

function bw_convert_file(
  Session: PBwSession;
  InputPathUtf8: PAnsiChar;
  OutputPathUtf8: PAnsiChar;
  ExportFormat: Cardinal
): Integer; cdecl; external BIMWARP_LIB;

function bw_convert_file_with_progress(
  Session: PBwSession;
  InputPathUtf8: PAnsiChar;
  OutputPathUtf8: PAnsiChar;
  ExportFormat: Cardinal;
  ProgressCb: TBwProgressCallback;
  UserData: Pointer
): Integer; cdecl; external BIMWARP_LIB;

function bw_pkg_open(PackageDirUtf8: PAnsiChar; OutReader: PPBwPackageReader): Integer; cdecl; external BIMWARP_LIB;
procedure bw_pkg_close(Reader: PBwPackageReader); cdecl; external BIMWARP_LIB;
function bw_pkg_search_props_json(Reader: PBwPackageReader; QueryUtf8: PAnsiChar; Limit: Cardinal): PAnsiChar; cdecl; external BIMWARP_LIB;

implementation

end.
