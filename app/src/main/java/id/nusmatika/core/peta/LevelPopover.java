package id.nusmatika.core.peta;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.ThemeColor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;

/** Places the lesson card inside the safe area and points to its map button. */
final class LevelPopover extends FrameLayout {
    private static final float FOLDED_SCALE = .06f;
    private static final long OPEN_MILLIS = 250L;
    private static final long CLOSE_MILLIS = 170L;
    private static final PathInterpolator OPEN_CURVE = new PathInterpolator(.22f, .78f, .30f, 1f);
    private static final PathInterpolator CLOSE_CURVE = new PathInterpolator(.32f, .63f, .46f, 1f);

    private final View anchor;
    private final LinearLayout content;
    private final Bubble bubble;
    private final boolean unlocked;
    private final int nodeTop, nodeBottom;
    private final int[] location = new int[2];
    private boolean opening;
    private boolean dismissing;

    LevelPopover(Context context, View anchor, LinearLayout content,
                 boolean unlocked, int nodeTop, int nodeBottom, boolean reducedMotion) {
        super(context);
        this.anchor = anchor;
        this.content = content;
        this.unlocked = unlocked;
        this.nodeTop = nodeTop;
        this.nodeBottom = nodeBottom;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        bubble = new Bubble(context);
        addView(bubble, new FrameLayout.LayoutParams(-2, -2));
        opening = !reducedMotion;
        if (opening) {
            bubble.setAlpha(0f);
            bubble.setScaleX(FOLDED_SCALE);
            bubble.setScaleY(FOLDED_SCALE);
        }
    }

    View anchor() {
        return anchor;
    }

    boolean isDismissing() {
        return dismissing;
    }

    void dismiss(boolean reducedMotion, Runnable after) {
        if (dismissing) return;
        dismissing = true;
        opening = false;
        bubble.animate().cancel();
        if (reducedMotion || !bubble.isLaidOut() || bubble.getAlpha() <= 0f) {
            after.run();
        } else {
            bubble.animate().alpha(0f).scaleX(FOLDED_SCALE).scaleY(FOLDED_SCALE)
                    .setInterpolator(CLOSE_CURVE).setDuration(CLOSE_MILLIS)
                    .withLayer().withEndAction(after).start();
        }
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent event) {
        return dismissing || super.onInterceptTouchEvent(event);
    }

    @Override protected void onDetachedFromWindow() {
        bubble.animate().cancel();
        super.onDetachedFromWindow();
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthSpec), MeasureSpec.getSize(heightSpec));
    }

    @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int margin = dp(16);
        int width = Math.min(dp(340), getWidth() - margin * 2);
        if (width <= 0 || getHeight() <= margin * 2) return;
        int pointerHeight = dp(9);
        int gap = dp(6);
        getLocationInWindow(location);
        int baseX = location[0], baseY = location[1];
        anchor.getLocationInWindow(location);
        int centerX = location[0] - baseX + anchor.getWidth() / 2;
        int centerY = location[1] - baseY + anchor.getHeight() / 2;

        content.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        int wantedHeight = content.getMeasuredHeight();
        int belowY = centerY + nodeBottom + gap + pointerHeight;
        int aboveY = centerY - nodeTop - gap - pointerHeight;
        int availableBelow = getHeight() - margin - belowY;
        int availableAbove = aboveY - margin;
        boolean below = availableBelow >= wantedHeight || availableBelow >= availableAbove;
        int space = below ? availableBelow : availableAbove;
        int height = Math.min(wantedHeight, Math.max(1, space));
        int x = Math.max(margin, Math.min(centerX - width / 2, getWidth() - width - margin));
        int y = Math.max(margin, Math.min(below ? belowY : aboveY - height,
                getHeight() - height - margin));

        bubble.place(x, y, width, height, centerX, below, pointerHeight);
        if (opening) {
            opening = false;
            bubble.animate().alpha(1f).scaleX(1f).scaleY(1f)
                    .setInterpolator(OPEN_CURVE).setDuration(OPEN_MILLIS).withLayer().start();
        }
    }

    // Only this bubble scales. The full-screen popover keeps its touch area.
    private final class Bubble extends FrameLayout {
        private final ScrollView panel;
        private final int border = dp(2), shadowOffset = dp(4);
        private final Path outline = new Path();
        private final Path tail = new Path();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int bodyTop, bodyHeight;

        Bubble(Context context) {
            super(context);
            setWillNotDraw(false);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(border);
            panel = new ScrollView(context);
            panel.setClickable(true);
            panel.setVerticalScrollBarEnabled(false);
            panel.setOverScrollMode(OVER_SCROLL_NEVER);
            panel.addView(content, new ScrollView.LayoutParams(-1, -2));
            addView(panel, new FrameLayout.LayoutParams(-2, -2));
        }

        void place(int x, int y, int width, int height, int anchorX, boolean below,
                   int pointerHeight) {
            bodyTop = border + (below ? pointerHeight : 0);
            bodyHeight = height;
            int left = x - border, top = y - bodyTop;
            int viewWidth = width + 2 * border;
            int viewHeight = height + pointerHeight + shadowOffset + 2 * border;
            measure(MeasureSpec.makeMeasureSpec(viewWidth, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(viewHeight, MeasureSpec.EXACTLY));
            layout(left, top, left + viewWidth, top + viewHeight);
            buildOutline(width, height, anchorX - left, below, pointerHeight);
            invalidate();
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            setMeasuredDimension(width, MeasureSpec.getSize(heightSpec));
            panel.measure(MeasureSpec.makeMeasureSpec(width - 2 * border, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(bodyHeight, MeasureSpec.EXACTLY));
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            panel.layout(border, bodyTop, getWidth() - border, bodyTop + bodyHeight);
        }

        private void buildOutline(int width, int height, int anchorX, boolean below,
                                  int pointerHeight) {
            float radius = Math.min(dp(20), Math.min(width, height) * .25f);
            float halfTail = dp(10);
            float inset = Math.min(radius + halfTail, width * .5f);
            float center = Math.max(border + inset, Math.min(anchorX, border + width - inset));
            float edge = below ? bodyTop : bodyTop + height;
            int direction = below ? -1 : 1;
            float tip = edge + direction * pointerHeight;
            outline.reset();
            outline.addRoundRect(border, bodyTop, border + width, bodyTop + height,
                    radius, radius, Path.Direction.CW);
            tail.reset();
            tail.moveTo(center - halfTail, edge - direction * border);
            tail.lineTo(center - border, tip - direction * border);
            tail.quadTo(center, tip, center + border, tip - direction * border);
            tail.lineTo(center + halfTail, edge - direction * border);
            tail.close();
            outline.op(tail, Path.Op.UNION);
            setPivotX(center);
            setPivotY(tip);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(unlocked ? 0x20000000 | (ThemeColor.current().title & 0x00FFFFFF) : 0x1F3A4037);
            int shadow = canvas.save();
            canvas.translate(0, shadowOffset);
            canvas.drawPath(outline, paint);
            canvas.restoreToCount(shadow);
            paint.setColor(unlocked ? ThemeColor.current().panel() : AppTheme.pick(0xFFF5F6F4, AppTheme.surface()));
            canvas.drawPath(outline, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(unlocked ? ThemeColor.current().border : AppTheme.pick(0xFFDDE2DA, AppTheme.line()));
            canvas.drawPath(outline, paint);
        }
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
