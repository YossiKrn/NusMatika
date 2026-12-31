package id.nusmatika.feature.petakumpet;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ScrollView;

import static id.nusmatika.feature.petakumpet.PetakUmpetAssemblyRenderer.HEIGHT;
import static id.nusmatika.feature.petakumpet.PetakUmpetAssemblyRenderer.LEFT;
import static id.nusmatika.feature.petakumpet.PetakUmpetAssemblyRenderer.RESULT_HEIGHT;
import static id.nusmatika.feature.petakumpet.PetakUmpetAssemblyRenderer.TOP;
import static id.nusmatika.feature.petakumpet.PetakUmpetAssemblyRenderer.UNIT;
import static id.nusmatika.feature.petakumpet.PetakUmpetAssemblyRenderer.WIDTH;

/** Kisi yang sama untuk contoh, praktik dengan sasaran, dan penyusunan bebas. */
final class PetakUmpetAssemblyView extends View {
    interface Host {
        void changed();
        void issue(String message);
        void rotate();
        void guidedPlacement(int item, int x, int y);
    }

    private static final int NEXT = 0x01000001, LEFT_KEY = NEXT + 1, RIGHT_KEY = NEXT + 2,
            UP = NEXT + 3, DOWN = NEXT + 4, ROTATE = NEXT + 5;
    private final PetakUmpetAssemblyModel model;
    private final PetakUmpetSession session;
    private final PetakUmpetAssemblyRenderer renderer;
    private final PetakUmpetMotion motion;
    private final Host host;
    private final boolean result, guided;
    private final int slop;
    private int active = -1, pointer = -1;
    private float downX, downY, grabX, grabY, rawX, rawY, screenX, screenY;
    private boolean moved, sticky, tappedTarget;
    private int dropCell = -1;
    private ScrollView scroll;
    private final Runnable autoScroll = new Runnable() {
        @Override public void run() {
            if (active < 0 || !moved || scroll == null) return;
            int[] loc = new int[2];
            scroll.getLocationOnScreen(loc);
            int edge = dp(44);
            int step = screenY < loc[1] + edge ? -dp(6)
                    : screenY > loc[1] + scroll.getHeight() - edge ? dp(6) : 0;
            if (step == 0) return;
            int before = scroll.getScrollY();
            scroll.scrollBy(0, step);
            if (before != scroll.getScrollY()) {
                getLocationOnScreen(loc);
                updateDrag((screenX - loc[0]) / scale(), (screenY - loc[1]) / scale());
                postOnAnimation(this);
            }
        }
    };

