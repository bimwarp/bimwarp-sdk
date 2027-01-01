// Bimwarp Commercial SDK v1.2.3 - Complete Unity NativePlugin C# P/Invoke & Managed Wrapper
using System;
using System.Collections.Generic;
using System.IO;
using System.Runtime.InteropServices;
#if UNITY_5_3_OR_NEWER
using UnityEngine;
#endif

namespace Bimwarp.Unity
{
    public static class BimwarpNativePlugin
    {
#if UNITY_IOS && !UNITY_EDITOR
        private const string LibName = "__Internal";
#else
        private const string LibName = "bimwarp_sdk";
#endif
        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern uint bw_sdk_version();

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern uint bw_sdk_build_number();

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern uint bw_sdk_abi_version();

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern long bw_sdk_build_timestamp();

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern void bw_string_free(IntPtr ptr);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern IntPtr bw_license_generate_request();

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_license_check_upgrade(IntPtr session, long targetBuildUnix);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_session_create(ref BwSessionConfigV1 cfg, out IntPtr session);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_session_create(IntPtr nullCfg, out IntPtr session);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern void bw_session_destroy(IntPtr session);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_session_license_info(IntPtr session, out BwLicenseInfoV1 info);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_session_apply_status_verdict(
            IntPtr session,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string verdictUtf8);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern IntPtr bw_session_license_notice_json(
            IntPtr session,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string localeUtf8);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_session_set_locale(
            IntPtr session,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string localeUtf8,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string customJsonPathUtf8,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string cacheDirUtf8);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_convert_file(
            IntPtr session,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string inputPath,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string outputPath,
            uint exportFormat);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_convert_file_ex(
            IntPtr session,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string inputPath,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string outputPath,
            uint exportFormat,
            uint convertFlags,
            IntPtr progressCb,
            IntPtr userData);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_convert_with_sink(
            IntPtr session,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string inputPath,
            ref BwOutputSinkV1 sink);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_pkg_open(
            [MarshalAs(UnmanagedType.LPUTF8Str)] string packageDirUtf8,
            out IntPtr outReader);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern void bw_pkg_close(IntPtr reader);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_pkg_get_stats(IntPtr reader, out BwPackageStatsV1 outStats);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_pkg_query_aabb(
            IntPtr reader,
            ref BwAabb3 queryBox,
            [Out] uint[] outElementIds,
            uint maxOut,
            out uint outWritten);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern IntPtr bw_pkg_get_element_props_json(IntPtr reader, uint elementId);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern IntPtr bw_pkg_search_props_json(
            IntPtr reader,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string queryUtf8,
            uint limit);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_clash_files_json(
            IntPtr session,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string fileA,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string fileB,
            double toleranceMm,
            uint groupingMode,
            out IntPtr outJsonPtr);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_diff_files_json(
            IntPtr session,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string baseFile,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string targetFile,
            out IntPtr outJsonPtr);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_export_boq_file(
            IntPtr session,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string inputPath,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string outputPath,
            uint formatCode);

        internal static string TakeOwnedUtf8String(IntPtr ptr)
        {
            if (ptr == IntPtr.Zero) return null;
            try { return Marshal.PtrToStringUTF8(ptr); }
            finally { bw_string_free(ptr); }
        }
    }

    public sealed class BimwarpUnitySession : IDisposable
    {
        private IntPtr _handle;
        public BwLicenseInfoV1 LicenseInfo { get; private set; }
        public IntPtr Handle => _handle;

