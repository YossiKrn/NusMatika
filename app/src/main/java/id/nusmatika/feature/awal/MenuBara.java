package id.nusmatika.feature.awal;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;

import id.nusmatika.core.karakter.BaraClip;
import id.nusmatika.core.karakter.CharacterMotion;
import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.GameAudio;
import id.nusmatika.core.ui.GameStyle;

/** Maskot yang sama di pemilih permainan dan kepala halaman pengaturan. */
final class MenuBara extends View {
    private static final int JUMPS_MS = 3500, DAY_LOOP_MS = 6000;
    private static final int REACTION_MS = 2300;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path star = new Path();
    private final Path heart = new Path();
    private final BaraClip jumping, smiling, sleeping, looking, grumpy;
    private BaraClip.Pose pose, previous;
    private boolean dark;
    private long started, tapped = -1;
    private float expression, tapFrom, night, nightFrom, sleepPhase, transition = 1;

    MenuBara(Context context) {
        super(context);
        setFocusable(true);
        jumping = BaraClip.load(context, "bara_semangat.bin");
        smiling = BaraClip.load(context, "bara_senang.bin");
        sleeping = BaraClip.load(context, "bara_sleep.bin");
        looking = BaraClip.load(context, "bara_simak.bin");
        grumpy = BaraClip.load(context, "bara_kesal.bin");
        paint.setTypeface(GameStyle.font(context, 850));
        paint.setTextAlign(Paint.Align.CENTER);
        star.moveTo(0, -10);
        star.quadTo(1.5f, -2, 8, 0);
        star.quadTo(1.5f, 2, 0, 10);
        star.quadTo(-1.5f, 2, -8, 0);
        star.quadTo(-1.5f, -2, 0, -10);
        star.close();
        heart.moveTo(0, -6);
        heart.cubicTo(7, -15, 19, -4, 0, 10);
        heart.cubicTo(-19, -4, -7, -15, 0, -6);
        heart.close();
        syncTheme();
        GameAudio.onClick(this, () -> {
            tapFrom = expression;
            tapped = SystemClock.uptimeMillis();
            invalidate();
        });
    }

    @Override public CharSequence getAccessibilityClassName() {
        return Button.class.getName();
    }

    void syncTheme() {
        if (pose != null && dark == AppTheme.dark()) return;
        // Simpan siluet terakhir, termasuk bila arah transisi dibalik di tengah jalan.
        if (transition > 0) previous = pose;
        nightFrom = night;
        dark = AppTheme.dark();
        pose = jumping.newPose();
        setContentDescription(dark ? "Bangunkan Bara" : "Ajak Bara bermain");
        started = SystemClock.uptimeMillis();
        tapped = -1;
        expression = 0;
        setThemeProgress(1);
    }

    void setThemeProgress(float progress) {
        transition = previous == null ? 1 : progress;
        night = CharacterMotion.mix(nightFrom, dark ? 1 : 0, transition);
        invalidate();
    }

