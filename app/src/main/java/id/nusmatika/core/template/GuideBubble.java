package id.nusmatika.core.template;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.ThemeColor;

/** Bingkai yang sama untuk petunjuk dalam LessonPage dan papan berbasis Canvas. */
public final class GuideBubble {
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private float width, height;

    public void draw(Canvas canvas, float left, float top, float right, float bottom, float unit) {
        float w = (right - left) / unit, h = (bottom - top) / unit;
        if (w <= 0 || h <= 0) return;
        if (w != width || h != height) {
            width = w;
            height = h;
            float r = Math.min(16, h / 2 - 7), middle = h / 2;
            path.rewind();
            path.moveTo(r, 0);
            path.lineTo(w - r, 0);
            path.quadTo(w, 0, w, r);
            path.lineTo(w, h - r);
            path.quadTo(w, h, w - r, h);
            path.lineTo(r, h);
            path.quadTo(0, h, 0, h - r);
            path.lineTo(0, middle + 7);
            path.lineTo(-7, middle + 1);
            path.quadTo(-8, middle, -7, middle - 1);
            path.lineTo(0, middle - 7);
            path.lineTo(0, r);
            path.quadTo(0, 0, r, 0);
            path.close();
        }
        int save = canvas.save();
        canvas.translate(left, top);
        canvas.scale(unit, unit);
        ThemeColor theme = ThemeColor.current();
        ink.setStyle(Paint.Style.FILL);
        ink.setColor(theme.panel());
        canvas.drawPath(path, ink);
        ink.setStyle(Paint.Style.STROKE);
        ink.setStrokeWidth(1.2f);
        ink.setStrokeJoin(Paint.Join.ROUND);
        ink.setColor(theme.border);
        ink.setAlpha(AppTheme.dark() ? 110 : 195);
        canvas.drawPath(path, ink);
        canvas.restoreToCount(save);
    }
}
