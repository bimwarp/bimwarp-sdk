// Bimwarp Commercial SDK v1.2.3 - Unity NativePlugin ABI v1 Struct & Enum Definitions
using System;
using System.Runtime.InteropServices;

namespace Bimwarp.Unity
{
    public static class BwConstants
    {
        public const uint AbiVersion = 1;
        public const ulong SessionFlagHeadlessCli = 0x0000000000000001UL;
    }

    public enum BwExportFormat : uint
    {
        Bwpack = 0,
        Glb = 1,
        Obj = 2,
        Stl = 3,
        JsonManifest = 4,
        Pdf = 5
    }

    [Flags]
    public enum BwConvertFlags : uint
    {
        None = 0,
        AllViews = 0x00000001u
    }

    public enum BwBoqFormat : uint
    {
        Json = 0,
        Csv = 1,
        Xlsx = 2
    }

    public enum BwClashGrouping : uint
    {
        PrimaryElement = 0,
        Category = 1,
        SpatialProximity = 2
    }

    public enum BwStatusCode : int
    {
        Ok = 0,
        InvalidArg = 1,
        AbiMismatch = 2,
        LicenseRequired = 3,
        LicenseExpired = 4,
        LicenseHardwareMismatch = 5,
        LicenseClockTamper = 6,
        UnsupportedFormat = 7,
        IoError = 8,
        DecodeError = 9,
        CallbackAborted = 10,
        UpgradeNotEntitled = 11,
        NonCommercialRestricted = 12,
        BinaryTampered = 13,
        StudentCommercialViolation = 14,
        LicenseSuspended = 15,
        InternalError = 99
    }

    [StructLayout(LayoutKind.Sequential)]
    public struct BwAabb3
    {
        public double MinX, MinY, MinZ;
        public double MaxX, MaxY, MaxZ;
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

    [StructLayout(LayoutKind.Sequential)]
    public struct BwDocInfoV1
    {
        public uint StructSize;
        public uint AbiVersion;
        public IntPtr FormatIdUtf8;
        public IntPtr DetectedVersionUtf8;
        public IntPtr SourceFileNameUtf8;
        public uint MaterialCount;
        public uint GeometryCount;
        public uint InstanceCount;
        public uint ElementCount;
        public uint Sheet2DCount;
        public BwAabb3 WorldBounds;
    }

    [StructLayout(LayoutKind.Sequential)]
    public struct BwMaterialViewV1
    {
        public uint StructSize;
        public uint AbiVersion;
        public uint MaterialId;
        public IntPtr NameUtf8;
        public float BaseColorR;
        public float BaseColorG;
        public float BaseColorB;
        public float BaseColorA;
        public float Metallic;
        public float Roughness;
        public uint DoubleSided;
        public IntPtr TextureUriUtf8;
    }

    [StructLayout(LayoutKind.Sequential)]
    public struct BwMeshViewV1
    {
        public uint StructSize;
        public uint AbiVersion;
        public uint GeometryId;
        public IntPtr PositionsPtr;
        public uint VertexCount;
        public IntPtr NormalsPtr;
        public uint NormalCount;
        public IntPtr UvsPtr;
        public uint UvCount;
        public IntPtr IndicesPtr;
        public uint IndexCount;
        public IntPtr EdgePositionsPtr;
        public uint EdgeFloatCount;
        public BwAabb3 LocalBounds;
    }

    [StructLayout(LayoutKind.Sequential)]
    public struct BwInstanceViewV1
    {
        public uint StructSize;
        public uint AbiVersion;
        public uint ElementId;
        public uint ParentElementId;
        public uint GeometryId;
        public uint MaterialId;
        [MarshalAs(UnmanagedType.ByValArray, SizeConst = 16)]
        public double[] WorldTransformColMajor;
        public BwAabb3 WorldBounds;
        public IntPtr NameUtf8;
        public IntPtr CategoryUtf8;
        public IntPtr ExternalGuidUtf8;
    }

