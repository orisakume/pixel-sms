package com.pixelsms.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.util.LruCache;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;
import java.time.LocalTime;

final class SeasonalDockBorder extends View {
    private static final int SLEIGH_STEPS = 12;
    private static final float SLEIGH_LEFT = -26;
    private static final float SLEIGH_TOP = -16;
    private static final LruCache<Integer, Bitmap[]> SLEIGH_FRAMES = new LruCache<>(3);

    private Bitmap[] sleighFrames;
    private final Paint spritePaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path border = new Path();
    private final Path fuse = new Path();
    private final PathMeasure track = new PathMeasure();
    private final float[] point = new float[2];
    private final float[] tangent = new float[2];
    private final boolean christmas, animate;
    private final float density;
    private double dayProgress;
    private long sampledAt = -60_000;

    SeasonalDockBorder(Context context, boolean christmas, boolean animate) {
        super(context);
        this.christmas = christmas;
        this.animate = animate;
        density = getResources().getDisplayMetrics().density;
        paint.setStrokeCap(Paint.Cap.ROUND);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        border.reset();
        // The Christmas overlay is taller than the dock and belongs to the root, so the
        // characters can travel outside the pill without intersecting its drawing bounds.
        float horizontal = (christmas ? 20 : 4) * density;
        float top = (christmas ? 29 : 4) * density;
        float bottom = height - (christmas ? 13 : 4) * density;
        RectF edges = new RectF(horizontal, top, width - horizontal, bottom);
        border.addRoundRect(edges, edges.height() / 2, edges.height() / 2, Path.Direction.CW);
        track.setPath(border, true);
        sampledAt = -30_000;
    }

    @Override protected void onDraw(Canvas canvas) {
        float length = track.getLength();
        if (length <= 0) return;
        long now = SystemClock.uptimeMillis();
        if (christmas) {
            float progress = animate ? (now % 24_000) / 24_000f : .14f;
            track.getPosTan(length * progress, point, tangent);
            float stride = animate ? (now % 410) / 410f * (float) (Math.PI * 2) : 0;
            drawSleigh(canvas, stride);
        } else {
            if (now - sampledAt >= 30_000) {
                dayProgress = LocalTime.now().toNanoOfDay() / 86_400_000_000_000.0;
                sampledAt = now;
                float burned = length * (float) dayProgress;
                fuse.rewind();
                track.getSegment(burned, length, fuse, true);
                track.getPosTan(burned, point, tangent);
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * density);
            paint.setColor(0x48f7a446);
            canvas.drawPath(border, paint);
            paint.setColor(0xffffbc67);
            canvas.drawPath(fuse, paint);
            paint.setStyle(Paint.Style.FILL);
            drawSparks(canvas, now);
        }
        if (isShown() && getWindowVisibility() == VISIBLE) {
            if (animate) SceneAnimationClock.request(this);
            else if (!christmas) postInvalidateDelayed(30_000);
        }
    }

    private void drawSparks(Canvas canvas, long now) {
        canvas.save();
        canvas.translate(point[0], point[1]);
        canvas.scale(density, density);
        circle(canvas, 0, 0, 5, 0x80ff7926);
        circle(canvas, 0, 0, 2.8f, 0xffffedb0);
        if (animate) {
            for (int i = 0; i < 9; i++) {
                float phase = ((now + 57L * i) % 590) / 590f;
                double angle = i * 2.399;
                float radius = 2 + phase * 15;
                int opacity = Math.round(210 * (1 - phase));
                circle(canvas, (float) Math.cos(angle) * radius, (float) Math.sin(angle) * radius + phase * 4,
                    1.5f - phase, (opacity << 24) | (i % 2 == 0 ? 0xffa537 : 0xffe39a));
            }
        }
        canvas.restore();
    }

