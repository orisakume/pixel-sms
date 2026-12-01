package com.pixelsms.app;

import android.util.ArraySet;
import android.view.Choreographer;
import android.view.View;

final class SceneAnimationClock {
    private static final long MIN_INTERVAL_NANOS = 31_000_000;
    private static final ArraySet<View> pending = new ArraySet<>();
    private static long lastFrame;
    private static final Choreographer.FrameCallback frame = SceneAnimationClock::invalidateVisibleViews;

    static void request(View view) {
        if (pending.add(view) && pending.size() == 1) Choreographer.getInstance().postFrameCallback(frame);
    }

    private static void invalidateVisibleViews(long frameTime) {
        if (frameTime - lastFrame < MIN_INTERVAL_NANOS) {
            Choreographer.getInstance().postFrameCallback(frame);
            return;
        }
        lastFrame = frameTime;
        for (int i = 0; i < pending.size(); i++) {
            View view = pending.valueAt(i);
            if (view.isAttachedToWindow() && view.isShown()) view.invalidate();
        }
        pending.clear();
    }

    private SceneAnimationClock() {}
}
