package id.nusmatika.feature.balapkarung;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.GameStyle;
import id.nusmatika.core.ui.ThemeColor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.widget.Button;

/** Tombol putih timbul untuk memilih satuan; panahnya mengikuti warna tema. */
final class UnitButton extends Button {
    static final float WIDTH = 93, HEIGHT = 46;
    private final DakonArtwork art;

    UnitButton(Context context, DakonArtwork art) {
        super(context);
        this.art = art;
        setAllCaps(false);
        setBackgroundColor(Color.TRANSPARENT);
        setStateListAnimator(null);
    }
    @Override protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }
    @Override protected void onDraw(Canvas canvas) {
        float down = isPressed() ? GameStyle.LIP - 1 : 0;
        canvas.save();
        canvas.scale(getWidth() / WIDTH, getHeight() / HEIGHT);
        GameStyle.raised(canvas, art.paint, 0, 0, WIDTH, HEIGHT, down);
        art.text(canvas, getText().toString(), 39, 26 + down, 14, GameStyle.BOLD, AppTheme.text(), true);
        if (isEnabled()) {
            art.stroke(ThemeColor.current().link(), 2.6f);
            canvas.drawLine(73, 19 + down, 77.5f, 23.5f + down, art.paint);
            canvas.drawLine(77.5f, 23.5f + down, 82, 19 + down, art.paint);
        }
        if (isFocused()) {
            art.stroke(DakonArtwork.BLUE, 2);
            canvas.drawRoundRect(1, 1, WIDTH - 1, HEIGHT - 1, GameStyle.BUTTON_RADIUS, GameStyle.BUTTON_RADIUS, art.paint);
        }
        canvas.restore();
    }
}