    PetakUmpetAssemblyView(Context context, PetakUmpetAssemblyModel model, PetakUmpetSession session,
            Typeface font, boolean result, Host host) {
        super(context);
        this.model = model;
        this.session = session;
        this.host = host;
        this.result = result;
        guided = session.getLevel() == 1;
        motion = new PetakUmpetMotion(this);
        renderer = new PetakUmpetAssemblyRenderer(context, model, session, font, motion);
        setFocusable(editable());
        setClickable(editable());
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        slop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    private boolean editable() { return !result && !session.isDemo() && !session.isComplete(); }

    // Ambil slot keping yang akan bergerak, bukan petak tempat keping akan mendarat.
    boolean tutorialBounds(Rect out) {
        if (result || !session.isDemo() || !session.isBuilding() || getWidth() == 0
                || motion.playing() || motion.at() >= 1) return false;
        RectF slot = renderer.traySlot(current().item);
        float scale = scale();
        int w = Math.max(dp(44), Math.round((slot.width() - 4) * scale));
        int h = Math.max(dp(48), Math.round((slot.height() - 4) * scale));
        int x = Math.round(slot.centerX() * scale - w / 2f);
        int y = Math.round(slot.centerY() * scale - h / 2f);
        out.set(x, y, x + w, y + h);
        return out.intersect(0, 0, getWidth(), getHeight());
    }

    /** Tandai satu bangun untuk petunjuk; -1 menghapus tandanya. */
    void hint(int item) {
        renderer.hinted = item;
        invalidate();
    }

    void demonstrate(Runnable done) {
        if (session.isBuilding()) motion.play(2250, done);
    }
    void pause() { cancelGesture(); motion.pause(); }
    void resume() { motion.resume(); }
    void stop() { cancelGesture(); motion.cancel(); }
    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        for (ViewParent p = getParent(); p != null; p = p.getParent()) {
            if (p instanceof ScrollView) { scroll = (ScrollView) p; break; }
        }
    }
    @Override protected void onDetachedFromWindow() {
        cancelGesture();
        scroll = null;
        super.onDetachedFromWindow();
    }
    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        int h = result ? Math.min(dp(RESULT_HEIGHT), Math.round(w * RESULT_HEIGHT / WIDTH))
                : Math.round(w * HEIGHT / WIDTH);
        setMeasuredDimension(w, h);
    }
    private float scale() {
        return result ? Math.max(1, getHeight()) / (float) RESULT_HEIGHT : Math.max(1, getWidth()) / WIDTH;
    }
    private int dp(float n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.save();
        canvas.scale(scale(), scale());
        if (result) renderer.drawResult(canvas, getWidth() / scale());
        else renderer.draw(canvas, active, moved, dropCell >= 0,
                dropCell < 0 ? rawX : dropCell % PetakUmpetAssemblyModel.COLS,
                dropCell < 0 ? rawY : dropCell / PetakUmpetAssemblyModel.COLS);
        canvas.restore();
    }

    private void updateDrag(float px, float py) {
        rawX = (px - LEFT) / UNIT - grabX;
        rawY = (py - TOP) / UNIT - grabY;
        int cols = PetakUmpetAssemblyModel.COLS;
        dropCell = model.dropCell(active, rawX, rawY);
        if (guided && (dropCell < 0 || !current().matches(model, active, dropCell % cols, dropCell / cols)))
            dropCell = -1;
        boolean magnet = dropCell >= 0 && (guided || model.magnet(active, rawX, rawY)
                || dropCell % cols != Math.round(rawX) || dropCell / cols != Math.round(rawY));
        if (moved && magnet && !sticky) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        sticky = magnet;
        invalidate();
    }

    private PetakUmpetGuide.Step current() { return PetakUmpetGuide.step(session.built()); }

    private boolean inGrid(float px, float py) {
        return px >= LEFT && py >= TOP && px < LEFT + UNIT * PetakUmpetAssemblyModel.COLS
                && py < TOP + UNIT * PetakUmpetAssemblyModel.ROWS;
    }

    /** Sel yang diketuk menjadi ujung pertama balok, atau ujung kedua bila ruangnya terhalang. */
    private void tapCell(float px, float py) {
        int item = model.selected;
        if (item < 0 || !inGrid(px, py)) return;
        int x = (int) ((px - LEFT) / UNIT), y = (int) ((py - TOP) / UNIT);
        if (model.place(item, x, y) || model.isBalok(item)
                && model.place(item, x + 1 - model.w[item], y + 1 - model.h[item])) {
            host.changed();
        } else {
            host.issue("Bangun bertumpuk atau di luar papan.");
        }
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (!editable() || motion.playing() || guided && !session.isBuilding()) return false;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            float px = event.getX() / scale(), py = event.getY() / scale();
            downX = px; downY = py;
            boolean placing = !guided && model.selected >= 0 && inGrid(px, py);
            int item = renderer.hit(px, py, placing);
            if (guided && renderer.targetContains(px, py)
                    || placing && item < 0) {
                tappedTarget = true;
                pointer = event.getPointerId(0);
                return true;
            }
            if (item < 0) return false;
            if (guided && item != current().item) {
                host.issue("Coba ambil bangun yang diberi garis hijau di bawah papan.");
                return true;
            }
            if (guided && current().needsTurn(model)) {
                host.issue("Balok ini masih mendatar. Tekan Putar balok dahulu.");
                return true;
            }
            active = model.selected = item;
            pointer = event.getPointerId(0);
            grabX = model.placed[item] ? (px - renderer.face(item).left) / UNIT : model.w[item] / 2f;
            grabY = model.placed[item] ? (py - renderer.face(item).top) / UNIT : model.h[item] / 2f;
            getParent().requestDisallowInterceptTouchEvent(true);
            host.changed();
            return true;
        }
        if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_POINTER_UP
                && event.getPointerId(event.getActionIndex()) == pointer) {
            cancelGesture();
            return true;
        }
        if (tappedTarget) {
            if (action == MotionEvent.ACTION_UP) {
                tappedTarget = false;
                pointer = -1;
                float px = event.getX() / scale(), py = event.getY() / scale();
                if (guided) {
                    if (renderer.targetContains(px, py)) performClick();
                } else if (Math.hypot(px - downX, py - downY) * scale() < slop) {
                    performClick();
                    tapCell(px, py);
                }
            }
            return true;
        }
        if (active < 0) return false;
        int index = event.findPointerIndex(pointer);
        if (index < 0) { cancelGesture(); return true; }
        float px = event.getX(index) / scale(), py = event.getY(index) / scale();
        if (action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_UP) {
            if (!moved && Math.hypot(px - downX, py - downY) * scale() >= slop) moved = true;
            if (moved) updateDrag(px, py);
        }
        if (action == MotionEvent.ACTION_MOVE && moved) {
            screenX = event.getRawX(); screenY = event.getRawY();
            removeCallbacks(autoScroll);
            postOnAnimation(autoScroll);
        }
        if (action == MotionEvent.ACTION_UP) {
            int item = active;
            boolean drag = moved;
            int cell = dropCell;
            cancelGesture();
            if (!drag) {
                super.performClick();
                if (guided) host.issue("Geser bangun ke petak bergaris atau ketuk petaknya.");
                return true;
            }
            int x = cell % PetakUmpetAssemblyModel.COLS, y = cell / PetakUmpetAssemblyModel.COLS;
            if (guided) host.guidedPlacement(item, x, y);
            else if (renderer.isInTray(px, py)) {
                model.placed[item] = false;
                host.changed();
            } else if (cell >= 0 && model.place(item, x, y)) host.changed();
            else host.issue("Bangun bertumpuk atau di luar papan.");
        }
        return true;
    }

    @Override public boolean performClick() {
        super.performClick();
        if (guided && session.isBuilding() && !motion.playing()) {
            PetakUmpetGuide.Step step = current();
            host.guidedPlacement(step.item, step.x, step.y);
        }
        return true;
    }

    void cancelGesture() {
        removeCallbacks(autoScroll);
        dropCell = active = pointer = -1;
        moved = sticky = tappedTarget = false;
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
        invalidate();
    }

    private boolean moveSelected(int dx, int dy) {
        if (model.selected < 0) model.selected = 0;
        int i = model.selected;
        if (!model.placed[i]) {
            for (int y = 0; y < PetakUmpetAssemblyModel.ROWS; y++)
                for (int x = 0; x < PetakUmpetAssemblyModel.COLS; x++)
                    if (model.place(i, x, y)) { host.changed(); return true; }
        } else if (model.place(i, model.x[i] + dx, model.y[i] + dy)) {
            host.changed();
            return true;
        }
        return false;
    }

    @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        if (!editable() || guided) return;
        String[] labels = {"Pilih bangun berikutnya", "Geser ke kiri", "Geser ke kanan",
                "Geser ke atas", "Geser ke bawah", "Putar bangun"};
        for (int i = 0; i < labels.length; i++)
            info.addAction(new AccessibilityNodeInfo.AccessibilityAction(NEXT + i, labels[i]));
    }

    @Override public boolean performAccessibilityAction(int action, Bundle arguments) {
        if (!editable() || guided) return super.performAccessibilityAction(action, arguments);
        if (action == NEXT) {
            model.selected = (model.selected + 1) % PetakUmpetGuide.COUNT;
            host.changed();
            announceForAccessibility("Bangun " + (model.selected + 1)
                    + ", " + model.kind(model.selected).label());
            return true;
        }
        if (action == ROTATE) { host.rotate(); return true; }
        if (action >= LEFT_KEY && action <= DOWN)
            return moveSelected(action == LEFT_KEY ? -1 : action == RIGHT_KEY ? 1 : 0,
                    action == UP ? -1 : action == DOWN ? 1 : 0);
        return super.performAccessibilityAction(action, arguments);
    }

    @Override public boolean onKeyDown(int key, KeyEvent event) {
        if (editable() && !guided) {
            if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER)
                return performAccessibilityAction(NEXT, null);
            if (key == KeyEvent.KEYCODE_DPAD_LEFT) return moveSelected(-1, 0);
            if (key == KeyEvent.KEYCODE_DPAD_RIGHT) return moveSelected(1, 0);
            if (key == KeyEvent.KEYCODE_DPAD_UP) return moveSelected(0, -1);
            if (key == KeyEvent.KEYCODE_DPAD_DOWN) return moveSelected(0, 1);
        }
        return super.onKeyDown(key, event);
    }
}
