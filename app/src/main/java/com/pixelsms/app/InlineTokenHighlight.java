package com.pixelsms.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.style.ReplacementSpan;

final class InlineTokenHighlight extends ReplacementSpan {
    private final float padding;
    private final int ink;

    final MessageTokens.Token token;

    InlineTokenHighlight(float padding, int ink, MessageTokens.Token token) {
        this.padding = padding;
        this.ink = ink;
        this.token = token;
    }

    @Override public int getSize(Paint paint, CharSequence text, int start, int end,
            Paint.FontMetricsInt metrics) {
        return (int) Math.ceil(paint.measureText(text, start, end) + 2 * padding);
    }

    @Override public void draw(Canvas canvas, CharSequence text, int start, int end, float x,
            int top, int baseline, int bottom, Paint paint) {
        float width = getSize(paint, text, start, end, null);
        RectF pill = new RectF(x + .5f, top + 1f, x + width - .5f, bottom - 1f);
        float radius = pill.height() / 2;
        Paint glass = new Paint(Paint.ANTI_ALIAS_FLAG);
        glass.setShader(new android.graphics.LinearGradient(0, pill.top, 0, pill.bottom,
            0x33FFFFFF, (ink & 0x00FFFFFF) | 0x16000000, android.graphics.Shader.TileMode.CLAMP));
        canvas.drawRoundRect(pill, radius, radius, glass);
        glass.setShader(null);
        glass.setColor((ink & 0x00FFFFFF) | 0x38000000);
        glass.setStyle(Paint.Style.STROKE);
        glass.setStrokeWidth(1f);
        canvas.drawRoundRect(pill, radius, radius, glass);
        canvas.drawText(text, start, end, x + padding, baseline, paint);
    }
}