        /// <summary>
        /// Firebase-style zero-config initializer supporting Unity multi-target builds:
        /// Windows, macOS, Linux, iOS, Android (APK/AAB via Resources), and Editor.
        ///
        /// Fallback resolution order:
        /// 1. Explicit key or path argument
        /// 2. Unity Resources (`Assets/Resources/bimwarp_license.txt`, works across Android/iOS/Desktop/Linux)
        /// 3. Unity StreamingAssets (`Assets/StreamingAssets/bimwarp.bwlic`, direct disk on Desktop/Linux/iOS)
        /// 4. Persistent data path (`Application.persistentDataPath/bimwarp.bwlic`)
        /// 5. Environment variables (`BIMWARP_LICENSE_KEY` / `BIMWARP_LICENSE_PATH`)
        ///
        /// Note: For Unity WebGL builds (`UNITY_WEBGL`), use `bimwarp-cdn.js` via `jslib` with
        /// an origin-locked `BWEMB-v1` embed token because WebGL runs in browser WebAssembly sandbox.
        /// </summary>
        public static BimwarpUnitySession AutoInit(string explicitKeyOrPath = null, bool airGapped = true)
        {
#if UNITY_WEBGL && !UNITY_EDITOR
            throw new PlatformNotSupportedException(
                "Unity WebGL runs inside the browser sandbox without native P/Invoke. " +
                "Load bimwarp-cdn.js via your WebGL jslib bridge with a backend-minted BWEMB-v1 embed token.");
#else
            var searched = new List<string>();
            string resolved = string.IsNullOrWhiteSpace(explicitKeyOrPath) ? null : explicitKeyOrPath.Trim();

#if UNITY_5_3_OR_NEWER
            if (resolved == null)
            {
                searched.Add("Assets/Resources/bimwarp_license.txt (Resources.Load)");
                var textAsset = Resources.Load<TextAsset>("bimwarp_license");
                if (textAsset != null && !string.IsNullOrWhiteSpace(textAsset.text))
                    resolved = textAsset.text.Trim();
            }
            if (resolved == null && !Application.streamingAssetsPath.Contains("://"))
            {
                var saPath = Path.Combine(Application.streamingAssetsPath, "bimwarp.bwlic");
                searched.Add(saPath);
                if (File.Exists(saPath)) resolved = saPath;
            }
            if (resolved == null)
            {
                var pdPath = Path.Combine(Application.persistentDataPath, "bimwarp.bwlic");
                searched.Add(pdPath);
                if (File.Exists(pdPath)) resolved = pdPath;
            }
#endif
            if (resolved == null)
            {
                searched.Add("ENV[BIMWARP_LICENSE_KEY / BIMWARP_LICENSE_PATH]");
                var envKey = Environment.GetEnvironmentVariable("BIMWARP_LICENSE_KEY");
                var envPath = Environment.GetEnvironmentVariable("BIMWARP_LICENSE_PATH");
                if (!string.IsNullOrWhiteSpace(envKey)) resolved = envKey.Trim();
                else if (!string.IsNullOrWhiteSpace(envPath) && File.Exists(envPath)) resolved = envPath.Trim();
            }
            if (resolved == null)
            {
                throw new FileNotFoundException(
                    "Bimwarp license not found (BW_STATUS_LICENSE_REQUIRED). " +
                    "Drop bimwarp_license.txt into Assets/Resources/ (works on Android, iOS, Windows, macOS & Linux) " +
                    "or bimwarp.bwlic into Assets/StreamingAssets/. Searched: " + string.Join(" -> ", searched));
            }

            string stateDir = null;
#if UNITY_5_3_OR_NEWER
            stateDir = Path.Combine(Application.persistentDataPath, "bw_state");
            Directory.CreateDirectory(stateDir);
#endif
            return new BimwarpUnitySession(resolved, stateDir, airGapped);
#endif
        }

        public BimwarpUnitySession(string licenseKeyOrPath, string stateDir = null, bool airGapped = true)
        {
            var licPtr = string.IsNullOrEmpty(licenseKeyOrPath)
                ? IntPtr.Zero
                : Marshal.StringToCoTaskMemUTF8(licenseKeyOrPath);
            var statePtr = string.IsNullOrEmpty(stateDir)
                ? IntPtr.Zero
                : Marshal.StringToCoTaskMemUTF8(stateDir);
            try
            {
                var cfg = new BwSessionConfigV1
                {
                    StructSize = (uint)Marshal.SizeOf<BwSessionConfigV1>(),
                    AbiVersion = BwConstants.AbiVersion,
                    MaxThreads = 0,
                    StrictAirGapped = airGapped ? 1u : 0u,
                    StateDirUtf8 = statePtr,
                    LicenseKeyOrPathUtf8 = licPtr
                };
                int rc = BimwarpNativePlugin.bw_session_create(ref cfg, out _handle);
                if (rc != 0 || _handle == IntPtr.Zero)
                    throw new InvalidOperationException($"bw_session_create failed (code={rc})");

                int licRc = BimwarpNativePlugin.bw_session_license_info(_handle, out var info);
                LicenseInfo = info;
                if (licRc != 0 || info.Permitted == 0)
                {
                    string notice = GetLicenseNoticeJson("en");
                    Dispose();
                    throw new UnauthorizedAccessException(
                        $"Bimwarp BWLIC-v2 license rejected (code={licRc}): {notice}");
                }
            }
            finally
            {
                if (licPtr != IntPtr.Zero) Marshal.FreeCoTaskMem(licPtr);
                if (statePtr != IntPtr.Zero) Marshal.FreeCoTaskMem(statePtr);
            }
        }

        public static string GenerateOfflineRequest()
            => BimwarpNativePlugin.TakeOwnedUtf8String(BimwarpNativePlugin.bw_license_generate_request());

