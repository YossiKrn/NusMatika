package id.nusmatika.core.template;

import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.SoundIcon;

import android.content.Context;
import android.graphics.Canvas;

// tombol suara
final class SoundButton extends HeaderButton {
    private boolean on;

    SoundButton(Context context) { super(context); }
    void on(boolean value) {
        on = value;
        invalidate();
    }
    @Override void drawIcon(Canvas canvas, DakonArtwork art, float x, float y) {
        SoundIcon.draw(canvas, art, x, y, on);
    }
}
