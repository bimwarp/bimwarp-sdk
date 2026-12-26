package com.bimwarp.demo;

import android.opengl.GLES30;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * Native OpenGL ES 3.0 PBR BIM Renderer with:
 * - Exact 1:1 finger-coupled holonomic zero-roll orbit (normalized by viewport height, FOV & hit depth)
 * - 2-finger screen-space pan & pinch zoom
 * - Ray-triangle 3D element picking + electric-blue selection highlight
 * - Real-time Y-elevation section plane cutaway + X-Ray Ghost mode
 * - Proper linear-to-sRGB gamma output matching Web & iOS Metal renderers
 */
public final class BimGlRenderer implements GLSurfaceView.Renderer {

    private static final float FOV_Y_DEG = 42f;
    private static final float[] SELECT_COLOR = new float[] { 0.0f, 0.443f, 0.890f, 1.0f };
    private static final float[] EDGE_COLOR_OPAQUE = new float[] { 0.118f, 0.161f, 0.231f, 0.68f };
    private static final float[] EDGE_COLOR_SELECTED = new float[] { 0.0f, 0.29f, 0.65f, 0.92f };
    private static final float[] GRID_COLOR = new float[] { 0.77f, 0.81f, 0.86f, 0.50f };
    private static final float STUDIO_GRID_STEP_METERS = 2.0f;
    /** Strictly bounded view-space pull (7.5 mm max per AGENTS.md) so interior edges never bleed through walls. */
    private static final float EDGE_MAX_VIEW_BIAS_METERS = 0.0075f;

    public interface OnCameraChangedListener {
        void onCameraChanged(float yawRad, float pitchRad);
    }

    private static final String EDGE_VS_SRC =
        "#version 300 es\n" +
        "layout(location=0) in vec3 aPos;\n" +
        "uniform mat4 uMvp;\n" +
        "uniform mat4 uModel;\n" +
        "uniform vec3 uCamPos;\n" +
        "out vec3 vWorldPos;\n" +
        "void main() {\n" +
        "  vec4 wp = uModel * vec4(aPos, 1.0);\n" +
        "  vWorldPos = wp.xyz;\n" +
        "  vec3 toCam = uCamPos - wp.xyz;\n" +
        "  float dist = length(toCam);\n" +
        "  float bias = clamp(dist * 0.00032, 0.001, 0.0075);\n" +
        "  vec3 biasedPos = aPos + (toCam / max(dist, 0.001)) * bias;\n" +
        "  gl_Position = uMvp * vec4(biasedPos, 1.0);\n" +
        "}\n";

    private static final String EDGE_FS_SRC =
        "#version 300 es\n" +
        "precision highp float;\n" +
        "in vec3 vWorldPos;\n" +
        "uniform vec4 uColor;\n" +
        "uniform float uSectionY;\n" +
        "out vec4 fragColor;\n" +
        "void main() {\n" +
        "  if (vWorldPos.y > uSectionY) discard;\n" +
        "  fragColor = uColor;\n" +
        "}\n";

    private static final String VS_SRC =
        "#version 300 es\n" +
        "layout(location=0) in vec3 aPos;\n" +
        "layout(location=1) in vec3 aNorm;\n" +
        "uniform mat4 uMvp;\n" +
        "uniform mat4 uModel;\n" +
        "out vec3 vNorm;\n" +
        "out vec3 vWorldPos;\n" +
        "void main() {\n" +
        "  vec4 wp = uModel * vec4(aPos, 1.0);\n" +
        "  vWorldPos = wp.xyz;\n" +
        "  vNorm = normalize(mat3(uModel) * aNorm);\n" +
        "  gl_Position = uMvp * vec4(aPos, 1.0);\n" +
        "}\n";

    private static final String FS_SRC =
        "#version 300 es\n" +
        "precision highp float;\n" +
        "in vec3 vNorm;\n" +
        "in vec3 vWorldPos;\n" +
        "uniform vec4 uColor;\n" +
        "uniform vec3 uCamPos;\n" +
        "uniform float uSectionY;\n" +
        "uniform float uGhostAlpha;\n" +
        "out vec4 fragColor;\n" +
        "void main() {\n" +
        "  if (vWorldPos.y > uSectionY) discard;\n" +
        "  vec3 n = normalize(vNorm);\n" +
        "  if (!gl_FrontFacing) n = -n;\n" +
        "  vec3 sun = normalize(vec3(0.52, 0.85, 0.45));\n" +
        "  vec3 fill = normalize(vec3(-0.62, 0.38, -0.50));\n" +
        "  float diff = max(dot(n, sun), 0.0);\n" +
        "  float fillDiff = max(dot(n, fill), 0.0) * 0.30;\n" +
        "  float hemi = 0.42 + 0.16 * n.y;\n" +
        "  vec3 viewDir = normalize(uCamPos - vWorldPos);\n" +
        "  vec3 halfV = normalize(sun + viewDir);\n" +
        "  float spec = pow(max(dot(n, halfV), 0.0), 32.0) * 0.18;\n" +
        "  vec3 linearLit = uColor.rgb * (hemi + diff * 0.65 + fillDiff) + vec3(spec);\n" +
        "  vec3 srgb = pow(clamp(linearLit, 0.0, 1.0), vec3(1.0 / 2.2));\n" +
        "  fragColor = vec4(srgb, uColor.a * uGhostAlpha);\n" +
        "}\n";

    private static final class GpuMesh {
        int elementId;
        String category;
        int vao, vboPos, vboNorm, ibo, indexCount;
        int edgeVao, edgeIbo, edgeIndexCount;
        float[] minB, maxB;
        float[] color;
        float[] smartColor;
    }

