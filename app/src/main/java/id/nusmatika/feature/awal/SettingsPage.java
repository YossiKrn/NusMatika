package id.nusmatika.feature.awal;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ComposeShader;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.view.View;
import android.widget.LinearLayout;

/** Warna baru menyebar dari tombol tema. Bara memakai waktu transisi yang sama. */
final class SettingsPage extends LinearLayout {
    private final Paint overlay = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Matrix transform = new Matrix();
    private ValueAnimator animator;

    SettingsPage(Context context) {
        super(context);
        setOrientation(VERTICAL);
    }

    void changeTheme(View source, MenuBara bara, Runnable apply) {
        if (!isLaidOut() || getWidth() == 0 || getHeight() == 0 || !ValueAnimator.areAnimatorsEnabled()) {
            if (animator != null) animator.end();
            apply.run();
            return;
        }

        Rect bounds = new Rect(0, 0, getWidth(), getHeight());
        if (source != null) {
            source.getDrawingRect(bounds);
            offsetDescendantRectToMyCoords(source, bounds);
        }
        float x = bounds.exactCenterX(), y = bounds.exactCenterY();
        float radius = (float) Math.hypot(Math.max(x, getWidth() - x), Math.max(y, getHeight() - y));

        // Tangkap hanya halaman yang terlihat, termasuk transisi yang belum selesai.
        // Batasi ukuran salinan pada tablet dan layar beresolusi tinggi.
        float scale = Math.min(1f, 1800f / Math.max(getWidth(), getHeight()));
        Bitmap frame = Bitmap.createBitmap(Math.round(getWidth() * scale), Math.round(getHeight() * scale),
                Bitmap.Config.ARGB_8888);
        Canvas snapshot = new Canvas(frame);
        snapshot.scale(scale, scale);
        draw(snapshot);
        View decor = getRootView();
        int oldIcons = decor.getSystemUiVisibility();
        if (animator != null) animator.cancel();
        apply.run();
        int newIcons = decor.getSystemUiVisibility();
        decor.setSystemUiVisibility(oldIcons);

        BitmapShader image = new BitmapShader(frame, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        transform.setScale(1 / scale, 1 / scale);
        image.setLocalMatrix(transform);
        RadialGradient edge = new RadialGradient(0, 0, 1,
                new int[]{Color.TRANSPARENT, Color.BLACK}, new float[]{.8f, 1f}, Shader.TileMode.CLAMP);
        overlay.setShader(new ComposeShader(image, edge, PorterDuff.Mode.DST_IN));
        animator = ValueAnimator.ofFloat(0, 1);
        animator.setDuration(900);
        animator.addUpdateListener(animation -> {
            float progress = animation.getAnimatedFraction();
            float spread = Math.max(1, radius * progress / .8f);
            transform.setScale(spread, spread);
            transform.postTranslate(x, y);
            edge.setLocalMatrix(transform);
            // Ganti kontras ikon ketika sapuan mencapai tepi atas dan bawah.
            if (progress >= .7f && decor.getSystemUiVisibility() != newIcons) {
                decor.setSystemUiVisibility(newIcons);
            }
            bara.setThemeProgress(progress);
            invalidate();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                overlay.setShader(null);
                animator = null;
                invalidate();
            }
        });
        animator.start();
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (overlay.getShader() != null) canvas.drawRect(0, 0, getWidth(), getHeight(), overlay);
    }

    @Override protected void onDetachedFromWindow() {
        if (animator != null) animator.end();
        super.onDetachedFromWindow();
    }
}
