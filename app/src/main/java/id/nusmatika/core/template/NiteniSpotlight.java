package id.nusmatika.core.template;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ScrollView;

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
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float unit;
    private final int maxWidth;
    private final ArrayList<Runnable> restore = new ArrayList<>();
    private final ViewTreeObserver.OnScrollChangedListener reposition = this::requestLayout;

    NiteniSpotlight(GameUi ui, View target, NiteniStep step) {
        super(ui.context);
        this.target = target;
        unit = getResources().getDisplayMetrics().density;
        maxWidth = ui.dp(456);
        setWillNotDraw(false);
        message = new ScrollView(getContext());
        message.setOverScrollMode(OVER_SCROLL_IF_CONTENT_SCROLLS);
        message.setClipChildren(false);
        bubble = new NiteniBubble(ui, step);
        message.addView(bubble, new ScrollView.LayoutParams(-1, -2));
        addView(message, new LayoutParams(-1, -2));
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnScrollChangedListener(reposition);
        View decor = getRootView();
        int flags = decor.getSystemUiVisibility();
        decor.setSystemUiVisibility(flags & ~(SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
        restore.add(() -> decor.setSystemUiVisibility(flags));
        // Sisakan jalur ke sasaran untuk TalkBack dan navigasi dengan papan ketik.
        View child = target;
        while (child.getParent() instanceof ViewGroup && child.getParent() != getParent()) {
            ViewGroup group = (ViewGroup) child.getParent();
            for (int i = 0; i < group.getChildCount(); i++) {
                View other = group.getChildAt(i);
                if (other == child) continue;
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
        target.getDrawingRect(button);
        ((ViewGroup) getParent()).offsetDescendantRectToMyCoords(target, button);
        button.offset(-l, -t);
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
        boolean underneath = height > above;
        int y = underneath ? button.bottom : button.top - height;
        message.layout(x, y, x + width, y + height);
        bubble.pointTo(button.centerX() - x, underneath);

        ring.set(button);
        ring.inset(-4 * unit, -4 * unit);
        shade.rewind();
        shade.addRect(0, 0, r - l, b - t, Path.Direction.CW);
        // Arah berlawanan melubangi lapisan gelap tepat di sekitar tombol.
        shade.addRoundRect(ring, 19 * unit, 19 * unit, Path.Direction.CCW);
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xA3000000);
        canvas.drawPath(shade, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(ThemeColor.current().light);
        for (int i = 3; i >= 0; i--) {
            paint.setAlpha(i == 0 ? 255 : 38);
            paint.setStrokeWidth((5 + i * 4) * unit);
            canvas.drawRoundRect(ring, 19 * unit, 19 * unit, paint);
        }
        paint.setColor(Color.WHITE);
        paint.setStrokeWidth(2 * unit);
        canvas.drawRoundRect(ring, 19 * unit, 19 * unit, paint);
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        // Teruskan seluruh gestur ke tombol asli agar tekan, batal, dan bunyi tetap sama.
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN
                && button.contains((int) event.getX(), (int) event.getY())) return false;
        super.dispatchTouchEvent(event);
        return true;
    }
}