    private int program;
    private int uMvpLoc, uModelLoc, uColorLoc, uCamPosLoc, uSectionYLoc, uGhostAlphaLoc;
    private int edgeProgram;
    private int uEdgeMvpLoc, uEdgeModelLoc, uEdgeCamPosLoc, uEdgeColorLoc, uEdgeSectionYLoc;
    private int gridVao, gridVbo, gridVertexCount;
    private final List<GpuMesh> gpuMeshes = new ArrayList<>();
    private final Set<Integer> hiddenElementIds = Collections.synchronizedSet(new HashSet<>());
    private volatile OnCameraChangedListener cameraListener;
    private float lastReportedYaw = Float.NaN;
    private float lastReportedPitch = Float.NaN;
    private volatile boolean showEdges = true;
    private volatile GlbMeshLoader.LoadedScene loadedScene;
    private volatile GlbMeshLoader.LoadedScene pendingScene;

    private final float[] proj = new float[16];
    private final float[] view = new float[16];
    private final float[] model = new float[16];
    private final float[] vp = new float[16];
    private final float[] invVp = new float[16];
    private final float[] mvp = new float[16];

    private volatile int viewW = 1080;
    private volatile int viewH = 2200;
    private volatile float yawRad = (float) Math.toRadians(36.0);
    private volatile float pitchRad = (float) Math.toRadians(24.0);
    private volatile float distScale = 2.05f;
    private volatile float[] target = new float[] { 0f, 0f, 0f };
    private volatile float[] defaultTarget = new float[] { 0f, 0f, 0f };
    private volatile float radius = 10f;
    private volatile float dragSurfaceRadius = 7f;
    private volatile float panAnchorDepth = 20f;
    private volatile float sectionFraction = 1.0f; // 1.0 = full model, 0.0 = bottom
    private volatile boolean ghostMode = false;
    private volatile boolean smartColorize = false;
    private volatile int selectedElementId = -1;

    public interface OnFrameRenderedListener {
        void onFrameRendered();
    }

    private volatile boolean walkMode = false;
    private volatile boolean autoWalkEnabled = false;
    private volatile float walkSpeedMps = 2.5f;
    private volatile float[] walkEyePos = new float[] { 0f, 1.68f, 6f };
    private volatile OnFrameRenderedListener frameListener;
    private long lastFrameTimeNs = 0L;

    public void setOnFrameRenderedListener(OnFrameRenderedListener l) {
        this.frameListener = l;
    }

    public void setWalkMode(boolean enabled) {
        this.walkMode = enabled;
        if (!enabled) {
            this.autoWalkEnabled = false;
            return;
        }
        GlbMeshLoader.LoadedScene sc = loadedScene;
        if (sc != null) {
            float eyeY = sc.worldMin[1] + 1.68f;
            float cx = 0.5f * (sc.worldMin[0] + sc.worldMax[0]);
            float cz = sc.worldMax[2] + Math.max(1.5f, radius * 0.35f);
            walkEyePos = new float[] { cx, eyeY, cz };
            yawRad = 0f;
            pitchRad = 0f;
        }
        lastFrameTimeNs = System.nanoTime();
    }

    public boolean isWalkMode() { return walkMode; }
    public void setAutoWalk(boolean enabled) { this.autoWalkEnabled = enabled; }
    public boolean isAutoWalk() { return autoWalkEnabled; }
    public void setWalkSpeed(float mps) { this.walkSpeedMps = Math.max(0.5f, Math.min(20.0f, mps)); }
    public float getWalkSpeed() { return walkSpeedMps; }

    public void stepWalkElevation(float deltaMeters) {
        float[] e = walkEyePos;
        walkEyePos = new float[] { e[0], e[1] + deltaMeters, e[2] };
    }

    public float[] projectWorldToScreen(float[] worldPt) {
        if (worldPt == null || viewW <= 0 || viewH <= 0) return null;
        float[] clip = new float[4];
        synchronized (vp) {
            Matrix.multiplyMV(clip, 0, vp, 0, new float[] { worldPt[0], worldPt[1], worldPt[2], 1f }, 0);
        }
        if (clip[3] <= 1e-4f) return null;
        float ndcX = clip[0] / clip[3];
        float ndcY = clip[1] / clip[3];
        return new float[] { (ndcX + 1f) * 0.5f * viewW, (1f - ndcY) * 0.5f * viewH };
    }

    public void setScene(GlbMeshLoader.LoadedScene scene) {
        this.loadedScene = scene;
        this.pendingScene = scene;
    }

    public void setSelectedElementId(int elementId) {
        this.selectedElementId = elementId;
    }

    public void setSectionFraction(float frac) {
        this.sectionFraction = Math.max(0.05f, Math.min(1.0f, frac));
    }

    public void setGhostMode(boolean enabled) {
        this.ghostMode = enabled;
    }

    public void setSmartColorize(boolean enabled) {
        this.smartColorize = enabled;
    }

    public void setShowEdges(boolean enabled) {
        this.showEdges = enabled;
    }

    public void setOnCameraChangedListener(OnCameraChangedListener listener) {
        this.cameraListener = listener;
    }

    public void hideElement(int elementId) {
        hiddenElementIds.add(elementId);
        if (selectedElementId == elementId) selectedElementId = -1;
    }

