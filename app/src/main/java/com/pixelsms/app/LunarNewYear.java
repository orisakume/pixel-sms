package com.pixelsms.app;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;

final class LunarNewYear {
    static final int SCENE = 31;
    static final NewFestival.Art ART = new NewFestival.Art(
        "Chinese New Year", "#E9A454", "#FFF2E1", "#5A2227", "✦", 0);

    static void backdrop(Canvas canvas, Paint paint, boolean light) {
        paint.setShader(new LinearGradient(0, 0, 0, 520,
            light ? 0xffffe6d5 : 0xff240e20, light ? 0xffdc8a70 : 0xff702b33, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, 360, 520, paint);
        paint.setShader(null);
        paint.setColor(light ? 0xfff5c38a : 0xffefb06c);
        canvas.drawCircle(272, 125, 43, paint);
        for (int i = 0; i < 14; i++) {
            int x = 13 + i * 26;
            int y = 323 + (i * 19 % 70);
            paint.setColor(light ? 0xffa85347 : 0xff542632);
            canvas.drawRoundRect(x - 14, y, x + 14, 520, 5, 5, paint);
            paint.setColor(light ? 0xfff6c184 : 0xffd08754);
            canvas.drawRect(x - 4, y + 17, x + 4, y + 30, paint);
        }
        for (int i = 0; i < 7; i++) {
            float x = 21 + i * 53;
            float y = 42 + (i * 17 % 50);
            float size = 9 + i % 3 * 4;
            paint.setStrokeWidth(1.3f);
            paint.setColor(light ? 0xff974637 : 0xffe4a367);
            canvas.drawLine(x, 0, x, y + size * 1.7f, paint);
            paint.setColor(light ? 0xffc6443e : 0xffdb5450);
            canvas.drawOval(x - size, y - size, x + size, y + size, paint);
            paint.setColor(0xfff3b95f);
            canvas.drawRoundRect(x - size / 2, y + size - 2, x + size / 2, y + size + 3, 2, 2, paint);
        }
    }
}
