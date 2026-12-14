package com.pixelsms.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

final class LondonScene {
    private static final int BRASS = 0xffe4bb7d;
    private static final int CRIMSON = 0xffa6414a;
    private static final RadialGradient LAMP_GLOW = new RadialGradient(0, 0, 1,
        0x7bffd28b, 0x00ffd28b, Shader.TileMode.CLAMP);
    private static final RadialGradient MIST = new RadialGradient(0, 0, 1,
        0x68bad4ed, 0x00bad4ed, Shader.TileMode.CLAMP);
    private static final Path BOAT = new Path();

    static {
        BOAT.moveTo(-22, -3);
        BOAT.lineTo(20, -3);
        BOAT.quadTo(23, -3, 24, -5);
        BOAT.quadTo(22, 3, 15, 5);
        BOAT.lineTo(-15, 5);
        BOAT.close();
    }

    static void backdrop(Canvas canvas, Paint paint, boolean light) {
        canvas.drawColor(light ? 0xff465970 : 0xff14263b);
    }

    static void motion(Canvas canvas, Paint paint, float seconds) {
        for (int cloud = 0; cloud < 3; cloud++) {
            float t = (seconds / (23 + cloud * 7) + .24f + cloud * .32f) % 1;
            float x = -120 + t * 630;
            float y = 44 + cloud * 25;
            paint.setColor(cloud % 2 == 0 ? 0xff6076a9 : 0xff7989b2);
            paint.setAlpha(55 - cloud * 7);
            canvas.drawOval(x - 66, y, x + 73, y + 15, paint);
            canvas.drawOval(x - 42, y - 7, x + 7, y + 12, paint);
            canvas.drawOval(x - 8, y - 11, x + 44, y + 13, paint);
        }
        paint.setAlpha(255);
        for (int layer = 0; layer < 3; layer++) {
            float phase = (seconds / (20 + layer * 4) + .31f + layer * .37f) % 1;
            canvas.save();
            canvas.translate(-128 + phase * 620, 37 + layer * 31);
            canvas.scale(142 + layer * 22, 15 + layer * 6);
            paint.setShader(MIST);
            paint.setAlpha(190 - layer * 28);
            canvas.drawCircle(0, 0, 1, paint);
            paint.setShader(null);
            canvas.restore();
        }
        paint.setAlpha(255);
        // Positions use the same normalized canvas as the wallpaper.
        for (int index = 0; index < 32; index++) {
            float y = 352 + index * 2.1f;
            float shoreline = Math.max(36, 40 + (y - 393) * 7);
            float x = 36 + (index * 97 % 300);
            if (x < shoreline) continue;
            float shimmer = (float) Math.sin(seconds * (1.1 + index % 5 * .23) + index * 2.4);
            if (shimmer <= 0) continue;
            paint.setColor(index % 4 == 0 ? 0xff8bbad5 : BRASS);
            paint.setAlpha(Math.round(shimmer * 112));
            paint.setStrokeWidth(.9f);
            canvas.drawLine(x - 3 * shimmer, y, x + 5.7f * shimmer, y, paint);
        }
        canvas.save();
        canvas.translate(23, 147);
        canvas.scale(30, 34);
        paint.setShader(LAMP_GLOW);
        paint.setAlpha(104 + Math.round(23 * (float) Math.sin(seconds * 1.35)));
        canvas.drawCircle(0, 0, 1, paint);
        paint.setShader(null);
        paint.setAlpha(255);
        canvas.restore();
        ferry(canvas, paint, seconds);
    }