    public void isolateElement(int elementId) {
        GlbMeshLoader.LoadedScene sc = loadedScene;
        if (sc == null) return;
        hiddenElementIds.clear();
        for (GlbMeshLoader.DrawPrimitive p : sc.primitives) {
            if (p.elementId != elementId) hiddenElementIds.add(p.elementId);
        }
        selectedElementId = elementId;
        zoomToElement(elementId);
    }

    public void showAllElements() {
        hiddenElementIds.clear();
    }

    public boolean hasHiddenElements() {
        return !hiddenElementIds.isEmpty();
    }

    public void zoomToElement(int elementId) {
        GlbMeshLoader.LoadedScene sc = loadedScene;
        if (sc == null) return;
        float mnX = Float.POSITIVE_INFINITY, mnY = Float.POSITIVE_INFINITY, mnZ = Float.POSITIVE_INFINITY;
        float mxX = Float.NEGATIVE_INFINITY, mxY = Float.NEGATIVE_INFINITY, mxZ = Float.NEGATIVE_INFINITY;
        boolean found = false;
        for (GlbMeshLoader.DrawPrimitive p : sc.primitives) {
            if (p.elementId != elementId) continue;
            found = true;
            mnX = Math.min(mnX, p.minB[0]); mnY = Math.min(mnY, p.minB[1]); mnZ = Math.min(mnZ, p.minB[2]);
            mxX = Math.max(mxX, p.maxB[0]); mxY = Math.max(mxY, p.maxB[1]); mxZ = Math.max(mxZ, p.maxB[2]);
        }
        if (!found) return;
        target = new float[] { 0.5f * (mnX + mxX), 0.5f * (mnY + mxY), 0.5f * (mnZ + mxZ) };
        float dx = mxX - mnX, dy = mxY - mnY, dz = mxZ - mnZ;
        float elemRadius = Math.max(0.45f, 0.5f * (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
        distScale = Math.max(0.35f, Math.min(4.0f, (elemRadius * 3.1f) / Math.max(0.5f, radius)));
    }

    public void setCameraPreset(String preset) {
        if ("top".equals(preset)) {
            yawRad = 0f;
            pitchRad = (float) Math.toRadians(82.0);
        } else if ("btm".equals(preset)) {
            yawRad = 0f;
            pitchRad = (float) Math.toRadians(-82.0);
        } else if ("front".equals(preset)) {
            yawRad = 0f;
            pitchRad = (float) Math.toRadians(6.0);
        } else if ("back".equals(preset)) {
            yawRad = (float) Math.PI;
            pitchRad = (float) Math.toRadians(6.0);
        } else if ("left".equals(preset)) {
            yawRad = (float) Math.toRadians(-90.0);
            pitchRad = (float) Math.toRadians(6.0);
        } else if ("right".equals(preset)) {
            yawRad = (float) Math.toRadians(90.0);
            pitchRad = (float) Math.toRadians(6.0);
        } else {
            yawRad = (float) Math.toRadians(36.0);
            pitchRad = (float) Math.toRadians(24.0);
        }
        distScale = 2.05f;
        target = new float[] { defaultTarget[0], defaultTarget[1], defaultTarget[2] };
    }

    public void resetCamera() {
        setCameraPreset("iso");
    }

    public float[] raycastSurfacePoint(float screenX, float screenY) {
        return raycastPoint(screenX, screenY);
    }

    /**
     * Resolves the exact perpendicular depth `z_anchor` under the 2-finger midpoint on gesture
     * start so 2-finger pan tracks the touched BIM surface at a 1:1 pixel ratio across all zooms.
     */
    public void beginTwoFingerPan(float midX, float midY) {
        float dist = radius * distScale;
        float[] hit = raycastPoint(midX, midY);
        if (hit != null) {
            float[] t = target;
            float cx = t[0] + (float) (dist * Math.cos(pitchRad) * Math.sin(yawRad));
            float cy = t[1] + (float) (dist * Math.sin(pitchRad));
            float cz = t[2] + (float) (dist * Math.cos(pitchRad) * Math.cos(yawRad));
            float fx = (t[0] - cx) / Math.max(1e-4f, dist);
            float fy = (t[1] - cy) / Math.max(1e-4f, dist);
            float fz = (t[2] - cz) / Math.max(1e-4f, dist);
            float zProj = (hit[0] - cx) * fx + (hit[1] - cy) * fy + (hit[2] - cz) * fz;
            panAnchorDepth = Math.max(dist * 0.15f, Math.min(dist * 2.5f, zProj));
        } else {
            panAnchorDepth = Math.max(0.25f, dist);
        }
    }

    /**
     * Unified 1:1 screen-space 2-finger pan + simultaneous pinch-zoom in one lockstep update
     * (updates `panAnchorDepth` immediately on zoom so finger-to-surface velocity stays 1:1).
     */
    public void applyTwoFingerPanAndZoom(float dxPx, float dyPx, float scaleFactor) {
        float h = Math.max(1f, viewH);
        float zAnchor = Math.max(0.25f, panAnchorDepth);
        float worldPerPx = (2f * zAnchor * (float) Math.tan(Math.toRadians(FOV_Y_DEG * 0.5))) / h;

        float rightX = (float) Math.cos(yawRad);
        float rightZ = (float) -Math.sin(yawRad);
        float upX = (float) (-Math.sin(pitchRad) * Math.sin(yawRad));
        float upY = (float) Math.cos(pitchRad);
        float upZ = (float) (-Math.sin(pitchRad) * Math.cos(yawRad));

        if (Math.abs(dxPx) > 1e-3f || Math.abs(dyPx) > 1e-3f) {
            float[] t = target;
            target = new float[] {
                t[0] - dxPx * worldPerPx * rightX + dyPx * worldPerPx * upX,
                t[1] + dyPx * worldPerPx * upY,
                t[2] - dxPx * worldPerPx * rightZ + dyPx * worldPerPx * upZ
            };
        }
        if (scaleFactor > 0.5f && scaleFactor < 2.0f && Math.abs(scaleFactor - 1f) > 0.001f) {
            float nextDistScale = Math.max(0.28f, Math.min(6.5f, distScale / scaleFactor));
            float appliedRatio = nextDistScale / Math.max(1e-4f, distScale);
            distScale = nextDistScale;
            panAnchorDepth = Math.max(0.25f, panAnchorDepth * appliedRatio);
        }
    }

    /**
     * Locks the effective orbit radius on touch-down to the actual 3D hit distance from pivot
     * so dragging moves the touched surface point at an exact 1:1 pixel ratio under the finger!
     */
    public void beginOrbitAt(float screenX, float screenY) {
        float[] hit = raycastPoint(screenX, screenY);
        if (hit != null) {
            float dx = hit[0] - target[0];
            float dy = hit[1] - target[1];
            float dz = hit[2] - target[2];
            float r = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            dragSurfaceRadius = Math.max(radius * 0.25f, Math.min(radius * 1.4f, r));
        } else {
            dragSurfaceRadius = radius * 0.65f;
        }
    }

    /**
     * Exact 1:1 screen-coupled spherical orbit: computes angular rotation from real viewport
     * height, camera vertical FOV, camera-to-surface depth, and touched point radius so the
     * 3D surface under the user's finger tracks at the exact same speed as the touch gesture.
     */
    public void orbitByPixels(float dxPx, float dyPx) {
        if (walkMode) {
            float lookRadPerPx = 0.0038f;
            yawRad -= dxPx * lookRadPerPx;
            pitchRad = Math.max((float) Math.toRadians(-80.0),
                    Math.min((float) Math.toRadians(80.0), pitchRad - dyPx * lookRadPerPx));
            return;
        }
        float h = Math.max(1f, viewH);
        float dist = radius * distScale;
        float rEff = Math.max(0.25f, dragSurfaceRadius);
        float zSurface = Math.max(dist * 0.25f, dist - rEff);
        float worldPerPx = (2f * zSurface * (float) Math.tan(Math.toRadians(FOV_Y_DEG * 0.5))) / h;
        float radPerPx = Math.max(0.0008f, Math.min(0.0075f, worldPerPx / rEff));

        yawRad -= dxPx * radPerPx;
        pitchRad = Math.max((float) Math.toRadians(-80.0),
                Math.min((float) Math.toRadians(84.0), pitchRad + dyPx * radPerPx));
    }

    /** Exact 1:1 screen-plane pan (2-finger drag moves world target pixel-for-pixel with fingers). */
    public void panByPixels(float dxPx, float dyPx) {
        float h = Math.max(1f, viewH);
        float dist = radius * distScale;
        float worldPerPx = (2f * dist * (float) Math.tan(Math.toRadians(FOV_Y_DEG * 0.5))) / h;

        float rightX = (float) Math.cos(yawRad);
        float rightZ = (float) -Math.sin(yawRad);
        float upX = (float) (-Math.sin(pitchRad) * Math.sin(yawRad));
        float upY = (float) Math.cos(pitchRad);
        float upZ = (float) (-Math.sin(pitchRad) * Math.cos(yawRad));

        float[] t = target;
        target = new float[] {
            t[0] - dxPx * worldPerPx * rightX + dyPx * worldPerPx * upX,
            t[1] + dyPx * worldPerPx * upY,
            t[2] - dxPx * worldPerPx * rightZ + dyPx * worldPerPx * upZ
        };
    }

    public void zoom(float factor) {
        distScale = Math.max(0.35f, Math.min(6.0f, distScale / factor));
    }

    /** Ray-casts against all visible triangles and returns the closest picked DrawPrimitive, or null. */
    public GlbMeshLoader.DrawPrimitive pickElementAt(float screenX, float screenY) {
        GlbMeshLoader.LoadedScene sc = loadedScene;
        if (sc == null || viewW <= 0 || viewH <= 0) return null;
        float[] ray = buildWorldRay(screenX, screenY);
        if (ray == null) return null;
        float ox = ray[0], oy = ray[1], oz = ray[2];
        float dx = ray[3], dy = ray[4], dz = ray[5];

        float cutY = currentSectionY(sc);
        float bestT = Float.POSITIVE_INFINITY;
        GlbMeshLoader.DrawPrimitive bestPrim = null;

        for (GlbMeshLoader.DrawPrimitive prim : sc.primitives) {
            if (hiddenElementIds.contains(prim.elementId)) continue;
            if (!rayIntersectsAabb(ox, oy, oz, dx, dy, dz, prim.minB, prim.maxB, bestT)) continue;
            float[] pos = prim.positions;
            int[] idx = prim.indices;
            for (int i = 0; i + 2 < idx.length; i += 3) {
                int a = idx[i] * 3, b = idx[i + 1] * 3, c = idx[i + 2] * 3;
                float t = rayTriangleHit(
                        ox, oy, oz, dx, dy, dz,
                        pos[a], pos[a + 1], pos[a + 2],
                        pos[b], pos[b + 1], pos[b + 2],
                        pos[c], pos[c + 1], pos[c + 2]);
                if (t > 0.05f && t < bestT) {
                    float hy = oy + dy * t;
                    if (hy <= cutY) {
                        bestT = t;
                        bestPrim = prim;
                    }
                }
            }
        }
        return bestPrim;
    }

    private float[] raycastPoint(float screenX, float screenY) {
        GlbMeshLoader.LoadedScene sc = loadedScene;
        if (sc == null || viewW <= 0 || viewH <= 0) return null;
        float[] ray = buildWorldRay(screenX, screenY);
        if (ray == null) return null;
        float ox = ray[0], oy = ray[1], oz = ray[2];
        float dx = ray[3], dy = ray[4], dz = ray[5];
        float cutY = currentSectionY(sc);
        float bestT = Float.POSITIVE_INFINITY;
        for (GlbMeshLoader.DrawPrimitive prim : sc.primitives) {
            if (hiddenElementIds.contains(prim.elementId)) continue;
            if (!rayIntersectsAabb(ox, oy, oz, dx, dy, dz, prim.minB, prim.maxB, bestT)) continue;
            float[] pos = prim.positions;
            int[] idx = prim.indices;
            for (int i = 0; i + 2 < idx.length; i += 3) {
                int a = idx[i] * 3, b = idx[i + 1] * 3, c = idx[i + 2] * 3;
                float t = rayTriangleHit(
                        ox, oy, oz, dx, dy, dz,
                        pos[a], pos[a + 1], pos[a + 2],
                        pos[b], pos[b + 1], pos[b + 2],
                        pos[c], pos[c + 1], pos[c + 2]);
                if (t > 0.005f && t < bestT && (oy + dy * t) <= cutY) bestT = t;
            }
        }
        if (bestT < Float.POSITIVE_INFINITY) {
            return new float[] { ox + dx * bestT, oy + dy * bestT, oz + dz * bestT };
        }
        return null;
    }

    private float[] buildWorldRay(float sx, float sy) {
        float[] inv = new float[16];
        synchronized (vp) {
            if (!Matrix.invertM(inv, 0, vp, 0)) return null;
        }
        float nx = (2f * sx) / viewW - 1f;
        float ny = 1f - (2f * sy) / viewH;
        float[] pNear = new float[4];
        float[] pFar = new float[4];
        Matrix.multiplyMV(pNear, 0, inv, 0, new float[] { nx, ny, -1f, 1f }, 0);
        Matrix.multiplyMV(pFar, 0, inv, 0, new float[] { nx, ny, 1f, 1f }, 0);
        if (Math.abs(pNear[3]) < 1e-6f || Math.abs(pFar[3]) < 1e-6f) return null;
        float ox = pNear[0] / pNear[3], oy = pNear[1] / pNear[3], oz = pNear[2] / pNear[3];
        float fx = pFar[0] / pFar[3], fy = pFar[1] / pFar[3], fz = pFar[2] / pFar[3];
        float dx = fx - ox, dy = fy - oy, dz = fz - oz;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1e-6f) return null;
        return new float[] { ox, oy, oz, dx / len, dy / len, dz / len };
    }

    private static boolean rayIntersectsAabb(
            float ox, float oy, float oz, float dx, float dy, float dz,
            float[] mn, float[] mx, float maxT
    ) {
        float tmin = 0f, tmax = maxT;
        float[] o = { ox, oy, oz }, d = { dx, dy, dz };
        for (int i = 0; i < 3; i++) {
            if (Math.abs(d[i]) < 1e-7f) {
                if (o[i] < mn[i] || o[i] > mx[i]) return false;
            } else {
                float invD = 1f / d[i];
                float t1 = (mn[i] - o[i]) * invD;
                float t2 = (mx[i] - o[i]) * invD;
                if (t1 > t2) { float tmp = t1; t1 = t2; t2 = tmp; }
                tmin = Math.max(tmin, t1);
                tmax = Math.min(tmax, t2);
                if (tmin > tmax) return false;
            }
        }
        return true;
    }

    private static float rayTriangleHit(
            float ox, float oy, float oz, float dx, float dy, float dz,
            float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz
    ) {
        float e1x = bx - ax, e1y = by - ay, e1z = bz - az;
        float e2x = cx - ax, e2y = cy - ay, e2z = cz - az;
        float hx = dy * e2z - dz * e2y;
        float hy = dz * e2x - dx * e2z;
        float hz = dx * e2y - dy * e2x;
        float a = e1x * hx + e1y * hy + e1z * hz;
        if (Math.abs(a) < 1e-6f) return -1f;
        float f = 1f / a;
        float sx = ox - ax, sy = oy - ay, sz = oz - az;
        float u = f * (sx * hx + sy * hy + sz * hz);
        if (u < 0f || u > 1f) return -1f;
        float qx = sy * e1z - sz * e1y;
        float qy = sz * e1x - sx * e1z;
        float qz = sx * e1y - sy * e1x;
        float v = f * (dx * qx + dy * qy + dz * qz);
        if (v < 0f || u + v > 1f) return -1f;
        float t = f * (e2x * qx + e2y * qy + e2z * qz);
        return t > 1e-4f ? t : -1f;
    }

    private float currentSectionY(GlbMeshLoader.LoadedScene sc) {
        if (sectionFraction >= 0.995f || sc == null) return 1e6f;
        float minY = sc.worldMin[1];
        float maxY = sc.worldMax[1];
        return minY + (maxY - minY) * sectionFraction;
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES30.glClearColor(0.949f, 0.961f, 0.976f, 1.0f);
        GLES30.glEnable(GLES30.GL_DEPTH_TEST);
        GLES30.glEnable(GLES30.GL_BLEND);
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA);
        GLES30.glEnable(GLES30.GL_POLYGON_OFFSET_FILL);
        GLES30.glPolygonOffset(1.2f, 1.2f);

        int vs = compile(GLES30.GL_VERTEX_SHADER, VS_SRC);
        int fs = compile(GLES30.GL_FRAGMENT_SHADER, FS_SRC);
        program = GLES30.glCreateProgram();
        GLES30.glAttachShader(program, vs);
        GLES30.glAttachShader(program, fs);
        GLES30.glLinkProgram(program);
        uMvpLoc = GLES30.glGetUniformLocation(program, "uMvp");
        uModelLoc = GLES30.glGetUniformLocation(program, "uModel");
        uColorLoc = GLES30.glGetUniformLocation(program, "uColor");
        uCamPosLoc = GLES30.glGetUniformLocation(program, "uCamPos");
        uSectionYLoc = GLES30.glGetUniformLocation(program, "uSectionY");
        uGhostAlphaLoc = GLES30.glGetUniformLocation(program, "uGhostAlpha");

        int evs = compile(GLES30.GL_VERTEX_SHADER, EDGE_VS_SRC);
        int efs = compile(GLES30.GL_FRAGMENT_SHADER, EDGE_FS_SRC);
        edgeProgram = GLES30.glCreateProgram();
        GLES30.glAttachShader(edgeProgram, evs);
        GLES30.glAttachShader(edgeProgram, efs);
        GLES30.glLinkProgram(edgeProgram);
        uEdgeMvpLoc = GLES30.glGetUniformLocation(edgeProgram, "uMvp");
        uEdgeModelLoc = GLES30.glGetUniformLocation(edgeProgram, "uModel");
        uEdgeCamPosLoc = GLES30.glGetUniformLocation(edgeProgram, "uCamPos");
        uEdgeColorLoc = GLES30.glGetUniformLocation(edgeProgram, "uColor");
        uEdgeSectionYLoc = GLES30.glGetUniformLocation(edgeProgram, "uSectionY");

        Matrix.setIdentityM(model, 0);
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int w, int h) {
        viewW = Math.max(1, w);
        viewH = Math.max(1, h);
        GLES30.glViewport(0, 0, viewW, viewH);
        float aspect = (float) viewW / viewH;
        Matrix.perspectiveM(proj, 0, FOV_Y_DEG, aspect, 0.1f, 5000f);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        GlbMeshLoader.LoadedScene incoming = pendingScene;
        if (incoming != null) {
            pendingScene = null;
            uploadScene(incoming);
        }

        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT | GLES30.GL_DEPTH_BUFFER_BIT);
        if (gpuMeshes.isEmpty()) return;

