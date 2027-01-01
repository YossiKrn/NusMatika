package id.nusmatika.core.template;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.ThemeColor;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Karakter misi menunjukkan tombol atau objek yang harus diketuk. */
final class NiteniBubble extends FrameLayout {
    private final ThemeColor theme = ThemeColor.current();
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path outline = new Path(), star = new Path();
    private final float unit;
    private final View portrait;
    private int pointerX = -1;
    private boolean underneath;
    private float portraitShift;
    private LinearGradient paper;

    NiteniBubble(GameUi ui, NiteniStep step, View portrait) {
        super(ui.context);
        unit = getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
        ink.setStrokeJoin(Paint.Join.ROUND);

        LinearLayout content = new LinearLayout(ui.context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(ui.dp(42), ui.dp(71), ui.dp(42), ui.dp(54));
        TextView action = ui.text(step.instruction(), 22, true);
        action.setGravity(Gravity.CENTER);
        action.setTextColor(theme.heading());
        if (Build.VERSION.SDK_INT >= 28) action.setAccessibilityHeading(true);
        content.addView(action, new LinearLayout.LayoutParams(-1, -2));

        TextView why = ui.text(step.purpose, 16, false);
        why.setGravity(Gravity.CENTER);
        why.setLineSpacing(ui.dp(2), 1f);
        LinearLayout.LayoutParams explanation = new LinearLayout.LayoutParams(-1, -2);
        explanation.topMargin = ui.dp(7);
        content.addView(why, explanation);

        addView(content, new LayoutParams(-1, -2));
        this.portrait = portrait;
        addView(portrait, new LayoutParams(ui.dp(72), ui.dp(64),
                Gravity.TOP | Gravity.CENTER_HORIZONTAL));

        star.moveTo(0, -1);
        star.quadTo(.16f, -.16f, .88f, 0);
        star.quadTo(.16f, .16f, 0, 1);
        star.quadTo(-.16f, .16f, -.88f, 0);
        star.quadTo(-.16f, -.16f, 0, -1);
        star.close();
    }

    @Override protected void onSizeChanged(int w, int h, int oldWidth, int oldHeight) {
        rebuild();
    }

    void pointTo(int x, boolean below) {
        if (x == pointerX && below == underneath) return;
        pointerX = x;
        underneath = below;
        rebuild();
    }

    private void rebuild() {
        float width = getWidth() / unit, bottom = getHeight() / unit - 34;
        if (width == 0 || bottom <= 40) return;
        float tip = pointerX < 0 ? width / 2 : Math.max(49, Math.min(width - 49, pointerX / unit));
        float base = Math.max(67, Math.min(width - 67, tip));
        float edge = underneath ? 40 : bottom;
        float sign = underneath ? -1 : 1;
        portraitShift = underneath && Math.abs(base - width / 2) < 75 ? (base < width / 2 ? 70 : -70) : 0;
        portrait.setTranslationX(portraitShift * unit);
        setPivotX(tip * unit);
        setPivotY(underneath ? 0 : getHeight());
        outline.rewind();
        outline.addRoundRect(23, 40, width - 23, bottom, 24, 24, Path.Direction.CW);
        Path tail = new Path();
        tail.moveTo(base - 22, edge - sign * 4);
        tail.lineTo(tip - 3, edge + sign * 15);
        tail.quadTo(tip, edge + sign * 18, tip + 3, edge + sign * 15);
        tail.lineTo(base + 22, edge - sign * 4);
        tail.close();
        outline.op(tail, Path.Op.UNION);
        paper = new LinearGradient(0, 40, 0, bottom * .7f, theme.panel(), AppTheme.surface(), Shader.TileMode.CLAMP);
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        int frame = c.save();
        c.scale(unit, unit);
        // Lapisan cahaya di luar balon menjaga tulisan tetap tajam.
        ink.setStyle(Paint.Style.STROKE);
        for (int i = 4; i > 0; i--) {
            ink.setStrokeWidth(4 + i * 4);
            ink.setColor(theme.light);
            ink.setAlpha(13 * (5 - i));
            c.drawPath(outline, ink);
        }
        stroke(c, outline, 6, theme.face);
        stroke(c, outline, 3, theme.light);
        fill(Color.WHITE);
        ink.setShader(paper);
        c.drawPath(outline, ink);
        ink.setShader(null);

        c.translate(getWidth() / (2 * unit) + portraitShift, 39);
        sparkle(c, -48, -6, 10);
        sparkle(c, 48, 3, 8);
        sparkle(c, 40, -14, 5);
        c.restoreToCount(frame);
    }

    private Paint fill(int color) {
        ink.setStyle(Paint.Style.FILL);
        ink.setColor(color);
        return ink;
    }
    private void stroke(Canvas c, Path path, float width, int color) {
        ink.setStyle(Paint.Style.STROKE);
        ink.setStrokeWidth(width);
        ink.setColor(color);
        c.drawPath(path, ink);
    }
    private void sparkle(Canvas c, float x, float y, float size) {
        int save = c.save();
        c.translate(x, y);
        c.scale(size, size);
        stroke(c, star, 2 / size, Color.WHITE);
        c.drawPath(star, fill(0xFFFFC02F));
        c.restoreToCount(save);
    }
}
