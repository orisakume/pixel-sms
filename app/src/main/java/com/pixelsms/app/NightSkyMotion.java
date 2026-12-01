package com.pixelsms.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class NightSkyMotion {
    private static final int TWINKLES = 3;
    private final Random random = new Random();
    private final List<Star> stars = new ArrayList<>();
    private final Spark[] sparks = new Spark[TWINKLES];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int light, glow;
    private long nextMeteor;
    private Meteor meteor;

    NightSkyMotion(int style, boolean daylight, long now) {
        light = style == 0 ? 0xfff2e0ff : 0xffe8f6ff;
        glow = daylight ? 0xff9a7fd7 : style == 0 ? 0xffbf9aff : 0xff93cdfc;
        paint.setStrokeCap(Paint.Cap.ROUND);
        Random background = new Random(384 + style);
        for (int i = 0; i < 80; i++) {
            background.nextInt(130);
            float x = background.nextFloat() * 360;
            float y = background.nextFloat() * 270;
            float radius = .4f + background.nextFloat() * 1.4f;
            if (x >= 12 && x <= 348 && y >= 8 && y <= 214 &&
                Math.hypot(x - 268, y - 126) >= 27) stars.add(new Star(x, y, radius));
        }
        for (int i = 0; i < sparks.length; i++) sparks[i] = spark(now + 150 + i * 450 + random.nextInt(950), i);
        nextMeteor = now + 2400 + random.nextInt(3900);
    }

    long draw(Canvas canvas, long now, float aspect) {
        long wait = Long.MAX_VALUE;
        boolean moving = false;
        for (int i = 0; i < sparks.length; i++) {
            Spark spark = sparks[i];
            if (now >= spark.start() + spark.duration()) {
                spark = spark(now + 350 + random.nextInt(3300), i);
                sparks[i] = spark;
            }
            if (now < spark.start()) {
                wait = Math.min(wait, spark.start() - now);
            } else {
                moving = true;
                float progress = (float) (now - spark.start()) / spark.duration();
                float shine = (float) Math.pow(Math.sin(Math.PI * progress), 1.6) * spark.strength();
                drawSpark(canvas, stars.get(spark.index()), shine, aspect);
            }
        }

        if (meteor != null && now >= meteor.start() + meteor.duration()) {
            meteor = null;
            nextMeteor = now + 6200 + random.nextInt(10_800);
        }
        if (meteor == null && now >= nextMeteor) meteor = meteor(now);
        if (meteor == null) {
            wait = Math.min(wait, nextMeteor - now);
        } else {
            moving = true;
            drawMeteor(canvas, meteor, (float) (now - meteor.start()) / meteor.duration(), aspect);
        }
        return moving ? 0 : Math.max(1, wait);
    }

    private Spark spark(long start, int slot) {
        int index;
        boolean occupied;
        do {
            index = random.nextInt(stars.size());
            occupied = false;
            for (int i = 0; i < sparks.length; i++) {
                if (i != slot && sparks[i] != null && sparks[i].index() == index) occupied = true;
            }
        } while (occupied);
        return new Spark(index, start, 420 + random.nextInt(850), .53f + random.nextFloat() * .47f);
    }

    private Meteor meteor(long start) {
        float vx = (random.nextBoolean() ? 1 : -1) * (105 + random.nextFloat() * 55);
        float x = (vx > 0 ? 31 : 223) + random.nextFloat() * 94;
        return new Meteor(start, 640 + random.nextInt(430), x, 25 + random.nextFloat() * 94,
            vx, 27 + random.nextFloat() * 35);
    }

    private void drawSpark(Canvas canvas, Star star, float shine, float aspect) {
        float core = star.radius() * (.9f + shine * .48f);
        float ray = core + 3.1f * shine;
        canvas.save();
        canvas.translate(star.x(), star.y());
        canvas.scale(1, aspect);
        paint.setColor(alpha(glow, 70 * shine));
        canvas.drawCircle(0, 0, core + 2 * shine, paint);
        paint.setColor(alpha(light, 180 * shine));
        canvas.drawCircle(0, 0, core, paint);
        paint.setColor(alpha(light, 196 * shine));
        paint.setStrokeWidth(.65f);
        canvas.drawLine(-ray, 0, ray, 0, paint);
        canvas.drawLine(0, -ray, 0, ray, paint);
        canvas.restore();
    }

    private void drawMeteor(Canvas canvas, Meteor meteor, float progress, float aspect) {
        float fade = Math.min(1, Math.min(progress * 6, (1 - progress) * 4));
        float trail = Math.min(progress, .24f);
        for (int i = 0; i < 10; i++) {
            float front = progress - i * trail / 10;
            float back = progress - (i + 1) * trail / 10;
            float strength = 1 - i / 11f;
            paint.setStrokeWidth(.4f + 1.45f * strength);
            paint.setColor(alpha(i < 3 ? light : glow, 224 * fade * strength * strength));
            canvas.drawLine(meteor.x() + meteor.vx() * front, meteor.y() + meteor.vy() * front,
                meteor.x() + meteor.vx() * back, meteor.y() + meteor.vy() * back, paint);
        }
        float x = meteor.x() + meteor.vx() * progress;
        float y = meteor.y() + meteor.vy() * progress;
        paint.setColor(alpha(glow, 105 * fade));
        canvas.drawOval(x - 3.8f, y - 3.8f * aspect, x + 3.8f, y + 3.8f * aspect, paint);
        paint.setColor(alpha(light, 245 * fade));
        canvas.drawOval(x - 1.65f, y - 1.65f * aspect, x + 1.65f, y + 1.65f * aspect, paint);
    }

    private static int alpha(int color, float opacity) {
        return (color & 0xffffff) | (Math.round(opacity) << 24);
    }

    private record Star(float x, float y, float radius) {}
    private record Spark(int index, long start, long duration, float strength) {}
    private record Meteor(long start, long duration, float x, float y, float vx, float vy) {}
}
