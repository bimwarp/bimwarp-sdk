// Bimwarp Commercial SDK v1.2.3 - IL2CPP AOT-Safe Zero-Copy Output Sink Bridge for Unity
using System;
using System.Runtime.InteropServices;

namespace Bimwarp.Unity
{
    public interface IBimwarpSceneSink
    {
        void OnDocumentBegin(string formatId, string version, string fileName, uint mats, uint geos, uint insts, BwAabb3 bounds);
        void OnMaterial(uint materialId, string name, float r, float g, float b, float a, float metallic, float roughness, bool doubleSided, string textureUri);
        void OnGeometryChunk(uint geometryId, float[] positions, float[] normals, float[] uvs, int[] indices);
        void OnInstance(uint elementId, uint parentId, uint geometryId, uint materialId, double[] colMajorTransform16, string name, string category);
        void OnElementProperties(uint elementId, string name, string className, string groupsJson);
        void OnProgress(float ratio, string stage);
        void OnDocumentEnd();
    }

    /// <summary>
    /// Static AOT-compatible trampoline dispatching native `bw_convert_with_sink` callbacks into
    /// a managed <see cref="IBimwarpSceneSink"/> instance via a pinned <see cref="GCHandle"/>.
    /// Safe under both Mono and IL2CPP (iOS, Android, macOS, Windows, Linux).
    /// </summary>
    public static class BimwarpNativeSinkBridge
    {
        private static readonly BwOnDocumentBegin BeginDelegate = HandleDocumentBegin;
        private static readonly BwOnMaterial MaterialDelegate = HandleMaterial;
        private static readonly BwOnGeometryChunk GeometryDelegate = HandleGeometry;
        private static readonly BwOnInstance InstanceDelegate = HandleInstance;
        private static readonly BwOnElementProps PropsDelegate = HandleProps;
        private static readonly BwOnSinkProgress ProgressDelegate = HandleProgress;
        private static readonly BwOnDocumentEnd EndDelegate = HandleDocumentEnd;

        public static void Run(IntPtr session, string inputPath, IBimwarpSceneSink sink)
        {
            if (sink == null) throw new ArgumentNullException(nameof(sink));
            var handle = GCHandle.Alloc(sink);
            try
            {
                var nativeSink = new BwOutputSinkV1
                {
                    StructSize = (uint)Marshal.SizeOf<BwOutputSinkV1>(),
                    AbiVersion = BwConstants.AbiVersion,
                    UserData = GCHandle.ToIntPtr(handle),
                    OnDocumentBegin = Marshal.GetFunctionPointerForDelegate(BeginDelegate),
                    OnMaterial = Marshal.GetFunctionPointerForDelegate(MaterialDelegate),
                    OnGeometryChunk = Marshal.GetFunctionPointerForDelegate(GeometryDelegate),
                    OnInstance = Marshal.GetFunctionPointerForDelegate(InstanceDelegate),
                    OnSheet2D = IntPtr.Zero,
                    OnElementProperties = Marshal.GetFunctionPointerForDelegate(PropsDelegate),
                    OnProgress = Marshal.GetFunctionPointerForDelegate(ProgressDelegate),
                    OnDocumentEnd = Marshal.GetFunctionPointerForDelegate(EndDelegate)
                };
                int rc = BimwarpNativePlugin.bw_convert_with_sink(session, inputPath, ref nativeSink);
                if (rc != 0) throw new InvalidOperationException($"bw_convert_with_sink failed (code={rc})");
            }
            finally
            {
                if (handle.IsAllocated) handle.Free();
            }
        }

