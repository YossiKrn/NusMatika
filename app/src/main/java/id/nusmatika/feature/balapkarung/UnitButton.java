package id.nusmatika.feature.balapkarung;

import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.ThemeColor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.widget.Button;

/** Tombol putih timbul untuk memilih satuan; panahnya mengikuti warna tema. */
final class UnitButton extends Button {
    static final float WIDTH = 93, HEIGHT = 46;
    private static final int LINE = 0xFFE5E5E5;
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
        float down = isPressed() ? 3 : 0;
        canvas.save();
        canvas.scale(getWidth() / WIDTH, getHeight() / HEIGHT);
        art.round(canvas, 0, 4, WIDTH, HEIGHT - 4, 12, LINE);
        art.round(canvas, 0, down, WIDTH, HEIGHT - 4, 12, LINE);
        art.round(canvas, 2, 2 + down, WIDTH - 4, HEIGHT - 8, 10, Color.WHITE);
        art.text(canvas, getText().toString(), 39, 26 + down, 14, 800, DakonArtwork.INK, true);
        art.stroke(ThemeColor.current().ink, 2.6f);
        canvas.drawLine(73, 19 + down, 77.5f, 23.5f + down, art.paint);
        canvas.drawLine(77.5f, 23.5f + down, 82, 19 + down, art.paint);
        if (isFocused()) {
            art.stroke(DakonArtwork.BLUE, 2);
            canvas.drawRoundRect(1, 1, WIDTH - 1, HEIGHT - 1, 12, 12, art.paint);
        }
        canvas.restore();
    }
}
