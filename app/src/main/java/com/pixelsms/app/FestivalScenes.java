package com.pixelsms.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

final class FestivalScenes {
    private static final int GOLD = 0xffffcf76;
    private static final int[] HOLI_COLORS = {0xfff653a0, 0xfffdb747, 0xff4ee3dd, 0xff9c78ff};

    static void backdrop(Canvas c, Paint p, int scene, boolean daylight) {
        var art = NewFestival.art(scene);
        int accent = Color.parseColor(art.accent());
        int paper = Color.parseColor(art.paper());
        int ink = Color.parseColor(art.ink());
        p.setShader(new LinearGradient(0, 0, 0, 520,
            new int[]{daylight ? paper : 0xff141624, daylight ? accent : translucent(ink, 245),
                daylight ? paper : 0xff11131b},
            new float[]{0, .58f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 360, 520, p);
        p.setShader(null);
        switch (scene) {
            case NewFestival.HOLI -> {
                heritageStreet(c, p, daylight, 0xffa85251, 0xffed9c70, 0xff683345);
                for (int i = 0; i < 26; i++) {
                    float x = 180 + (i % 2 == 0 ? 1 : -1) * (92 + i * 17 % 83);
                    float y = 180 + i * 43 % 278;
                    circle(c, p, x, y, 8 + i % 6 * 4, translucent(HOLI_COLORS[i % 4], 120));
                }
                for (int i = 0; i < 3; i++) bowl(c, p, 104 + i * 75, 440, HOLI_COLORS[i]);
            }
            case NewFestival.UGADI -> {
                heritageStreet(c, p, daylight, 0xff597149, 0xffffd08a, 0xff364331);
                for (int i = 0; i < 14; i++) {
                    float x = 12 + i * 26;
                    leaf(c, p, x, 80 + wave(i * .28f, 13), i % 2 == 0 ? 25 : -25);
                    circle(c, p, x, 77 + wave(i * .28f, 13), 3.5f, GOLD);
                }
                flower(c, p, 180, 444, 58, 0xfff9e6a3);
                flower(c, p, 180, 444, 41, 0xffe99372);
                bowl(c, p, 180, 420, 0xffbd773c);
                leaf(c, p, 163, 408, 62);
            }
            case NewFestival.GANESH -> {
                heritageStreet(c, p, daylight, 0xff9a572d, 0xffeaa85e, 0xff572d3b);
                fill(p, translucent(0xff8e3b49, 225));
                c.drawRoundRect(74, 211, 286, 416, 91, 91, p);
                fill(p, translucent(GOLD, 110));
                c.drawRoundRect(88, 226, 272, 409, 84, 84, p);
                circle(c, p, 180, 319, 65, translucent(GOLD, 165));
                c.save();
                c.translate(180, 389);
                c.scale(3.1f, 3.1f);
                ganesha(c, p);
                c.restore();
                for (int i = 0; i < 8; i++) lamp(c, p, 39 + i * 40, 444 - i % 2 * 7);
                for (int i = 0; i < 15; i++) circle(c, p, 30 + i * 21, 161 + wave(i * .44f, 14), 5, 0xffffb245);
            }
            case NewFestival.ONAM -> {
                fill(p, translucent(0xff117d72, daylight ? 176 : 153));
                c.drawRect(0, 265, 360, 520, p);
                c.save();
                c.scale(1, .34f);
                circle(c, p, 270, 891, 72, translucent(0xffffd798, 115));
                c.restore();
                for (int i = 0; i < 40; i++) {
                    float x = i * 59 % 360, y = 278 + i * 27 % 200;
                    line(c, p, x, y, x + 12 + i % 4 * 13, y, 1.2f, translucent(paper, 110));
                }
                for (int i = 0; i < 8; i++) palm(c, p, i * 53 - 7, 274, ink, i % 2 == 0 ? 1 : -1);
                boat(c, p, 232, 324, 0);
                flower(c, p, 180, 448, 57, GOLD);
                flower(c, p, 180, 448, 36, 0xffef8064);
            }
            default -> navaratriBackdrop(c, p, scene, daylight, accent, ink);
        }
    }

    private static void heritageStreet(Canvas c, Paint p, boolean daylight, int walls, int gold, int shadow) {
        circle(c, p, 271, 162, 52, translucent(gold, daylight ? 166 : 88));
        fill(p, translucent(shadow, 160));
        c.drawRect(0, 354, 360, 520, p);
        for (int side : new int[]{-1, 1}) {
            c.save();
            c.translate(180, 0);
            c.scale(side, 1);
            for (int i = 2; i >= 0; i--) {
                float x = 105 - i * 25, y = 190 + i * 40;
                fill(p, translucent(walls, 229 - i * 31));
                c.drawRect(x, y, x + 65, 390, p);
                fill(p, translucent(gold, 217 - i * 40));
                c.drawRoundRect(x + 7, y + 16, x + 42, y + 56, 11, 11, p);
                fill(p, shadow);
                c.drawRoundRect(x + 13, y + 23, x + 35, y + 55, 8, 8, p);
                line(c, p, x, y + 3, x + 65, y + 3, 3, gold);
                line(c, p, x, 387, x + 50, 387, 2, gold);
            }
            c.restore();
        }
        for (int i = 0; i < 6; i++) {
            line(c, p, 56 + i * 47, 520, 145 + i * 13, 356, 1.5f, translucent(gold, 94));
        }
    }

    private static void navaratriBackdrop(Canvas c, Paint p, int scene, boolean daylight, int accent, int ink) {
        int day = scene - NewFestival.NAVARATRI;
        float horizon = 294 + day % 3 * 15;
        circle(c, p, day % 2 == 0 ? 270 : 86, 155, 49 + day * 2, translucent(GOLD, daylight ? 218 : 111));
        for (int ridge = 0; ridge < 3; ridge++) {
            Path hills = new Path();
            hills.moveTo(0, horizon + ridge * 23);
            for (int x = 0; x <= 360; x += 36) {
                hills.lineTo(x, horizon + ridge * 23 + wave(x * .029f + day + ridge, 24 + day * 2));
            }
            hills.lineTo(360, 520);
            hills.lineTo(0, 520);
            hills.close();
            fill(p, translucent(ink, 91 + ridge * 45));
            c.drawPath(hills, p);
        }
        // Layered shrine silhouettes inspired by South Indian temple towers.
        for (int side : new int[]{-1, 1}) {
            float x = 180 + side * (97 + day % 3 * 9);
            for (int tier = 0; tier < 5; tier++) {
                float half = 31 - tier * 5;
                float y = 359 - tier * (12 + day % 2 * 3);
                fill(p, ink);
                c.drawRoundRect(x - half, y - 10, x + half, y + 3, 4, 4, p);
                line(c, p, x - half, y + 1, x + half, y + 1, 1.8f, translucent(GOLD, 160));
            }
        }
        // The wallpaper depicts the shrine and offerings. The deity remains in the dock scene.
        fill(p, translucent(ink, 223));
        c.drawRoundRect(118, 282, 242, 417, 51, 51, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2);
        p.setColor(translucent(GOLD, 147));
        c.drawRoundRect(123, 288, 237, 410, 47, 47, p);
        p.setStyle(Paint.Style.FILL);
        flower(c, p, 180, 397, 49, translucent(accent, 209));
        flower(c, p, 180, 397, 31, translucent(GOLD, 203));
        if (day % 3 == 0) {
            bowl(c, p, 180, 364, accent);
            for (int i = 0; i < 5; i++) leaf(c, p, 165 + i * 8, 342, 36 - 18 * i);
        } else if (day % 3 == 1) {
            lamp(c, p, 162, 366);
            lamp(c, p, 198, 366);
        } else {
            for (int i = 0; i < 5; i++) flower(c, p, 160 + i * 10, 362 + wave(i, 7), 7, accent);
        }
        for (int i = 0; i < 8; i++) lamp(c, p, 33 + 42 * i, 455 + 9 * (i % 2));
    }

    static void motion(Canvas c, Paint p, int scene, float time) {
        int accent = Color.parseColor(NewFestival.art(scene).accent());
        if (scene == NewFestival.ONAM) {
            boat(c, p, 64 + (float) (1 + Math.sin(time * .35)) * 112, 378 + wave(time, 2), time);
        }
        for (int i = 0; i < 16; i++) {
            float phase = (time * (.08f + i % 3 * .02f) + i * .193f) % 1f;
            float x = (i * 97 % 360) + wave(time + i, 12);
            float y = 43 + phase * 427;
            int alpha = Math.round((float) Math.sin(phase * Math.PI) * 148);
            if (scene == NewFestival.UGADI) {
                c.save();
                c.rotate(time * 17 + i * 45, x, y);
                fill(p, translucent(0xff92bc57, alpha));
                c.drawOval(x - 3, y - 7, x + 3, y + 7, p);
                c.restore();
            } else {
                int tint = scene == NewFestival.HOLI ? HOLI_COLORS[i % 4] : i % 3 == 0 ? accent : GOLD;
                circle(c, p, x, y, 1.5f + i % 4, translucent(tint, alpha));
            }
        }
    }

    static final class Dock extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int scene;
        private final boolean animated;
        private final long start = SystemClock.uptimeMillis();

        Dock(Context context, int scene, boolean animated) {
            super(context);
            this.scene = scene;
            this.animated = animated;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas c) {
            float time = animated ? (SystemClock.uptimeMillis() - start) / 1000f : 0;
            float unit = getHeight() / 44f;
            if (unit <= 0) return;
            float width = getWidth() / unit;
            c.save();
            c.scale(unit, unit);
            switch (scene) {
                case NewFestival.HOLI -> {
                    kid(c, paint, 20, 40, 1, wave(time * 3, 1.5f), HOLI_COLORS[0], false);
                    kid(c, paint, 48, 39, 1, wave(time * 3 + 1, 2), HOLI_COLORS[3], true);
                    kid(c, paint, width - 20, 40, -1, wave(time * 3 + 2, 1.5f), HOLI_COLORS[2], false);
                    kid(c, paint, width - 48, 39, -1, wave(time * 3 + 3, 2), HOLI_COLORS[1], true);
                    for (int i = 0; i < 2; i++) {
                        float origin = 42 + i * 28;
                        float distance = Math.max(8, width / 2 - origin + 18);
                        spray(c, paint, origin, distance, time + i * .53f, 1, HOLI_COLORS[i == 0 ? 0 : 3]);
                        spray(c, paint, width - origin, distance, time + .7f + i * .53f, -1, HOLI_COLORS[i + 1]);
                    }
                }
                case NewFestival.GANESH -> {
                    c.save();
                    c.translate(width - 27, 39);
                    c.scale(.88f, .88f);
                    ganesha(c, paint);
                    c.restore();
                    float cycle = (time % 7f);
                    float run = cycle < 2.6f ? cycle / 2.6f : cycle < 3.5f ? 1 :
                        Math.max(0, 1 - (cycle - 3.5f) / 2.2f);
                    float x = 22 + run * Math.max(5, width - 75);
                    boolean carrying = cycle >= 3.1f && cycle < 6.4f;
                    float bounce = cycle < 2.6f || cycle >= 3.5f && cycle < 5.7f ? wave(time * 20, 2) : 0;
                    mouse(c, paint, x, 34 + bounce, cycle < 3.5f ? 1 : -1,
                        carrying, time, cycle > 5.7f);
                    if (cycle >= 2.6f && cycle < 3.1f) {
                        float give = (cycle - 2.6f) / .5f;
                        circle(c, paint, width - 39 - give * 9, 23 + give * 8, 3.5f, GOLD);
                    }
                }
                case NewFestival.ONAM -> {
                    flower(c, paint, width - 20, 24, 13, GOLD);
                    boat(c, paint, width / 2 + wave(time * .8f, width * .34f), 29 + wave(time, 2), time);
                }
                default -> {
                    int day = scene - NewFestival.NAVARATRI;
                    int accent = Color.parseColor(NewFestival.art(scene).accent());
                    float goddessX = width / 2 + 17;
                    c.save();
                    c.translate(goddessX, 41);
                    goddess(c, paint, day, accent);
                    c.restore();
                    float phase = time % 9f;
                    float approach = Math.min(1, phase / 3.2f);
                    if (phase > 7.4f) approach = Math.max(0, (9 - phase) / 1.6f);
                    float x = 25 + (goddessX - 36) * approach;
                    if (day == 1 || day == 8) {
                        symbol(c, paint, NewFestival.art(scene).mark(), goddessX - 19,
                            32 + wave(time * 2f, 2), 15);
                    } else {
                        mount(c, paint, day, x, 35, phase, approach >= 1);
                    }
                    lamp(c, paint, goddessX + 42, 39);
                }
            }
            c.restore();
            if (animated && isShown() && getWindowVisibility() == VISIBLE) SceneAnimationClock.request(this);
        }
    }

    static final class Mark extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int scene;
        private final boolean animated;

        Mark(Context context, int scene, boolean animated) {
            super(context);
            this.scene = scene;
            this.animated = animated;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas c) {
            float d = Math.min(getWidth(), getHeight());
            float time = animated ? SystemClock.uptimeMillis() % 6000L / 1000f : 0;
            var art = NewFestival.art(scene);
            float x = getWidth() - d * .26f;
            float y = d * .31f + wave(time * 1.05f, d * .045f);
            circle(c, paint, x, y, d * .24f, translucent(Color.parseColor(art.ink()), 224));
            circle(c, paint, x - d * .06f, y - d * .09f, d * .06f, 0x88ffffff);
            symbol(c, paint, art.mark(), x, y + d * .11f, d * .28f);
            if (animated && isShown() && getWindowVisibility() == VISIBLE) postInvalidateDelayed(50);
        }
    }

