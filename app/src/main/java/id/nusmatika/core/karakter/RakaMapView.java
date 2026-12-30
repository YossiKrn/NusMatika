package id.nusmatika.core.karakter;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import java.io.IOException;

/** Raka menyelidiki petunjuk di peta dan di samping panduan Petak Umpet. */
public final class RakaMapView extends View {
    public static final float WIDTH = 126f;
    public static final float HEIGHT = 178f;
    public static final float RIGHT_GAP = 60f;
    private RakaDetectiveArtwork artwork;
    private boolean running;
    private long startTime, pausedAt;

    public RakaMapView(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public void resume(boolean reducedMotion) {
        if (artwork == null) {
            try {
                artwork = new RakaDetectiveArtwork(getContext().getAssets());
            } catch (IOException error) {
                Log.e("RakaMap", "Gambar Raka tidak dapat dibuka", error);
                return;
            }
        }
        if (reducedMotion) pausedAt = 0;
        startTime = SystemClock.uptimeMillis() - pausedAt;
        running = !reducedMotion;
        invalidate();
    }

    public void pause() {
        if (running) pausedAt = (SystemClock.uptimeMillis() - startTime) % RakaDetectiveArtwork.DURATION;
        running = false;
    }

    public void releaseArtwork() {
        pause();
        artwork = null;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (artwork == null) return;
        long time = running ? SystemClock.uptimeMillis() - startTime : pausedAt;
        int saved = canvas.save();
        float scale = Math.min(getWidth() / WIDTH, getHeight() / HEIGHT);
        canvas.translate((getWidth() - WIDTH * scale) / 2, (getHeight() - HEIGHT * scale) / 2);
        canvas.scale(scale, scale);
        artwork.draw(canvas, time);
        canvas.restoreToCount(saved);
        if (running && isShown()) postInvalidateOnAnimation();
    }
}