    [StructLayout(LayoutKind.Sequential)]
    public struct BwElementPropsViewV1
    {
        public uint StructSize;
        public uint AbiVersion;
        public uint ElementId;
        public IntPtr NameUtf8;
        public IntPtr ClassNameUtf8;
        public IntPtr ExternalIdUtf8;
        public IntPtr GroupsJsonUtf8;
    }

    [StructLayout(LayoutKind.Sequential)]
    public struct BwSheet2DViewV1
    {
        public uint StructSize;
        public uint AbiVersion;
        public IntPtr SheetIdUtf8;
        public IntPtr NameUtf8;
        public double PaperWidthMm;
        public double PaperHeightMm;
        public double BoundsMinX;
        public double BoundsMinY;
        public double BoundsMaxX;
        public double BoundsMaxY;
        public IntPtr VectorJsonUtf8;
    }

    [StructLayout(LayoutKind.Sequential)]
    public struct BwPackageStatsV1
    {
        public uint StructSize;
        public uint AbiVersion;
        public uint GeometryShards;
        public uint InstanceCount;
        public uint ElementCount;
        public uint PackFileCount;
        public ulong TotalCompressedBytes;
        public BwAabb3 WorldBounds;
    }

    [StructLayout(LayoutKind.Sequential)]
    public struct BwProgressEventV1
    {
        public uint StructSize;
        public uint AbiVersion;
        public uint Stage;
        public float Progress0To1;
        public ulong CurrentItem;
        public ulong TotalItems;
        public IntPtr StatusUtf8;
        public IntPtr LocaleUtf8;
    }

    [UnmanagedFunctionPointer(CallingConvention.Cdecl)]
    public delegate int BwProgressCallback(IntPtr userData, ref BwProgressEventV1 ev);

    [UnmanagedFunctionPointer(CallingConvention.Cdecl)]
    public delegate int BwOnDocumentBegin(IntPtr ud, ref BwDocInfoV1 info);
    [UnmanagedFunctionPointer(CallingConvention.Cdecl)]
    public delegate int BwOnMaterial(IntPtr ud, ref BwMaterialViewV1 mat);
    [UnmanagedFunctionPointer(CallingConvention.Cdecl)]
    public delegate int BwOnGeometryChunk(IntPtr ud, ref BwMeshViewV1 mesh);
    [UnmanagedFunctionPointer(CallingConvention.Cdecl)]
    public delegate int BwOnInstance(IntPtr ud, ref BwInstanceViewV1 inst);
    [UnmanagedFunctionPointer(CallingConvention.Cdecl)]
    public delegate int BwOnSheet2D(IntPtr ud, ref BwSheet2DViewV1 sheet);
    [UnmanagedFunctionPointer(CallingConvention.Cdecl)]
    public delegate int BwOnElementProps(IntPtr ud, ref BwElementPropsViewV1 props);
    [UnmanagedFunctionPointer(CallingConvention.Cdecl)]
    public delegate int BwOnSinkProgress(IntPtr ud, float ratio, IntPtr stageUtf8);
    [UnmanagedFunctionPointer(CallingConvention.Cdecl)]
    public delegate int BwOnDocumentEnd(IntPtr ud);

    [StructLayout(LayoutKind.Sequential)]
    public struct BwOutputSinkV1
    {
        public uint StructSize;
        public uint AbiVersion;
        public IntPtr UserData;
        public IntPtr OnDocumentBegin;
        public IntPtr OnMaterial;
        public IntPtr OnGeometryChunk;
        public IntPtr OnInstance;
        public IntPtr OnSheet2D;
        public IntPtr OnElementProperties;
        public IntPtr OnProgress;
        public IntPtr OnDocumentEnd;
        public UIntPtr Reserved0;
        public UIntPtr Reserved1;
        public UIntPtr Reserved2;
        public UIntPtr Reserved3;
    }
}
