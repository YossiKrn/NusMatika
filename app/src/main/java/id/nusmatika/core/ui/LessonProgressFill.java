package id.nusmatika.core.ui;

import android.graphics.Canvas;

/** Times changes to the lesson header without resetting an in-flight transition. */
public final class LessonProgressFill {
    /** Panjang bar; yang pendek memberi tempat untuk lampu petunjuk. */
    public static final float FULL = 240, SHORT = 200;
    static final long DURATION_MS = 460L;

    private float start;
    private float target = -1f;
    private long startedAt;

    static float ease(float fraction) {
        float remaining = 1f - fraction;
        return 1f - remaining * remaining * remaining;
    }

    private float at(long now) {
        float time = Math.min(1f, Math.max(0f, (now - startedAt) / (float) DURATION_MS));
        return start + (target - start) * ease(time);
    }

    public void draw(Canvas canvas, DakonArtwork art, float track, float next,
              long now, boolean reducedMotion) {
        next = Math.max(0, Math.min(track, next));
        if (target < 0 || reducedMotion) {
            start = target = next;
        } else if (target != next) {
            start = at(now);
            target = next;
            startedAt = now;
        }
        float width = at(now);
        art.round(canvas,56,20,track,14,7,AppTheme.line());
        if (width > 0) art.round(canvas,56,20,width,14,Math.min(7,width / 2),ThemeColor.current().face);
        if (width > 14) art.round(canvas,62,23,width-14,4,2,ThemeColor.current().light);
    }
}
