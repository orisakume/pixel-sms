package com.pixelsms.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

final class WorldThemes {
    static final int FIRST = 32, YI_PENG = 32, MID_AUTUMN = 33, JAPANESE_SHRINE = 34, OLD_LONDON = 35, MANGA = 36;
    private static final NewFestival.Art[] ART = {
        new NewFestival.Art("Yi Peng", "#F3AD57", "#FFF1DD", "#522D36", "", 0),
        new NewFestival.Art("Mid-Autumn Festival", "#E6B965", "#F6ECFF", "#3B2A55", "", 0),
        new NewFestival.Art("Japanese Shrine", "#E88A81", "#FFEDE1", "#412838", "", R.drawable.logo_japanese_shrine),
        new NewFestival.Art("Old London", "#C04F5C", "#F5E6CD", "#35283D", "", R.drawable.logo_old_london),
        new NewFestival.Art("Manga", "#828282", "#F8F8F8", "#171717", "", R.drawable.logo_manga)
    };

    static boolean includes(int scene) { return scene >= FIRST && scene <= MANGA; }
    private static ArtColor colors(int scene) {
        return scene == YI_PENG ? new ArtColor(0xff1c142d, 0xff82505c, 0xffffe5ba, 0xffb07a83) :
            new ArtColor(0xff151c39, 0xff4f476f, 0xffefdcf9, 0xffa58fbf);
    }
    record ArtColor(int darkTop, int darkBottom, int lightTop, int lightBottom) {}
    static NewFestival.Art art(int scene) { return ART[scene - FIRST]; }

