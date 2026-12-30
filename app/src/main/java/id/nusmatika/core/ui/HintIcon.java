package id.nusmatika.core.ui;

import android.graphics.Canvas;
import android.graphics.Path;

/** Gambar lampu petunjuk, bergaris sama dengan {@link SoundIcon}. */
public final class HintIcon {
    private static final Path BULB = new Path();
    static {
        BULB.moveTo(-4, 5);
        BULB.cubicTo(-4, 2, -8, 1, -8, -3.5f);
        BULB.cubicTo(-8, -8, -4.5f, -11, 0, -11);
        BULB.cubicTo(4.5f, -11, 8, -8, 8, -3.5f);
        BULB.cubicTo(8, 1, 4, 2, 4, 5);
        BULB.close();
    }

    private HintIcon() { }

    public static void draw(Canvas canvas, DakonArtwork art, float x, float y, boolean ready) {
        canvas.save();
        canvas.translate(x, y);
        art.stroke(ready ? AppTheme.icon() : AppTheme.line(), 2.5f);
        canvas.drawPath(BULB, art.paint);
        canvas.drawLine(-3, 9.5f, 3, 9.5f, art.paint);
        canvas.restore();
    }
}