        public string GetLicenseNoticeJson(string locale = "en")
            => BimwarpNativePlugin.TakeOwnedUtf8String(
                BimwarpNativePlugin.bw_session_license_notice_json(_handle, locale ?? "en"));

        public void SetLocale(string locale, string customJsonPath = null, string cacheDir = null)
        {
            int rc = BimwarpNativePlugin.bw_session_set_locale(_handle, locale ?? "en", customJsonPath, cacheDir);
            if (rc != 0) throw new InvalidOperationException($"bw_session_set_locale failed (code={rc})");
        }

        public void ConvertFile(
            string inputPath,
            string outputPath,
            BwExportFormat format = BwExportFormat.Bwpack,
            BwConvertFlags flags = BwConvertFlags.None)
        {
            int rc = BimwarpNativePlugin.bw_convert_file_ex(
                _handle, inputPath, outputPath, (uint)format, (uint)flags, IntPtr.Zero, IntPtr.Zero);
            if (rc != 0) throw new InvalidOperationException($"bw_convert_file_ex failed (code={rc})");
        }

        public void StreamWithSink(string inputPath, IBimwarpSceneSink sink)
            => BimwarpNativeSinkBridge.Run(_handle, inputPath, sink);

        public string RunClashJson(
            string fileA,
            string fileB,
            double toleranceMm = 10.0,
            BwClashGrouping grouping = BwClashGrouping.PrimaryElement)
        {
            int rc = BimwarpNativePlugin.bw_clash_files_json(
                _handle, fileA, fileB, toleranceMm, (uint)grouping, out var ptr);
            if (rc != 0) throw new InvalidOperationException($"bw_clash_files_json failed (code={rc})");
            return BimwarpNativePlugin.TakeOwnedUtf8String(ptr);
        }

        public string RunDiffJson(string baseFile, string targetFile)
        {
            int rc = BimwarpNativePlugin.bw_diff_files_json(_handle, baseFile, targetFile, out var ptr);
            if (rc != 0) throw new InvalidOperationException($"bw_diff_files_json failed (code={rc})");
            return BimwarpNativePlugin.TakeOwnedUtf8String(ptr);
        }

        public void ExportBoq(string inputPath, string outputPath, BwBoqFormat format = BwBoqFormat.Xlsx)
        {
            int rc = BimwarpNativePlugin.bw_export_boq_file(_handle, inputPath, outputPath, (uint)format);
            if (rc != 0) throw new InvalidOperationException($"bw_export_boq_file failed (code={rc})");
        }

        public BimwarpPackageReader OpenPackage(string packageDir) => new BimwarpPackageReader(packageDir);

        public void Dispose()
        {
            if (_handle != IntPtr.Zero)
            {
                BimwarpNativePlugin.bw_session_destroy(_handle);
                _handle = IntPtr.Zero;
            }
            GC.SuppressFinalize(this);
        }

        ~BimwarpUnitySession() => Dispose();
    }

    public sealed class BimwarpPackageReader : IDisposable
    {
        private IntPtr _reader;

        public BimwarpPackageReader(string packageDir)
        {
            int rc = BimwarpNativePlugin.bw_pkg_open(packageDir, out _reader);
            if (rc != 0 || _reader == IntPtr.Zero)
                throw new InvalidOperationException($"bw_pkg_open failed (code={rc})");
        }

        public BwPackageStatsV1 GetStats()
        {
            int rc = BimwarpNativePlugin.bw_pkg_get_stats(_reader, out var stats);
            if (rc != 0) throw new InvalidOperationException($"bw_pkg_get_stats failed (code={rc})");
            return stats;
        }

        public uint[] QueryAabb(BwAabb3 box, uint maxResults = 512)
        {
            var buf = new uint[maxResults];
            int rc = BimwarpNativePlugin.bw_pkg_query_aabb(_reader, ref box, buf, maxResults, out uint written);
            if (rc != 0) throw new InvalidOperationException($"bw_pkg_query_aabb failed (code={rc})");
            Array.Resize(ref buf, (int)written);
            return buf;
        }

        public string GetElementPropertiesJson(uint elementId)
            => BimwarpNativePlugin.TakeOwnedUtf8String(
                BimwarpNativePlugin.bw_pkg_get_element_props_json(_reader, elementId));

        public string SearchPropertiesJson(string query, uint limit = 50)
            => BimwarpNativePlugin.TakeOwnedUtf8String(
                BimwarpNativePlugin.bw_pkg_search_props_json(_reader, query ?? "", limit));

        public void Dispose()
        {
            if (_reader != IntPtr.Zero)
            {
                BimwarpNativePlugin.bw_pkg_close(_reader);
                _reader = IntPtr.Zero;
            }
            GC.SuppressFinalize(this);
        }

        ~BimwarpPackageReader() => Dispose();
    }
}
