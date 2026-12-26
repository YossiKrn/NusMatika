package id.nusmatika.feature.kelereng;

import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.ThemeColor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.widget.Button;

/** Tombol putih timbul seperti di Pengaturan; tombol terpilih mengikuti warna tema. */
final class RaisedButton extends Button {
    /** Tinggi bibir bawah dalam dp; termasuk dalam tinggi tombol. */
    static final int LIP = 4;
    private static final int LINE = 0xFFE5E5E5;
    private static final float RADIUS = 14;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float unit;

    RaisedButton(Context context) {
        super(context);
        unit = getResources().getDisplayMetrics().density;
        setBackgroundColor(Color.TRANSPARENT);
    }
    @Override protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }
    @Override protected void onDraw(Canvas canvas) {
        ThemeColor theme = ThemeColor.current();
        boolean on = isSelected();
        float down = isPressed() ? LIP - 1 : 0, line = on ? 3 : 2;
        float width = getWidth() / unit, face = getHeight() / unit - LIP;
        canvas.save();
        canvas.scale(unit, unit);
        round(canvas, 0, LIP, width, face, RADIUS, on ? theme.edge : LINE);
        round(canvas, 0, down, width, face, RADIUS, on ? theme.face : LINE);
        round(canvas, line, line + down, width - 2 * line, face - 2 * line, RADIUS - line,
                on ? theme.paper : Color.WHITE);
        if (isFocused()) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(DakonArtwork.BLUE);
            canvas.drawRoundRect(1, 1, width - 1, face + LIP - 1, RADIUS, RADIUS, paint);
        }
        canvas.restore();
        canvas.save();
        canvas.translate(0, down * unit);
        super.onDraw(canvas);
        canvas.restore();
    }
    private void round(Canvas canvas, float x, float y, float width, float height, float radius, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawRoundRect(x, y, x + width, y + height, radius, radius, paint);
    }
}
