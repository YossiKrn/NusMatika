package id.nusmatika.core.template;

import id.nusmatika.core.karakter.LessonCharacter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import id.nusmatika.core.ui.GameAudio;

/** Satu petunjuk dan satu tombol aktif untuk setiap contoh Niteni. */
public final class NiteniPopup {
    /** Posisi objek dihitung ulang dari gambar setelah papan selesai diukur. */
    public interface Bounds { boolean locate(Rect out); }
    public interface Shape { boolean trace(Path out); }
    private final Activity activity;
    private final LessonPage page;
    private final GameUi ui;
    private final LessonCharacter.Artwork character;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable showMessage = this::open;
    private NiteniStep step;
    private Runnable action;
    private NiteniSpotlight spotlight;
    private View target;
    private Shape shape;
    private boolean resumed, closing;

    public NiteniPopup(Activity activity, LessonCharacter.Artwork character) {
        this(activity, null, character);
    }

    public NiteniPopup(Activity activity, LessonPage page) {
        this(activity, page, page.character);
    }

    private NiteniPopup(Activity activity, LessonPage page, LessonCharacter.Artwork character) {
        this.character = character;
        this.activity = activity;
        this.page = page;
        ui = page == null ? new GameUi(activity) : page.ui;
    }

    public void offer(NiteniStep next, Runnable onAction, long delay) {
        offer(page.primaryButton(), next, onAction, delay);
    }

    /** Untuk papan yang memakai tombol sendiri, misalnya lubang Dakon atau tombol balapan. */
    public void offer(View button, NiteniStep next, Runnable onAction, long delay) {
        prepare(button, null, next, onAction, delay);
    }

    public void offerObject(View board, Bounds bounds, NiteniStep next, Runnable onAction, long delay) {
        Rect box = new Rect();
        prepare(board, path -> {
            if (!bounds.locate(box) || box.isEmpty()) return false;
            int radius = ui.dp(13);
            path.addRoundRect(box.left, box.top, box.right, box.bottom, radius, radius, Path.Direction.CW);
            return true;
        }, next, onAction, delay);
    }

    public void offerField(AnswerField field, NiteniStep next, Runnable onAction, long delay) {
        offerObject(field.input, box -> {
            field.input.getDrawingRect(box);
            return !box.isEmpty();
        }, next, onAction, delay);
    }

    public void offerShape(View board, Shape outline, NiteniStep next, Runnable onAction, long delay) {
        prepare(board, outline, next, onAction, delay);
    }

    private void prepare(View button, Shape outline, NiteniStep next, Runnable onAction, long delay) {
        if (step == next && target == button) {
            action = onAction;
            enable(spotlight != null && !closing);
            return;
        }
        clear();
        target = button;
        shape = outline;
        step = next;
        action = onAction;
        if (shape != null) page.primaryButton().setVisibility(View.GONE);
        else if (page != null) page.primary(next.button, this::accept);
        else GameAudio.onClick(target, this::accept);
        // Saat anak masih mengamati contoh, jangan sampai ia melewati pesan berikutnya.
        enable(false);
        if (resumed) handler.postDelayed(showMessage, delay);
    }

    private void enable(boolean enabled) {
        if (shape != null) page.primaryEnabled(false);
        else if (page != null) page.primaryEnabled(enabled);
        else target.setEnabled(enabled);
    }

    public void open() {
        handler.removeCallbacks(showMessage);
        if (!resumed || step == null || spotlight != null || activity.isFinishing() || activity.isDestroyed()) return;
        if (page != null) page.showTutorial(true);
        View portrait = character.who == LessonCharacter.BARA
                ? new NiteniCat(activity) : character.portrait(activity);
        spotlight = new NiteniSpotlight(ui, target, step, shape, this::accept, portrait);
        ViewGroup root = activity.findViewById(android.R.id.content);
        root.addView(spotlight, new ViewGroup.LayoutParams(-1, -1));
        enable(true);
        if (ValueAnimator.areAnimatorsEnabled()) {
            spotlight.setAlpha(0f);
            spotlight.animate().alpha(1f).setDuration(170).start();
            View bubble = spotlight.bubble;
            bubble.setScaleX(.82f);
            bubble.setScaleY(.82f);
            bubble.setRotation(-2.5f);
            bubble.setTranslationY(ui.dp(12));
            bubble.animate().scaleX(1).scaleY(1).translationY(0).rotation(0)
                    .setDuration(340).setInterpolator(new OvershootInterpolator(1.6f)).start();
        }
    }

    private void accept() {
        if (!resumed || spotlight == null || closing) return;
        closing = true;
        if (shape == null) target.setEnabled(false);
        if (!ValueAnimator.areAnimatorsEnabled()) {
            perform();
            return;
        }
        spotlight.animate().cancel();
        spotlight.animate().alpha(0).setDuration(175).start();
        View bubble = spotlight.bubble;
        bubble.animate().cancel();
        bubble.animate().scaleX(.86f).scaleY(.86f).rotation(2f).translationY(ui.dp(12))
                .setDuration(175).setInterpolator(new AccelerateInterpolator()).withEndAction(this::perform).start();
    }

    private void perform() {
        if (!resumed || action == null || !closing || activity.isFinishing()) return;
        Runnable run = action;
        clear();
        if (page != null) page.primaryEnabled(false);
        run.run();
    }

    private void removeSpotlight() {
        handler.removeCallbacks(showMessage);
        closing = false;
        if (spotlight == null) return;
        spotlight.animate().cancel();
        spotlight.bubble.animate().cancel();
        if (page != null) page.showTutorial(false);
        ViewGroup parent = (ViewGroup) spotlight.getParent();
        if (parent != null) parent.removeView(spotlight);
        spotlight = null;
    }

    public void clear() {
        if (page == null && target != null) target.setOnClickListener(null);
        target = null;
        shape = null;
        step = null;
        action = null;
        removeSpotlight();
    }
    public void pause() {
        resumed = false;
        removeSpotlight();
    }
    public void resume() {
        resumed = true;
        if (step != null) handler.post(showMessage);
    }
}