    private void drawSleigh(Canvas canvas, float stride) {
        float scale = .72f * density;
        canvas.save();
        canvas.translate(point[0], point[1]);
        canvas.scale(tangent[0] < 0 ? -1 : 1, 1);
        if (!animate) {
            canvas.scale(scale, scale);
            drawSleighArt(canvas, 0);
        } else {
            if (sleighFrames == null) sleighFrames = buildSleighFrames(scale);
            int index = Math.min(SLEIGH_STEPS - 1, (int) (stride * SLEIGH_STEPS / (2 * Math.PI)));
            canvas.drawBitmap(sleighFrames[index], SLEIGH_LEFT * scale, SLEIGH_TOP * scale, spritePaint);
        }
        canvas.restore();
    }

    private Bitmap[] buildSleighFrames(float scale) {
        int key = Math.round(density * 100);
        var cached = SLEIGH_FRAMES.get(key);
        if (cached != null) return cached;
        var frames = new Bitmap[SLEIGH_STEPS];
        int width = Math.max(1, (int) Math.ceil(57 * scale));
        int height = Math.max(1, (int) Math.ceil(26 * scale));
        for (int i = 0; i < frames.length; i++) {
            Bitmap sprite = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            sprite.setDensity(Bitmap.DENSITY_NONE);
            Canvas image = new Canvas(sprite);
            image.scale(scale, scale);
            image.translate(-SLEIGH_LEFT, -SLEIGH_TOP);
            drawSleighArt(image, (float) (2 * Math.PI * i / frames.length));
            frames[i] = sprite;
        }
        SLEIGH_FRAMES.put(key, frames);
        return frames;
    }

    private void drawSleighArt(Canvas canvas, float stride) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xff872e4e);
        canvas.drawRoundRect(-23, -3, -6, 3, 2.5f, 2.5f, paint);
        line(canvas, -23, 6, -5, 6, 0xffffcf82, 1.6f);
        line(canvas, -20, 2, -21, 6, 0xffffcf82, 1);
        line(canvas, -8, 2, -9, 6, 0xffffcf82, 1);
        circle(canvas, -16, -5, 4.3f, 0xffd84b60);
        circle(canvas, -14, -8, 2.6f, 0xffffd7b3);
        line(canvas, -17, -11, -13, -11, 0xfff36d86, 2.3f);
        line(canvas, -15, -6, -12, -6, 0xfffffff3, 1.3f);
        line(canvas, -7, -1, 3, -4, 0xffffd391, .9f);
        reindeer(canvas, 2, stride);
        line(canvas, 10, -2, 16, -3, 0xffffd391, .9f);
        reindeer(canvas, 15, stride + .92f);
    }

    private void reindeer(Canvas canvas, float x, float stride) {
        int fur = 0xffa5583a;
        paint.setColor(fur);
        canvas.drawOval(x, -4, x + 9, 1, paint);
        line(canvas, x + 7, -3, x + 9, -7, fur, 2);
        circle(canvas, x + 9, -6, 2.1f, fur);
        line(canvas, x + 8, -8, x + 6, -12, 0xff986d58, 1);
        line(canvas, x + 7, -10, x + 4, -10, 0xff986d58, 1);
        runningLeg(canvas, x + 2.6f, stride, 0xff764737);
        runningLeg(canvas, x + 6.4f, stride + 2.8f, 0xff764737);
        runningLeg(canvas, x + 3.4f, stride + 1.4f, fur);
        runningLeg(canvas, x + 7.1f, stride + 4.1f, fur);
        circle(canvas, x + 10.7f, -5.7f, 1, 0xffff6776);
    }

    private void runningLeg(Canvas canvas, float x, float stride, int fur) {
        float swing = (float) Math.sin(stride);
        float reach = swing * 3.7f;
        float lift = (float) Math.max(0, Math.cos(stride)) * 2.3f;
        float knee = x + reach * .52f;
        line(canvas, x, -.4f, knee, 2.1f - lift * .55f, fur, 1.15f);
        line(canvas, knee, 2.1f - lift * .55f, x + reach, 4.9f - lift, fur, 1.0f);
    }

    private void line(Canvas canvas, float x, float y, float right, float bottom, int color, float width) {
        paint.setColor(color);
        paint.setStrokeWidth(width);
        canvas.drawLine(x, y, right, bottom, paint);
    }

    private void circle(Canvas canvas, float x, float y, float radius, int color) {
        paint.setColor(color);
        canvas.drawCircle(x, y, radius, paint);
    }
}