    private static void ferry(Canvas canvas, Paint paint, float seconds) {
        float phase = (seconds / 18f + .38f) % 1;
        float x = 27 + 367 * phase;
        float y = 365 + 10 * phase + (float) Math.sin(seconds * 2.1) * .8f;
        canvas.save();
        canvas.translate(x, y);
        paint.setStrokeWidth(.85f);
        for (int i = 0; i < 13; i++) {
            float fraction = (seconds * .68f + i / 13f) % 1;
            float start = -14 - fraction * 63;
            float offset = 5 + fraction * 9;
            paint.setColor(i % 3 == 0 ? BRASS : 0xffb2cfe4);
            paint.setAlpha(Math.round(160 * (1 - fraction)));
            canvas.drawLine(start, offset, start - 7 - fraction * 8, offset + 2.8f, paint);
            canvas.drawLine(start, 6 - fraction * 9, start - 8, 6 - fraction * 12, paint);
        }
        paint.setColor(0xff122435);
        canvas.drawPath(BOAT, paint);
        paint.setColor(0xffb46c57);
        canvas.drawLine(-20, -2, 20, -2, paint);
        paint.setColor(0xffe6d6ac);
        canvas.drawRoundRect(-13, -11, 13, -3, 1.5f, 1.5f, paint);
        paint.setColor(0xff3f4653);
        canvas.drawLine(-14, -11, 14, -11, paint);
        paint.setColor(0xfffaca77);
        for (int i = 0; i < 5; i++) {
            float window = -11 + i * 5;
            canvas.drawRect(window, -8.8f, window + 3.4f, -5.5f, paint);
        }
        canvas.restore();
    }

    static final class Dock extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final long start = SystemClock.uptimeMillis();
        private final boolean animate;

        Dock(Context context, boolean motion) {
            super(context);
            animate = motion && android.animation.ValueAnimator.areAnimatorsEnabled();
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas canvas) {
            float width = getWidth(), height = getHeight();
            if (width <= 0 || height <= 0) return;
            float time = animate ? (SystemClock.uptimeMillis() - start) / 1000f : 0;
            float road = height * .88f;
            paint.setStrokeWidth(Math.max(1, height * .032f));
            paint.setColor(0x9ae4bb7d);
            canvas.drawLine(width * .12f, road, width * .89f, road, paint);
            drawEye(canvas, width * .77f, height * .45f, height * .33f, road, time);
            float progress = animate ? time / 10f % 1 : .45f;
            paint.setColor(CRIMSON);
            drawBus(canvas, width * (.19f + progress * .4f), road, height);
            if (animate && isShown()) SceneAnimationClock.request(this);
        }

        private void drawEye(Canvas canvas, float x, float y, float radius, float base, float time) {
            paint.setColor(BRASS);
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawCircle(x, y, radius, paint);
            canvas.drawLine(x, y, x - radius * .7f, base, paint);
            canvas.drawLine(x, y, x + radius * .45f, base, paint);
            paint.setStyle(Paint.Style.FILL);
            for (int i = 0; i < 12; i++) {
                double angle = time * .35 + i * Math.PI / 6;
                float px = x + radius * (float) Math.cos(angle);
                float py = y + radius * (float) Math.sin(angle);
                paint.setColor(0x9ae4bb7d);
                canvas.drawLine(x, y, px, py, paint);
                paint.setColor(i % 3 == 0 ? 0xfff9deb3 : 0xffc99467);
                canvas.drawRoundRect(px - radius * .13f, py - radius * .08f,
                    px + radius * .13f, py + radius * .08f, radius * .08f, radius * .08f, paint);
            }
        }

        private void drawBus(Canvas canvas, float x, float bottom, float height) {
            float busWidth = height * .88f;
            float top = bottom - height * .52f;
            canvas.drawRoundRect(x, top, x + busWidth, bottom, height * .08f, height * .08f, paint);
            paint.setColor(0xffffe1a6);
            for (int row = 0; row < 2; row++) {
                for (int column = 0; column < 3; column++) {
                    float wx = x + busWidth * (.11f + column * .28f);
                    float wy = top + height * (.08f + row * .19f);
                    canvas.drawRect(wx, wy, wx + busWidth * .2f, wy + height * .105f, paint);
                }
            }
            paint.setColor(0xff152235);
            canvas.drawCircle(x + busWidth * .22f, bottom, height * .084f, paint);
            canvas.drawCircle(x + busWidth * .77f, bottom, height * .084f, paint);
        }
    }
}
