package id.nusmatika.core.karakter;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;

/** Fits Nara to the existing UI bounds and blends changes in lesson feedback. */
public final class NaraRenderer {
    private final NaraGuideArtwork artwork = new NaraGuideArtwork();
    private NaraGuideArtwork.Motion shown = new NaraGuideArtwork.Motion();
    private NaraGuideArtwork.Motion previous = new NaraGuideArtwork.Motion();
    private final NaraGuideArtwork.Motion target = new NaraGuideArtwork.Motion();
    private CharacterMotion.Cue cue = CharacterMotion.Cue.IDLE;
    private long cueStarted = Long.MIN_VALUE;
    private boolean released;

    public NaraRenderer() {}

    /** Kept so Petak Umpet and Engklek can build it with a Context. */
    public NaraRenderer(Context context) {}

    public void draw(Canvas canvas, RectF bounds, long elapsedMillis, boolean reducedMotion) {
        draw(canvas, bounds, elapsedMillis, reducedMotion, CharacterMotion.Cue.IDLE);
    }

    void draw(Canvas canvas, RectF bounds, long elapsedMillis, boolean reducedMotion,
              CharacterMotion.Cue nextCue) {
        if (released || canvas == null || bounds == null || bounds.isEmpty()) return;
        float seconds = Math.max(0, elapsedMillis) * .001f;
        if (nextCue != cue) {
            NaraGuideArtwork.Motion spare = previous;
            previous = shown;
            shown = spare;
            cue = nextCue;
            cueStarted = elapsedMillis;
        }
        long age = cueStarted == Long.MIN_VALUE ? 1000L : Math.max(0L, elapsedMillis - cueStarted);
        NaraGuideArtwork.sample(seconds, cue, age * .001f, reducedMotion, target);
        shown.blend(previous, target, reducedMotion ? 1 : CharacterMotion.ease(age / 200f));
        artwork.draw(canvas, bounds, shown);
    }

    public void release() {
        released = true;
    }
}
