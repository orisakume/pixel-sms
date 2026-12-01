package com.pixelsms.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

final class FestivalGlyph extends View {
    private static final int PINE = 0xff247260;
    private static final int CRANBERRY = 0xffbd3655;
    private static final int GOLD = 0xfff4b94f;
    private static final int ICE = 0xff468ba9;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int festival;
    private final String action;

    FestivalGlyph(Context context, int festival, String action) {
        super(context);
        this.festival = festival;
        this.action = action;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override protected void onDraw(Canvas canvas) {
        canvas.save();
        float size = Math.min(getWidth(), getHeight());
        canvas.translate((getWidth() - size) / 2f, (getHeight() - size) / 2f);
        canvas.scale(size / 24, size / 24);
        switch (festival) {
            case 0 -> {
                switch (action) {
                    case "search", "grid" -> rangoli(canvas);
                    case "compose", "send", "people" -> spark(canvas);
                    default -> lamp(canvas);
                }
            }
            case 1 -> {
                switch (action) {
                    case "snowman" -> snowman(canvas);
                    case "search", "image" -> snowflake(canvas);
                    case "compose", "send", "chat" -> parcel(canvas);
                    case "people", "more" -> holly(canvas);
                    case "grid" -> bauble(canvas);
                    default -> tree(canvas);
                }
            }
            case 3 -> spark(canvas);
            case 4 -> rangoli(canvas);
            case 5 -> {
                if (action.equals("people") || action.equals("more")) ghost(canvas);
                else if (action.equals("compose") || action.equals("send")) bat(canvas);
                else pumpkin(canvas);
            }
            default -> {
                if (action.equals("settings") || action.equals("search")) sun(canvas);
                else if (action.equals("people") || action.equals("more")) spool(canvas);
                else kite(canvas, action.equals("compose") || action.equals("grid"));
            }
        }
        canvas.restore();
    }

    private void pumpkin(Canvas canvas) {
        paint.setColor(0xffe58840);
        canvas.drawOval(2, 6, 22, 22, paint);
        paint.setColor(0xffffa550);
        canvas.drawOval(7, 5, 17, 22, paint);
        line(canvas, 12, 6, 14, 2, 0xff6a7840, 2.4f);
        polygon(canvas, 0xff5a2d42, 6, 13, 8, 9, 10, 13);
        polygon(canvas, 0xff5a2d42, 14, 13, 16, 9, 18, 13);
        polygon(canvas, 0xff5a2d42, 6, 15, 12, 17, 18, 15, 15, 20, 9, 20);
    }

    private void ghost(Canvas canvas) {
        paint.setColor(0xffdfd2fa);
        canvas.drawRoundRect(4, 3, 20, 21, 8, 8, paint);
        polygon(canvas, 0xffdfd2fa, 4, 13, 20, 13, 21, 21, 16, 19, 12, 22, 8, 19, 3, 21);
        circle(canvas, 9, 11, 1.3f, 0xff5f3d77);
        circle(canvas, 15, 11, 1.3f, 0xff5f3d77);
    }

    private void bat(Canvas canvas) {
        polygon(canvas, 0xff8764b7, 2, 6, 7, 7, 10, 12, 11, 8, 13, 8, 14, 12, 17, 7, 22, 6,
            20, 16, 16, 14, 12, 20, 8, 14, 4, 16);
    }

    private void rangoli(Canvas canvas) {
        for (int i = 0; i < 8; i++) {
            canvas.save();
            canvas.rotate(i * 45, 12, 12);
            polygon(canvas, i % 2 == 0 ? CRANBERRY : 0xffba6727, 12, 2, 15, 7, 12, 11, 9, 7);
            canvas.restore();
        }
        circle(canvas, 12, 12, 3, 0xff7d479b);
        circle(canvas, 12, 12, 1.3f, GOLD);
    }

    private void spark(Canvas canvas) {
        polygon(canvas, 0xffa64d78, 12, 1, 14, 9, 22, 12, 14, 15, 12, 23, 10, 15, 2, 12, 10, 9);
        polygon(canvas, 0xffffc45f, 12, 5, 14, 10, 19, 12, 14, 14, 12, 19, 10, 14, 5, 12, 10, 10);
    }

    private void spool(Canvas canvas) {
        paint.setColor(CRANBERRY);
        canvas.drawRoundRect(6, 6, 18, 18, 2, 2, paint);
        for (int i = 8; i <= 15; i += 3) line(canvas, 7, i, 17, i + 2, 0xfff9c4d1, 1.3f);
        line(canvas, 4, 6, 20, 6, 0xff215674, 2.3f);
        line(canvas, 4, 18, 20, 18, 0xff215674, 2.3f);
        line(canvas, 18, 13, 22, 17, 0xff215674, 1.5f);
    }

    private void lamp(Canvas canvas) {
        paint.setColor(CRANBERRY);
        canvas.drawOval(2, 13, 22, 22, paint);
        paint.setColor(GOLD);
        canvas.drawOval(2, 12, 22, 16, paint);
        polygon(canvas, 0xffe26e36, 12, 1, 16, 7, 16, 11, 12, 14, 8, 11, 8, 7);
        circle(canvas, 12, 10, 2, 0xffffe589);
    }

    private void snowman(Canvas canvas) {
        circle(canvas, 12, 16.6f, 7, 0xff70aad1);
        circle(canvas, 12, 16.1f, 5.9f, 0xffe9f7ff);
        circle(canvas, 12, 8.3f, 5.1f, 0xffbbdef4);
        circle(canvas, 12, 8, 4.1f, 0xfff4fbff);
        line(canvas, 7, 4.8f, 17, 4.8f, 0xff40496c, 2);
        paint.setColor(0xff40496c);
        canvas.drawRoundRect(9, 1, 15, 4.5f, 1, 1, paint);
        circle(canvas, 10.5f, 7.2f, .6f, 0xff344164);
        circle(canvas, 13.5f, 7.2f, .6f, 0xff344164);
        polygon(canvas, 0xffe99345, 12, 8, 15.8f, 9.1f, 12, 9.9f);
        line(canvas, 8.1f, 11.8f, 15.9f, 11.8f, CRANBERRY, 2.2f);
        line(canvas, 9.4f, 12.6f, 8.9f, 16, CRANBERRY, 2);
        circle(canvas, 12.5f, 16.5f, .7f, 0xff546891);
        circle(canvas, 12.5f, 19, .7f, 0xff546891);
    }

    private void snowflake(Canvas canvas) {
        for (int i = 0; i < 6; i++) {
            canvas.save();
            canvas.rotate(60 * i, 12, 12);
            line(canvas, 12, 12, 12, 2, ICE, 2);
            line(canvas, 12, 7, 8, 4, ICE, 1.6f);
            line(canvas, 12, 7, 16, 4, ICE, 1.6f);
            canvas.restore();
        }
    }

    private void parcel(Canvas canvas) {
        paint.setColor(CRANBERRY);
        canvas.drawRoundRect(3, 8, 21, 22, 2, 2, paint);
        line(canvas, 12, 22, 12, 8, GOLD, 2.5f);
        line(canvas, 3, 13, 21, 13, GOLD, 2);
        paint.setColor(PINE);
        canvas.drawOval(5, 3, 12, 8, paint);
        canvas.drawOval(12, 3, 19, 8, paint);
    }

    private void holly(Canvas canvas) {
        polygon(canvas, PINE, 12, 14, 5, 12, 2, 4, 8, 7, 10, 5, 13, 11);
        polygon(canvas, PINE, 12, 14, 20, 12, 23, 4, 17, 7, 15, 5, 12, 11);
        circle(canvas, 8.5f, 15, 3.4f, CRANBERRY);
        circle(canvas, 15.5f, 15, 3.4f, CRANBERRY);
        circle(canvas, 12, 20, 3.4f, 0xffa9294d);
    }

    private void bauble(Canvas canvas) {
        circle(canvas, 12, 14, 8, CRANBERRY);
        line(canvas, 10, 5, 14, 5, GOLD, 3);
        polygon(canvas, 0xffffd98e, 12, 8, 14, 12, 18, 14, 14, 16, 12, 20, 10, 16, 6, 14, 10, 12);
    }

    private void tree(Canvas canvas) {
        polygon(canvas, PINE, 12, 2, 18, 10, 16, 10, 22, 19, 14, 19, 14, 22, 10, 22, 10, 19, 2, 19, 8, 10, 6, 10);
        circle(canvas, 12, 4, 2.5f, GOLD);
        circle(canvas, 9, 14, 1.5f, GOLD);
        circle(canvas, 16, 16, 1.5f, 0xfff598a7);
    }

    private void sun(Canvas canvas) {
        circle(canvas, 12, 12, 5.5f, 0xffd8872e);
        for (int i = 0; i < 8; i++) {
            canvas.save();
            canvas.rotate(45 * i, 12, 12);
            line(canvas, 12, 3, 12, 5, 0xffb96525, 1.8f);
            canvas.restore();
        }
    }

    private void kite(Canvas canvas, boolean warm) {
        polygon(canvas, warm ? CRANBERRY : ICE, 12, 2, 21, 8, 12, 17, 3, 8);
        polygon(canvas, warm ? GOLD : PINE, 12, 2, 12, 17, 3, 8);
        line(canvas, 12, 16, 14, 20, 0xff2b415e, 1.5f);
        line(canvas, 14, 20, 19, 21, 0xff2b415e, 1.5f);
        polygon(canvas, warm ? CRANBERRY : ICE, 13, 19, 10, 22, 17, 22);
    }

    private void circle(Canvas canvas, float x, float y, float radius, int color) {
        paint.setColor(color);
        canvas.drawCircle(x, y, radius, paint);
    }

    private void line(Canvas canvas, float x, float y, float endX, float endY, int color, float width) {
        paint.setColor(color);
        paint.setStrokeWidth(width);
        canvas.drawLine(x, y, endX, endY, paint);
    }

    private void polygon(Canvas canvas, int color, float... coordinates) {
        Path path = new Path();
        path.moveTo(coordinates[0], coordinates[1]);
        for (int i = 2; i < coordinates.length; i += 2) path.lineTo(coordinates[i], coordinates[i + 1]);
        path.close();
        paint.setColor(color);
        canvas.drawPath(path, paint);
    }
}
