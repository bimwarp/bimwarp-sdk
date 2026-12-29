// Bimwarp Commercial SDK — .NET 8+ Zero-Copy C# Binding (`sdk/bindings/csharp/BimwarpSdk.cs`)
using System;
using System.Runtime.InteropServices;

namespace Bimwarp.Sdk;

public enum ExportFormat : uint
{
    BwPack = 0,
    Glb = 1,
    Obj = 2,
    Stl = 3,
    JsonManifest = 4,
}

[StructLayout(LayoutKind.Sequential)]
public struct BwAabb3
{
    public double MinX, MinY, MinZ;
    public double MaxX, MaxY, MaxZ;
}

[StructLayout(LayoutKind.Sequential)]
public unsafe struct BwMeshViewV1
{
    public uint StructSize;
    public uint AbiVersion;
    public uint GeometryId;
    public float* PositionsPtr;
    public uint VertexCount;
    public float* NormalsPtr;
    public uint NormalCount;
    public float* UvsPtr;
    public uint UvCount;
    public uint* IndicesPtr;
    public uint IndexCount;
    public float* EdgePositionsPtr;
    public uint EdgeFloatCount;
    public BwAabb3 LocalBounds;

    public ReadOnlySpan<float> Positions => new(PositionsPtr, (int)(VertexCount * 3));
    public ReadOnlySpan<uint> Indices => new(IndicesPtr, (int)IndexCount);
}

public static partial class NativeMethods
{
    private const string Lib = "bimwarp_sdk";

    [LibraryImport(Lib)] public static partial uint bw_sdk_version();
    [LibraryImport(Lib)] public static partial uint bw_sdk_abi_version();
    [LibraryImport(Lib)] public static partial void bw_string_free(IntPtr ptr);
    [LibraryImport(Lib)] public static partial IntPtr bw_license_generate_request();
    [LibraryImport(Lib)] public static partial int bw_session_create(IntPtr config, out IntPtr session);
    [LibraryImport(Lib)] public static partial void bw_session_destroy(IntPtr session);

    [LibraryImport(Lib, StringMarshalling = StringMarshalling.Utf8)]
    public static partial int bw_convert_file(IntPtr session, string inputPath, string outputPath, uint exportFormat);

    [LibraryImport(Lib, StringMarshalling = StringMarshalling.Utf8)]
    public static partial int bw_pkg_open(string packageDir, out IntPtr reader);

    [LibraryImport(Lib)] public static partial void bw_pkg_close(IntPtr reader);

    [LibraryImport(Lib, StringMarshalling = StringMarshalling.Utf8)]
    public static partial IntPtr bw_pkg_search_props_json(IntPtr reader, string query, uint limit);
}

public sealed class BimwarpSession : IDisposable
{
    private IntPtr _handle;

    public BimwarpSession()
    {
        int rc = NativeMethods.bw_session_create(IntPtr.Zero, out _handle);
        if (rc != 0) throw new InvalidOperationException($"bw_session_create failed ({rc})");
    }

    public static string GenerateOfflineRequest()
    {
        IntPtr p = NativeMethods.bw_license_generate_request();
        try { return Marshal.PtrToStringUTF8(p) ?? string.Empty; }
        finally { NativeMethods.bw_string_free(p); }
    }

    public void ConvertFile(string inputPath, string outputPath, ExportFormat format = ExportFormat.BwPack)
    {
        int rc = NativeMethods.bw_convert_file(_handle, inputPath, outputPath, (uint)format);
        if (rc != 0) throw new InvalidOperationException($"bw_convert_file failed ({rc})");
    }

    public void Dispose()
    {
        if (_handle != IntPtr.Zero)
        {
            NativeMethods.bw_session_destroy(_handle);
            _handle = IntPtr.Zero;
        }
    }
}
