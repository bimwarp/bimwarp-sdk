package com.bimwarp.sdk.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Verbatim Android port of Bimwarp Native Viewer's `viewcube.rs` & `axis_triad.rs`.
 *
 * - ViewCube: Thick matte architectural compass ring band, grounded square contact shadow,
 *   true 3D perspective-skewed planar `N / E / S / W` letters (depth-occluded behind cube),
 *   luminous pearl-white to soft cool-grey gradient faces with affine 3D face typography,
 *   ZERO solid face borders, ONLY crisp 3D dashed wireframe edges drawn on top, and `0.68`
 *   idle opacity lifting to `1.0` when touched.
 * - AxisTriadView: Exact Native Viewer `+X` Blue `#2563EB`, `+Y` Green `#16A34A`, `+Z` Red `#EF4444`,
 *   central slate hub `#475569`, cylindrical rods + sharp conical arrowheads, crisp inverted white
 *   circular badges with `2.1dp` colored ring & bold colored letter, subtle negative `-X/-Y/-Z`
 *   caps, and tap-to-snap camera alignment.
 */
public final class BimwarpViewCubeView extends View {

    public interface PresetListener {
        void onSelectPreset(String preset);
    }

    public interface OrbitListener {
        void onOrbitDelta(float dxPx, float dyPx);
    }

    private static final float RING_Z = -1.03f;
    private static final float RING_MID_R = 2.15f;
    private static final int RING_STEPS = 56;
    private static final float IDLE_ALPHA = 0.68f;
    /** Touch travel threshold (dp) separating tap-to-snap from orbit drag. */
    private static final float DRAG_SLOP_DP = 6f;
    /** Fraction of view diameter claiming single-finger ViewCube touches; outside passes through. */
    private static final float ACTIVE_HIT_RADIUS_RATIO = 0.44f;
    /** Hit radius (dp) around planar N/E/S/W compass ring letters. */
    private static final float CARDINAL_HIT_RADIUS_DP = 18f;
    /** Sentinel indicating no active single-finger drag pointer. */
    private static final int INVALID_POINTER_ID = MotionEvent.INVALID_POINTER_ID;

    private static final class CubeFace {
        final String label;
        final String preset;
        final float[] normal;
        final float[] uVec;
        final float[] vVec;
        final float shade;

        CubeFace(String label, String preset, float[] normal, float[] uVec, float[] vVec, float shade) {
            this.label = label;
            this.preset = preset;
            this.normal = normal;
            this.uVec = uVec;
            this.vVec = vVec;
            this.shade = shade;
        }
    }

    // Z-up BIM coordinates matching Native Viewer `viewcube.rs`
    private static final CubeFace[] FACES = {
        new CubeFace("TOP",   "top",   new float[]{ 0,  0,  1}, new float[]{ 1,  0,  0}, new float[]{ 0,  1,  0}, 1.000f),
        new CubeFace("BTM",   "btm",   new float[]{ 0,  0, -1}, new float[]{ 1,  0,  0}, new float[]{ 0, -1,  0}, 0.885f),
        new CubeFace("FRONT", "front", new float[]{ 0, -1,  0}, new float[]{ 1,  0,  0}, new float[]{ 0,  0,  1}, 0.975f),
        new CubeFace("BACK",  "back",  new float[]{ 0,  1,  0}, new float[]{-1,  0,  0}, new float[]{ 0,  0,  1}, 0.935f),
        new CubeFace("RIGHT", "right", new float[]{ 1,  0,  0}, new float[]{ 0,  1,  0}, new float[]{ 0,  0,  1}, 0.925f),
        new CubeFace("LEFT",  "left",  new float[]{-1,  0,  0}, new float[]{ 0, -1,  0}, new float[]{ 0,  0,  1}, 0.955f),
    };

