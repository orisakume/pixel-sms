package com.pixelsms.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

final class Glyph extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String kind;

    Glyph(Context context, String kind, int color) {
        this(context, kind, color, false);
    }

    Glyph(Context context, String kind, int color, boolean manga) {
        super(context);
        this.kind = kind;
        paint.setColor(color);
        paint.setStrokeWidth(manga ? 2.1f : 1.8f);
        paint.setStrokeCap(manga ? Paint.Cap.SQUARE : Paint.Cap.ROUND);
        paint.setStrokeJoin(manga ? Paint.Join.MITER : Paint.Join.ROUND);
    }

    @Override protected void onDraw(Canvas canvas) {
        float size = Math.min(getWidth(), getHeight()) * (getWidth() > getResources().getDisplayMetrics().density * 36 ? .51f : .91f);
        canvas.save();
        canvas.translate((getWidth() - size) / 2, (getHeight() - size) / 2);
        canvas.scale(size / 24, size / 24);
        paint.setStyle(Paint.Style.STROKE);
        switch (kind) {
            case "manga_chat" -> {
                Path balloon = new Path();
                balloon.moveTo(5, 4);
                balloon.lineTo(20, 4);
                balloon.lineTo(22, 7);
                balloon.lineTo(21, 16);
                balloon.lineTo(11, 17);
                balloon.lineTo(5, 21);
                balloon.lineTo(6, 17);
                balloon.lineTo(3, 15);
                balloon.lineTo(3, 7);
                balloon.close();
                canvas.drawPath(balloon, paint);
                paint.setStyle(Paint.Style.FILL);
                for (int x = 8; x <= 16; x += 4) canvas.drawCircle(x, 10, 1, paint);
            }
            case "manga_grid" -> {
                canvas.drawRect(3, 3, 21, 21, paint);
                canvas.drawLine(3, 11, 21, 8, paint);
                canvas.drawLine(10, 10, 14, 21, paint);
                canvas.drawLine(6, 15, 8, 13, paint);
                canvas.drawLine(7, 18, 9, 16, paint);
            }
            case "london_post" -> {
                canvas.drawRoundRect(6, 6, 18, 21, 2, 2, paint);
                canvas.drawLine(5, 6, 19, 6, paint);
                canvas.drawLine(9, 3, 15, 3, paint);
                canvas.drawRoundRect(9, 9, 15, 11, .5f, .5f, paint);
                canvas.drawLine(9, 16, 15, 16, paint);
            }
            case "london_bus" -> {
                canvas.drawRoundRect(3, 4, 21, 18, 2, 2, paint);
                canvas.drawLine(3, 11, 21, 11, paint);
                canvas.drawLine(9, 4, 9, 18, paint);
                canvas.drawLine(15, 4, 15, 18, paint);
                canvas.drawCircle(7, 19, 1.6f, paint);
                canvas.drawCircle(17, 19, 1.6f, paint);
            }
            case "london_eye" -> {
                canvas.drawCircle(12, 10, 7, paint);
                canvas.drawLine(12, 10, 7, 21, paint);
                canvas.drawLine(12, 10, 17, 21, paint);
                canvas.drawLine(12, 3, 12, 17, paint);
                canvas.drawLine(5, 10, 19, 10, paint);
            }
            case "london_clock" -> {
                canvas.drawLine(12, 2, 17, 7, paint);
                canvas.drawLine(12, 2, 7, 7, paint);
                canvas.drawRect(8, 7, 16, 22, paint);
                canvas.drawCircle(12, 11, 2.1f, paint);
                canvas.drawLine(12, 17, 12, 22, paint);
            }
            case "london_search" -> {
                canvas.drawCircle(10, 10, 6.5f, paint);
                canvas.drawLine(15, 15, 21, 21, paint);
                canvas.drawLine(10, 6, 10, 14, paint);
                canvas.drawLine(7, 10, 13, 10, paint);
            }
            case "london_quill" -> {
                canvas.drawOval(8, 2, 20, 15, paint);
                canvas.drawLine(4, 21, 16, 6, paint);
                canvas.drawLine(10, 13, 17, 12, paint);
            }
            case "down" -> {
                canvas.drawLine(6, 9, 12, 15, paint);
                canvas.drawLine(12, 15, 18, 9, paint);
            }
            case "shield" -> {
                Path shield = new Path();
                shield.moveTo(12, 3);
                shield.lineTo(20, 6);
                shield.lineTo(20, 11);
                shield.quadTo(20, 17, 12, 21);
                shield.quadTo(4, 17, 4, 11);
                shield.lineTo(4, 6);
                shield.close();
                canvas.drawPath(shield, paint);
                canvas.drawLine(8, 12, 11, 15, paint);
                canvas.drawLine(11, 15, 16, 9, paint);
            }
            case "check" -> {
                canvas.drawLine(4, 12, 10, 18, paint);
                canvas.drawLine(10, 18, 20, 6, paint);
            }
            case "folder" -> {
                Path folder = new Path();
                folder.moveTo(3, 19);
                folder.lineTo(3, 5);
                folder.lineTo(10, 5);
                folder.lineTo(13, 8);
                folder.lineTo(21, 8);
                folder.lineTo(21, 19);
                folder.close();
                canvas.drawPath(folder, paint);
            }
            case "time" -> {
                canvas.drawCircle(12, 12, 8.5f, paint);
                canvas.drawLine(12, 7, 12, 12, paint);
                canvas.drawLine(12, 12, 15.5f, 14, paint);
            }
            case "pin" -> {
                Path pin = new Path();
                pin.moveTo(8, 4);
                pin.lineTo(16, 4);
                pin.lineTo(15, 10);
                pin.lineTo(19, 14);
                pin.lineTo(5, 14);
                pin.lineTo(9, 10);
                pin.close();
                canvas.drawPath(pin, paint);
                canvas.drawLine(12, 14, 12, 22, paint);
            }
            case "favorite" -> {
                Path heart = new Path();
                heart.moveTo(12, 21);
                heart.cubicTo(8, 17, 3, 14, 3, 9);
                heart.cubicTo(3, 4, 9, 3, 12, 7);
                heart.cubicTo(15, 3, 21, 4, 21, 9);
                heart.cubicTo(21, 14, 16, 17, 12, 21);
                canvas.drawPath(heart, paint);
            }
            case "restore" -> {
                canvas.drawArc(4, 4, 21, 21, -150, 285, false, paint);
                canvas.drawLine(3, 9, 8, 9, paint);
                canvas.drawLine(3, 9, 3, 4, paint);
            }
            case "trash" -> {
                canvas.drawLine(4, 6, 20, 6, paint);
                canvas.drawLine(9, 3, 15, 3, paint);
                canvas.drawRoundRect(6, 6, 18, 21, 2, 2, paint);
                canvas.drawLine(10, 10, 10, 17, paint);
                canvas.drawLine(14, 10, 14, 17, paint);
            }
            case "sim" -> {
                Path card = new Path();
                card.moveTo(6, 2);
                card.lineTo(14, 2);
                card.lineTo(19, 7);
                card.lineTo(19, 21);
                card.lineTo(6, 21);
                card.close();
                canvas.drawPath(card, paint);
                canvas.drawRoundRect(9, 10, 16, 17, 1, 1, paint);
                canvas.drawLine(12.5f, 10, 12.5f, 17, paint);
                canvas.drawLine(9, 13.5f, 16, 13.5f, paint);
            }
            case "sun" -> {
                canvas.drawCircle(12, 12, 4, paint);
                for (int i = 0; i < 8; i++) {
                    canvas.save();
                    canvas.rotate(i * 45, 12, 12);
                    canvas.drawLine(12, 2, 12, 5, paint);
                    canvas.restore();
                }
            }
            case "moon" -> {
                Path moon = new Path();
                moon.moveTo(12, 3);
                moon.cubicTo(3, 3, 1, 15, 8, 19);
                moon.cubicTo(12, 22, 19, 20, 21, 14);
                moon.cubicTo(15, 17, 8, 11, 12, 3);
                canvas.drawPath(moon, paint);
            }
            case "font" -> {
                canvas.drawLine(4, 19, 10, 5, paint);
                canvas.drawLine(10, 5, 16, 19, paint);
                canvas.drawLine(7, 14, 13, 14, paint);
                canvas.drawLine(17, 11, 22, 11, paint);
                canvas.drawLine(19.5f, 11, 19.5f, 19, paint);
            }
            case "sparkle" -> {
                Path star = new Path();
                star.moveTo(12, 3);
                star.lineTo(14.5f, 9);
                star.lineTo(21, 12);
                star.lineTo(14.5f, 15);
                star.lineTo(12, 21);
                star.lineTo(9.5f, 15);
                star.lineTo(3, 12);
                star.lineTo(9.5f, 9);
                star.close();
                canvas.drawPath(star, paint);
            }
            case "vibrate" -> {
                canvas.drawRoundRect(8, 3, 16, 21, 2, 2, paint);
                canvas.drawLine(4, 7, 4, 17, paint);
                canvas.drawLine(20, 7, 20, 17, paint);
                canvas.drawLine(11, 18, 13, 18, paint);
            }
            case "lock" -> {
                canvas.drawRoundRect(5, 10, 19, 21, 2, 2, paint);
                canvas.drawArc(8, 3, 16, 13, 180, 180, false, paint);
                canvas.drawLine(8, 8, 8, 10, paint);
                canvas.drawLine(16, 8, 16, 10, paint);
                canvas.drawLine(12, 14, 12, 17, paint);
            }
            case "info" -> {
                canvas.drawCircle(12, 12, 9, paint);
                canvas.drawPoint(12, 7, paint);
                canvas.drawLine(12, 11, 12, 17, paint);
            }
            case "filter" -> {
                canvas.drawLine(4, 5, 20, 5, paint);
                canvas.drawLine(7, 12, 17, 12, paint);
                canvas.drawLine(10, 19, 14, 19, paint);
            }
            case "copy" -> {
                canvas.drawRoundRect(9, 8, 21, 21, 2, 2, paint);
                canvas.drawLine(5, 3, 16, 3, paint);
                canvas.drawLine(4, 4, 4, 16, paint);
            }
            case "close" -> {
                canvas.drawLine(6, 6, 18, 18, paint);
                canvas.drawLine(18, 6, 6, 18, paint);
            }
            case "compose" -> {
                canvas.drawLine(13, 4, 5, 4, paint);
                canvas.drawLine(5, 4, 5, 20, paint);
                canvas.drawLine(5, 20, 20, 20, paint);
                canvas.drawLine(20, 20, 20, 13, paint);
                canvas.drawLine(10, 14, 12, 9, paint);
                canvas.drawLine(12, 9, 18, 3, paint);
                canvas.drawLine(18, 3, 21, 6, paint);
                canvas.drawLine(21, 6, 15, 12, paint);
                canvas.drawLine(15, 12, 10, 14, paint);
            }
            case "send" -> {
                Path plane = new Path();
                plane.moveTo(4, 4);
                plane.lineTo(21, 12);
                plane.lineTo(4, 20);
                plane.lineTo(8, 12);
                plane.close();
                canvas.drawPath(plane, paint);
                canvas.drawLine(8, 12, 15, 12, paint);
            }
            case "search" -> {
                canvas.drawCircle(10, 10, 6, paint);
                canvas.drawLine(14.5f, 14.5f, 21, 21, paint);
            }
            case "chat" -> {
                Path path = new Path();
                path.moveTo(6, 19);
                path.lineTo(3, 21);
                path.lineTo(3, 9);
                path.quadTo(3, 5, 8, 5);
                path.lineTo(16, 5);
                path.quadTo(21, 5, 21, 11);
                path.quadTo(21, 17, 16, 17);
                path.lineTo(9, 17);
                path.close();
                canvas.drawPath(path, paint);
                paint.setStyle(Paint.Style.FILL);
                for (int x = 7; x <= 17; x += 5) canvas.drawCircle(x, 11, 1, paint);
            }
            case "people" -> {
                canvas.drawCircle(10, 7, 3.5f, paint);
                canvas.drawArc(3, 13, 17, 25, 180, 180, false, paint);
                canvas.drawArc(13, 3, 20, 10, 260, 170, false, paint);
                canvas.drawArc(13, 13, 23, 24, 270, 90, false, paint);
            }
            case "grid" -> {
                for (int y = 3; y <= 14; y += 11) {
                    for (int x = 3; x <= 14; x += 11) canvas.drawRoundRect(x, y, x + 7, y + 7, 1, 1, paint);
                }
            }
            case "settings" -> {
                Path gear = new Path();
                for (int i = 0; i < 32; i++) {
                    double angle = i * Math.PI / 16;
                    float radius = i % 4 < 2 ? 9.7f : 7.8f;
                    float x = 12 + (float) Math.cos(angle) * radius;
                    float y = 12 + (float) Math.sin(angle) * radius;
                    if (i == 0) gear.moveTo(x, y);
                    else gear.lineTo(x, y);
                }
                gear.close();
                canvas.drawPath(gear, paint);
                canvas.drawCircle(12, 12, 3, paint);
            }
            case "image" -> {
                canvas.drawRoundRect(3, 3, 21, 21, 2, 2, paint);
                canvas.drawCircle(8, 8, 1.4f, paint);
                canvas.drawLine(4, 17, 10, 12, paint);
                canvas.drawLine(10, 12, 13, 15, paint);
                canvas.drawLine(13, 15, 17, 11, paint);
                canvas.drawLine(17, 11, 21, 15, paint);
            }
            case "back" -> {
                canvas.drawLine(20, 12, 4, 12, paint);
                canvas.drawLine(4, 12, 11, 5, paint);
                canvas.drawLine(4, 12, 11, 19, paint);
            }
            case "more" -> {
                paint.setStyle(Paint.Style.FILL);
                for (int y = 5; y <= 19; y += 7) canvas.drawCircle(12, y, 1.45f, paint);
            }
        }
        canvas.restore();
    }
}
