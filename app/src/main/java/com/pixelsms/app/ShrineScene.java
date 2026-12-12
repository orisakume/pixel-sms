package com.pixelsms.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;
import java.time.LocalTime;

final class ShrineScene {
    static final int LAUNCHER_ICON = SeasonalThemes.FIRST_ICON + SeasonalThemes.WINTER - SeasonalThemes.FIRST + 1;
    private static final int ASCEND = 6 * 3600, ARRIVE = 12 * 3600, LEAVE = 14 * 3600, RETURN = 20 * 3600;
    private static final int ROOF = 0xff312c3b, GOLD = 0xfff3c78b;
    private static final float FOOT = 510, LANDING = 232;
    // Centerline traced from the stair treads in wallpaper_japanese_shrine.
    private static final float[] STEP_Y = {232, 245, 255, 271, 285, 300, 313, 329, 345, 359, 377, 393, 412, 432, 451, 475, 510};
    private static final float[] STEP_X = {180, 182, 194, 225, 231, 145, 141, 177, 224, 237, 192, 142, 128, 148, 198, 227, 229};
    private static final float[][] LAMPS = {
        {50, 357, 15}, {303, 372, 16}, {240, 310, 10}, {96, 278, 10},
        {268, 269, 8}, {139, 245, 7}, {237, 245, 8}, {178, 216, 6}
    };
    private static final RadialGradient LAMP_HALO = new RadialGradient(0, 0, 1,
        0xcaffbc69, 0x00ffbc69, Shader.TileMode.CLAMP);
    private static final Path ROBE = path(-4, -22, 4, -22, 5, -14, 7, -4, -7, -4, -5, -14);
    private static final Path SLEEVE = path(-4, -22, -6, -22, -10, -12, -6, -10, -3, -16);

    private static void lantern(Canvas c, Paint p, float x, float y, float scale, boolean light) {
        c.save();
        c.translate(x, y);
        c.scale(scale, scale);
        p.setColor(light ? 0xff8b8188 : 0xff777283);
        c.drawRect(-2, -16, 2, 1, p);
        c.drawRoundRect(-8, -2, 8, 2, 2, 2, p);
        c.drawRoundRect(-7, -26, 7, -16, 2, 2, p);
        polygon(c, p, -10, -25, -6, -31, 6, -31, 10, -25);
        p.setColor(GOLD);
        c.drawRect(-3, -24, 3, -19, p);
        c.restore();
    }

    static void motion(Canvas c, Paint p, float seconds, boolean preview) {
        for (int i = 0; i < LAMPS.length; i++) {
            float[] lamp = LAMPS[i];
            float glow = (float) Math.sin(seconds * (.48f + i * .07f) + i * 2.1f);
            c.save();
            c.translate(lamp[0], lamp[1]);
            c.scale(lamp[2], lamp[2]);
            p.setShader(LAMP_HALO);
            p.setAlpha(Math.round(43 + 15 * glow));
            c.drawCircle(0, 0, 1, p);
            p.setShader(null);
            p.setAlpha(255);
            c.restore();
        }
        Journey position = preview
            ? journey(ASCEND + (seconds % 20) / 20 * (RETURN - ASCEND))
            : journey(LocalTime.now().toSecondOfDay());
        visitors(c, p, seconds, position);
        for (int i = 0; i < 18; i++) {
            float phase = (seconds / (12 + i % 9) + i * .143f) % 1;
            float fromX = i % 2 == 0 ? 14 + i * 5 : 347 - i * 5;
            float fromY = 6 + i % 4 * 36;
            float x = fromX + (180 - fromX) * phase * .62f + (float) Math.sin(seconds * .65 + i) * 15;
            float y = fromY + phase * (526 - fromY);
            float width = 1.6f + Math.abs((float) Math.cos(seconds * 1.6 + i)) * 2;
            int opacity = (int) (190 * Math.min(1, Math.min(phase * 14, (1 - phase) * 7)));
            c.save();
            c.rotate(phase * 360 + i * 13, x, y);
            p.setColor(i % 3 == 0 ? 0xffb5ac79 : i % 3 == 1 ? 0xfff6bdcb : 0xffdf8ca6);
            p.setAlpha(opacity);
            c.drawOval(x - width, y - 1.6f, x + width, y + 1.6f, p);
            c.restore();
        }
        p.setAlpha(255);
    }

