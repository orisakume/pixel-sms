package com.pixelsms.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.view.View;

final class DockPill extends View {
    private final Drawable surface;
    float leftEdge;
    float rightEdge;

    DockPill(Context context, Drawable surface) {
        super(context);
        this.surface = surface;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void setEdges(float left, float right) {
        leftEdge = left;
        rightEdge = right;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (rightEdge <= leftEdge) return;
        int save = canvas.save();
        canvas.translate(leftEdge, 0);
        surface.setBounds(0, 0, Math.max(1, Math.round(rightEdge - leftEdge)), getHeight());
        surface.draw(canvas);
        canvas.restoreToCount(save);
    }
}
