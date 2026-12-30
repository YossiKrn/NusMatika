package id.nusmatika.core.template;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;

import id.nusmatika.core.karakter.BaraClip;

/** Bara menyapa sekali, lalu bernapas dan berkedip selama anak membaca. */
public final class NiteniCat extends View {
    // Semua pesan digambar di utas UI. Simpan hanya klip, tanpa referensi ke Activity.
    private static BaraClip greeting, resting;
    private long started;

    public NiteniCat(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        if (resting == null) {
            try (DataInputStream input = new DataInputStream(new BufferedInputStream(
                    context.getAssets().open("bara_welcome.bin")))) {
                greeting = new BaraClip(input);
                resting = new BaraClip(input);
            } catch (IOException error) {
                throw new IllegalStateException("Aset Bara gagal dibaca", error);
            }
        }
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        started = SystemClock.uptimeMillis();
    }

    @Override protected void onDraw(Canvas canvas) {
        boolean animate = ValueAnimator.areAnimatorsEnabled();
        long elapsed = animate ? Math.max(0L, getDrawingTime() - started) : 0L;
        boolean hello = elapsed < greeting.duration;
        int time = hello ? (int) elapsed : (int) ((elapsed - greeting.duration) % resting.duration);

        // Ruang untuk ujung ekor dan lompatan pada kedua klip asli Bara.
        float scale = Math.min(getWidth() / 148f, getHeight() / 128f);
        int save = canvas.save();
        canvas.translate(getWidth() * .5f, getHeight() * .5f);
        canvas.scale(scale, scale);
        canvas.translate(-80, -80);
        (hello ? greeting : resting).draw(canvas, time, 1f);
        canvas.restoreToCount(save);
        if (animate) postInvalidateOnAnimation();
    }
}