    private static float routeX(float y) {
        int next = 1;
        while (next < STEP_Y.length - 1 && y > STEP_Y[next]) next++;
        int previous = next - 1;
        float t = (y - STEP_Y[previous]) / (STEP_Y[next] - STEP_Y[previous]);
        float a = STEP_X[Math.max(0, previous - 1)], b = STEP_X[previous];
        float d = STEP_X[Math.min(STEP_X.length - 1, next + 1)], c = STEP_X[next];
        return b + .5f * t * (c - a + t * (2 * a - 5 * b + 4 * c - d + t * (3 * b - a - 3 * c + d)));
    }

    static final class Canopy {
        private static final int COLUMNS = 22, ROWS = 32;
        private final float[] vertices = new float[(COLUMNS + 1) * (ROWS + 1) * 2];
        private final float[] flexibility = new float[vertices.length / 2];

        Canopy() {
            for (int row = 0; row <= ROWS; row++) {
                for (int col = 0; col <= COLUMNS; col++) {
                    float x = col / (float) COLUMNS, y = row / (float) ROWS;
                    float sides = Math.max(0, Math.abs(x - .5f) - .27f) * 3.5f;
                    float top = Math.max(0, .15f - y) * 4;
                    float edges = Math.min(1, Math.min(Math.min(x, 1 - x), Math.min(y, 1 - y)) * 16);
                    flexibility[row * (COLUMNS + 1) + col] = edges * Math.max(sides, top);
                }
            }
        }

        void draw(Canvas canvas, Bitmap photo, Paint paint, float seconds) {
            float wind = (float) Math.sin(seconds * .86) + .35f * (float) Math.sin(seconds * 1.67);
            for (int row = 0, index = 0; row <= ROWS; row++) {
                float sway = wind * 1.7f * (float) Math.sin(row * .21 + seconds * .78);
                for (int col = 0; col <= COLUMNS; col++, index++) {
                    float amount = flexibility[index];
                    vertices[index * 2] = col * 360f / COLUMNS + sway * amount;
                    vertices[index * 2 + 1] = row * 520f / ROWS + sway * amount * .35f;
                }
            }
            canvas.drawBitmapMesh(photo, COLUMNS, ROWS, vertices, 0, null, 0, paint);
        }
    }

    record Journey(float progress, boolean praying, boolean descending) {}

    static Journey journey(float second) {
        if (second < ASCEND || second >= RETURN) return new Journey(0, false, false);
        if (second < ARRIVE) return new Journey((second - ASCEND) / (ARRIVE - ASCEND), false, false);
        if (second < LEAVE) return new Journey(1, true, false);
        return new Journey((RETURN - second) / (RETURN - LEAVE), false, true);
    }

    static void visitors(Canvas c, Paint p, float seconds, Journey journey) {
        float progress = journey.progress();
        if (progress == 0) return;
        float y = FOOT + (LANDING - FOOT) * progress;
        float x = routeX(y);
        float scale = 1.27f - .47f * progress;
        float step = (float) Math.sin(seconds * 5);
        float bow = journey.praying() ? (.5f + .5f * (float) Math.sin(seconds * 1.55f)) : 0;
        figure(c, p, x - 9 * scale, y - 3, scale, false, step, bow, journey.praying(), journey.descending());
        figure(c, p, x + 10 * scale, y + 4, scale, true, -step, bow, journey.praying(), journey.descending());
    }

