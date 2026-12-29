package id.nusmatika.core.template;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ScrollView;

/** Pesan Niteni menunggu ketukan anak. Menutup pesan saja tidak memajukan pelajaran. */
public final class NiteniPopup {
    private final Activity activity;
    private final LessonPage page;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable showMessage = this::open;
    private NiteniStep step;
    private Runnable action;
    private Dialog dialog;
    private View bubble;
    private boolean resumed, requested, closing;

    public NiteniPopup(Activity activity, LessonPage page) {
        this.activity = activity;
        this.page = page;
    }

    public void offer(NiteniStep next, Runnable onAction, long delay) {
        // Pembaruan papan atau onResume tidak boleh membuka lagi pesan yang baru ditutup.
        if (step == next) return;
        clear();
        step = next;
        action = onAction;
        page.primaryEnabled(true);
        page.primary(next.button, this::perform);
        requested = true;
        if (resumed) handler.postDelayed(showMessage, delay);
    }

    public void open() {
        handler.removeCallbacks(showMessage);
        if (!resumed || step == null || dialog != null || activity.isFinishing() || activity.isDestroyed()) return;
        requested = true;
        dialog = new Dialog(activity, android.R.style.Theme_Material_Light_Dialog_NoActionBar) {
            @Override public void cancel() { NiteniPopup.this.hide(false); }
        };
        dialog.setCanceledOnTouchOutside(true);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setDimAmount(.64f);
        window.setWindowAnimations(0);
        window.setTitle("Petunjuk Niteni");

        ScrollView scroll = new ScrollView(activity);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        bubble = new NiteniBubble(page.ui, step, () -> hide(true), () -> hide(false));
        scroll.addView(bubble, new ScrollView.LayoutParams(-1, -2));
        dialog.setContentView(scroll);
        int width = Math.min(page.ui.dp(456), activity.getResources().getDisplayMetrics().widthPixels);
        window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
        if (ValueAnimator.areAnimatorsEnabled()) {
            bubble.setAlpha(0f);
            bubble.setScaleX(.82f);
            bubble.setScaleY(.82f);
            bubble.setRotation(-2.5f);
            bubble.setTranslationY(page.ui.dp(28));
            bubble.animate().alpha(1).scaleX(1).scaleY(1).translationY(0).rotation(0)
                    .setDuration(340).setInterpolator(new OvershootInterpolator(1.6f)).start();
        }
        page.coverPrimary(true);
        dialog.show();
    }

    private void hide(boolean proceed) {
        if (closing || dialog == null) return;
        closing = true;
        Runnable end = () -> {
            requested = false;
            removeDialog();
            if (proceed) perform();
        };
        if (!ValueAnimator.areAnimatorsEnabled()) {
            end.run();
            return;
        }
        bubble.animate().cancel();
        bubble.animate().alpha(0).scaleX(.86f).scaleY(.86f).rotation(2f)
                .translationY(page.ui.dp(24)).setDuration(175)
                .setInterpolator(new AccelerateInterpolator()).withEndAction(end).start();
    }

    private void perform() {
        if (!resumed || action == null || activity.isFinishing()) return;
        Runnable run = action;
        clear();
        page.primaryEnabled(false);
        run.run();
    }

    private void removeDialog() {
        handler.removeCallbacks(showMessage);
        if (dialog != null) {
            bubble.animate().cancel();
            dialog.dismiss();
            page.coverPrimary(false);
            bubble = null;
            dialog = null;
        }
        closing = false;
    }

    public void clear() {
        requested = false;
        step = null;
        action = null;
        removeDialog();
    }
    public void pause() {
        resumed = false;
        removeDialog();
    }
    public void resume() {
        resumed = true;
        if (requested) handler.post(showMessage);
    }
}