    static void backdrop(Canvas c, Paint p, int scene, boolean light) {
        if (scene == MANGA) {
            c.drawColor(light ? 0xffeeeeee : 0xff171717);
            return;
        }
        if (scene == OLD_LONDON) {
            LondonScene.backdrop(c, p, light);
            return;
        }
        if (scene == JAPANESE_SHRINE) {
            c.drawColor(light ? 0xff67554d : 0xff25282e);
            return;
        }
        ArtColor colors = colors(scene);
        p.setShader(new LinearGradient(0, 0, 0, 520, light ? colors.lightTop() : colors.darkTop(),
            light ? colors.lightBottom() : colors.darkBottom(), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 360, 520, p);
        p.setShader(null);
        if (scene == MID_AUTUMN) {
            p.setColor(0x44ffe2a7);
            c.drawCircle(252, 149, 62, p);
            p.setColor(0xffffe6b0);
            c.drawCircle(252, 149, 48, p);
            p.setColor(0x24b68a74);
            c.drawCircle(235, 139, 11, p);
            c.drawCircle(260, 162, 14, p);
            rabbit(c, p, 213, 168, .63f, 0, 0xffbd946f);
            rabbit(c, p, 261, 174, .48f, 0, 0xffca9e76);
        }
        for (int i = 0; i < 28; i++) {
            float x = (i * 79 + 17) % 360;
            float y = 18 + (i * 73 % 250);
            p.setColor(0x90ffe9c2);
            c.drawCircle(x, y, .65f + i % 3 * .3f, p);
            if (scene == YI_PENG && i % 6 == 0) lantern(c, p, x, y, 2 + i % 4);
        }
        Path ridge = new Path();
        for (int i = 0; i < 2; i++) {
            float y = 331 + i * 51;
            ridge.rewind();
            ridge.moveTo(0, y + 18);
            ridge.cubicTo(85, y - 95, 132, y - 25, 181, y + 12);
            ridge.cubicTo(240, y + 40, 269, y - 79, 360, y - 17);
            ridge.lineTo(360, 520);
            ridge.lineTo(0, 520);
            ridge.close();
            p.setColor(light ? (i == 0 ? 0x5D6A5273 : 0xA6464764) : (i == 0 ? 0xff303453 : 0xff1d233d));
            c.drawPath(ridge, p);
        }
        if (scene == YI_PENG) {
            p.setShader(new LinearGradient(0, 390, 0, 520, light ? 0xff93647b : 0xff342743,
                light ? 0xff59455f : 0xff17182c, Shader.TileMode.CLAMP));
            c.drawOval(-125, 393, 476, 556, p);
            p.setShader(null);
            p.setColor(light ? 0xff653c4d : 0xff291e35);
            Path roof = new Path();
            roof.moveTo(17, 415);
            roof.quadTo(60, 395, 74, 352);
            roof.quadTo(89, 392, 133, 411);
            roof.lineTo(109, 417);
            roof.lineTo(37, 417);
            roof.close();
            c.drawPath(roof, p);
            c.drawRect(42, 414, 110, 480, p);
            p.setColor(0xffefac63);
            for (int i = 0; i < 4; i++) c.drawRect(49 + 14 * i, 431, 55 + 14 * i, 444, p);
            p.setColor(0x60ffbf72);
            for (int i = 0; i < 7; i++) c.drawOval(166 - i * 3, 448 + i * 7, 228 + i * 4, 450 + i * 7, p);
        } else {
            for (int i = 0; i < 5; i++) lantern(c, p, 24 + 76 * i, 346 + i % 2 * 37, 6 + i % 3);
        }
    }

    private static void lantern(Canvas c, Paint p, float x, float y, float r) {
        p.setColor(0x36ffbf63);
        c.drawCircle(x, y, r * 2.1f, p);
        p.setColor(0xffd48552);
        c.drawRoundRect(x - r, y - r * 1.2f, x + r, y + r * 1.2f, r * .45f, r * .45f, p);
        p.setColor(0xffffd584);
        c.drawRoundRect(x - r * .60f, y - r, x + r * .6f, y + r, r * .4f, r * .4f, p);
        c.drawCircle(x, y + r * 1.55f, r * .2f, p);
    }

    static void motion(Canvas c, Paint p, int scene, float seconds) {
        if (scene == MANGA) {
            p.setStrokeWidth(.7f);
            for (int i = 0; i < 22; i++) {
                float x = 8 + i * 83 % 345;
                float y = (seconds * (45 + i % 5 * 7) + i * 123) % 540 - 10;
                p.setColor(i % 2 == 0 ? 0x48ffffff : 0x38222222);
                c.drawLine(x, y, x - 3, y + 10, p);
            }
            return;
        }
        if (scene == OLD_LONDON) {
            LondonScene.motion(c, p, seconds);
            return;
        }
        int count = scene == YI_PENG ? 16 : 8;
        for (int i = 0; i < count; i++) {
            float phase = (seconds / (18 + i % 6 * 3) + i * .173f) % 1;
            float x = 18 + (i * 89 % 322) + (float) Math.sin(seconds * .42 + i) * (7 + i % 4 * 3);
            float y = 547 - 584 * phase;
            lantern(c, p, x, y, 3.6f + i % 5 * 1.6f);
        }
        if (scene == MID_AUTUMN) {
            for (int i = 0; i < 2; i++) {
                float travel = (seconds / (19 + 4 * i) + i * .54f) % 1;
                float hop = Math.max(0, (float) Math.sin(seconds * 3.2f + i));
                rabbit(c, p, -42 + travel * 420, 445 + i * 35 - hop * 12, .8f + i * .15f, hop, 0xfff1d5bf);
            }
        }
    }

    private static void rabbit(Canvas canvas, Paint paint, float x, float y, float scale, float hop, int tint) {
        canvas.save();
        canvas.translate(x, y);
        canvas.scale(scale, scale);
        canvas.rotate(-hop * 10);
        paint.setColor(tint);
        canvas.drawOval(0, 0, 32, 21, paint);
        canvas.drawCircle(3, 7, 6, paint);
        canvas.drawOval(23, -7, 43, 11, paint);
        canvas.drawOval(25, -26, 32, 0, paint);
        canvas.drawOval(32, -23, 38, -1, paint);
        canvas.drawOval(20, 15, 38, 22, paint);
        paint.setColor(0xff573b52);
        canvas.drawCircle(37, -1, 1.6f, paint);
        canvas.restore();
    }

    static final class Dock extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final long start = SystemClock.uptimeMillis();
        private final int scene;
        private final boolean animated;

        Dock(Context context, int scene, boolean animated) {
            super(context);
            this.scene = scene;
            this.animated = animated && android.animation.ValueAnimator.areAnimatorsEnabled();
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas canvas) {
            float height = getHeight(), width = getWidth();
            if (height == 0 || width == 0) return;
            float time = animated ? (SystemClock.uptimeMillis() - start) * .001f : 0;
            for (int i = 0; i < 10; i++) {
                float phase = (i * .137f + time / (5 + i % 3)) % 1;
                float x = width * (.06f + i * .097f) + height * .16f * (float) Math.sin(time + i);
                if (scene == MID_AUTUMN && i == 4) {
                    paint.setColor(0x70ffdf8e);
                    canvas.drawCircle(x, height * .43f, height * .27f, paint);
                    paint.setColor(0xffffe3a6);
                    canvas.drawCircle(x, height * .43f, height * .19f, paint);
                } else {
                    lantern(canvas, paint, x, height * (.78f - phase * .52f), height * .085f);
                }
            }
            if (animated) SceneAnimationClock.request(this);
        }
    }
}
