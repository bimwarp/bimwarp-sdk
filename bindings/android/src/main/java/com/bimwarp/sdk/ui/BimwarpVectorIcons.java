package com.bimwarp.sdk.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/**
 * Exact 1:1 Android port of Bimwarp Viewer's `CadDockIcons.tsx` & `SectionCutawayGlyph`.
 *
 * Every glyph uses the exact 24x24 viewBox coordinates, 1.55 primary engineering stroke width,
 * 1.30 fine-detail stroke width, round caps/joins, and dashed hidden-line conventions used by
 * the Bimwarp Web & Native Viewers (Antigravity / Apple SF Symbols hairline standard).
 *
 * The Bimwarp brand mark is strictly flat `#0071E3` (zero gradients, zero drop shadows).
 */
public final class BimwarpVectorIcons {
    private BimwarpVectorIcons() {}

    /** Primary stroke width in 24x24 design units (matches `CAD_ICON_STROKE_WIDTH`). */
    public static final float PRIMARY_STROKE_24 = 1.55f;
    /** Fine-detail stroke width in 24x24 design units (matches `CAD_ICON_FINE_STROKE_WIDTH`). */
    public static final float FINE_STROKE_24 = 1.30f;
    /** Exact Bimwarp Viewer Daylight palette tokens (synced with `cde-web/src/index.css`). */
    public static final int BRAND_BLUE_HEX = 0xFF0071E3;
    public static final int COLOR_BRAND_BLUE = 0xFF0071E3;
    public static final int COLOR_INK_PRIMARY = 0xFF0F172A;     // --bw-icon
    public static final int COLOR_INK_SECONDARY = 0xFF5A606C;   // --bw-muted
    public static final int COLOR_HAIRLINE = 0x1C0F172A;        // rgba(15, 23, 42, 0.11) --bw-glass-border
    public static final int COLOR_DIVIDER = 0x180F172A;         // --bw-glass-divider
    public static final int COLOR_SURFACE_SUBTLE = 0x0E0F172A;  // --bw-subtle-bg

    public enum Glyph {
        MODEL_TREE,     // IconCadLayers
        PROPERTIES,     // IconPropertiesInspector
        LEVELS,         // IconFloorSlice
        FIT_VIEW,       // IconFitToView
        SECTION_CUT,    // SectionCutawayGlyph
        MEASURE,        // IconMeasureRuler
        XRAY_GHOST,     // IconGhost3D
        EXPLODE,        // IconExplode3D
        ORBIT_3D,       // IconOrbit3D
        RESET_VIEW,     // IconResetView
        SETTINGS,       // IconSettingsSliders
        MORE_DOTS,      // IconMoreDots
        SEARCH,         // Precision optical lens
        CLOSE,          // Hairline X
        EYE_OFF,        // Hairline visibility off
        PROJECTION,     // IconProjectionCube
        COLORIZE,       // Hairline palette/swatch
        WALK_3D,        // IconWalk3D
        PLAY,           // Auto Walk play triangle
        PAUSE           // Auto Walk pause bars
    }

