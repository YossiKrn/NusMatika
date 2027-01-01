package id.nusmatika.core.template;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Region;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.Button;
import android.widget.ScrollView;

import id.nusmatika.core.ui.GameAudio;
import id.nusmatika.core.ui.ThemeColor;
import java.util.ArrayList;

/** Sorotan mengikuti posisi tombol halaman, termasuk ketika ukuran teks atau inset berubah. */
final class NiteniSpotlight extends FrameLayout {
    final NiteniBubble bubble;
    private final View target;
    private final ScrollView message;
    private final Rect button = new Rect();
    private final RectF ring = new RectF();
    private final Path shade = new Path();
    private final Path outline = new Path();
    private final Region hit = new Region();
    private final NiteniPopup.Shape shape;
    private final Button objectTap;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float unit;
    private final int maxWidth;
    private final ArrayList<Runnable> restore = new ArrayList<>();
    private final ViewTreeObserver.OnScrollChangedListener reposition = this::requestLayout;

    NiteniSpotlight(GameUi ui, View target, NiteniStep step, NiteniPopup.Shape shape, Runnable accept, View portrait) {
        super(ui.context);
        this.target = target;
        this.shape = shape;
        unit = getResources().getDisplayMetrics().density;
        maxWidth = ui.dp(456);
        setWillNotDraw(false);
        message = new ScrollView(getContext());
        message.setOverScrollMode(OVER_SCROLL_IF_CONTENT_SCROLLS);
        message.setClipChildren(false);
        bubble = new NiteniBubble(ui, step, portrait);
        message.addView(bubble, new ScrollView.LayoutParams(-1, -2));
        addView(message, new LayoutParams(-1, -2));
        // Satu sasaran aksesibel di atas gambar, tanpa mengubah kendali papan latihan.
        objectTap = shape == null ? null : new Button(getContext());
        if (objectTap != null) {
            objectTap.setContentDescription(step.instruction());
            objectTap.setBackgroundColor(Color.TRANSPARENT);
            objectTap.setStateListAnimator(null);
            GameAudio.onClick(objectTap, accept);
            addView(objectTap, new LayoutParams(-2, -2));
        }
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnScrollChangedListener(reposition);
        View decor = getRootView();
        int flags = decor.getSystemUiVisibility();
        decor.setSystemUiVisibility(flags & ~(SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
        restore.add(() -> decor.setSystemUiVisibility(flags));
        // Sisakan jalur ke sasaran untuk TalkBack dan navigasi dengan papan ketik.
        View child = objectTap == null ? target : this;
        while (child.getParent() instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) child.getParent();
            for (int i = 0; i < group.getChildCount(); i++) {
                View other = group.getChildAt(i);
                if (other == child || other == this) continue;
                int importance = other.getImportantForAccessibility();
                boolean focus = other.isFocusable();
                boolean touch = other.isFocusableInTouchMode();
                other.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                if (focus) other.setFocusable(false);
                restore.add(() -> {
                    other.setImportantForAccessibility(importance);
                    if (focus) other.setFocusable(true);
                    if (touch) other.setFocusableInTouchMode(true);
                });
                if (other instanceof ViewGroup) {
                    ViewGroup branch = (ViewGroup) other;
                    int previous = branch.getDescendantFocusability();
                    branch.setDescendantFocusability(FOCUS_BLOCK_DESCENDANTS);
                    restore.add(() -> branch.setDescendantFocusability(previous));
                }
            }
            if (group == getParent()) break;
            child = group;
        }
    }

    @Override protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnScrollChangedListener(reposition);
        for (Runnable reset : restore) reset.run();
        restore.clear();
        super.onDetachedFromWindow();
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        outline.rewind();
        if (shape == null) {
            target.getDrawingRect(button);
            toOverlay(button);
            ring.set(button);
            ring.inset(-4 * unit, -4 * unit);
            outline.addRoundRect(ring, 19 * unit, 19 * unit, Path.Direction.CCW);
        } else {
            if (target.getWidth() == 0 || target.getHeight() == 0) return;
            if (!shape.trace(outline) || outline.isEmpty()) {
                // Jika proyeksi belum tersedia, papan tetap dapat diketuk.
                outline.rewind();
                outline.addRoundRect(0, 0, target.getWidth(), target.getHeight(),
                        12 * unit, 12 * unit, Path.Direction.CW);
            }
            outline.computeBounds(ring, true);
            ring.roundOut(button);
            Rect visible = new Rect(button);
            int margin = Math.round(10 * unit);
            visible.inset(-margin, -margin);
            target.requestRectangleOnScreen(visible, true);
            toOverlay(button);
            outline.offset(button.left - (float)Math.floor(ring.left), button.top - (float)Math.floor(ring.top));
            hit.setPath(outline, new Region(button));
            objectTap.measure(MeasureSpec.makeMeasureSpec(button.width(), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(button.height(), MeasureSpec.EXACTLY));
            objectTap.layout(button.left, button.top, button.right, button.bottom);
        }
        WindowInsets insets = getRootWindowInsets();
        int topInset = insets == null ? 0 : insets.getSystemWindowInsetTop();
        int bottomInset = insets == null ? 0 : insets.getSystemWindowInsetBottom();
        int width = Math.min(r - l, maxWidth);
        int x = Math.max(0, Math.min(r - l - width, button.centerX() - width / 2));
        int above = Math.max(0, button.top - topInset);
        int below = Math.max(0, b - t - bottomInset - button.bottom);
        message.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(Math.max(above, below), MeasureSpec.AT_MOST));
        int height = message.getMeasuredHeight();
        // Utamakan ruang di bawah objek agar contoh susunan dan isian sebelumnya tetap terlihat.
        boolean underneath = height > above || shape != null && below >= height;
        int y = underneath ? button.bottom : button.top - height;
        message.layout(x, y, x + width, y + height);
        int arrow = button.centerX();
        if (shape != null) {
            // Leher pola salib bisa bergeser dari tengah kotak pembatas.
            Region edge = new Region(hit);
            int yEdge = underneath ? button.bottom - 1 : button.top;
            int band = Math.round(5 * unit);
            if (edge.op(button.left, yEdge - band, button.right, yEdge + band, Region.Op.INTERSECT))
                arrow = edge.getBounds().centerX();
        }
        bubble.pointTo(arrow - x, underneath);

        shade.rewind();
        shade.addRect(0, 0, r - l, b - t, Path.Direction.CW);
        shade.op(outline, Path.Op.DIFFERENCE);
        invalidate();
    }