    private static final float[][][] CUBE_EDGES = {
        {{-1, -1, -1}, { 1, -1, -1}}, {{ 1, -1, -1}, { 1,  1, -1}},
        {{ 1,  1, -1}, {-1,  1, -1}}, {{-1,  1, -1}, {-1, -1, -1}},
        {{-1, -1,  1}, { 1, -1,  1}}, {{ 1, -1,  1}, { 1,  1,  1}},
        {{ 1,  1,  1}, {-1,  1,  1}}, {{-1,  1,  1}, {-1, -1,  1}},
        {{-1, -1, -1}, {-1, -1,  1}}, {{ 1, -1, -1}, { 1, -1,  1}},
        {{ 1,  1, -1}, { 1,  1,  1}}, {{-1,  1, -1}, {-1,  1,  1}},
    };

    private static final class CardinalDef {
        final String letter;
        final String preset;
        final float[] pos;
        final float[] uTan;
        final float[] vTan;

        CardinalDef(String letter, String preset, float[] pos, float[] uTan, float[] vTan) {
            this.letter = letter;
            this.preset = preset;
            this.pos = pos;
            this.uTan = uTan;
            this.vTan = vTan;
        }
    }

    private static final CardinalDef[] CARDINALS = {
        new CardinalDef("N", "back",  new float[]{ 0,  RING_MID_R, RING_Z + 0.01f}, new float[]{-1,  0, 0}, new float[]{ 0,  1, 0}),
        new CardinalDef("S", "front", new float[]{ 0, -RING_MID_R, RING_Z + 0.01f}, new float[]{ 1,  0, 0}, new float[]{ 0, -1, 0}),
        new CardinalDef("E", "right", new float[]{ RING_MID_R,  0, RING_Z + 0.01f}, new float[]{ 0,  1, 0}, new float[]{ 1,  0, 0}),
        new CardinalDef("W", "left",  new float[]{-RING_MID_R,  0, RING_Z + 0.01f}, new float[]{ 0, -1, 0}, new float[]{-1,  0, 0}),
    };

    private final float density;
    private final PresetListener listener;
    private OrbitListener orbitListener;
    private float yawRad = (float) Math.toRadians(36.0);
    private float pitchRad = (float) Math.toRadians(24.0);
    private boolean pressed = false;
    private boolean dragging = false;
    private int activePointerId = INVALID_POINTER_ID;
    private float downX, downY, prevX, prevY;

    public void setOrbitListener(OrbitListener l) { this.orbitListener = l; }

    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint facePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dashEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cardinalPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private static final class VisibleFaceHit {
        final CubeFace face;
        final float depth;
        final float[] xs = new float[4];
        final float[] ys = new float[4];
        VisibleFaceHit(CubeFace f, float d) { face = f; depth = d; }
    }

    private final List<VisibleFaceHit> lastFaces = new ArrayList<>();
    private final float[][] lastCardHits = new float[4][2];

    public BimwarpViewCubeView(Context ctx, PresetListener listener) {
        super(ctx);
        this.density = ctx.getResources().getDisplayMetrics().density;
        this.listener = listener;

        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeJoin(Paint.Join.ROUND);

        shadowPaint.setStyle(Paint.Style.FILL);
        facePaint.setStyle(Paint.Style.FILL);

        dashEdgePaint.setStyle(Paint.Style.STROKE);
        dashEdgePaint.setStrokeWidth(1.1f * density);
        dashEdgePaint.setPathEffect(new DashPathEffect(new float[]{3.8f * density, 2.5f * density}, 0f));

        textPaint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);

