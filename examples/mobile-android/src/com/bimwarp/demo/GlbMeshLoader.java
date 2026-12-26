package com.bimwarp.demo;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Per-element GLB 2.0 binary parser extracting world-space meshes, PBR colors, bounding boxes,
 * and BIM `extras` (`element_id`, `category`, `guid`) for native 3D ray-picking on Android.
 */
public final class GlbMeshLoader {

    public static final class DrawPrimitive {
        public int elementId = 0;
        public String name = "BIM Element";
        public String category = "BIM";
        public String guid = "";
        public float[] positions;
        public float[] normals;
        public int[] indices;
        public int[] edgeIndices;
        public float[] baseColorRgba = new float[] { 0.78f, 0.80f, 0.84f, 1.0f };
        public float[] minB = new float[3];
        public float[] maxB = new float[3];
    }

    public static final class LoadedScene {
        public final List<DrawPrimitive> primitives = new ArrayList<>();
        public int totalTriangles = 0;
        public int materialCount = 0;
        public float[] center = new float[] { 0f, 0f, 0f };
        public float[] worldMin = new float[] { 0f, 0f, 0f };
        public float[] worldMax = new float[] { 0f, 10f, 0f };
        public float radius = 10f;
    }

    public static LoadedScene load(File glbFile) throws Exception {
        byte[] all = new byte[(int) glbFile.length()];
        try (FileInputStream fis = new FileInputStream(glbFile)) {
            int off = 0;
            while (off < all.length) {
                int r = fis.read(all, off, all.length - off);
                if (r <= 0) break;
                off += r;
            }
        }
        ByteBuffer bb = ByteBuffer.wrap(all).order(ByteOrder.LITTLE_ENDIAN);
        if (bb.getInt(0) != 0x46546C67) throw new IllegalArgumentException("Invalid GLB magic");

        int offset = 12;
        String jsonText = null;
        byte[] binChunk = null;
        while (offset + 8 <= all.length) {
            int chunkLen = bb.getInt(offset);
            int chunkType = bb.getInt(offset + 4);
            int dataStart = offset + 8;
            if (chunkType == 0x4E4F534A) {
                jsonText = new String(all, dataStart, chunkLen, StandardCharsets.UTF_8);
            } else if (chunkType == 0x004E4942) {
                binChunk = new byte[chunkLen];
                System.arraycopy(all, dataStart, binChunk, 0, chunkLen);
            }
            offset = dataStart + chunkLen;
        }
        if (jsonText == null || binChunk == null) throw new IllegalStateException("Missing GLB chunks");

        JSONObject root = new JSONObject(jsonText);
        JSONArray accessors = root.optJSONArray("accessors");
        JSONArray bufferViews = root.optJSONArray("bufferViews");
        JSONArray materials = root.optJSONArray("materials");
        JSONArray meshes = root.optJSONArray("meshes");
        JSONArray nodes = root.optJSONArray("nodes");

        LoadedScene scene = new LoadedScene();
        scene.materialCount = materials != null ? materials.length() : 0;

        float[] minB = new float[] { Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY };
        float[] maxB = new float[] { Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY };
        ByteBuffer bin = ByteBuffer.wrap(binChunk).order(ByteOrder.LITTLE_ENDIAN);

        if (nodes != null && nodes.length() > 0 && meshes != null) {
            for (int n = 0; n < nodes.length(); n++) {
                JSONObject node = nodes.getJSONObject(n);
                if (!node.has("mesh")) continue;
                int meshIdx = node.getInt("mesh");
                float[] mat = parseNodeMatrix(node);
                JSONObject extras = node.optJSONObject("extras");
                int elemId = extras != null ? extras.optInt("element_id", n + 1) : (n + 1);
                String name = node.optString("name", "Element #" + elemId);
                String cat = extras != null ? extras.optString("category", "BIM") : "BIM";
                String guid = extras != null ? extras.optString("guid", "") : "";
                appendMeshPrimitives(
                        meshes.getJSONObject(meshIdx), mat, elemId, name, cat, guid,
                        accessors, bufferViews, materials, bin, scene, minB, maxB);
            }
        } else if (meshes != null) {
            float[] id = identityMatrix();
            for (int m = 0; m < meshes.length(); m++) {
                appendMeshPrimitives(
                        meshes.getJSONObject(m), id, m + 1, "Mesh #" + (m + 1), "BIM", "",
                        accessors, bufferViews, materials, bin, scene, minB, maxB);
            }
        }

        if (minB[0] < Float.POSITIVE_INFINITY) {
            scene.worldMin = minB;
            scene.worldMax = maxB;
            scene.center[0] = 0.5f * (minB[0] + maxB[0]);
            scene.center[1] = 0.5f * (minB[1] + maxB[1]);
            scene.center[2] = 0.5f * (minB[2] + maxB[2]);
            float dx = maxB[0] - minB[0];
            float dy = maxB[1] - minB[1];
            float dz = maxB[2] - minB[2];
            scene.radius = Math.max(0.5f, 0.5f * (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
        }
        return scene;
    }

    private static void appendMeshPrimitives(
            JSONObject mesh, float[] mat, int elemId, String name, String cat, String guid,
            JSONArray accessors, JSONArray bufferViews, JSONArray materials, ByteBuffer bin,
            LoadedScene scene, float[] worldMin, float[] worldMax
    ) throws Exception {
        JSONArray prims = mesh.optJSONArray("primitives");
        if (prims == null) return;
        for (int p = 0; p < prims.length(); p++) {
            JSONObject prim = prims.getJSONObject(p);
            JSONObject attrs = prim.optJSONObject("attributes");
            if (attrs == null || !attrs.has("POSITION")) continue;

            float[] rawPos = readFloatVec(accessors.getJSONObject(attrs.getInt("POSITION")), bufferViews, bin, 3);
            int vertCount = rawPos.length / 3;
            float[] pos = new float[rawPos.length];
            float[] pMin = new float[] { Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY };
            float[] pMax = new float[] { Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY };

            for (int i = 0; i < vertCount; i++) {
                float x = rawPos[i * 3];
                float y = rawPos[i * 3 + 1];
                float z = rawPos[i * 3 + 2];
                float tx = mat[0] * x + mat[4] * y + mat[8] * z + mat[12];
                float ty = mat[1] * x + mat[5] * y + mat[9] * z + mat[13];
                float tz = mat[2] * x + mat[6] * y + mat[10] * z + mat[14];
                pos[i * 3] = tx; pos[i * 3 + 1] = ty; pos[i * 3 + 2] = tz;
                if (tx < pMin[0]) pMin[0] = tx; if (ty < pMin[1]) pMin[1] = ty; if (tz < pMin[2]) pMin[2] = tz;
                if (tx > pMax[0]) pMax[0] = tx; if (ty > pMax[1]) pMax[1] = ty; if (tz > pMax[2]) pMax[2] = tz;
                if (tx < worldMin[0]) worldMin[0] = tx; if (ty < worldMin[1]) worldMin[1] = ty; if (tz < worldMin[2]) worldMin[2] = tz;
                if (tx > worldMax[0]) worldMax[0] = tx; if (ty > worldMax[1]) worldMax[1] = ty; if (tz > worldMax[2]) worldMax[2] = tz;
            }

            int[] idx = prim.has("indices")
                    ? readIndices(accessors.getJSONObject(prim.getInt("indices")), bufferViews, bin)
                    : sequentialIndices(vertCount);
            float[] norm = attrs.has("NORMAL")
                    ? transformNormals(readFloatVec(accessors.getJSONObject(attrs.getInt("NORMAL")), bufferViews, bin, 3), mat)
                    : computeNormals(pos, idx);

            DrawPrimitive dp = new DrawPrimitive();
            dp.elementId = elemId;
            dp.name = name;
            dp.category = cat;
            dp.guid = guid;
            dp.positions = pos;
            dp.normals = norm;
            dp.indices = idx;
            dp.edgeIndices = CadEdgeExtractor.extractCreaseEdgeIndices(pos, idx);
            dp.minB = pMin;
            dp.maxB = pMax;

            if (prim.has("material") && materials != null) {
                int mIdx = prim.getInt("material");
                if (mIdx >= 0 && mIdx < materials.length()) {
                    JSONObject pbr = materials.getJSONObject(mIdx).optJSONObject("pbrMetallicRoughness");
                    if (pbr != null && pbr.has("baseColorFactor")) {
                        JSONArray cf = pbr.getJSONArray("baseColorFactor");
                        dp.baseColorRgba = new float[] {
                            (float) cf.optDouble(0, 0.78),
                            (float) cf.optDouble(1, 0.80),
                            (float) cf.optDouble(2, 0.84),
                            (float) cf.optDouble(3, 1.0)
                        };
                    }
                }
            }
            scene.primitives.add(dp);
            scene.totalTriangles += idx.length / 3;
        }
    }

    private static int[] sequentialIndices(int count) {
        int[] out = new int[count];
        for (int i = 0; i < count; i++) out[i] = i;
        return out;
    }

    private static float[] transformNormals(float[] rawNorm, float[] mat) {
        int n = rawNorm.length / 3;
        float[] out = new float[rawNorm.length];
        for (int i = 0; i < n; i++) {
            float nx = rawNorm[i * 3], ny = rawNorm[i * 3 + 1], nz = rawNorm[i * 3 + 2];
            float tx = mat[0] * nx + mat[4] * ny + mat[8] * nz;
            float ty = mat[1] * nx + mat[5] * ny + mat[9] * nz;
            float tz = mat[2] * nx + mat[6] * ny + mat[10] * nz;
            float len = (float) Math.sqrt(tx * tx + ty * ty + tz * tz);
            if (len < 1e-6f) len = 1f;
            out[i * 3] = tx / len; out[i * 3 + 1] = ty / len; out[i * 3 + 2] = tz / len;
        }
        return out;
    }

    private static float[] readFloatVec(JSONObject acc, JSONArray views, ByteBuffer bin, int comps) throws Exception {
        JSONObject bv = views.getJSONObject(acc.getInt("bufferView"));
        int baseOff = bv.optInt("byteOffset", 0) + acc.optInt("byteOffset", 0);
        int stride = bv.optInt("byteStride", comps * 4);
        int count = acc.getInt("count");
        float[] out = new float[count * comps];
        for (int i = 0; i < count; i++) {
            int p = baseOff + i * stride;
            for (int c = 0; c < comps; c++) out[i * comps + c] = bin.getFloat(p + c * 4);
        }
        return out;
    }

    private static int[] readIndices(JSONObject acc, JSONArray views, ByteBuffer bin) throws Exception {
        JSONObject bv = views.getJSONObject(acc.getInt("bufferView"));
        int baseOff = bv.optInt("byteOffset", 0) + acc.optInt("byteOffset", 0);
        int compType = acc.getInt("componentType");
        int count = acc.getInt("count");
        int[] out = new int[count];
        for (int i = 0; i < count; i++) {
            if (compType == 5125) out[i] = bin.getInt(baseOff + i * 4);
            else if (compType == 5123) out[i] = bin.getShort(baseOff + i * 2) & 0xFFFF;
            else out[i] = bin.get(baseOff + i) & 0xFF;
        }
        return out;
    }

    private static float[] computeNormals(float[] pos, int[] idx) {
        float[] norm = new float[pos.length];
        for (int i = 0; i + 2 < idx.length; i += 3) {
            int a = idx[i] * 3, b = idx[i + 1] * 3, c = idx[i + 2] * 3;
            if (a + 2 >= pos.length || b + 2 >= pos.length || c + 2 >= pos.length) continue;
            float ux = pos[b] - pos[a], uy = pos[b + 1] - pos[a + 1], uz = pos[b + 2] - pos[a + 2];
            float vx = pos[c] - pos[a], vy = pos[c + 1] - pos[a + 1], vz = pos[c + 2] - pos[a + 2];
            float nx = uy * vz - uz * vy;
            float ny = uz * vx - ux * vz;
            float nz = ux * vy - uy * vx;
            norm[a] += nx; norm[a + 1] += ny; norm[a + 2] += nz;
            norm[b] += nx; norm[b + 1] += ny; norm[b + 2] += nz;
            norm[c] += nx; norm[c + 1] += ny; norm[c + 2] += nz;
        }
        for (int i = 0; i + 2 < norm.length; i += 3) {
            float l = (float) Math.sqrt(norm[i] * norm[i] + norm[i + 1] * norm[i + 1] + norm[i + 2] * norm[i + 2]);
            if (l < 1e-6f) { norm[i] = 0f; norm[i + 1] = 1f; norm[i + 2] = 0f; }
            else { norm[i] /= l; norm[i + 1] /= l; norm[i + 2] /= l; }
        }
        return norm;
    }

    private static float[] identityMatrix() {
        return new float[] { 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1 };
    }

    private static float[] parseNodeMatrix(JSONObject node) {
        if (node.has("matrix")) {
            JSONArray m = node.optJSONArray("matrix");
            if (m != null && m.length() == 16) {
                float[] out = new float[16];
                for (int i = 0; i < 16; i++) out[i] = (float) m.optDouble(i, 0.0);
                return out;
            }
        }
        float[] mat = identityMatrix();
        JSONArray t = node.optJSONArray("translation");
        if (t != null && t.length() == 3) {
            mat[12] = (float) t.optDouble(0, 0.0);
            mat[13] = (float) t.optDouble(1, 0.0);
            mat[14] = (float) t.optDouble(2, 0.0);
        }
        return mat;
    }
}
