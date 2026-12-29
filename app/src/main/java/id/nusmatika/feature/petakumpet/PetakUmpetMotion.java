package id.nusmatika.feature.petakumpet;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Satu garis waktu per arena. Mengulang animasi tidak mencatat kemajuan. */
final class PetakUmpetMotion {
    private final View view;
    private ValueAnimator animator;
    // Papan Niteni menunggu anak memulai contoh sebelum memperlihatkan hasil akhirnya.
    private float fraction;
    private static final Path FINGER = finger();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    PetakUmpetMotion(View view) { this.view = view; }
    float at() { return fraction; }
    boolean playing() { return animator != null; }

    void play(long duration, Runnable done) {
        cancel();
        if (!ValueAnimator.areAnimatorsEnabled() || duration == 0) {
            fraction = 1;
            view.invalidate();
            done.run();
            return;
        }
        fraction = 0;
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(duration);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            fraction = (float) a.getAnimatedValue();
            view.invalidate();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                if (animation != animator) return;
                animator = null;
                done.run();
            }
        });
        animator.start();
    }

    void cancel() {
        if (animator != null) {
            ValueAnimator old = animator;
            animator = null;
            old.cancel();
        }
    }
    void pause() { if (animator != null) animator.pause(); }
    void resume() { if (animator != null && animator.isPaused()) animator.resume(); }

    static float mix(float a, float b, float t) { return a + (b - a) * t; }
    static float between(float value, float from, float to) {
        float t = Math.max(0, Math.min(1, (value - from) / (to - from)));
        return t * t * (3 - 2 * t);
    }

    void ring(Canvas c, float x, float y, float r) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(0xFFFFFFFF); paint.setStrokeWidth(6);
        c.drawCircle(x, y, r, paint);
        paint.setColor(0xFF087F79); paint.setStrokeWidth(3);
        c.drawCircle(x, y, r, paint);
    }

    void point(Canvas c, float x, float y, float scale) {
        c.save();
        c.translate(x, y);
        c.scale(scale, scale);
        c.rotate(x > 280 ? 22 : -12);
        paint.setColor(0xFFFFFFFF); paint.setStyle(Paint.Style.FILL);
        c.drawPath(FINGER, paint);
        paint.setColor(0xFF204A5A); paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.9f); paint.setStrokeJoin(Paint.Join.ROUND);
        c.drawPath(FINGER, paint);
        c.restore();
    }

    private static Path finger() {
        Path p = new Path();
        p.moveTo(-3, 17); p.lineTo(-3, 3);
        p.cubicTo(-3, -1, 3, -1, 3, 3); p.lineTo(3, 12);
        p.quadTo(7, 9, 9, 13); p.quadTo(13, 11, 15, 15);
        p.quadTo(21, 13, 21, 20); p.lineTo(20, 27);
        p.quadTo(19, 35, 12, 35); p.lineTo(5, 35);
        p.quadTo(0, 35, -4, 29); p.lineTo(-11, 19);
        p.cubicTo(-13, 14, -8, 13, -3, 19); p.close();
        return p;
    }
}