    private static void figure(Canvas c, Paint p, float x, float y, float scale, boolean girl,
                               float step, float bow, boolean praying, boolean facingFront) {
        c.save();
        c.translate(x, y - (praying ? 0 : Math.abs(step) * scale * 1.1f));
        c.scale(scale, scale);
        p.setColor(0x55271f32);
        c.drawOval(-7, -2, 7, 2, p);
        float stride = praying ? 0 : step * 2.3f;
        sandal(c, p, -3.4f, -Math.max(0, stride));
        sandal(c, p, 3.4f, Math.min(0, stride));
        c.scale(1, 1 - .21f * bow, 0, -10);
        c.rotate(-6 * bow, 0, -10);
        p.setColor(girl ? 0xffad4f76 : 0xff3a6170);
        for (int side = -1; side <= 1; side += 2) {
            c.save();
            c.scale(side, 1);
            c.rotate(praying ? -21 : stride * 4 * side, -4, -21);
            c.drawPath(SLEEVE, p);
            c.restore();
        }
        p.setColor(girl ? 0xffdc83a8 : 0xff5a8c93);
        c.drawPath(ROBE, p);
        p.setColor(girl ? 0xffffcfda : 0xffa2c4c8);
        p.setStrokeWidth(.7f);
        if (facingFront) {
            c.drawLine(-3.8f, -21, 3.1f, -15, p);
            c.drawLine(3.8f, -21, -2.9f, -15, p);
        } else {
            c.drawLine(0, -21, 0, -15, p);
        }
        for (int i = 0; i < 3; i++) {
            float detailX = (i - 1) * 3.2f;
            if (girl) blossom(c, p, detailX, -6.8f - (i % 2) * 2, .63f);
            else c.drawLine(detailX * .7f, -10, detailX, -4.5f, p);
        }
        p.setColor(girl ? 0xfff6bf8f : 0xffc4c9b5);
        c.drawRoundRect(-5.2f, -15.1f, 5.2f, -11.1f, 1, 1, p);
        if (!facingFront && girl) c.drawRoundRect(-3.6f, -15.9f, 3.6f, -10.5f, 1.3f, 1.3f, p);
        p.setColor(0xfff1bd9e);
        c.drawOval(-4.8f, -30, 4.8f, -21.7f, p);
        p.setColor(ROOF);
        c.drawOval(-5, -31, 5, facingFront ? -25.6f : -22, p);
        if (facingFront) {
            c.drawCircle(-1.8f, -24.8f, .55f, p);
            c.drawCircle(1.8f, -24.8f, .55f, p);
            p.setColor(0xffa96568);
            c.drawOval(-.9f, -23.3f, .9f, -22.8f, p);
        }
        if (girl) {
            p.setColor(ROOF);
            c.drawCircle(3.6f, -30, 2.8f, p);
            p.setColor(0xffffcdda);
            blossom(c, p, 4.7f, -28.6f, .85f);
        }
        if (praying) {
            p.setColor(0xfff1bd9e);
            c.drawRoundRect(-1.8f, -18, 1.8f, -12, 1.5f, 1.5f, p);
        }
        c.restore();
    }

    private static void sandal(Canvas c, Paint p, float x, float lift) {
        p.setColor(0xffffe5d1);
        c.drawRoundRect(x - 2, -5 + lift, x + 2, -.8f + lift, 1.1f, 1.1f, p);
        p.setColor(ROOF);
        c.drawRoundRect(x - 2.2f, -2.4f + lift, x + 2.2f, lift, .7f, .7f, p);
    }

    private static void blossom(Canvas c, Paint p, float x, float y, float r) {
        for (int i = 0; i < 5; i++) {
            double angle = i * Math.PI * .4;
            c.drawCircle(x + (float) Math.cos(angle) * r, y + (float) Math.sin(angle) * r, r * .78f, p);
        }
    }

    private static void polygon(Canvas c, Paint p, float... points) {
        c.drawPath(path(points), p);
    }