        long nowNs = System.nanoTime();
        float dtSec = (lastFrameTimeNs > 0L) ? Math.min(0.05f, Math.max(0.001f, (nowNs - lastFrameTimeNs) * 1e-9f)) : 0.016f;
        lastFrameTimeNs = nowNs;

        float cx, cy, cz, tx, ty, tz;
        if (walkMode) {
            // Gaze vector in GL Y-up space: forward = (-cos(pitch)*sin(yaw), sin(pitch), -cos(pitch)*cos(yaw))
            float fx = (float) (-Math.cos(pitchRad) * Math.sin(yawRad));
            float fy = (float) (Math.sin(pitchRad));
            float fz = (float) (-Math.cos(pitchRad) * Math.cos(yawRad));
            if (autoWalkEnabled) {
                float step = walkSpeedMps * dtSec;
                float[] e = walkEyePos;
                walkEyePos = new float[] { e[0] + fx * step, e[1] + fy * step, e[2] + fz * step };
            }
            float[] e = walkEyePos;
            cx = e[0]; cy = e[1]; cz = e[2];
            tx = cx + fx * 4.0f;
            ty = cy + fy * 4.0f;
            tz = cz + fz * 4.0f;
            target = new float[] { tx, ty, tz };
        } else {
            float[] t = target;
            float dist = radius * distScale;
            cx = t[0] + (float) (dist * Math.cos(pitchRad) * Math.sin(yawRad));
            cy = t[1] + (float) (dist * Math.sin(pitchRad));
            cz = t[2] + (float) (dist * Math.cos(pitchRad) * Math.cos(yawRad));
            tx = t[0]; ty = t[1]; tz = t[2];
        }

