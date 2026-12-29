package id.nusmatika.core.template;

import id.nusmatika.core.ui.MainButton;
import id.nusmatika.core.ui.ThemeColor;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.os.Build;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Balon percakapan. Teks dan tombol tetap komponen Android agar mengikuti ukuran huruf. */
final class NiteniBubble extends FrameLayout {
    private final ThemeColor theme = ThemeColor.current();
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path outline = new Path(), mark = new Path(), star = new Path();
    private final float unit;
    private LinearGradient paper;

    NiteniBubble(GameUi ui, NiteniStep step, Runnable accept, Runnable dismiss) {
        super(ui.context);
        unit = getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
        ink.setStrokeJoin(Paint.Join.ROUND);

        LinearLayout content = new LinearLayout(ui.context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(ui.dp(39), ui.dp(82), ui.dp(39), ui.dp(57));
        TextView action = ui.text(step.instruction(), 22, true);
        action.setGravity(Gravity.CENTER);
        action.setTextColor(theme.title);
        if (Build.VERSION.SDK_INT >= 28) action.setAccessibilityHeading(true);
        content.addView(action, new LinearLayout.LayoutParams(-1, -2));

        TextView why = ui.text(step.purpose, 16, false);
        why.setGravity(Gravity.CENTER);
        why.setLineSpacing(ui.dp(2), 1f);
        LinearLayout.LayoutParams explanation = new LinearLayout.LayoutParams(-1, -2);
        explanation.topMargin = ui.dp(7);
        content.addView(why, explanation);

        LinearLayout.LayoutParams button = new LinearLayout.LayoutParams(-1, -2);
        button.topMargin = ui.dp(17);
        content.addView(new MainButton(ui.context, step.button, accept), button);
        addView(content, new LayoutParams(-1, -2));

        Button close = ui.plainButton("×", dismiss);
        close.setContentDescription("Tutup petunjuk");
        close.setBackgroundColor(Color.TRANSPARENT);
        close.setTextColor(theme.note);
        close.setTextSize(27);
        LayoutParams corner = new LayoutParams(ui.dp(48), ui.dp(48), Gravity.TOP | Gravity.END);
        corner.setMargins(0, ui.dp(43), ui.dp(22), 0);
        addView(close, corner);

        // Tanda pesan di kepala balon, dengan ekor kecil dan tiga titik.
        mark.addRoundRect(-29, -21, 29, 19, 14, 14, Path.Direction.CW);
        Path tail = new Path();
        tail.moveTo(-19, 13);
        tail.quadTo(-18, 19, -22, 26);
        tail.quadTo(-12, 26, -3, 15);
        tail.close();
        mark.op(tail, Path.Op.UNION);
        star.moveTo(0, -1);
        star.quadTo(.16f, -.16f, .88f, 0);
        star.quadTo(.16f, .16f, 0, 1);
        star.quadTo(-.16f, .16f, -.88f, 0);
        star.quadTo(-.16f, -.16f, 0, -1);
        star.close();
    }

    @Override protected void onSizeChanged(int w, int h, int oldWidth, int oldHeight) {
        float width = w / unit, bottom = h / unit - 37;
        setPivotX(w * .3f);
        setPivotY(h - 25 * unit);
        outline.rewind();
        outline.addRoundRect(19, 40, width - 19, bottom, 26, 26, Path.Direction.CW);
        Path tail = new Path();
        tail.moveTo(65, bottom - 6);
        tail.quadTo(64, bottom + 5, 53, bottom + 16);
        tail.quadTo(51, bottom + 20, 56, bottom + 19);
        tail.quadTo(83, bottom + 16, 97, bottom - 6);
        tail.close();
        outline.op(tail, Path.Op.UNION);
        paper = new LinearGradient(0, 40, 0, bottom * .7f, theme.paper, Color.WHITE, Shader.TileMode.CLAMP);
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

        c.translate(getWidth() / (2 * unit), 39);
        sparkle(c, -43, -5, 10);
        sparkle(c, 43, 3, 8);
        sparkle(c, 33, -14, 5);
        c.rotate(-6);
        stroke(c, mark, 6, Color.WHITE);
        c.drawPath(mark, fill(theme.edge));
        c.translate(0, -3);
        c.drawPath(mark, fill(theme.face));
        for (int i = -1; i <= 1; i++) c.drawCircle(12 * i, 0, 3.6f, fill(Color.WHITE));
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
