package com.bimwarp.demo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Architectural B-Rep / Crease Edge Extractor for Mobile OpenGL ES 3.0.
 *
 * Welds split-normal vertices at 1 mm precision (`POS_QUANTIZE_MM`) and retains every boundary
 * edge or sharp crease whose adjacent triangle dihedral angle exceeds `CREASE_ANGLE_DEG` (24 deg).
 * Produces compact `GL_LINES` vertex-index buffers matching Bwarp Viewer's crisp technical outlines.
 */
public final class CadEdgeExtractor {

    /** Minimum dihedral angle (degrees) between adjacent faces to emit a sharp architectural edge. */
    public static final double CREASE_ANGLE_DEG = 24.0;
    private static final float CREASE_COS_THRESHOLD = (float) Math.cos(Math.toRadians(CREASE_ANGLE_DEG));
    /** Millimeter quantization scale for topological welding across split-normal seams. */
    private static final float POS_QUANTIZE_MM = 1000.0f;
    /** Maximum line vertices per primitive to bound mobile GPU memory on dense curved furniture. */
    private static final int MAX_EDGE_INDICES_PER_PRIMITIVE = 24000;

    private CadEdgeExtractor() {}

    private static final class EdgeRecord {
        final int v0;
        final int v1;
        final float nx;
        final float ny;
        final float nz;
        int count;
        boolean sharp;

        EdgeRecord(int v0, int v1, float nx, float ny, float nz) {
            this.v0 = v0;
            this.v1 = v1;
            this.nx = nx;
            this.ny = ny;
            this.nz = nz;
            this.count = 1;
            this.sharp = false;
        }
    }

    private static long quantizePosKey(float x, float y, float z) {
        long qx = Math.round(x * POS_QUANTIZE_MM) & 0x1FFFFFL;
        long qy = Math.round(y * POS_QUANTIZE_MM) & 0x1FFFFFL;
        long qz = Math.round(z * POS_QUANTIZE_MM) & 0x1FFFFFL;
        return (qx << 42) | (qy << 21) | qz;
    }

    public static int[] extractCreaseEdgeIndices(float[] positions, int[] triIndices) {
        if (positions == null || triIndices == null || triIndices.length < 3) {
            return new int[0];
        }
        int vertCount = positions.length / 3;
        int[] weldedIds = new int[vertCount];
        Map<Long, Integer> posToWeld = new HashMap<>(vertCount);
        int nextWeld = 0;
        for (int i = 0; i < vertCount; i++) {
            long pk = quantizePosKey(positions[i * 3], positions[i * 3 + 1], positions[i * 3 + 2]);
            Integer existing = posToWeld.get(pk);
            if (existing == null) {
                posToWeld.put(pk, nextWeld);
                weldedIds[i] = nextWeld++;
            } else {
                weldedIds[i] = existing;
            }
        }

        Map<Long, EdgeRecord> edgeMap = new HashMap<>(triIndices.length);
        for (int i = 0; i + 2 < triIndices.length; i += 3) {
            int ia = triIndices[i];
            int ib = triIndices[i + 1];
            int ic = triIndices[i + 2];
            if (ia < 0 || ib < 0 || ic < 0 || ia >= vertCount || ib >= vertCount || ic >= vertCount) {
                continue;
            }
            float ax = positions[ia * 3], ay = positions[ia * 3 + 1], az = positions[ia * 3 + 2];
            float bx = positions[ib * 3], by = positions[ib * 3 + 1], bz = positions[ib * 3 + 2];
            float cx = positions[ic * 3], cy = positions[ic * 3 + 1], cz = positions[ic * 3 + 2];
            float ux = bx - ax, uy = by - ay, uz = bz - az;
            float vx = cx - ax, vy = cy - ay, vz = cz - az;
            float nx = uy * vz - uz * vy;
            float ny = uz * vx - ux * vz;
            float nz = ux * vy - uy * vx;
            float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (len < 1e-7f) continue;
            nx /= len;
            ny /= len;
            nz /= len;

            registerEdge(edgeMap, weldedIds, ia, ib, nx, ny, nz);
            registerEdge(edgeMap, weldedIds, ib, ic, nx, ny, nz);
            registerEdge(edgeMap, weldedIds, ic, ia, nx, ny, nz);
        }

        List<Integer> out = new ArrayList<>(Math.min(edgeMap.size() * 2, MAX_EDGE_INDICES_PER_PRIMITIVE));
        for (EdgeRecord rec : edgeMap.values()) {
            if (rec.count == 1 || rec.sharp) {
                out.add(rec.v0);
                out.add(rec.v1);
                if (out.size() >= MAX_EDGE_INDICES_PER_PRIMITIVE) break;
            }
        }
        int[] result = new int[out.size()];
        for (int i = 0; i < out.size(); i++) result[i] = out.get(i);
        return result;
    }

    private static void registerEdge(
            Map<Long, EdgeRecord> edgeMap,
            int[] weldedIds,
            int a,
            int b,
            float nx,
            float ny,
            float nz
    ) {
        int wa = weldedIds[a];
        int wb = weldedIds[b];
        if (wa == wb) return;
        int lo = Math.min(wa, wb);
        int hi = Math.max(wa, wb);
        long key = (((long) lo) << 32) | (hi & 0xFFFFFFFFL);
        EdgeRecord existing = edgeMap.get(key);
        if (existing == null) {
            edgeMap.put(key, new EdgeRecord(a, b, nx, ny, nz));
        } else {
            existing.count++;
            float dot = existing.nx * nx + existing.ny * ny + existing.nz * nz;
            if (dot < CREASE_COS_THRESHOLD) {
                existing.sharp = true;
            }
        }
    }
}