    static final class Search extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final NewFestival.Art art;
        private final boolean animated;

        Search(Context context, int scene, boolean animated) {
            super(context);
            art = NewFestival.art(scene);
            this.animated = animated;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas c) {
            float unit = Math.min(getWidth(), getHeight()) / 44f;
            c.save();
            c.translate((getWidth() - 44 * unit) / 2, (getHeight() - 44 * unit) / 2);
            c.scale(unit, unit);
            int accent = Color.parseColor(art.accent());
            line(c, paint, 27, 27, 37, 37, 9, Color.parseColor(art.ink()));
            line(c, paint, 27, 27, 36, 36, 5, accent);
            paint.setShader(new android.graphics.RadialGradient(15, 12, 23,
                new int[]{Color.parseColor(art.paper()), accent, Color.parseColor(art.ink())},
                new float[]{0, .65f, 1}, Shader.TileMode.CLAMP));
            c.drawCircle(19, 19, 15, paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.8f);
            paint.setColor(0xcdffffff);
            c.drawCircle(19, 19, 14.4f, paint);
            paint.setStyle(Paint.Style.FILL);
            float blink = animated ? wave(SystemClock.uptimeMillis() % 4000 / 450f, 1.8f) : 0;
            symbol(c, paint, art.mark(), 19, 24, 14);
            circle(c, paint, 11, 10, 2.2f + blink * .3f, 0xdfffffff);
            c.restore();
            if (animated && isShown() && getWindowVisibility() == VISIBLE) postInvalidateDelayed(70);
        }
    }

    private static void goddess(Canvas c, Paint p, int day, int accent) {
        circle(c, p, 0, -24, 15.5f, translucent(GOLD, 96));
        circle(c, p, 0, -24, 12.8f, translucent(GOLD, 146));
        circle(c, p, 0, -23, 6.2f, 0xff3a233c);
        fill(p, accent);
        c.drawOval(-13, -12, 13, 2, p);
        c.drawRoundRect(-6.5f, -19, 6.5f, -4, 5, 5, p);
        fill(p, translucent(GOLD, 205));
        c.drawOval(-12, -4, 12, 1, p);
        line(c, p, 4, -17, -3, -6, 2.1f, GOLD);
        float hand = day % 2 == 0 ? 1 : -1;
        line(c, p, hand * 4, -16, hand * 12, -21, 2.8f, 0xffc78768);
        line(c, p, -hand * 4, -15, -hand * 11, -7, 2.8f, 0xffc78768);
        circle(c, p, 0, -23, 4.5f, day == 6 ? 0xff75467d : 0xffd99572);
        circle(c, p, 0, -24, .8f, 0xff983c57);
        circle(c, p, -4.2f, -21, 1, GOLD);
        circle(c, p, 4.2f, -21, 1, GOLD);
        if (day != 1) {
            fill(p, GOLD);
            c.drawRoundRect(-4.5f, -31, 4.5f, -27, 2, 2, p);
            circle(c, p, 0, -32, 1.8f, GOLD);
        }
        String emblem = switch (day) {
            case 0 -> "🔱";
            case 1 -> "📿";
            case 2 -> "🔔";
            case 3 -> "☀";
            case 4 -> "🪷";
            case 5 -> "⚔";
            case 6 -> "⚡";
            case 7 -> "✦";
            default -> "🪷";
        };
        symbol(c, p, emblem, hand * 14, -21, 9);
    }

    private static void mount(Canvas c, Paint p, int day, float x, float y, float time, boolean resting) {
        boolean bovine = day == 0 || day == 7;
        boolean tiger = day == 2;
        boolean donkey = day == 6;
        int fur = bovine ? 0xffebdcc5 : donkey ? 0xffb8a2bc : tiger ? 0xffd69251 : 0xffc59455;
        c.save();
        c.translate(x, y + (resting ? wave(time * 2, .5f) : wave(time * 15, 1.5f)));
        if (time > 7.4f) c.scale(-1, 1);
        float step = resting ? 0 : wave(time * 19, 3);
        line(c, p, -5, 1, -6 + step, resting ? 3 : 7, 2.4f, fur);
        line(c, p, 4, 1, 5 - step, resting ? 3 : 7, 2.4f, fur);
        line(c, p, -8, 0, -13, resting ? 2 : -4, 1.8f, fur);
        fill(p, fur);
        c.drawOval(-10, -5, 8, 4, p);
        float headY = resting ? -1 : -4;
        if (!bovine && !tiger && !donkey) circle(c, p, 7, headY, 5.4f, 0xff785234);
        circle(c, p, 8, headY, 4, fur);
        if (bovine || donkey) {
            line(c, p, 6, headY - 2, 4.2f, headY - 6, 1.5f, bovine ? GOLD : fur);
            line(c, p, 9, headY - 3, 10.4f, headY - 7, 1.5f, bovine ? GOLD : fur);
        }
        if (tiger) for (int i = 0; i < 3; i++)
            line(c, p, -6 + i * 4, -4, -5 + i * 4, -1, 1.3f, 0xff553136);
        if (resting) line(c, p, 8, headY, 10, headY, .75f, 0xff4d333d);
        else circle(c, p, 9.5f, headY - 1, .75f, 0xff422936);
        c.restore();
    }

    private static void flower(Canvas c, Paint p, float x, float y, float size, int tint) {
        c.save();
        c.translate(x, y);
        fill(p, tint);
        for (int i = 0; i < 10; i++) {
            c.drawOval(-size * .23f, -size, size * .23f, -size * .17f, p);
            c.rotate(36);
        }
        c.restore();
        circle(c, p, x, y, size * .19f, 0xfff69d4e);
    }

    private static void leaf(Canvas c, Paint p, float x, float y, float angle) {
        c.save();
        c.translate(x, y);
        c.rotate(angle);
        fill(p, 0xff669e4b);
        c.drawOval(-5, 0, 5, 21, p);
        line(c, p, 0, 1, 0, 19, 1, 0xffc2df72);
        c.restore();
    }

    private static void bowl(Canvas c, Paint p, float x, float y, int color) {
        fill(p, 0xffa8573a);
        c.drawRoundRect(x - 13, y - 5, x + 13, y + 6, 6, 6, p);
        fill(p, color);
        c.drawOval(x - 13, y - 7, x + 13, y - 1, p);
        circle(c, p, x + 3, y - 5, 3, translucent(Color.WHITE, 120));
    }

    private static void lamp(Canvas c, Paint p, float x, float y) {
        circle(c, p, x, y - 4, 12, 0x37ffb459);
        fill(p, GOLD);
        c.drawOval(x - 2, y - 11, x + 2, y - 2, p);
        fill(p, 0xffdc754b);
        c.drawOval(x - 7, y - 2, x + 7, y + 3, p);
    }

    private static void palm(Canvas c, Paint p, float x, float y, int color, int direction) {
        line(c, p, x, y, x + direction * 12, y - 58, 4, color);
        for (int i = 0; i < 5; i++) {
            c.save();
            c.translate(x + direction * 12, y - 58);
            c.rotate(-120 + 49 * i);
            fill(p, color);
            c.drawOval(-5, 0, 5, 33, p);
            c.restore();
        }
    }

    private static void boat(Canvas c, Paint p, float x, float y, float time) {
        fill(p, 0xff6c3c29);
        c.drawOval(x - 28, y - 1, x + 28, y + 7, p);
        Path prow = new Path();
        prow.moveTo(x + 13, y + 1);
        prow.quadTo(x + 31, y - 2, x + 36, y - 12);
        prow.quadTo(x + 34, y + 4, x + 22, y + 5);
        prow.close();
        c.drawPath(prow, p);
        for (int i = 0; i < 5; i++) {
            float seat = x - 19 + i * 8;
            circle(c, p, seat, y - 5, 2.4f, GOLD);
            line(c, p, seat, y - 2, seat - 4 + wave(time * 9 - i * .35f, 5), y + 8, 1.4f, 0xffe6b66f);
        }
    }

    private static void kid(Canvas c, Paint p, float x, float y, int direction, float bob, int shirt, boolean girl) {
        c.save();
        c.translate(x, y + bob);
        c.scale(direction, 1);
        line(c, p, -2, -11, -5, -1, 4, 0xff473046);
        line(c, p, 3, -11, 6, -1, 4, 0xff473046);
        fill(p, shirt);
        c.drawRoundRect(-6, -24, 7, -9, 4, 4, p);
        if (girl) {
            line(c, p, -5, -28, -10, -18 + bob, 4, 0xff382336);
            circle(c, p, -10, -19 + bob, 2, GOLD);
        }
        circle(c, p, 1, -28, 6.5f, girl ? 0xffb76d51 : 0xff9f5c43);
        fill(p, 0xff382336);
        c.drawArc(-6, -36, 8, -23, 180, 180, true, p);
        circle(c, p, 4, -28, 1, 0xff362239);
        line(c, p, 4, -20, 12, -18, 3, 0xff9f5c43);
        line(c, p, 8, -19, 22, -19, 4, GOLD);
        line(c, p, 16, -19, 16, -14, 3, 0xff79c5dd);
        line(c, p, 21, -20, 24, -20, 2, 0xffdbf8ff);
        c.restore();
    }

    private static void spray(Canvas c, Paint p, float origin, float distance, float time, int direction, int tint) {
        float burst = time % 2.4f;
        if (burst > 1.17f) return;
        for (int i = 0; i < 19; i++) {
            float q = burst - i * .027f;
            if (q < 0 || q > .8f) continue;
            float x = origin + direction * distance * q / .8f;
            float y = 20 - (7 + i % 6 * 2) * q + q * q * (8 + i % 7 * 3);
            circle(c, p, x, y, 1.4f + i % 5 * .48f, translucent(tint, (int) (235 * (1 - q))));
        }
    }

    private static void ganesha(Canvas c, Paint p) {
        fill(p, 0xffc55f54);
        c.drawOval(-16, -14, 16, 1, p);
        circle(c, p, -10, -23, 6, 0xffed9a78);
        circle(c, p, 10, -23, 6, 0xffed9a78);
        circle(c, p, 0, -25, 9, 0xffffb088);
        fill(p, GOLD);
        c.drawRoundRect(-6, -37, 6, -32, 2, 2, p);
        circle(c, p, 0, -38, 2, GOLD);
        circle(c, p, -4, -25, 1, 0xff482c35);
        circle(c, p, 4, -25, 1, 0xff482c35);
        Path trunk = new Path();
        trunk.moveTo(0, -23);
        trunk.cubicTo(-1, -16, 2, -12, 8, -16);
        p.setColor(0xffffb088);
        p.setStrokeWidth(4);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStyle(Paint.Style.STROKE);
        c.drawPath(trunk, p);
        p.setStyle(Paint.Style.FILL);
        circle(c, p, -14, -10, 3.4f, GOLD);
    }

    private static void mouse(Canvas c, Paint p, float x, float y, int direction, boolean carrying,
                              float time, boolean eating) {
        c.save();
        c.translate(x, y);
        c.scale(direction, 1);
        float step = eating ? 0 : wave(time * 20, 3);
        line(c, p, -5, 4, -6 + step, 7, 1.8f, 0xffc8aab2);
        line(c, p, 3, 4, 5 - step, 7, 1.8f, 0xffc8aab2);
        line(c, p, -7, 1, -13, -1, 1.8f, 0xffc8aab2);
        fill(p, 0xffbdb0bd);
        c.drawOval(-9, -4, 7, 5, p);
        circle(c, p, 6, -2, 4, 0xffcfc1ce);
        circle(c, p, 4, -6, 2.5f, 0xffee93a9);
        circle(c, p, 8, -3, .8f, 0xff382832);
        if (carrying) circle(c, p, 11, 1 + (eating ? wave(time * 22, 1.7f) : 0), 3.3f, GOLD);
        c.restore();
    }

    private static void symbol(Canvas c, Paint p, String text, float x, float y, float size) {
        fill(p, Color.WHITE);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(size);
        c.drawText(text, x, y, p);
    }

    private static void line(Canvas c, Paint p, float x, float y, float endX, float endY, float width, int color) {
        fill(p, color);
        p.setStrokeWidth(width);
        p.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(x, y, endX, endY, p);
    }

    private static void circle(Canvas c, Paint p, float x, float y, float radius, int color) {
        fill(p, color);
        c.drawCircle(x, y, radius, p);
    }

    private static void fill(Paint paint, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
    }

    private static int translucent(int color, int alpha) { return (color & 0x00ffffff) | (alpha << 24); }

    private static float wave(float phase, float amplitude) { return (float) Math.sin(phase) * amplitude; }
}
