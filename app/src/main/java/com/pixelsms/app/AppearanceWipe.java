package com.pixelsms.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.view.View;

final class AppearanceWipe extends View {
    private static final int POINTS = 48;
    private final Bitmap snapshot;
    private final float originX, originY, radius;
    private final float[] edgeX = new float[POINTS], edgeY = new float[POINTS];
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Path edge = new Path();
    private final Rect bounds = new Rect();
    private float progress;

    AppearanceWipe(View host, Bitmap snapshot, float x, float y) {
        super(host.getContext());
        this.snapshot = snapshot;
        originX = Math.max(0, Math.min(x, host.getWidth()));
        originY = Math.max(0, Math.min(y, host.getHeight()));
        radius = (float) Math.hypot(Math.max(originX, host.getWidth() - originX),
            Math.max(originY, host.getHeight() - originY)) * 1.10f;
        for (int i = 0; i < POINTS; i++) {
            double angle = 2 * Math.PI * i / POINTS;
            double ripple = 1 + .035 * Math.sin(3 * angle) + .025 * Math.cos(5 * angle);
            edgeX[i] = (float) (Math.cos(angle) * ripple);
            edgeY[i] = (float) (Math.sin(angle) * ripple);
        }
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void reveal(float value) {
        progress = value;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        float spread = radius * progress;
        edge.rewind();
        edge.moveTo(originX + spread * edgeX[0], originY + spread * edgeY[0]);
        for (int i = 1; i < POINTS; i++) {
            edge.lineTo(originX + spread * edgeX[i], originY + spread * edgeY[i]);
        }
        edge.close();
        bounds.set(0, 0, getWidth(), getHeight());
        int restore = canvas.save();
        canvas.clipOutPath(edge);
        canvas.drawBitmap(snapshot, null, bounds, paint);
        canvas.restoreToCount(restore);
    }
}