    /** Flat `#0071E3` seamless 2-path Bimwarp brand mark (zero gradient, zero shadow). */
    public static Drawable createBrandMark(Context ctx, int sizeDp) {
        final int px = dp(ctx, sizeDp);
        return new Drawable() {
            private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                fillPaint.setStyle(Paint.Style.FILL);
                fillPaint.setColor(BRAND_BLUE_HEX);
            }

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                float w = b.width() > 0 ? b.width() : px;
                float h = b.height() > 0 ? b.height() : px;
                float s = Math.min(w, h) / 64f;
                canvas.save();
                canvas.translate(b.left + (w - 64f * s) * 0.5f, b.top + (h - 64f * s) * 0.5f);
                canvas.scale(s, s);

                // Exact 2-path seamless flat Bimwarp geometric "B" mark
                Path p1 = new Path();
                p1.moveTo(15f, 10f);
                p1.lineTo(41.5f, 10f);
                p1.cubicTo(48.8f, 10f, 52.8f, 14.5f, 51.3f, 21.8f);
                p1.cubicTo(50.3f, 26.8f, 47.0f, 30.1f, 42.3f, 31.3f);
                p1.lineTo(42.3f, 31.7f);
                p1.cubicTo(47.3f, 33.1f, 49.8f, 37.2f, 48.5f, 43.3f);
                p1.cubicTo(46.9f, 50.8f, 41.2f, 55f, 33.0f, 55f);
                p1.lineTo(6.5f, 55f);
                p1.lineTo(8.5f, 45.4f);
                p1.lineTo(31.5f, 45.4f);
                p1.cubicTo(35.0f, 45.4f, 37.3f, 43.8f, 37.9f, 40.9f);
                p1.cubicTo(38.5f, 38.0f, 36.8f, 36.4f, 33.3f, 36.4f);
                p1.lineTo(20.2f, 36.4f);
                p1.lineTo(22.1f, 27.6f);
                p1.lineTo(35.0f, 27.6f);
                p1.cubicTo(38.3f, 27.6f, 40.4f, 26.1f, 41.0f, 23.4f);
                p1.cubicTo(41.5f, 20.8f, 39.9f, 19.3f, 36.7f, 19.3f);
                p1.lineTo(13.1f, 19.3f);
                p1.close();
                canvas.drawPath(p1, fillPaint);

                Path p2 = new Path();
                p2.moveTo(11.3f, 27.6f);
                p2.lineTo(19.6f, 27.6f);
                p2.lineTo(16.0f, 44.0f);
                p2.lineTo(7.7f, 44.0f);
                p2.close();
                canvas.drawPath(p2, fillPaint);

                canvas.restore();
            }

