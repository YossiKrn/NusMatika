package id.nusmatika.core.karakter;

import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ImageDecoder;
import android.graphics.Movie;
import android.graphics.Paint;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.widget.ImageView;

import id.nusmatika.core.ui.AppTheme;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Decorative Bima on the sack race path. Both decoders play the same timed artwork. */
@SuppressWarnings("deprecation")
public final class BimaMapView extends ImageView {
    public static final float WIDTH = 190f;
    public static final float ASPECT = 624f / 325f;

    // GIF tidak punya tepi tembus pandang, jadi tiap latar memakai gambarnya sendiri.
    private static String loop() { return AppTheme.dark() ? "bima/balap-loop-malam.gif" : "bima/balap-loop.gif"; }
    private static String rest() { return AppTheme.dark() ? "bima/balap-rest-malam.webp" : "bima/balap-rest.webp"; }
    private final Paint filter = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private Movie movie;
    private long baseTime, pausedAt;
    private boolean running;

    public BimaMapView(Context context) {
        super(context);
        setScaleType(ScaleType.FIT_CENTER);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setFocusable(false);
        setClickable(false);
    }

    public void resume(boolean reducedMotion) {
        if (reducedMotion) {
            releaseArtwork();
            showRestPose();
            return;
        }
        if (movie == null && !(getDrawable() instanceof Animatable)) {
            try {
                // Android 9's hardware renderer can leave AnimatedImageDrawable blank.
                // Use our clock-driven software drawing through API 28.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    setImageDrawable(Modern.decode(getContext()));
                } else {
                    try (InputStream stream = getResources().getAssets().open(loop())) {
                        ByteArrayOutputStream data = new ByteArrayOutputStream();
                        byte[] chunk = new byte[16384];
                        int count;
                        while ((count = stream.read(chunk)) != -1) data.write(chunk, 0, count);
                        byte[] bytes = data.toByteArray();
                        movie = Movie.decodeByteArray(bytes, 0, bytes.length);
                    }
                    if (movie == null || movie.duration() <= 0) throw new IOException("Invalid animation");
                    setLayerType(LAYER_TYPE_SOFTWARE, null);
                    setImageDrawable(null);
                }
            } catch (IOException | RuntimeException error) {
                Log.w("BimaMap", "Could not read animation", error);
                releaseArtwork();
                showRestPose();
                return;
            }
        }
        running = true;
        baseTime = SystemClock.uptimeMillis() - pausedAt;
        if (getDrawable() instanceof Animatable) {
            ((Animatable) getDrawable()).start();
        }
        invalidate();
    }

    public void pause() {
        if (!running) return;
        if (getDrawable() instanceof Animatable) {
            ((Animatable) getDrawable()).stop();
        }
        if (movie != null) pausedAt = (SystemClock.uptimeMillis() - baseTime) % movie.duration();
        running = false;
    }

    public void releaseArtwork() {
        pause();
        setImageDrawable(null);
        movie = null;
        pausedAt = 0;
    }

    private void showRestPose() {
        try (InputStream stream = getResources().getAssets().open(rest())) {
            setImageBitmap(BitmapFactory.decodeStream(stream));
        } catch (IOException error) {
            Log.w("BimaMap", "Could not read resting pose", error);
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        if (movie == null) {
            super.onDraw(canvas);
            return;
        }
        long elapsed = running ? SystemClock.uptimeMillis() - baseTime : pausedAt;
        movie.setTime((int) (elapsed % movie.duration()));
        int saved = canvas.save();
        float scale = Math.min(getWidth() / (float) movie.width(), getHeight() / (float) movie.height());
        canvas.translate((getWidth() - movie.width() * scale) / 2f,
                (getHeight() - movie.height() * scale) / 2f);
        canvas.scale(scale, scale);
        movie.draw(canvas, 0, 0, filter);
        canvas.restoreToCount(saved);
        if (running && isShown()) postInvalidateDelayed(20L - elapsed % 20L);
    }

    @TargetApi(28)
    private static final class Modern {
        static Drawable decode(Context context) throws IOException {
            Drawable image = ImageDecoder.decodeDrawable(ImageDecoder.createSource(context.getAssets(), loop()));
            if (!(image instanceof AnimatedImageDrawable)) throw new IOException("Expected animated GIF");
            ((AnimatedImageDrawable) image).setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);
            return image;
        }
    }
}
