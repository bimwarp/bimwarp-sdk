// Bimwarp Unity Sample: Zero-Copy Native Scene Loader (Z-up meters -> Unity Y-up left-handed)
using System;
using System.Collections.Generic;
using UnityEngine;
using UnityEngine.Rendering;

namespace Bimwarp.Unity.Samples
{
    /// <summary>
    /// Drops onto any Unity GameObject to load RVT, NWD, IFC, DWG, STEP, or 3DM files directly
    /// into native Unity Meshes, PBR Materials, and MeshColliders using <see cref="BimwarpUnitySession"/>.
    /// </summary>
    public sealed class BimwarpSceneLoader : MonoBehaviour, IBimwarpSceneSink
    {
        [Header("License & Input")]
        [Tooltip("Ed25519 BWLIC-v2.* key string or path to a .bwlic file.")]
        public string licenseKeyOrPath;

        [Tooltip("Path to any supported CAD/BIM file (.rvt, .nwd, .ifc, .dwg, .step, .glb, ...).")]
        public string modelFilePath;

        [Tooltip("Attach MeshColliders to spawned instances for raycast picking.")]
        public bool generateColliders = true;

        [Header("Optional Controllers")]
        public BimwarpOrbitCamera orbitCamera;
        public BimwarpPropertyHud propertyHud;

        private readonly Dictionary<uint, Material> _materials = new Dictionary<uint, Material>();
        private readonly Dictionary<uint, Mesh> _meshes = new Dictionary<uint, Mesh>();
        private readonly Dictionary<uint, string> _elementPropsJson = new Dictionary<uint, string>();
        private Transform _modelRoot;
        private Shader _pbrShader;
        private Bounds _sceneBounds;
        private bool _hasBounds;

        private void Start()
        {
            if (!string.IsNullOrWhiteSpace(licenseKeyOrPath) && !string.IsNullOrWhiteSpace(modelFilePath))
            {
                LoadModel(modelFilePath);
            }
        }

        public void LoadModel(string filePath)
        {
            ClearCurrentModel();
            _pbrShader = Shader.Find("Universal Render Pipeline/Lit")
                ?? Shader.Find("HDRP/Lit")
                ?? Shader.Find("Standard");

            var rootGo = new GameObject($"BimwarpModel_{System.IO.Path.GetFileName(filePath)}");
            rootGo.transform.SetParent(transform, false);
            _modelRoot = rootGo.transform;

            using var session = new BimwarpUnitySession(
                licenseKeyOrPath,
                Application.persistentDataPath,
                airGapped: true);
            session.StreamWithSink(filePath, this);

            if (_hasBounds && orbitCamera != null)
            {
                orbitCamera.FitBounds(_sceneBounds);
            }
        }

        public string GetElementPropertiesJson(uint elementId)
            => _elementPropsJson.TryGetValue(elementId, out var json) ? json : null;

        public void ClearCurrentModel()
        {
            if (_modelRoot != null) Destroy(_modelRoot.gameObject);
            foreach (var m in _meshes.Values) if (m != null) Destroy(m);
            foreach (var mat in _materials.Values) if (mat != null) Destroy(mat);
            _meshes.Clear();
            _materials.Clear();
            _elementPropsJson.Clear();
            _hasBounds = false;
        }

        // ---- IBimwarpSceneSink ----
        public void OnDocumentBegin(string formatId, string version, string fileName, uint mats, uint geos, uint insts, BwAabb3 bounds)
        {
            Debug.Log($"[Bimwarp] Loading {fileName} ({formatId} {version}): {mats} mats, {geos} geos, {insts} instances");
        }

        public void OnMaterial(uint materialId, string name, float r, float g, float b, float a, float metallic, float roughness, bool doubleSided, string textureUri)
        {
            var mat = new Material(_pbrShader) { name = string.IsNullOrEmpty(name) ? $"Mat_{materialId}" : name };
            var color = new Color(r, g, b, a);
            if (mat.HasProperty("_BaseColor")) mat.SetColor("_BaseColor", color);
            if (mat.HasProperty("_Color")) mat.SetColor("_Color", color);
            if (mat.HasProperty("_Metallic")) mat.SetFloat("_Metallic", metallic);
            if (mat.HasProperty("_Smoothness")) mat.SetFloat("_Smoothness", Mathf.Clamp01(1f - roughness));
            if (mat.HasProperty("_Glossiness")) mat.SetFloat("_Glossiness", Mathf.Clamp01(1f - roughness));
            if (doubleSided && mat.HasProperty("_Cull")) mat.SetInt("_Cull", (int)CullMode.Off);
            _materials[materialId] = mat;
        }

