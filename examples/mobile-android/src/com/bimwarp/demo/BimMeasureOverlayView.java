package com.bimwarp.demo;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

import java.util.Locale;

/**
 * Zero-Touch-Blocking 3D-Projected Ruler Measure Overlay for Bimwarp Android SDK.
 * Draws crisp Apple-blue Point A & emerald Point B markers, haloed ruler line, and a live
 * floating distance pill (`3.42 m  dZ 1.20 m`) that tracks the 3D BIM surfaces at 60 FPS.
 */
public final class BimMeasureOverlayView extends View {

    private final float d;
    private float[] screenA;
    private float[] screenB;
    private String label;

    private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotRing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinLetter = new Paint(Paint.ANTI_ALIAS_FLAG);

    public BimMeasureOverlayView(Context ctx) {
        super(ctx);
        this.d = ctx.getResources().getDisplayMetrics().density;
        setClickable(false);
        setFocusable(false);

        haloPaint.setStyle(Paint.Style.STROKE);
        haloPaint.setStrokeCap(Paint.Cap.ROUND);
        haloPaint.setStrokeWidth(5.0f * d);
        haloPaint.setColor(0xD9FFFFFF);

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeWidth(2.4f * d);
        linePaint.setColor(0xFF0071E3);

        dotFill.setStyle(Paint.Style.FILL);
        dotRing.setStyle(Paint.Style.STROKE);
        dotRing.setStrokeWidth(2.2f * d);
        dotRing.setColor(Color.WHITE);

        pillFill.setStyle(Paint.Style.FILL);
        pillFill.setColor(0xEB14181F);

        pillText.setColor(Color.WHITE);
        pillText.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        pillText.setTextAlign(Paint.Align.CENTER);
        pillText.setTextSize(12f * d);

        pinLetter.setColor(Color.WHITE);
        pinLetter.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        pinLetter.setTextAlign(Paint.Align.CENTER);
        pinLetter.setTextSize(9.5f * d);
    }

    public void updatePoints(float[] sA, float[] sB, float[] worldA, float[] worldB) {
        this.screenA = sA;
        this.screenB = sB;
        if (worldA != null && worldB != null) {
            float dx = worldB[0] - worldA[0];
            float dy = worldB[1] - worldA[1];
            float dz = worldB[2] - worldA[2];
            float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            this.label = String.format(Locale.US, "%.2f m  dZ %.2f m", dist, Math.abs(dy));
        } else {
            this.label = null;
        }
        postInvalidateOnAnimation();
    }

    public void clear() {
        screenA = null;
        screenB = null;
        label = null;
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (screenA == null && screenB == null) return;
        if (screenA != null && screenB != null) {
            canvas.drawLine(screenA[0], screenA[1], screenB[0], screenB[1], haloPaint);
            canvas.drawLine(screenA[0], screenA[1], screenB[0], screenB[1], linePaint);
        }
        if (screenA != null) drawPin(canvas, screenA[0], screenA[1], 0xFF0071E3, "A");
        if (screenB != null) drawPin(canvas, screenB[0], screenB[1], 0xFF10B981, "B");
        if (screenA != null && screenB != null && label != null) {
            float mx = 0.5f * (screenA[0] + screenB[0]);
            float my = 0.5f * (screenA[1] + screenB[1]) - 18f * d;
            float tw = pillText.measureText(label);
            float padX = 11f * d, padY = 6f * d;
            Paint.FontMetrics fm = pillText.getFontMetrics();
            float th = fm.descent - fm.ascent;
            RectF rect = new RectF(mx - tw * 0.5f - padX, my - th * 0.5f - padY,
                    mx + tw * 0.5f + padX, my + th * 0.5f + padY);
            canvas.drawRoundRect(rect, 14f * d, 14f * d, pillFill);
            canvas.drawText(label, mx, my - (fm.ascent + fm.descent) * 0.5f, pillText);
        }
    }

    private void drawPin(Canvas c, float x, float y, int color, String letter) {
        float r = 9.5f * d;
        dotFill.setColor(color);
        c.drawCircle(x, y, r, dotFill);
        c.drawCircle(x, y, r, dotRing);
        Paint.FontMetrics fm = pinLetter.getFontMetrics();
        c.drawText(letter, x, y - (fm.ascent + fm.descent) * 0.5f, pinLetter);
    }
}
