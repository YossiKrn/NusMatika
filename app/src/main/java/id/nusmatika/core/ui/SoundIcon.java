package id.nusmatika.core.ui;

import android.graphics.Canvas;
import android.graphics.Path;

/** Gambar speaker yang sama untuk semua permainan. */
public final class SoundIcon {
    private static final Path BODY = new Path(), WAVE = new Path();
    static {
        BODY.moveTo(-10, -4); BODY.lineTo(-6, -4); BODY.lineTo(0, -9);
        BODY.lineTo(0, 9); BODY.lineTo(-6, 4); BODY.lineTo(-10, 4); BODY.close();
        WAVE.moveTo(5, -5); WAVE.cubicTo(10, -2, 10, 2, 5, 5);
    }

    private SoundIcon() { }

    public static void draw(Canvas canvas, DakonArtwork art, float x, float y, boolean on) {
        canvas.save();
        canvas.translate(x, y);
        art.stroke(GameStyle.CLOSE, 2.5f);
        canvas.drawPath(BODY, art.paint);
        if (on) canvas.drawPath(WAVE, art.paint);
        else {
            canvas.drawLine(5, -4, 11, 4, art.paint);
            canvas.drawLine(11, -4, 5, 4, art.paint);
        }
        canvas.restore();
    }
}
