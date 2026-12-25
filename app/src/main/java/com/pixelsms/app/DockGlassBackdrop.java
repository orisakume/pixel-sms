package com.pixelsms.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.view.View;
import android.view.ViewTreeObserver;

final class DockGlassBackdrop extends View {
    private final View content;
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final int[] contentLocation = new int[2];
    private final int[] dockLocation = new int[2];
    private final Rect destination = new Rect();
    private final ViewTreeObserver.OnScrollChangedListener scrollChanged = this::refresh;
    private final OnLayoutChangeListener layoutChanged = (view, l, t, r, b, ol, ot, or, ob) -> refresh();
    private Bitmap sample;
    private Canvas buffer;
    private boolean refreshPosted;
    private final Runnable sampleFrame = () -> {
        refreshPosted = false;
        capture();
    };

    DockGlassBackdrop(Context context, View content) {
        super(context);
        this.content = content;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            float radius = 7 * getResources().getDisplayMetrics().density;
            setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP));
        }
    }

    boolean samples(View view) {
        return content == view;
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        content.getViewTreeObserver().addOnScrollChangedListener(scrollChanged);
        content.addOnLayoutChangeListener(layoutChanged);
        refresh();
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(sampleFrame);
        refreshPosted = false;
        ViewTreeObserver observer = content.getViewTreeObserver();
        if (observer.isAlive()) observer.removeOnScrollChangedListener(scrollChanged);
        content.removeOnLayoutChangeListener(layoutChanged);
        sample = null;
        buffer = null;
        super.onDetachedFromWindow();
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;
        sample = Bitmap.createBitmap(Math.max(1, (w + 3) / 4), Math.max(1, (h + 3) / 4), Bitmap.Config.ARGB_8888);
        buffer = new Canvas(sample);
        destination.set(0, 0, w, h);
        refresh();
    }

    private void refresh() {
        if (refreshPosted) return;
        refreshPosted = true;
        postOnAnimation(sampleFrame);
    }

    private void capture() {
        if (buffer == null || !content.isAttachedToWindow()) return;
        sample.eraseColor(Color.TRANSPARENT);
        content.getLocationInWindow(contentLocation);
        getLocationInWindow(dockLocation);
        buffer.save();
        buffer.scale((float) sample.getWidth() / getWidth(), (float) sample.getHeight() / getHeight());
        buffer.translate(contentLocation[0] - dockLocation[0], contentLocation[1] - dockLocation[1]);
        content.draw(buffer);
        buffer.restore();
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (sample != null) canvas.drawBitmap(sample, null, destination, paint);
    }
}
