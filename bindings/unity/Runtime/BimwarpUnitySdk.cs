// Bimwarp Commercial SDK v1.0.0 — Unity NativePlugin C# Binding (Mono + IL2CPP AOT)
using System;
using System.Runtime.InteropServices;

namespace Bimwarp.Unity
{
    public enum BwExportFormat : uint
    {
        Bwpack = 0,
        Glb = 1,
        Obj = 2,
        Stl = 3,
        JsonManifest = 4
    }

    [StructLayout(LayoutKind.Sequential)]
    public struct BwSessionConfigV1
    {
        public uint StructSize;
        public uint AbiVersion;
        public uint MaxThreads;
        public uint StrictAirGapped;
        public IntPtr StateDirUtf8;
        public IntPtr LicenseKeyOrPathUtf8;
        public ulong Reserved0;
        public ulong Reserved1;
        public ulong Reserved2;
        public ulong Reserved3;
    }

    [StructLayout(LayoutKind.Sequential)]
    public struct BwLicenseInfoV1
    {
        public uint StructSize;
        public uint AbiVersion;
        public uint Permitted;
        public uint AirGapped;
        public long DaysRemaining;
        public long ExpiresAtUnix;
        public ulong AllowedFormatsMask;
        public uint MaxMajorVersion;
        public uint Seats;
    }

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
        public static extern uint bw_sdk_abi_version();

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern IntPtr bw_license_generate_request();

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern void bw_string_free(IntPtr ptr);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_session_create(ref BwSessionConfigV1 cfg, out IntPtr session);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern void bw_session_destroy(IntPtr session);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_session_license_info(IntPtr session, out BwLicenseInfoV1 info);

        [DllImport(LibName, CallingConvention = CallingConvention.Cdecl)]
        public static extern int bw_convert_file(
            IntPtr session,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string inputPath,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string outputPath,
            uint exportFormat);
    }

    public sealed class BimwarpUnitySession : IDisposable
    {
        private IntPtr _handle;

        public BimwarpUnitySession(string licenseKeyOrPath, string stateDir = null, bool airGapped = true)
        {
            var licPtr = Marshal.StringToCoTaskMemUTF8(licenseKeyOrPath);
            var statePtr = string.IsNullOrEmpty(stateDir) ? IntPtr.Zero : Marshal.StringToCoTaskMemUTF8(stateDir);
            try
            {
                var cfg = new BwSessionConfigV1
                {
                    StructSize = (uint)Marshal.SizeOf<BwSessionConfigV1>(),
                    AbiVersion = 1,
                    MaxThreads = 0,
                    StrictAirGapped = airGapped ? 1u : 0u,
                    StateDirUtf8 = statePtr,
                    LicenseKeyOrPathUtf8 = licPtr
                };
                int rc = BimwarpNativePlugin.bw_session_create(ref cfg, out _handle);
                if (rc != 0 || _handle == IntPtr.Zero)
                    throw new InvalidOperationException($"bw_session_create failed ({rc})");

                int licRc = BimwarpNativePlugin.bw_session_license_info(_handle, out var info);
                if (licRc != 0 || info.Permitted == 0)
                {
                    Dispose();
                    throw new UnauthorizedAccessException(
                        $"Bimwarp BWLIC-v2 license rejected (code={licRc}). Activate at https://bimwarp.com/portal");
                }
            }
            finally
            {
                Marshal.FreeCoTaskMem(licPtr);
                if (statePtr != IntPtr.Zero) Marshal.FreeCoTaskMem(statePtr);
            }
        }

        public void ConvertFile(string inputPath, string outputPath, BwExportFormat format = BwExportFormat.Bwpack)
        {
            int rc = BimwarpNativePlugin.bw_convert_file(_handle, inputPath, outputPath, (uint)format);
            if (rc != 0)
                throw new InvalidOperationException($"bw_convert_file failed (code={rc})");
        }

        public void Dispose()
        {
            if (_handle != IntPtr.Zero)
            {
                BimwarpNativePlugin.bw_session_destroy(_handle);
                _handle = IntPtr.Zero;
            }
            GC.SuppressFinalize(this);
        }
    }
}