        public void OnGeometryChunk(uint geometryId, float[] positions, float[] normals, float[] uvs, int[] indices)
        {
            int vCount = positions.Length / 3;
            var verts = new Vector3[vCount];
            for (int i = 0; i < vCount; i++)
            {
                // Right-handed Z-up (Bimwarp) -> Left-handed Y-up (Unity): (x, y, z) -> (x, z, y)
                verts[i] = new Vector3(positions[i * 3], positions[i * 3 + 2], positions[i * 3 + 1]);
            }

            // Flip triangle winding to preserve outward normals under hand-axis swap
            var flipped = new int[indices.Length];
            for (int i = 0; i + 2 < indices.Length; i += 3)
            {
                flipped[i] = indices[i];
                flipped[i + 1] = indices[i + 2];
                flipped[i + 2] = indices[i + 1];
            }

            var mesh = new Mesh
            {
                name = $"BwGeo_{geometryId}",
                indexFormat = vCount > 65535 ? IndexFormat.UInt32 : IndexFormat.UInt16
            };
            mesh.SetVertices(verts);
            if (normals.Length == positions.Length)
            {
                var nArr = new Vector3[vCount];
                for (int i = 0; i < vCount; i++)
                    nArr[i] = new Vector3(normals[i * 3], normals[i * 3 + 2], normals[i * 3 + 1]);
                mesh.SetNormals(nArr);
            }
            if (uvs.Length == vCount * 2)
            {
                var uvArr = new Vector2[vCount];
                for (int i = 0; i < vCount; i++)
                    uvArr[i] = new Vector2(uvs[i * 2], uvs[i * 2 + 1]);
                mesh.SetUVs(0, uvArr);
            }
            mesh.SetTriangles(flipped, 0);
            if (normals.Length != positions.Length) mesh.RecalculateNormals();
            mesh.RecalculateBounds();
            _meshes[geometryId] = mesh;
        }

        public void OnInstance(uint elementId, uint parentId, uint geometryId, uint materialId, double[] m, string name, string category)
        {
            if (!_meshes.TryGetValue(geometryId, out var mesh)) return;

            var go = new GameObject(string.IsNullOrEmpty(name) ? $"Element_{elementId}" : name);
            go.transform.SetParent(_modelRoot, false);

            // Convert Z-up column-major 4x4 transform into Unity Y-up space via basis conjugation S * M * S
            if (m != null && m.Length == 16)
            {
                var raw = new Matrix4x4(
                    new Vector4((float)m[0], (float)m[1], (float)m[2], (float)m[3]),
                    new Vector4((float)m[4], (float)m[5], (float)m[6], (float)m[7]),
                    new Vector4((float)m[8], (float)m[9], (float)m[10], (float)m[11]),
                    new Vector4((float)m[12], (float)m[13], (float)m[14], (float)m[15]));
                var swap = Matrix4x4.zero;
                swap[0, 0] = 1f; swap[1, 2] = 1f; swap[2, 1] = 1f; swap[3, 3] = 1f;
                var unityM = swap * raw * swap;
                go.transform.localPosition = unityM.GetColumn(3);
                go.transform.localRotation = unityM.rotation;
                go.transform.localScale = unityM.lossyScale;
            }

            var mf = go.AddComponent<MeshFilter>();
            mf.sharedMesh = mesh;
            var mr = go.AddComponent<MeshRenderer>();
            if (_materials.TryGetValue(materialId, out var mat)) mr.sharedMaterial = mat;
            if (generateColliders) go.AddComponent<MeshCollider>().sharedMesh = mesh;

            var tag = go.AddComponent<BimwarpElementRef>();
            tag.elementId = elementId;
            tag.elementName = name;
            tag.category = category;
            tag.loader = this;

            if (!_hasBounds)
            {
                _sceneBounds = mr.bounds;
                _hasBounds = true;
            }
            else
            {
                _sceneBounds.Encapsulate(mr.bounds);
            }
        }

        public void OnElementProperties(uint elementId, string name, string className, string groupsJson)
        {
            _elementPropsJson[elementId] = groupsJson;
        }

        public void OnProgress(float ratio, string stage) { }
        public void OnDocumentEnd() => Debug.Log($"[Bimwarp] Scene ready: {_meshes.Count} shared meshes, {_materials.Count} materials.");

        private void OnDestroy() => ClearCurrentModel();
    }

    public sealed class BimwarpElementRef : MonoBehaviour
    {
        public uint elementId;
        public string elementName;
        public string category;
        public BimwarpSceneLoader loader;
    }
}
