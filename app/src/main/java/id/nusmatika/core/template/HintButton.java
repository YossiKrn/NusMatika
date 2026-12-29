package id.nusmatika.core.template;

import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.GameAudio;
import id.nusmatika.core.ui.HintIcon;

import android.content.Context;
import android.graphics.Canvas;

// tombol lampu untuk membuka petunjuk
public final class HintButton extends HeaderButton {
    public HintButton(Context context, Runnable open) {
        super(context);
        setContentDescription("Buka petunjuk untuk soal ini");
        setTooltipText("Petunjuk");
        GameAudio.onClick(this, open);
    }
    @Override void drawIcon(Canvas canvas, DakonArtwork art, float x, float y) {
        HintIcon.draw(canvas, art, x, y, true);
    }
}