        private static IBimwarpSceneSink Unwrap(IntPtr ud)
            => (IBimwarpSceneSink)GCHandle.FromIntPtr(ud).Target;

#if UNITY_2020_1_OR_NEWER
        [AOT.MonoPInvokeCallback(typeof(BwOnDocumentBegin))]
#endif
        private static int HandleDocumentBegin(IntPtr ud, ref BwDocInfoV1 info)
        {
            Unwrap(ud).OnDocumentBegin(
                Marshal.PtrToStringUTF8(info.FormatIdUtf8),
                Marshal.PtrToStringUTF8(info.DetectedVersionUtf8),
                Marshal.PtrToStringUTF8(info.SourceFileNameUtf8),
                info.MaterialCount,
                info.GeometryCount,
                info.InstanceCount,
                info.WorldBounds);
            return 0;
        }

#if UNITY_2020_1_OR_NEWER
        [AOT.MonoPInvokeCallback(typeof(BwOnMaterial))]
#endif
        private static int HandleMaterial(IntPtr ud, ref BwMaterialViewV1 m)
        {
            Unwrap(ud).OnMaterial(
                m.MaterialId,
                Marshal.PtrToStringUTF8(m.NameUtf8),
                m.BaseColorR, m.BaseColorG, m.BaseColorB, m.BaseColorA,
                m.Metallic, m.Roughness,
                m.DoubleSided != 0,
                Marshal.PtrToStringUTF8(m.TextureUriUtf8));
            return 0;
        }

#if UNITY_2020_1_OR_NEWER
        [AOT.MonoPInvokeCallback(typeof(BwOnGeometryChunk))]
#endif
        private static int HandleGeometry(IntPtr ud, ref BwMeshViewV1 g)
        {
            var pos = new float[g.VertexCount * 3];
            if (g.PositionsPtr != IntPtr.Zero && pos.Length > 0)
                Marshal.Copy(g.PositionsPtr, pos, 0, pos.Length);

            var norm = g.NormalsPtr != IntPtr.Zero && g.NormalCount > 0
                ? new float[g.NormalCount * 3]
                : Array.Empty<float>();
            if (norm.Length > 0) Marshal.Copy(g.NormalsPtr, norm, 0, norm.Length);

            var uvs = g.UvsPtr != IntPtr.Zero && g.UvCount > 0
                ? new float[g.UvCount * 2]
                : Array.Empty<float>();
            if (uvs.Length > 0) Marshal.Copy(g.UvsPtr, uvs, 0, uvs.Length);

            var idx = new int[g.IndexCount];
            if (g.IndicesPtr != IntPtr.Zero && idx.Length > 0)
                Marshal.Copy(g.IndicesPtr, idx, 0, idx.Length);

            Unwrap(ud).OnGeometryChunk(g.GeometryId, pos, norm, uvs, idx);
            return 0;
        }

#if UNITY_2020_1_OR_NEWER
        [AOT.MonoPInvokeCallback(typeof(BwOnInstance))]
#endif
        private static int HandleInstance(IntPtr ud, ref BwInstanceViewV1 i)
        {
            Unwrap(ud).OnInstance(
                i.ElementId,
                i.ParentElementId,
                i.GeometryId,
                i.MaterialId,
                i.WorldTransformColMajor,
                Marshal.PtrToStringUTF8(i.NameUtf8),
                Marshal.PtrToStringUTF8(i.CategoryUtf8));
            return 0;
        }

#if UNITY_2020_1_OR_NEWER
        [AOT.MonoPInvokeCallback(typeof(BwOnElementProps))]
#endif
        private static int HandleProps(IntPtr ud, ref BwElementPropsViewV1 p)
        {
            Unwrap(ud).OnElementProperties(
                p.ElementId,
                Marshal.PtrToStringUTF8(p.NameUtf8),
                Marshal.PtrToStringUTF8(p.ClassNameUtf8),
                Marshal.PtrToStringUTF8(p.GroupsJsonUtf8));
            return 0;
        }

#if UNITY_2020_1_OR_NEWER
        [AOT.MonoPInvokeCallback(typeof(BwOnSinkProgress))]
#endif
        private static int HandleProgress(IntPtr ud, float ratio, IntPtr stageUtf8)
        {
            Unwrap(ud).OnProgress(ratio, Marshal.PtrToStringUTF8(stageUtf8));
            return 0;
        }

#if UNITY_2020_1_OR_NEWER
        [AOT.MonoPInvokeCallback(typeof(BwOnDocumentEnd))]
#endif
        private static int HandleDocumentEnd(IntPtr ud)
        {
            Unwrap(ud).OnDocumentEnd();
            return 0;
        }
    }
}