    private void toOverlay(Rect rect) {
        ((ViewGroup) getParent()).offsetDescendantRectToMyCoords(target, rect);
        rect.offset(-getLeft(), -getTop());
    }

    @Override protected void onDraw(Canvas canvas) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xA3000000);
        canvas.drawPath(shade, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(ThemeColor.current().light);
        for (int i = 3; i >= 0; i--) {
            paint.setAlpha(i == 0 ? 255 : 38);
            paint.setStrokeWidth((5 + i * 4) * unit);
            canvas.drawPath(outline, paint);
        }
        paint.setColor(Color.WHITE);
        paint.setStrokeWidth(2 * unit);
        canvas.drawPath(outline, paint);
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        // Teruskan seluruh gestur ke tombol asli agar tekan, batal, dan bunyi tetap sama.
        if (button.contains((int) event.getX(), (int) event.getY())) {
            if (shape == null && event.getActionMasked() == MotionEvent.ACTION_DOWN) return false;
            if (shape != null && event.getActionMasked() == MotionEvent.ACTION_DOWN
                    && !hit.contains((int) event.getX(), (int) event.getY())) return true;
        }
        if (shape != null && event.getActionMasked() == MotionEvent.ACTION_UP
                && !hit.contains((int) event.getX(), (int) event.getY())) {
            MotionEvent cancel = MotionEvent.obtain(event);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            super.dispatchTouchEvent(cancel);
            cancel.recycle();
            return true;
        }
        super.dispatchTouchEvent(event);
        return true;
    }
}