    @Override public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        if (visible) invalidate();
        else {
            tapped = -1;
            expression = 0;
        }
    }

    // Dua lompatan berakhir di 7/8 klip. Perpanjang bagian istirahatnya
    // agar senyum bertahan tanpa membuat Bara melayang di udara terlalu lama.
    private int dayTime(int cycle) {
        int landed = jumping.duration * 7 / 8;
        if (cycle < JUMPS_MS) return cycle * landed / JUMPS_MS;
        return landed + (cycle - JUMPS_MS) * (jumping.duration - landed) / (DAY_LOOP_MS - JUMPS_MS);
    }

    @Override protected void onDraw(Canvas canvas) {
        boolean animate = ValueAnimator.areAnimatorsEnabled();
        long now = SystemClock.uptimeMillis();
        long elapsed = animate ? now - started : 0;
        int cycle = (int) (elapsed % (dark ? sleeping.duration : DAY_LOOP_MS));
        int time = dark ? cycle : dayTime(cycle);
        long age = tapped < 0 ? REACTION_MS : now - tapped;
        float reaction = 0;
        if (age < REACTION_MS) {
            // Mulai dari ekspresi yang terlihat, termasuk saat diketuk berulang.
            reaction = animate ? CharacterMotion.mix(tapFrom, 1, CharacterMotion.ease(age / (dark ? 260f : 560f)))
                    * CharacterMotion.ease((REACTION_MS - age) / 780f) : 1;
        }
        float smile = dark ? 0 : CharacterMotion.hold(cycle, 3250, 3970, 5260, DAY_LOOP_MS);
        expression = Math.max(reaction, smile);

        // Sisakan ruang di atas telinga untuk dua lompatan pada klip semangat.
        float scale = Math.min(getWidth() / 140f, getHeight() / CharacterMotion.mix(142, 128, night));
        int save = canvas.save();
        canvas.translate(getWidth() * .5f, getHeight() * .5f);
        canvas.scale(scale, scale);
        canvas.translate(-75, CharacterMotion.mix(-79, -88, night));

        // Semua klip memakai urutan titik yang sama sehingga siluet tetap menyambung.
        BaraClip idle = dark ? sleeping : jumping;
        idle.samplePose(time, pose, previous, transition);
        float glance = 0;
        if (dark) {
            sleepPhase = time / (float) sleeping.duration;
            int lookTime = (int) (elapsed % (4L * sleeping.duration)) - 2 * sleeping.duration;
            if (lookTime >= 0 && lookTime < looking.duration) {
                glance = CharacterMotion.hold(lookTime, 0, 470, 2130, 2870);
                looking.samplePose(lookTime, pose, pose, .8f * glance);
            }
        }
        if (expression > 0) {
            if (dark) grumpy.samplePose(animate ? (int) age : 0, pose, pose, expression);
            else smiling.samplePose(time, pose, pose, expression);
        }

        canvas.save();
        if (animate && age < 700) {
            float dip;
            if (dark) {
                float shake = CharacterMotion.pulse(age, 0, 650);
                canvas.translate(3 * shake * (float) Math.sin(age * .022), 0);
                dip = .06f * shake;
            } else {
                dip = .11f * CharacterMotion.pulse(age, 0, 370) + .05f * CharacterMotion.pulse(age, 370, 330);
            }
            canvas.scale(1 + dip * .5f, 1 - dip, 80, 138);
        }
        idle.drawPose(canvas, pose);
        canvas.restore();
        if (night > 0) drawSleep(canvas, sleepPhase, night * (1 - reaction) * (1 - glance));
        if (dark) {
            if (age < REACTION_MS) drawGrumble(canvas, age, animate);
        } else {
            float first = CharacterMotion.pulse(time, 560, 1080);
            float second = CharacterMotion.pulse(time, 1980, 880);
            if (age >= 1500) sparkle(canvas, 17, 48, first);
            sparkle(canvas, 134, 62, Math.max(second, reaction));
            if (age < REACTION_MS) drawHeart(canvas, age, animate);
        }
        canvas.restoreToCount(save);
        if (animate && isShown() && getWindowVisibility() == VISIBLE) postInvalidateOnAnimation();
        else if (!animate && age < REACTION_MS) postInvalidateDelayed(REACTION_MS - age);
    }

    private void drawGrumble(Canvas canvas, long age, boolean animate) {
        float size = animate ? CharacterMotion.hold(age, 0, 210, 1320, 1850)
                * (1 + .09f * (float) Math.sin(age * .014)) : 1;
        if (size < .01f) return;
        canvas.save();
        canvas.translate(93, 42);
        canvas.scale(size, size);
        paint.setColor(0xFFFF685C);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(4);
        // Jarak antarlengkung tetap terlihat setelah ujung garis dibulatkan.
        for (int i = 0; i < 4; i++) {
            canvas.drawArc(-22, -22, -4, -4, 0, 90, false, paint);
            canvas.rotate(90);
        }
        paint.setStyle(Paint.Style.FILL);
        canvas.restore();
    }

    private void drawHeart(Canvas canvas, long age, boolean animate) {
        float size = animate ? CharacterMotion.hold(age, 0, 210, 980, 1500) : 1;
        if (size < .01f) return;
        float rise = animate ? CharacterMotion.ease(age / 1500f) : .5f;
        canvas.save();
        canvas.translate(18, 65 - 32 * rise);
        canvas.scale(size, size);
        paint.setColor(0xFFFF5977);
        canvas.drawPath(heart, paint);
        canvas.restore();
    }

    private void sparkle(Canvas canvas, float x, float y, float amount) {
        if (amount < .01f) return;
        canvas.save();
        canvas.translate(x, y + 6 * (1 - amount));
        canvas.scale(amount, amount);
        paint.setColor(0xFFFFB400);
        canvas.drawPath(star, paint);
        canvas.restore();
    }

    private void drawSleep(Canvas canvas, float cycle, float opacity) {
        paint.setColor(0xFF91B6E5);
        for (int i = 0; i < 2; i++) {
            float phase = (cycle + .28f + i * .5f) % 1f;
            paint.setAlpha(Math.round(225 * opacity * (float) Math.sin(Math.PI * phase)));
            paint.setTextSize(13 + 7 * phase);
            float x = 77 + 33 * phase, y = 62 - 24 * phase;
            canvas.save();
            canvas.rotate(-9 + 14 * phase, x, y);
            canvas.drawText("z", x, y, paint);
            canvas.restore();
        }
    }
}