        cardinalPaint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        cardinalPaint.setTextAlign(Paint.Align.CENTER);
        cardinalPaint.setTextSize(17f);
    }

    public void updateCamera(float yawRad, float pitchRad) {
        if (Math.abs(this.yawRad - yawRad) < 1e-3f && Math.abs(this.pitchRad - pitchRad) < 1e-3f) return;
        this.yawRad = yawRad;
        this.pitchRad = pitchRad;
        postInvalidateOnAnimation();
    }

    /** Computes Z-up BIM camera basis (right, up, fwd) from GL renderer yaw/pitch. */
    static void computeCameraBasis(float yawRad, float pitchRad, float[] right, float[] up, float[] fwd) {
        // GL camera eye direction in GL (X=East, Y=Up, Z=South):
        //   eye_gl = (cos(p)*sin(y), sin(p), cos(p)*cos(y))
        // Mapped to BIM Z-up (X=East, Y=North=-Z_gl, Z=Up=Y_gl):
        float cp = (float) Math.cos(pitchRad);
        float sp = (float) Math.sin(pitchRad);
        float sy = (float) Math.sin(yawRad);
        float cy = (float) Math.cos(yawRad);
        // fwd points FROM camera TOWARD target (= -eye_bim)
        float fx = -cp * sy;
        float fy =  cp * cy;
        float fz = -sp;
        // right = normalize(fwd x WorldZ) = (cy, sy, 0)
        float rx =  cy;
        float ry =  sy;
        float rz =  0f;
        // up = right x fwd
        float ux = ry * fz - rz * fy;
        float uy = rz * fx - rx * fz;
        float uz = rx * fy - ry * fx;
        right[0] = rx; right[1] = ry; right[2] = rz;
        up[0] = ux;    up[1] = uy;    up[2] = uz;
        fwd[0] = fx;   fwd[1] = fy;   fwd[2] = fz;
    }

    private static void projectPt(float px, float py, float pz,
                                  float[] right, float[] up, float[] fwd,
                                  float cx, float cy, float scale, float[] out) {
        float x = px * right[0] + py * right[1] + pz * right[2];
        float y = px * up[0]    + py * up[1]    + pz * up[2];
        float depth = -(px * fwd[0] + py * fwd[1] + pz * fwd[2]);
        float persp = 1.0f / Math.max(0.55f, 1.0f - depth * 0.118f);
        out[0] = cx + x * scale * persp;
        out[1] = cy - y * scale * persp;
        out[2] = depth;
    }

    private static int mulAlpha(int baseAlpha, float mul) {
        return Math.max(0, Math.min(255, Math.round(baseAlpha * mul)));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float size = Math.min(getWidth(), getHeight());
        if (size <= 4f) return;
        float cx = getWidth() * 0.5f;
        float cy = getHeight() * 0.48f;
        float scale = size * 0.172f;
        float alphaMul = pressed ? 1.0f : IDLE_ALPHA;

        float[] right = new float[3], up = new float[3], fwd = new float[3];
        computeCameraBasis(yawRad, pitchRad, right, up, fwd);
        float[] pt = new float[3];

        // 1. Thick matte compass ring band (exact `viewcube.rs` geometry & color)
        Path ringPath = new Path();
        for (int i = 0; i < RING_STEPS; i++) {
            float ang = (float) ((i / (double) RING_STEPS) * Math.PI * 2.0);
            projectPt((float) Math.cos(ang) * RING_MID_R, (float) Math.sin(ang) * RING_MID_R, RING_Z,
                    right, up, fwd, cx, cy, scale, pt);
            if (i == 0) ringPath.moveTo(pt[0], pt[1]);
            else ringPath.lineTo(pt[0], pt[1]);
        }
        ringPath.close();
        ringPaint.setColor(Color.argb(mulAlpha(146, alphaMul), 178, 186, 196));
        ringPaint.setStrokeWidth(size * 0.10f);
        canvas.drawPath(ringPath, ringPaint);

        // Grounded cube-footprint soft contact shadow right under cube base
        float[][] shCorners = {{-1.05f, -1.05f}, {1.05f, -1.05f}, {1.05f, 1.05f}, {-1.05f, 1.05f}};
        Path shPath = new Path();
        for (int i = 0; i < 4; i++) {
            projectPt(shCorners[i][0], shCorners[i][1], RING_Z + 0.02f, right, up, fwd, cx, cy, scale, pt);
            if (i == 0) shPath.moveTo(pt[0], pt[1]);
            else shPath.lineTo(pt[0], pt[1]);
        }
        shPath.close();
        shadowPaint.setColor(Color.argb(mulAlpha(74, alphaMul), 62, 72, 86));
        canvas.drawPath(shPath, shadowPaint);

        // Back-half planar N/E/S/W cardinal letters (occluded behind cube)
        for (int i = 0; i < CARDINALS.length; i++) {
            CardinalDef cd = CARDINALS[i];
            projectPt(cd.pos[0], cd.pos[1], cd.pos[2], right, up, fwd, cx, cy, scale, pt);
            lastCardHits[i][0] = pt[0];
            lastCardHits[i][1] = pt[1];
            if (pt[2] < 0f) {
                drawPlanarCardinal(canvas, cd, right, up, fwd, cx, cy, scale, alphaMul);
            }
        }

        // 2. Visible Solid Cube Faces with Luminous Pearl-Silver Gradients & 3D Perspective Text
        lastFaces.clear();
        for (CubeFace f : FACES) {
            float viewDot = -(f.normal[0] * fwd[0] + f.normal[1] * fwd[1] + f.normal[2] * fwd[2]);
            if (viewDot <= 0.015f) continue;
            float[][] signs = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
            VisibleFaceHit hit = new VisibleFaceHit(f, 0f);
            float sumD = 0f;
            for (int k = 0; k < 4; k++) {
                float sx = f.normal[0] + signs[k][0] * f.uVec[0] + signs[k][1] * f.vVec[0];
                float sy = f.normal[1] + signs[k][0] * f.uVec[1] + signs[k][1] * f.vVec[1];
                float sz = f.normal[2] + signs[k][0] * f.uVec[2] + signs[k][1] * f.vVec[2];
                projectPt(sx, sy, sz, right, up, fwd, cx, cy, scale, pt);
                hit.xs[k] = pt[0];
                hit.ys[k] = pt[1];
                sumD += pt[2];
            }
            VisibleFaceHit finalHit = new VisibleFaceHit(f, sumD * 0.25f);
            System.arraycopy(hit.xs, 0, finalHit.xs, 0, 4);
            System.arraycopy(hit.ys, 0, finalHit.ys, 0, 4);
            lastFaces.add(finalHit);
        }
        Collections.sort(lastFaces, Comparator.comparingDouble(a -> a.depth));

        float[] pC = new float[3], pU = new float[3], pV = new float[3];
        for (VisibleFaceHit vf : lastFaces) {
            float minY = Math.min(Math.min(vf.ys[0], vf.ys[1]), Math.min(vf.ys[2], vf.ys[3]));
            float maxY = Math.max(Math.max(vf.ys[0], vf.ys[1]), Math.max(vf.ys[2], vf.ys[3]));
            float sh = vf.face.shade;
            int hi = Math.min(255, Math.round(252f * sh));
            int lo = Math.min(255, Math.round(220f * sh));
            int topCol = Color.argb(mulAlpha(255, alphaMul), hi, Math.min(255, hi + 1), Math.min(255, hi + 2));
            int botCol = Color.argb(mulAlpha(255, alphaMul), lo, Math.min(255, lo + 2), Math.min(255, lo + 5));

            Path fp = new Path();
            fp.moveTo(vf.xs[0], vf.ys[0]);
            fp.lineTo(vf.xs[1], vf.ys[1]);
            fp.lineTo(vf.xs[2], vf.ys[2]);
            fp.lineTo(vf.xs[3], vf.ys[3]);
            fp.close();
            facePaint.setShader(new LinearGradient(cx, minY, cx, Math.max(minY + 1f, maxY), topCol, botCol, Shader.TileMode.CLAMP));
            canvas.drawPath(fp, facePaint);

            // True 3D perspective-aligned face typography via affine Canvas Matrix
            CubeFace f = vf.face;
            projectPt(f.normal[0], f.normal[1], f.normal[2], right, up, fwd, cx, cy, scale, pC);
            projectPt(f.normal[0] + f.uVec[0], f.normal[1] + f.uVec[1], f.normal[2] + f.uVec[2], right, up, fwd, cx, cy, scale, pU);
            projectPt(f.normal[0] - f.vVec[0], f.normal[1] - f.vVec[1], f.normal[2] - f.vVec[2], right, up, fwd, cx, cy, scale, pV);
            float ux = pU[0] - pC[0], uy = pU[1] - pC[1];
            float vx = pV[0] - pC[0], vy = pV[1] - pC[1];
            if (Math.abs(ux * vy - uy * vx) > 2.0f) {
                float halfTex = 256f;
                float fontPx = f.label.length() >= 5 ? 134f : (f.label.length() == 4 ? 152f : 158f);
                float sxCond = f.label.length() >= 5 ? 0.84f : (f.label.length() == 4 ? 0.90f : 1.0f);
                Matrix m = new Matrix();
                m.setValues(new float[]{
                    (ux / halfTex) * sxCond, vx / halfTex, pC[0],
                    (uy / halfTex) * sxCond, vy / halfTex, pC[1],
                    0f, 0f, 1f
                });
                canvas.save();
                canvas.concat(m);
                textPaint.setTextSize(fontPx);
                textPaint.setColor(Color.argb(mulAlpha(255, alphaMul), 82, 92, 104));
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                float baseline = -(fm.ascent + fm.descent) * 0.5f;
                canvas.drawText(f.label, 0f, baseline, textPaint);
                canvas.restore();
            }
        }

        // 3. Crisp 3D Dashed Cube Edges (ZERO harsh solid borders - matches Native Viewer!)
        dashEdgePaint.setColor(Color.argb(mulAlpha(224, alphaMul), 92, 102, 114));
        float[] pa = new float[3], pb = new float[3];
        for (float[][] e : CUBE_EDGES) {
            float mx = 0.5f * (e[0][0] + e[1][0]);
            float my = 0.5f * (e[0][1] + e[1][1]);
            float mz = 0.5f * (e[0][2] + e[1][2]);
            // Only draw visible front-facing cube edges (at least one adjacent face faces camera)
            boolean visible = false;
            if (Math.abs(mx) > 0.5f && (mx * -fwd[0]) > -0.05f) visible = true;
            if (Math.abs(my) > 0.5f && (my * -fwd[1]) > -0.05f) visible = true;
            if (Math.abs(mz) > 0.5f && (mz * -fwd[2]) > -0.05f) visible = true;
            if (!visible) continue;
            projectPt(e[0][0], e[0][1], e[0][2], right, up, fwd, cx, cy, scale, pa);
            projectPt(e[1][0], e[1][1], e[1][2], right, up, fwd, cx, cy, scale, pb);
            canvas.drawLine(pa[0], pa[1], pb[0], pb[1], dashEdgePaint);
        }

        // Front-half planar N/E/S/W cardinal letters (in front of cube)
        for (CardinalDef cd : CARDINALS) {
            projectPt(cd.pos[0], cd.pos[1], cd.pos[2], right, up, fwd, cx, cy, scale, pt);
            if (pt[2] >= 0f) {
                drawPlanarCardinal(canvas, cd, right, up, fwd, cx, cy, scale, alphaMul);
            }
        }
    }

    private void drawPlanarCardinal(Canvas canvas, CardinalDef cd,
                                    float[] right, float[] up, float[] fwd,
                                    float cx, float cy, float scale, float alphaMul) {
        float[] c = new float[3], pu = new float[3], pv = new float[3];
        projectPt(cd.pos[0], cd.pos[1], cd.pos[2], right, up, fwd, cx, cy, scale, c);
        projectPt(cd.pos[0] + cd.uTan[0] * 0.42f, cd.pos[1] + cd.uTan[1] * 0.42f, cd.pos[2] + cd.uTan[2] * 0.42f,
                right, up, fwd, cx, cy, scale, pu);
        projectPt(cd.pos[0] + cd.vTan[0] * 0.42f, cd.pos[1] + cd.vTan[1] * 0.42f, cd.pos[2] + cd.vTan[2] * 0.42f,
                right, up, fwd, cx, cy, scale, pv);
        float ux = pu[0] - c[0], uy = pu[1] - c[1];
        float vx = pv[0] - c[0], vy = pv[1] - c[1];
        if (Math.abs(ux * vy - uy * vx) < 0.8f) return;

        float unit = 12f;
        Matrix m = new Matrix();
        m.setValues(new float[]{
            ux / unit, vx / unit, c[0],
            uy / unit, vy / unit, c[1],
            0f, 0f, 1f
        });
        canvas.save();
        canvas.concat(m);
        cardinalPaint.setColor(Color.argb(mulAlpha(240, alphaMul), 75, 85, 99));
        Paint.FontMetrics fm = cardinalPaint.getFontMetrics();
        float baseline = -(fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(cd.letter, 0f, baseline, cardinalPaint);
        canvas.restore();
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        int act = ev.getActionMasked();

        // Never swallow multi-touch pinch-zoom/pan gestures on mobile viewports: immediately yield
        // whenever a 2nd finger lands so the underlying 3D canvas handles pinch-zoom uninterrupted.
        if (ev.getPointerCount() >= 2
                || act == MotionEvent.ACTION_POINTER_DOWN
                || act == MotionEvent.ACTION_POINTER_UP) {
            if (pressed || dragging) {
                pressed = false;
                dragging = false;
                activePointerId = INVALID_POINTER_ID;
                invalidate();
            }
            return false;
        }

        float cx = getWidth() * 0.5f;
        float cy = getHeight() * 0.48f;
        float activeRadius = Math.min(getWidth(), getHeight()) * ACTIVE_HIT_RADIUS_RATIO;

        if (act == MotionEvent.ACTION_DOWN) {
            float dist = (float) Math.hypot(ev.getX() - cx, ev.getY() - cy);
            // Pass through empty transparent corners directly to the 3D viewport underneath!
            if (dist > activeRadius) return false;
            pressed = true;
            dragging = false;
            activePointerId = ev.getPointerId(0);
            downX = prevX = ev.getX();
            downY = prevY = ev.getY();
            invalidate();
            return true;
        }
        if (act == MotionEvent.ACTION_MOVE && pressed) {
            int ptrIdx = ev.findPointerIndex(activePointerId);
            if (ptrIdx < 0) {
                pressed = false;
                dragging = false;
                activePointerId = INVALID_POINTER_ID;
                invalidate();
                return false;
            }
            float curX = ev.getX(ptrIdx);
            float curY = ev.getY(ptrIdx);
            float dx = curX - prevX;
            float dy = curY - prevY;
            if (!dragging && Math.hypot(curX - downX, curY - downY) > DRAG_SLOP_DP * density) {
                dragging = true;
            }
            if (dragging && orbitListener != null) {
                orbitListener.onOrbitDelta(dx, dy);
            }
            prevX = curX;
            prevY = curY;
            return true;
        }
        if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
            boolean wasDrag = dragging;
            pressed = false;
            dragging = false;
            activePointerId = INVALID_POINTER_ID;
            invalidate();
            if (act == MotionEvent.ACTION_UP && !wasDrag && listener != null) {
                float tx = ev.getX(), ty = ev.getY();
                // 1. Frontmost visible face hit test
                for (int i = lastFaces.size() - 1; i >= 0; i--) {
                    VisibleFaceHit vf = lastFaces.get(i);
                    if (pointInQuad(tx, ty, vf.xs, vf.ys)) {
                        listener.onSelectPreset(vf.face.preset);
                        return true;
                    }
                }
                // 2. Cardinal N/E/S/W ring hit test
                float hitR = CARDINAL_HIT_RADIUS_DP * density;
                for (int i = 0; i < CARDINALS.length; i++) {
                    if (Math.hypot(tx - lastCardHits[i][0], ty - lastCardHits[i][1]) <= hitR) {
                        listener.onSelectPreset(CARDINALS[i].preset);
                        return true;
                    }
                }
                listener.onSelectPreset("iso");
            }
            return true;
        }
        return false;
    }

    private static boolean pointInQuad(float px, float py, float[] xs, float[] ys) {
        float sign = 0f;
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) & 3;
            float cross = (xs[j] - xs[i]) * (py - ys[i]) - (ys[j] - ys[i]) * (px - xs[i]);
            if (Math.abs(cross) > 1e-3f) {
                if (sign == 0f) sign = Math.signum(cross);
                else if (sign != Math.signum(cross)) return false;
            }
        }
        return sign != 0f;
    }

    /**
     * Verbatim Android port of Bimwarp Native Viewer's `axis_triad.rs`:
     * `+X` Blue `#2563EB`, `+Y` Green `#16A34A`, `+Z` Red `#EF4444`, slate hub `#475569`,
     * conical arrowheads, inverted white circular badges with colored ring & bold letter,
     * subtle negative axis caps, and interactive tap-to-snap alignment.
     */
    public static final class AxisTriadView extends View {
        private static final class AxisTip {
            final String label;
            final String preset;
            final float[] dir;
            final boolean positive;
            final int color;
            AxisTip(String label, String preset, float[] dir, boolean positive, int color) {
                this.label = label; this.preset = preset; this.dir = dir;
                this.positive = positive; this.color = color;
            }
        }

        private static final AxisTip[] TIPS = {
            new AxisTip("X",  "right", new float[]{ 1,  0,  0}, true,  0xFF2563EB),
            new AxisTip("Y",  "back",  new float[]{ 0,  1,  0}, true,  0xFF16A34A),
            new AxisTip("Z",  "top",   new float[]{ 0,  0,  1}, true,  0xFFEF4444),
            new AxisTip("-X", "left",  new float[]{-1,  0,  0}, false, 0xFF2563EB),
            new AxisTip("-Y", "front", new float[]{ 0, -1,  0}, false, 0xFF16A34A),
            new AxisTip("-Z", "btm",   new float[]{ 0,  0, -1}, false, 0xFFEF4444),
        };

        private final float density;
        private PresetListener presetListener;
        private float yawRad = (float) Math.toRadians(36.0);
        private float pitchRad = (float) Math.toRadians(24.0);

        private final Paint shaftPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final List<ProjectedTip> lastProjected = new ArrayList<>();

        private static final class ProjectedTip {
            final AxisTip tip;
            final float sx, sy, depth;
            ProjectedTip(AxisTip t, float x, float y, float d) { tip = t; sx = x; sy = y; depth = d; }
        }

        public AxisTriadView(Context ctx) {
            this(ctx, null);
        }

        public AxisTriadView(Context ctx, PresetListener listener) {
            super(ctx);
            this.density = ctx.getResources().getDisplayMetrics().density;
            this.presetListener = listener;
            shaftPaint.setStyle(Paint.Style.STROKE);
            shaftPaint.setStrokeCap(Paint.Cap.ROUND);
            shaftPaint.setStrokeWidth(2.4f * density);
            fillPaint.setStyle(Paint.Style.FILL);
            ringPaint.setStyle(Paint.Style.STROKE);
            textPaint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTextSize(10.5f * density);
        }

        public void setPresetListener(PresetListener l) { this.presetListener = l; }

        public void updateCamera(float yawRad, float pitchRad) {
            if (Math.abs(this.yawRad - yawRad) < 1e-3f && Math.abs(this.pitchRad - pitchRad) < 1e-3f) return;
            this.yawRad = yawRad;
            this.pitchRad = pitchRad;
            postInvalidateOnAnimation();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float size = Math.min(getWidth(), getHeight());
            if (size <= 4f) return;
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float posArm = size * 0.34f;
            float negArm = posArm * (0.78f / 1.16f);
            float rodRatio = 0.82f / 1.16f;
            float tipRatio = (0.82f + 0.20f * 0.65f) / 1.16f;

            float[] right = new float[3], up = new float[3], fwd = new float[3];
            computeCameraBasis(yawRad, pitchRad, right, up, fwd);

            lastProjected.clear();
            for (AxisTip t : TIPS) {
                float rScale = t.positive ? posArm : negArm;
                float sx = cx + (t.dir[0] * right[0] + t.dir[1] * right[1] + t.dir[2] * right[2]) * rScale;
                float sy = cy - (t.dir[0] * up[0]    + t.dir[1] * up[1]    + t.dir[2] * up[2]) * rScale;
                float depth = -(t.dir[0] * fwd[0] + t.dir[1] * fwd[1] + t.dir[2] * fwd[2]);
                lastProjected.add(new ProjectedTip(t, sx, sy, depth));
            }
            Collections.sort(lastProjected, Comparator.comparingDouble(a -> a.depth));

            boolean hubDrawn = false;
            float posBadgeR = 9.5f * density;
            float negCapR = 4.6f * density;
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textOffset = -(fm.ascent + fm.descent) * 0.5f;

            for (ProjectedTip pt : lastProjected) {
                if (!hubDrawn && pt.depth >= 0f) {
                    fillPaint.setColor(0xFF475569);
                    canvas.drawCircle(cx, cy, 2.8f * density, fillPaint);
                    hubDrawn = true;
                }
                AxisTip tip = pt.tip;
                if (tip.positive) {
                    float dx = pt.sx - cx;
                    float dy = pt.sy - cy;
                    float len = (float) Math.hypot(dx, dy);
                    if (len > 2.5f * density) {
                        float ux = dx / len, uy = dy / len;
                        float sEndX = cx + dx * rodRatio;
                        float sEndY = cy + dy * rodRatio;
                        float tEndX = cx + dx * tipRatio;
                        float tEndY = cy + dy * tipRatio;
                        shaftPaint.setColor(tip.color);
                        canvas.drawLine(cx + ux * 2.0f * density, cy + uy * 2.0f * density, sEndX, sEndY, shaftPaint);

                        if (len > 9f * density) {
                            float pxn = -uy, pyn = ux;
                            float hw = 3.0f * density;
                            Path cone = new Path();
                            cone.moveTo(tEndX, tEndY);
                            cone.lineTo(sEndX + pxn * hw, sEndY + pyn * hw);
                            cone.lineTo(sEndX - pxn * hw, sEndY - pyn * hw);
                            cone.close();
                            fillPaint.setColor(tip.color);
                            canvas.drawPath(cone, fillPaint);
                        }
                    }
                    // Inverted white circular badge with crisp colored ring & bold colored letter
                    fillPaint.setColor(Color.WHITE);
                    canvas.drawCircle(pt.sx, pt.sy, posBadgeR, fillPaint);
                    ringPaint.setColor(tip.color);
                    ringPaint.setStrokeWidth(1.9f * density);
                    canvas.drawCircle(pt.sx, pt.sy, posBadgeR, ringPaint);
                    textPaint.setColor(tip.color);
                    canvas.drawText(tip.label, pt.sx, pt.sy + textOffset, textPaint);
                } else {
                    // Subtle negative axis cap (-X, -Y, -Z)
                    fillPaint.setColor(0xD2FFFFFF);
                    canvas.drawCircle(pt.sx, pt.sy, negCapR, fillPaint);
                    ringPaint.setColor((tip.color & 0x00FFFFFF) | 0xD7000000);
                    ringPaint.setStrokeWidth(1.5f * density);
                    canvas.drawCircle(pt.sx, pt.sy, negCapR, ringPaint);
                }
            }
            if (!hubDrawn) {
                fillPaint.setColor(0xFF475569);
                canvas.drawCircle(cx, cy, 2.8f * density, fillPaint);
            }
        }

        private static final float POS_BADGE_HIT_RADIUS_DP = 15f;
        private static final float NEG_BADGE_HIT_RADIUS_DP = 10f;

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (presetListener == null || ev.getPointerCount() >= 2) return false;
            int act = ev.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                // Only claim touch if directly on an axis badge; pass empty space straight to 3D viewport!
                float tx = ev.getX(), ty = ev.getY();
                for (int i = lastProjected.size() - 1; i >= 0; i--) {
                    ProjectedTip pt = lastProjected.get(i);
                    float hitR = (pt.tip.positive ? POS_BADGE_HIT_RADIUS_DP : NEG_BADGE_HIT_RADIUS_DP) * density;
                    if (Math.hypot(tx - pt.sx, ty - pt.sy) <= hitR) return true;
                }
                return false;
            }
            if (act == MotionEvent.ACTION_UP) {
                float tx = ev.getX(), ty = ev.getY();
                for (int i = lastProjected.size() - 1; i >= 0; i--) {
                    ProjectedTip pt = lastProjected.get(i);
                    float hitR = (pt.tip.positive ? POS_BADGE_HIT_RADIUS_DP : NEG_BADGE_HIT_RADIUS_DP) * density;
                    if (Math.hypot(tx - pt.sx, ty - pt.sy) <= hitR) {
                        presetListener.onSelectPreset(pt.tip.preset);
                        return true;
                    }
                }
            }
            return false;
        }
    }
}