        Matrix.setLookAtM(view, 0, cx, cy, cz, tx, ty, tz, 0f, 1f, 0f);
        synchronized (vp) {
            Matrix.multiplyMM(vp, 0, proj, 0, view, 0);
            Matrix.multiplyMM(mvp, 0, vp, 0, model, 0);
        }

        OnFrameRenderedListener fl = frameListener;
        if (fl != null) fl.onFrameRendered();

        float curYaw = yawRad;
        float curPitch = pitchRad;
        OnCameraChangedListener camCb = cameraListener;
        if (camCb != null && (Float.isNaN(lastReportedYaw)
                || Math.abs(curYaw - lastReportedYaw) > 0.005f
                || Math.abs(curPitch - lastReportedPitch) > 0.005f)) {
            lastReportedYaw = curYaw;
            lastReportedPitch = curPitch;
            camCb.onCameraChanged(curYaw, curPitch);
        }

        float cutY = currentSectionY(loadedScene);
        int selId = selectedElementId;
        boolean ghost = ghostMode;
        boolean colorize = smartColorize;

        // Pass 0: Subtle architectural studio reference ground grid
        if (gridVao != 0 && gridVertexCount > 0) {
            GLES30.glUseProgram(edgeProgram);
            GLES30.glUniformMatrix4fv(uEdgeMvpLoc, 1, false, mvp, 0);
            GLES30.glUniformMatrix4fv(uEdgeModelLoc, 1, false, model, 0);
            GLES30.glUniform3f(uEdgeCamPosLoc, cx, cy, cz);
            GLES30.glUniform1f(uEdgeSectionYLoc, 1e6f);
            GLES30.glUniform4fv(uEdgeColorLoc, 1, GRID_COLOR, 0);
            GLES30.glDepthMask(false);
            GLES30.glBindVertexArray(gridVao);
            GLES30.glDrawArrays(GLES30.GL_LINES, 0, gridVertexCount);
            GLES30.glBindVertexArray(0);
            GLES30.glDepthMask(true);
        }