    private static Path path(float... points) {
        Path path = new Path();
        path.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) path.lineTo(points[i], points[i + 1]);
        path.close();
        return path;
    }

    static View icon(Context context, String symbol, int tint) {
        return switch (symbol) {
            case "search", "chat", "people", "grid", "settings", "compose", "plus", "sakura" ->
                new ShrineIcon(context, symbol, tint);
            default -> null;
        };
    }

    private static final class ShrineIcon extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String symbol;
        private final int tint;

        ShrineIcon(Context context, String symbol, int tint) {
            super(context);
            this.symbol = symbol;
            this.tint = tint;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas c) {
            float s = Math.min(getWidth(), getHeight()) / 32f;
            c.save();
            c.translate((getWidth() - 32 * s) / 2, (getHeight() - 32 * s) / 2);
            c.scale(s, s);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(2.8f);
            paint.setColor(tint);
            switch (symbol) {
                case "search" -> {
                    paint.setStyle(Paint.Style.STROKE);
                    c.drawCircle(13, 13, 9, paint);
                    c.drawLine(20, 20, 27, 27, paint);
                    paint.setStyle(Paint.Style.FILL);
                    flower(c, 13, 13, 2.6f);
                }
                case "chat" -> {
                    c.drawRoundRect(3, 5, 29, 24, 7, 7, paint);
                    polygon(c, paint, 7, 21, 7, 28, 15, 22);
                    flower(c, 16, 14.5f, 3.3f);
                }
                case "people" -> {
                    c.drawCircle(10, 9, 3.6f, paint);
                    c.drawCircle(22, 9, 3.6f, paint);
                    polygon(c, paint, 7, 14, 13, 14, 17, 26, 3, 26);
                    polygon(c, paint, 19, 14, 25, 14, 29, 26, 16, 26);
                    paint.setColor(0xffb85f73);
                    c.drawRect(6, 19, 14, 21, paint);
                    c.drawRect(18, 19, 26, 21, paint);
                }
                case "grid" -> {
                    c.drawRect(7, 10, 10, 28, paint);
                    c.drawRect(22, 10, 25, 28, paint);
                    c.drawRoundRect(4, 14, 28, 17, 1, 1, paint);
                    paint.setColor(0xffb85f73);
                    polygon(c, paint, 2, 5, 16, 8, 30, 5, 28, 10, 4, 10);
                }
                case "settings" -> {
                    flower(c, 16, 16, 7);
                    paint.setColor(tint);
                    c.drawCircle(16, 16, 3.1f, paint);
                }
                case "sakura" -> flower(c, 16, 16, 7);
                default -> {
                    c.drawLine(16, 6, 16, 26, paint);
                    c.drawLine(6, 16, 26, 16, paint);
                    flower(c, 22, 9, 2.6f);
                }
            }
            c.restore();
        }

        private void flower(Canvas canvas, float x, float y, float radius) {
            paint.setColor(0xffbd627c);
            blossom(canvas, paint, x, y, radius);
            paint.setColor(0xffffdfad);
            canvas.drawCircle(x, y, radius * .32f, paint);
        }
    }

    static final class Dock extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean animated;

        Dock(Context context, boolean motion) {
            super(context);
            animated = motion && android.animation.ValueAnimator.areAnimatorsEnabled();
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas c) {
            float h = getHeight(), x = getWidth() * .5f;
            if (h <= 0 || x <= 0) return;
            float scale = h / 34;
            paint.setColor(0x55e79eb0);
            paint.setStrokeWidth(Math.max(1, h * .045f));
            c.drawLine(x * .21f, h * .88f, x * 1.79f, h * .88f, paint);
            lantern(c, paint, x * .23f, h * .88f, scale, false);
            lantern(c, paint, x * 1.77f, h * .88f, scale, false);
            paint.setColor(0xffe1a2b1);
            blossom(c, paint, x * .5f, h * .7f, h * .075f);
            blossom(c, paint, x * 1.5f, h * .7f, h * .075f);
            float progress = journey(LocalTime.now().toSecondOfDay()).progress();
            if (progress < .04f) {
                int opacity = Math.round((1 - progress / .04f) * 255);
                int layer = c.saveLayerAlpha(0, 0, getWidth(), h, opacity);
                float stairEntrance = x * 1.28f;
                figure(c, paint, stairEntrance - 9 * scale, h * .97f, scale, false, 0, 0, false, true);
                figure(c, paint, stairEntrance + 9 * scale, h * .97f, scale, true, 0, 0, false, true);
                c.restoreToCount(layer);
            }
            if (animated && isShown()) postInvalidateDelayed(1000 - SystemClock.uptimeMillis() % 1000);
        }
    }
}