            @Override public int getIntrinsicWidth() { return px; }
            @Override public int getIntrinsicHeight() { return px; }
            @Override public void setAlpha(int alpha) { fillPaint.setAlpha(alpha); }
            @Override public void setColorFilter(ColorFilter cf) { fillPaint.setColorFilter(cf); }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        };
    }

    /** Creates a razor-sharp 24x24 viewer vector icon drawable matching `CadDockIcons.tsx`. */
    public static Drawable createGlyph(Context ctx, Glyph glyph, int sizeDp, int color) {
        final int px = dp(ctx, sizeDp);
        return new Drawable() {
            private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint fine = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint dashed = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            {
                stroke.setStyle(Paint.Style.STROKE);
                stroke.setStrokeCap(Paint.Cap.ROUND);
                stroke.setStrokeJoin(Paint.Join.ROUND);
                stroke.setColor(color);
                stroke.setStrokeWidth(PRIMARY_STROKE_24);

                fine.setStyle(Paint.Style.STROKE);
                fine.setStrokeCap(Paint.Cap.ROUND);
                fine.setStrokeJoin(Paint.Join.ROUND);
                fine.setColor(color);
                fine.setStrokeWidth(FINE_STROKE_24);

                dashed.setStyle(Paint.Style.STROKE);
                dashed.setStrokeCap(Paint.Cap.ROUND);
                dashed.setStrokeJoin(Paint.Join.ROUND);
                dashed.setColor(color);
                dashed.setAlpha(178); // 0.70 opacity
                dashed.setStrokeWidth(FINE_STROKE_24);
                dashed.setPathEffect(new DashPathEffect(new float[]{2.0f, 2.2f}, 0f));

                fill.setStyle(Paint.Style.FILL);
                fill.setColor(color);
            }

            @Override
            public void draw(Canvas c) {
                Rect b = getBounds();
                float w = b.width() > 0 ? b.width() : px;
                float h = b.height() > 0 ? b.height() : px;
                float side = Math.min(w, h);
                float scale = side / 24f;
                c.save();
                c.translate(b.left + (w - side) * 0.5f, b.top + (h - side) * 0.5f);
                c.scale(scale, scale);

                switch (glyph) {
                    case MODEL_TREE: {
                        // Exact IconCadLayers
                        Path top = new Path();
                        top.moveTo(12f, 4f);
                        top.lineTo(20f, 8.2f);
                        top.lineTo(12f, 12.4f);
                        top.lineTo(4f, 8.2f);
                        top.close();
                        c.drawPath(top, stroke);

                        Path mid = new Path();
                        mid.moveTo(4f, 12.2f);
                        mid.lineTo(12f, 16.4f);
                        mid.lineTo(20f, 12.2f);
                        c.drawPath(mid, stroke);

                        Path bot = new Path();
                        bot.moveTo(4f, 16f);
                        bot.lineTo(12f, 20.2f);
                        bot.lineTo(20f, 16f);
                        c.drawPath(bot, stroke);
                        break;
                    }
                    case PROPERTIES: {
                        // Exact IconPropertiesInspector
                        c.drawRoundRect(new RectF(3.8f, 4.2f, 20.2f, 19.8f), 2.4f, 2.4f, stroke);
                        c.drawLine(3.8f, 9f, 20.2f, 9f, stroke);
                        c.drawLine(10.2f, 9f, 10.2f, 19.8f, stroke);
                        c.drawLine(6.8f, 12.8f, 7.8f, 12.8f, stroke);
                        c.drawLine(13f, 12.8f, 17.2f, 12.8f, stroke);
                        c.drawLine(6.8f, 16f, 7.8f, 16f, stroke);
                        c.drawLine(13f, 16f, 16.4f, 16f, stroke);
                        break;
                    }
                    case LEVELS: {
                        // Exact IconFloorSlice
                        Paint rail = new Paint(stroke);
                        rail.setAlpha(153); // 0.60
                        c.drawLine(5.2f, 4.5f, 5.2f, 19.5f, rail);
                        c.drawLine(3.8f, 7f, 6.6f, 7f, fine);
                        c.drawLine(3.8f, 12f, 6.6f, 12f, fine);
                        c.drawLine(3.8f, 17f, 6.6f, 17f, fine);
                        c.drawLine(9.4f, 7f, 19.6f, 7f, stroke);
                        c.drawLine(9.4f, 12f, 19.6f, 12f, stroke);
                        c.drawLine(9.4f, 17f, 19.6f, 17f, stroke);
                        Path arrow = new Path();
                        arrow.moveTo(16.6f, 10.2f);
                        arrow.lineTo(18.4f, 12f);
                        arrow.lineTo(16.6f, 13.8f);
                        c.drawPath(arrow, fine);
                        break;
                    }
                    case FIT_VIEW: {
                        // Exact IconFitToView
                        drawCornerBracket(c, 4f, 8.5f, 4f, 4f, 8.5f, 4f);
                        drawCornerBracket(c, 15.5f, 4f, 20f, 4f, 20f, 8.5f);
                        drawCornerBracket(c, 20f, 15.5f, 20f, 20f, 15.5f, 20f);
                        drawCornerBracket(c, 8.5f, 20f, 4f, 20f, 4f, 15.5f);
                        c.drawRoundRect(new RectF(8.2f, 8.8f, 15.8f, 15.2f), 1.0f, 1.0f, stroke);
                        break;
                    }
                    case SECTION_CUT: {
                        // Exact SectionCutawayGlyph from StudioToolFlyouts.tsx
                        Path upper = new Path();
                        upper.moveTo(6.2f, 8.2f);
                        upper.lineTo(12f, 4.8f);
                        upper.lineTo(17.8f, 8.2f);
                        c.drawPath(upper, dashed);

                        Path plane = new Path();
                        plane.moveTo(3.4f, 11.4f);
                        plane.lineTo(12f, 15.8f);
                        plane.lineTo(20.6f, 11.4f);
                        plane.lineTo(12f, 7f);
                        plane.close();
                        c.drawPath(plane, stroke);

                        Path lower = new Path();
                        lower.moveTo(5.8f, 12.9f);
                        lower.lineTo(5.8f, 16.8f);
                        lower.lineTo(12f, 20.3f);
                        lower.lineTo(18.2f, 16.8f);
                        lower.lineTo(18.2f, 12.9f);
                        c.drawPath(lower, stroke);
                        c.drawLine(12f, 15.8f, 12f, 20.3f, stroke);
                        break;
                    }
                    case MEASURE: {
                        // Exact IconMeasureRuler
                        Path body = new Path();
                        body.moveTo(16.2f, 3.8f);
                        body.lineTo(20.2f, 7.8f);
                        body.lineTo(7.8f, 20.2f);
                        body.lineTo(3.8f, 16.2f);
                        body.close();
                        c.drawPath(body, stroke);
                        c.drawLine(13.6f, 6.4f, 15.4f, 8.2f, fine);
                        c.drawLine(11.1f, 8.9f, 12.6f, 10.4f, fine);
                        c.drawLine(8.6f, 11.4f, 10.4f, 13.2f, fine);
                        c.drawLine(6.1f, 13.9f, 7.6f, 15.4f, fine);
                        break;
                    }
                    case XRAY_GHOST: {
                        // Exact IconGhost3D (solid front + outer top/right + crisp dashed back-left)
                        c.drawRoundRect(new RectF(4.5f, 8.8f, 15.2f, 19.5f), 0.9f, 0.9f, stroke);
                        Path outer = new Path();
                        outer.moveTo(4.8f, 9f);
                        outer.lineTo(8.9f, 4.5f);
                        outer.lineTo(19.5f, 4.5f);
                        outer.lineTo(19.5f, 15.1f);
                        outer.lineTo(15f, 19.3f);
                        c.drawPath(outer, stroke);
                        c.drawLine(15f, 9f, 19.5f, 4.5f, stroke);

                        Path hidden = new Path();
                        hidden.moveTo(8.9f, 4.5f);
                        hidden.lineTo(8.9f, 15.1f);
                        hidden.lineTo(19.5f, 15.1f);
                        c.drawPath(hidden, dashed);
                        c.drawLine(8.9f, 15.1f, 4.7f, 19.3f, dashed);
                        break;
                    }
                    case EXPLODE: {
                        // Exact IconExplode3D (3 crisp separated isometric slabs)
                        float[] ys = {3.1f, 9.6f, 16.1f};
                        for (float y : ys) {
                            Path slab = new Path();
                            slab.moveTo(12f, y);
                            slab.lineTo(19.4f, y + 2.4f);
                            slab.lineTo(12f, y + 4.8f);
                            slab.lineTo(4.6f, y + 2.4f);
                            slab.close();
                            c.drawPath(slab, stroke);
                        }
                        break;
                    }
                    case ORBIT_3D: {
                        // Exact IconOrbit3D
                        c.drawCircle(12f, 12f, 3.4f, stroke);
                        c.save();
                        c.rotate(-24f, 12f, 12f);
                        c.drawOval(new RectF(3f, 7.8f, 21f, 16.2f), stroke);
                        c.restore();
                        c.drawCircle(19.3f, 8.7f, 1.5f, fill);
                        break;
                    }
                    case RESET_VIEW: {
                        // Exact IconResetView
                        c.drawArc(new RectF(4.6f, 4.6f, 19.4f, 19.4f), 192f, 290f, false, stroke);
                        Path head = new Path();
                        head.moveTo(4.5f, 6.2f);
                        head.lineTo(4.5f, 10.8f);
                        head.lineTo(9.1f, 10.8f);
                        c.drawPath(head, stroke);
                        c.drawCircle(12f, 12f, 1.5f, fill);
                        break;
                    }
                    case SETTINGS: {
                        // Exact IconSettingsSliders
                        c.drawLine(4f, 7f, 8.8f, 7f, stroke);
                        c.drawLine(13.2f, 7f, 20f, 7f, stroke);
                        c.drawCircle(11f, 7f, 2.2f, stroke);
                        c.drawLine(4f, 12f, 14.8f, 12f, stroke);
                        c.drawLine(19.2f, 12f, 20f, 12f, stroke);
                        c.drawCircle(17f, 12f, 2.2f, stroke);
                        c.drawLine(4f, 17f, 6.8f, 17f, stroke);
                        c.drawLine(11.2f, 17f, 20f, 17f, stroke);
                        c.drawCircle(9f, 17f, 2.2f, stroke);
                        break;
                    }
                    case MORE_DOTS: {
                        // Exact IconMoreDots
                        c.drawCircle(6.2f, 12f, 1.45f, fill);
                        c.drawCircle(12f, 12f, 1.45f, fill);
                        c.drawCircle(17.8f, 12f, 1.45f, fill);
                        break;
                    }
                    case PROJECTION: {
                        // Exact IconProjectionCube
                        Path hex = new Path();
                        hex.moveTo(12f, 4f);
                        hex.lineTo(19f, 7.8f);
                        hex.lineTo(19f, 16.2f);
                        hex.lineTo(12f, 20f);
                        hex.lineTo(5f, 16.2f);
                        hex.lineTo(5f, 7.8f);
                        hex.close();
                        c.drawPath(hex, stroke);
                        c.drawLine(12f, 12f, 19f, 7.8f, stroke);
                        c.drawLine(12f, 12f, 5f, 7.8f, stroke);
                        c.drawLine(12f, 12f, 12f, 20f, stroke);
                        break;
                    }
                    case COLORIZE: {
                        // Hairline Lucide Palette equivalent (1.55 stroke)
                        c.drawCircle(12f, 12f, 7.8f, stroke);
                        c.drawCircle(9.2f, 9.5f, 1.1f, fill);
                        c.drawCircle(13.8f, 8.8f, 1.1f, fill);
                        c.drawCircle(15.6f, 12.6f, 1.1f, fill);
                        c.drawCircle(10.0f, 14.5f, 1.1f, fill);
                        break;
                    }
                    case SEARCH: {
                        // Exact IconZoomIn optical lens without plus
                        c.drawCircle(10.8f, 10.8f, 6.5f, stroke);
                        c.drawLine(15.6f, 15.6f, 19.8f, 19.8f, stroke);
                        break;
                    }
                    case CLOSE: {
                        c.drawLine(6.5f, 6.5f, 17.5f, 17.5f, stroke);
                        c.drawLine(17.5f, 6.5f, 6.5f, 17.5f, stroke);
                        break;
                    }
                    case EYE_OFF: {
                        Path arc = new Path();
                        arc.moveTo(3.5f, 12f);
                        arc.quadTo(12f, 5.2f, 20.5f, 12f);
                        arc.quadTo(12f, 18.8f, 3.5f, 12f);
                        c.drawPath(arc, fine);
                        c.drawLine(4.5f, 4.5f, 19.5f, 19.5f, fine);
                        break;
                    }
                    case WALK_3D: {
                        // Exact IconWalk3D twin-step silhouette from CadDockIcons.tsx
                        c.drawOval(new RectF(5.5f, 4.0f, 10.1f, 11.2f), stroke);
                        c.drawRoundRect(new RectF(6.3f, 13.4f, 9.1f, 15.8f), 1.1f, 1.1f, stroke);
                        c.drawOval(new RectF(13.9f, 8.2f, 18.5f, 15.4f), stroke);
                        c.drawRoundRect(new RectF(14.7f, 17.6f, 17.5f, 20.0f), 1.1f, 1.1f, stroke);
                        break;
                    }
                    case PLAY: {
                        Path tri = new Path();
                        tri.moveTo(8f, 5.8f);
                        tri.lineTo(18.5f, 12f);
                        tri.lineTo(8f, 18.2f);
                        tri.close();
                        c.drawPath(tri, fill);
                        break;
                    }
                    case PAUSE: {
                        c.drawRoundRect(new RectF(6.8f, 5.8f, 10.2f, 18.2f), 1.0f, 1.0f, fill);
                        c.drawRoundRect(new RectF(13.8f, 5.8f, 17.2f, 18.2f), 1.0f, 1.0f, fill);
                        break;
                    }
                }
                c.restore();
            }

            private void drawCornerBracket(Canvas c, float x1, float y1, float cx, float cy, float x2, float y2) {
                Path p = new Path();
                p.moveTo(x1, y1);
                p.quadTo(cx, cy, x2, y2);
                c.drawPath(p, stroke);
            }

            @Override public int getIntrinsicWidth() { return px; }
            @Override public int getIntrinsicHeight() { return px; }
            @Override public void setAlpha(int alpha) {
                stroke.setAlpha(alpha);
                fine.setAlpha(alpha);
                fill.setAlpha(alpha);
            }
            @Override public void setColorFilter(ColorFilter cf) {
                stroke.setColorFilter(cf);
                fine.setColorFilter(cf);
                dashed.setColorFilter(cf);
                fill.setColorFilter(cf);
            }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        };
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}