        GLES30.glUseProgram(program);
        GLES30.glUniformMatrix4fv(uMvpLoc, 1, false, mvp, 0);
        GLES30.glUniformMatrix4fv(uModelLoc, 1, false, model, 0);
        GLES30.glUniform3f(uCamPosLoc, cx, cy, cz);
        GLES30.glUniform1f(uSectionYLoc, cutY);

        // Pass 1: Selected element (always opaque electric blue) + non-translucent meshes
        GLES30.glDepthMask(true);
        for (GpuMesh m : gpuMeshes) {
            if (hiddenElementIds.contains(m.elementId)) continue;
            boolean isSel = (m.elementId == selId);
            float[] baseC = colorize ? m.smartColor : m.color;
            if (!isSel && (ghost || baseC[3] < 0.98f)) continue;
            GLES30.glUniform1f(uGhostAlphaLoc, 1.0f);
            GLES30.glUniform4fv(uColorLoc, 1, isSel ? SELECT_COLOR : baseC, 0);
            drawMesh(m);
        }

        // Pass 1.5: Crisp architectural B-Rep crease edge outlines (strict 7.5 mm view-space bias)
        if (showEdges) {
            GLES30.glUseProgram(edgeProgram);
            GLES30.glUniformMatrix4fv(uEdgeMvpLoc, 1, false, mvp, 0);
            GLES30.glUniformMatrix4fv(uEdgeModelLoc, 1, false, model, 0);
            GLES30.glUniform3f(uEdgeCamPosLoc, cx, cy, cz);
            GLES30.glUniform1f(uEdgeSectionYLoc, cutY);
            GLES30.glLineWidth(1.4f);
            GLES30.glDepthMask(false);
            for (GpuMesh m : gpuMeshes) {
                if (m.edgeIndexCount <= 0 || hiddenElementIds.contains(m.elementId)) continue;
                boolean isSel = (m.elementId == selId);
                if (isSel) {
                    GLES30.glUniform4fv(uEdgeColorLoc, 1, EDGE_COLOR_SELECTED, 0);
                } else if (ghost) {
                    GLES30.glUniform4f(uEdgeColorLoc, 0.15f, 0.22f, 0.34f, 0.28f);
                } else {
                    GLES30.glUniform4fv(uEdgeColorLoc, 1, EDGE_COLOR_OPAQUE, 0);
                }
                GLES30.glBindVertexArray(m.edgeVao);
                GLES30.glDrawElements(GLES30.GL_LINES, m.edgeIndexCount, GLES30.GL_UNSIGNED_INT, 0);
            }
            GLES30.glBindVertexArray(0);
            GLES30.glDepthMask(true);
        }

