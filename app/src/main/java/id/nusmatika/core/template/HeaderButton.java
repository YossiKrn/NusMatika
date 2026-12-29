package id.nusmatika.core.template;

import id.nusmatika.core.ui.DakonArtwork;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.widget.Button;

// tombol ikon tanpa kotak di kepala halaman
abstract class HeaderButton extends Button {
    private final DakonArtwork art;

    HeaderButton(Context context) {
        super(context);
        art = new DakonArtwork(context);
        setBackgroundColor(Color.TRANSPARENT);
        setStateListAnimator(null);
        setMinWidth(0);
        setMinimumWidth(0);
        setMinHeight(0);
        setMinimumHeight(0);
    }
    abstract void drawIcon(Canvas canvas, DakonArtwork art, float x, float y);

    @Override protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }
    @Override protected void onDraw(Canvas canvas) {
        // sama besar dengan halaman yang digambar selebar 360
        float unit = getResources().getDisplayMetrics().widthPixels / 360f;
        float width = getWidth() / unit, height = getHeight() / unit;
        canvas.save();
        canvas.scale(unit, unit);
        drawIcon(canvas, art, width / 2 + 2, height / 2 + (isPressed() ? 1 : 0));
        if (isFocused()) {
            art.stroke(DakonArtwork.BLUE, 2);
            canvas.drawRoundRect(1, 1, width - 1, height - 1, 14, 14, art.paint);
        }
        canvas.restore();
    }
}
