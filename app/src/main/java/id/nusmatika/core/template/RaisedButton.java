package id.nusmatika.core.template;

import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.GameStyle;
import id.nusmatika.core.ui.ThemeColor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.widget.Button;

// tombol putih timbul
final class RaisedButton extends Button {
    // tinggi bibir bawah
    static final int LIP = GameStyle.LIP;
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
        float down = isPressed() ? LIP - 1 : 0;
        float width = getWidth() / unit, height = getHeight() / unit;
        canvas.save();
        canvas.scale(unit, unit);
        if (isSelected()) GameStyle.raised(canvas, paint, 0, 0, width, height, down, 3, theme.face, theme.edge, theme.panel());
        else GameStyle.raised(canvas, paint, 0, 0, width, height, down);
        if (isFocused()) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(DakonArtwork.BLUE);
            canvas.drawRoundRect(1, 1, width - 1, height - 1,
                    GameStyle.BUTTON_RADIUS, GameStyle.BUTTON_RADIUS, paint);
        }
        canvas.restore();
        canvas.save();
        canvas.translate(0, down * unit);
        super.onDraw(canvas);
        canvas.restore();
    }
}
