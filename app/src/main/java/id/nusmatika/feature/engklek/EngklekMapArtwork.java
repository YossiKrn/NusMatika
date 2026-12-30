package id.nusmatika.feature.engklek;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import id.nusmatika.core.karakter.RaniArtwork;

import static id.nusmatika.core.karakter.CharacterMotion.clamp;

/** Rani berpindah di antara petak kuning dan biru di peta misi. */
public final class EngklekMapArtwork {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RaniArtwork rani = new RaniArtwork();

    public void draw(Canvas c, RectF area, long elapsed, boolean reduced) {
        float t = reduced ? 0 : elapsed % 8800L / 1000f;
        float out = clamp((t - 1.4f) / .51f, 0, 1);
        float back = clamp((t - 4.14f) / .54f, 0, 1);
        float air = 4 * (out * (1 - out) + back * (1 - back));

        int start = c.save();
        c.translate(area.centerX(), area.bottom - 37);
        c.scale(.91f, .91f);
        tile(c, 0, -19, 0xFFF0E6FF);
        tile(c, -24, 0, 0xFFC3E8FE);
        tile(c, 24, 0, 0xFFFFDE99);
        tile(c, 0, 19, 0xFFC7F1D3);
        c.translate(24 - 48 * (out - back), 0);
        float shadow = 19 - 6 * air;
        paint.setColor(0x30356D7D);
        c.drawOval(-shadow, -4, shadow, 4, paint);
        c.translate(0, -34 * air);
        rani.draw(c, t, air);
        c.restoreToCount(start);
    }

    private void tile(Canvas c, float x, float y, int color) {
        paint.setColor(0xFFE2E8EC);
        c.drawRoundRect(x - 22, y - 5, x + 22, y + 11, 5, 5, paint);
        paint.setColor(color);
        c.drawRoundRect(x - 22, y - 8, x + 22, y + 8, 5, 5, paint);
    }
}
