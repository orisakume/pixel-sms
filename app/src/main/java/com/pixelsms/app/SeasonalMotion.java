package com.pixelsms.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;

final class SeasonalMotion {
    private static final Path LEAF = new Path();
    private static final Shader MIST = new LinearGradient(0, -1, 0, 1,
        new int[]{0x00cde7ed, 0x46cde7ed, 0x00cde7ed}, null, Shader.TileMode.CLAMP);
    private static final int[] LEAF_COLORS = {0xffe47f34, 0xfff3ac48, 0xffbd5131, 0xffec9c59};

    static {
        LEAF.moveTo(0, -10);
        LEAF.lineTo(3, -4);
        LEAF.lineTo(8, -6);
        LEAF.lineTo(6, -1);
        LEAF.lineTo(10, 2);
        LEAF.lineTo(3, 4);
        LEAF.lineTo(1, 9);
        LEAF.lineTo(-1, 9);
        LEAF.lineTo(-2, 4);
        LEAF.lineTo(-9, 2);
        LEAF.lineTo(-5, -1);
        LEAF.lineTo(-7, -6);
        LEAF.lineTo(-2, -4);
        LEAF.close();
    }

    static void draw(Canvas canvas, Paint paint, int style, float time) {
        paint.setStyle(Paint.Style.FILL);
        switch (style) {
            case SeasonalThemes.MONSOON -> {
                mist(canvas, paint, time, 3);
                paint.setColor(0x547fb1cc);
                paint.setStrokeWidth(.75f);
                for (int i = 0; i < 24; i++) {
                    float x = (i * 83.7f) % 360, y = (time * (44 + i % 4 * 14) + i * 61) % 520;
                    canvas.drawLine(x, y, x - 2, y + 10 + i % 5, paint);
                }
            }
            case SeasonalThemes.DEW -> {
                mist(canvas, paint, time, 2);
                stars(canvas, paint, time, 345, 155, 9, 0xffffe6bd);
            }
            case SeasonalThemes.SUMMER -> {
                stars(canvas, paint, time * .65f, 262, 132, 14, 0xffffdea3);
                for (int i = 0; i < 5; i++) {
                    float sweep = wave(time * .46f + i * .9f);
                    paint.setColor(0x33ffeece);
                    canvas.drawOval(129 + sweep * 14, 285 + i * 22, 284 + sweep * 14, 286.5f + i * 22, paint);
                }
            }
            case SeasonalThemes.WINTER -> {
                stars(canvas, paint, time, 8, 255, 17, 0xfff1f8ff);
                for (int i = 0; i < 25; i++) {
                    float y = (time * (11 + i % 6 * 4) + i * 47.2f) % 544 - 12;
                    float x = (i * 97.1f) % 360 + wave(time * .48f + i) * 9;
                    paint.setColor(0xbbeaf7ff);
                    if (i % 6 == 0) {
                        paint.setStrokeWidth(.8f);
                        for (int arm = 0; arm < 3; arm++) {
                            float angle = arm * (float) Math.PI / 3 + time * .18f;
                            float sx = (float) Math.cos(angle) * 4, sy = (float) Math.sin(angle) * 4;
                            canvas.drawLine(x - sx, y - sy, x + sx, y + sy, paint);
                        }
                    } else canvas.drawCircle(x, y, .7f + i % 4 * .39f, paint);
                }
            }
            case SeasonalThemes.SPRING, SeasonalThemes.AUTUMN -> {
                boolean autumn = style == SeasonalThemes.AUTUMN;
                for (int i = 0; i < 16; i++) {
                    float y = (time * (15 + i % 4 * 5) + i * 41.7f) % 560 - 24;
                    float x = (i * 73.1f) % 360 + wave(time * .8f + i) * (9 + i % 4 * 4);
                    canvas.save();
                    canvas.translate(x, y);
                    canvas.rotate((time * (19 + i % 5 * 6) + i * 60) % 360);
                    float size = .45f + i % 4 * .13f;
                    canvas.scale(size, size);
                    if (autumn) {
                        paint.setColor(LEAF_COLORS[i % LEAF_COLORS.length]);
                        paint.setAlpha(180 + i % 3 * 20);
                        canvas.drawPath(LEAF, paint);
                    } else {
                        paint.setColor(i % 3 == 0 ? 0xd7fff1df : 0xcbe98eae);
                        canvas.drawOval(-3, -9, 3, 6, paint);
                    }
                    canvas.restore();
                }
            }
        }
    }

    private static void mist(Canvas c, Paint p, float time, int count) {
        p.setAlpha(255);
        p.setShader(MIST);
        for (int i = 0; i < count; i++) {
            c.save();
            c.translate(170 + wave(time * .16f + i * 1.7f) * 68, 277 + i * 46);
            c.scale(175 + i * 15, 12 + i * 3);
            c.drawOval(-1.45f, -1, 1.45f, 1, p);
            c.restore();
        }
        p.setShader(null);
    }

    private static void stars(Canvas c, Paint p, float time, int start, int height, int count, int tint) {
        for (int i = 0; i < count; i++) {
            float phase = (time / (3.2f + i % 7 * .37f) + i * .618f) % 1f;
            if (phase > .29f) continue;
            int alpha = (int) (210 * Math.sin(phase / .29f * Math.PI));
            p.setColor((tint & 0xffffff) | alpha << 24);
            p.setStrokeWidth(1);
            float x = 12 + i * 79.3f % 335, y = start + i * 61.7f % height;
            c.drawLine(x - 2.7f, y, x + 2.7f, y, p);
            c.drawLine(x, y - 3.3f, x, y + 3.3f, p);
        }
    }

    private static float wave(float phase) { return (float) Math.sin(phase); }
}