        // Pass 2: Translucent glass / Ghost X-Ray meshes
        GLES30.glUseProgram(program);
        GLES30.glDepthMask(false);
        for (GpuMesh m : gpuMeshes) {
            if (hiddenElementIds.contains(m.elementId)) continue;
            boolean isSel = (m.elementId == selId);
            float[] baseC = colorize ? m.smartColor : m.color;
            if (isSel || (!ghost && baseC[3] >= 0.98f)) continue;
            GLES30.glUniform1f(uGhostAlphaLoc, ghost ? 0.24f : 1.0f);
            GLES30.glUniform4fv(uColorLoc, 1, baseC, 0);
            drawMesh(m);
        }
        GLES30.glDepthMask(true);
    }

    private void drawMesh(GpuMesh m) {
        GLES30.glBindVertexArray(m.vao);
        GLES30.glDrawElements(GLES30.GL_TRIANGLES, m.indexCount, GLES30.GL_UNSIGNED_INT, 0);
        GLES30.glBindVertexArray(0);
    }

    private void uploadScene(GlbMeshLoader.LoadedScene scene) {
        gpuMeshes.clear();
        hiddenElementIds.clear();
        defaultTarget = new float[] { scene.center[0], scene.center[1], scene.center[2] };
        target = new float[] { scene.center[0], scene.center[1], scene.center[2] };
        radius = scene.radius;
        uploadStudioGroundGrid(scene);

        for (GlbMeshLoader.DrawPrimitive prim : scene.primitives) {
            GpuMesh gm = new GpuMesh();
            gm.elementId = prim.elementId;
            gm.category = prim.category != null ? prim.category : "Element";
            gm.minB = prim.minB;
            gm.maxB = prim.maxB;
            gm.color = prim.baseColorRgba;
            gm.smartColor = categorySmartColor(gm.category);
            gm.indexCount = prim.indices.length;

            int[] vaoArr = new int[1];
            int[] bufs = new int[3];
            GLES30.glGenVertexArrays(1, vaoArr, 0);
            GLES30.glGenBuffers(3, bufs, 0);
            gm.vao = vaoArr[0]; gm.vboPos = bufs[0]; gm.vboNorm = bufs[1]; gm.ibo = bufs[2];

            GLES30.glBindVertexArray(gm.vao);

            FloatBuffer pb = ByteBuffer.allocateDirect(prim.positions.length * 4)
                    .order(ByteOrder.nativeOrder()).asFloatBuffer();
            pb.put(prim.positions).position(0);
            GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, gm.vboPos);
            GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, prim.positions.length * 4, pb, GLES30.GL_STATIC_DRAW);
            GLES30.glEnableVertexAttribArray(0);
            GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, 0);

            FloatBuffer nb = ByteBuffer.allocateDirect(prim.normals.length * 4)
                    .order(ByteOrder.nativeOrder()).asFloatBuffer();
            nb.put(prim.normals).position(0);
            GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, gm.vboNorm);
            GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, prim.normals.length * 4, nb, GLES30.GL_STATIC_DRAW);
            GLES30.glEnableVertexAttribArray(1);
            GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, 0, 0);

            IntBuffer ib = ByteBuffer.allocateDirect(prim.indices.length * 4)
                    .order(ByteOrder.nativeOrder()).asIntBuffer();
            ib.put(prim.indices).position(0);
            GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, gm.ibo);
            GLES30.glBufferData(GLES30.GL_ELEMENT_ARRAY_BUFFER, prim.indices.length * 4, ib, GLES30.GL_STATIC_DRAW);

            GLES30.glBindVertexArray(0);

            // Architectural B-Rep crease edge line buffer sharing the same vertex positions
            if (prim.edgeIndices != null && prim.edgeIndices.length >= 2) {
                gm.edgeIndexCount = prim.edgeIndices.length;
                int[] eVao = new int[1];
                int[] eBuf = new int[1];
                GLES30.glGenVertexArrays(1, eVao, 0);
                GLES30.glGenBuffers(1, eBuf, 0);
                gm.edgeVao = eVao[0];
                gm.edgeIbo = eBuf[0];
                GLES30.glBindVertexArray(gm.edgeVao);
                GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, gm.vboPos);
                GLES30.glEnableVertexAttribArray(0);
                GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, 0);
                IntBuffer eib = ByteBuffer.allocateDirect(prim.edgeIndices.length * 4)
                        .order(ByteOrder.nativeOrder()).asIntBuffer();
                eib.put(prim.edgeIndices).position(0);
                GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, gm.edgeIbo);
                GLES30.glBufferData(GLES30.GL_ELEMENT_ARRAY_BUFFER, prim.edgeIndices.length * 4, eib, GLES30.GL_STATIC_DRAW);
                GLES30.glBindVertexArray(0);
            }

            gpuMeshes.add(gm);
        }
    }

    private void uploadStudioGroundGrid(GlbMeshLoader.LoadedScene scene) {
        float halfSpan = Math.max(12f, (float) Math.ceil(scene.radius * 2.2f / STUDIO_GRID_STEP_METERS) * STUDIO_GRID_STEP_METERS);
        int steps = (int) (halfSpan / STUDIO_GRID_STEP_METERS);
        float y = scene.worldMin[1] - 0.02f;
        float cx = scene.center[0];
        float cz = scene.center[2];
        int lineCount = (steps * 2 + 1) * 2;
        float[] verts = new float[lineCount * 6];
        int o = 0;
        for (int s = -steps; s <= steps; s++) {
            float d = s * STUDIO_GRID_STEP_METERS;
            verts[o++] = cx - halfSpan; verts[o++] = y; verts[o++] = cz + d;
            verts[o++] = cx + halfSpan; verts[o++] = y; verts[o++] = cz + d;
            verts[o++] = cx + d; verts[o++] = y; verts[o++] = cz - halfSpan;
            verts[o++] = cx + d; verts[o++] = y; verts[o++] = cz + halfSpan;
        }
        gridVertexCount = lineCount * 2;
        int[] va = new int[1];
        int[] vb = new int[1];
        GLES30.glGenVertexArrays(1, va, 0);
        GLES30.glGenBuffers(1, vb, 0);
        gridVao = va[0];
        gridVbo = vb[0];
        GLES30.glBindVertexArray(gridVao);
        FloatBuffer fb = ByteBuffer.allocateDirect(verts.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        fb.put(verts).position(0);
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, gridVbo);
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, verts.length * 4, fb, GLES30.GL_STATIC_DRAW);
        GLES30.glEnableVertexAttribArray(0);
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, 0);
        GLES30.glBindVertexArray(0);
    }

    private static float[] categorySmartColor(String cat) {
        String u = cat.toUpperCase();
        if (u.contains("WALL")) return new float[] { 0.14f, 0.39f, 0.92f, 1.0f };
        if (u.contains("SLAB") || u.contains("FLOOR")) return new float[] { 0.06f, 0.72f, 0.50f, 1.0f };
        if (u.contains("ROOF")) return new float[] { 0.96f, 0.62f, 0.04f, 1.0f };
        if (u.contains("WINDOW") || u.contains("GLAZ")) return new float[] { 0.02f, 0.71f, 0.83f, 0.55f };
        if (u.contains("DOOR")) return new float[] { 0.85f, 0.47f, 0.02f, 1.0f };
        if (u.contains("STAIR") || u.contains("COLUMN") || u.contains("BEAM")) return new float[] { 0.49f, 0.23f, 0.93f, 1.0f };
        return new float[] { 0.93f, 0.28f, 0.60f, 1.0f };
    }

    private static int compile(int type, String src) {
        int s = GLES30.glCreateShader(type);
        GLES30.glShaderSource(s, src);
        GLES30.glCompileShader(s);
        return s;
    }
}
