package com.pixelsms.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

final class BhogiFire extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path flame = new Path();
    private final Path inner = new Path();
    private static final Shader GLOW = new RadialGradient(0, -5, 19,
        new int[]{0xbaff9237, 0x00ff9237}, null, Shader.TileMode.CLAMP);
    private static final Shader FLAME_COLORS = new LinearGradient(0, -25, 0, 0,
        new int[]{0xffffd989, 0xffff9d46, 0xffeb4e37}, null, Shader.TileMode.CLAMP);
    private final boolean motion;

    BhogiFire(Context context, boolean motion) {
        super(context);
        this.motion = motion;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override protected void onDraw(Canvas canvas) {
        float seconds = motion ? (SystemClock.uptimeMillis() % 60_000) / 1000f : 0;
        float scale = Math.min(getWidth() / 46f, getHeight() / 32f);
        canvas.save();
        canvas.translate(getWidth() / 2f, getHeight() - 6 * scale);
        canvas.scale(scale, scale);
        drawFlame(canvas, paint, seconds, flame, inner);
        canvas.restore();
        if (motion && isShown() && getWindowVisibility() == VISIBLE) SceneAnimationClock.request(this);
    }

    static void drawFlame(Canvas canvas, Paint paint, float seconds) {
        drawFlame(canvas, paint, seconds, new Path(), new Path());
    }

    private static void drawFlame(Canvas canvas, Paint paint, float seconds, Path flame, Path inner) {
        paint.setShader(GLOW);
        canvas.drawOval(-21, -19, 21, 8, paint);
        paint.setShader(null);

        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(3.6f);
        paint.setColor(0xff774326);
        canvas.drawLine(-13, 3, 12, -2, paint);
        canvas.drawLine(-11, -1, 13, 4, paint);
        paint.setStrokeWidth(1.2f);
        paint.setColor(0xffca864d);
        canvas.drawLine(-10, 2, 11, -2, paint);
        canvas.drawLine(-9, -2, 12, 3, paint);

        float sway = (float) Math.sin(seconds * 8) * 2.2f;
        flame.rewind();
        flame.moveTo(-10, -2);
        flame.cubicTo(-14, -7, -9, -13, -7, -17);
        flame.quadTo(-7, -10, -3, -11);
        flame.quadTo(2, -18, sway, -25);
        flame.cubicTo(7, -21, 10, -15, 8, -10);
        flame.quadTo(12, -11, 13, -15);
        flame.quadTo(18, -7, 10, -2);
        flame.close();
        paint.setShader(FLAME_COLORS);
        canvas.drawPath(flame, paint);
        paint.setShader(null);

        inner.rewind();
        inner.moveTo(-5, -3);
        inner.quadTo(-10, -8, -1, -15);
        inner.quadTo(sway + 1, -19, 2, -20);
        inner.quadTo(5, -14, 7, -10);
        inner.quadTo(11, -5, 5, -3);
        inner.close();
        paint.setColor(0xffffdf76);
        canvas.drawPath(inner, paint);

        for (int i = 0; i < 5; i++) {
            float progress = (seconds * .8f + i * .191f) % 1f;
            float x = (i - 2) * 3.8f + sway * progress;
            paint.setColor((Math.round((1 - progress) * 218) << 24) | 0xffce7a);
            canvas.drawCircle(x, -13 - progress * 14, 1.05f - .35f * progress, paint);
        }
    }
}
