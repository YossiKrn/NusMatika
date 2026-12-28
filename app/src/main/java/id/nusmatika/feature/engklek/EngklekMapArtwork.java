package id.nusmatika.feature.engklek;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import static id.nusmatika.core.karakter.CharacterMotion.blink;
import static id.nusmatika.core.karakter.CharacterMotion.clamp;
import static id.nusmatika.core.karakter.CharacterMotion.hold;
import static id.nusmatika.core.karakter.CharacterMotion.pulse;

/** Rani melompat di antara dua petak. Titik tumpu gambar ada di sepatu yang mendarat. */
public final class EngklekMapArtwork {
    private static final int HAIR = 0xFF502F2A, INK = 0xFF422721, SKIN = 0xFFFFB572;
    private static final int TEE = 0xFF0EB9A1, HEM = 0xFF009989, SUN = 0xFFFFC238;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path fringe = new Path();
    private final Path mouth = new Path();

    public EngklekMapArtwork() {
        paint.setStrokeCap(Paint.Cap.ROUND);
        fringe.moveTo(-28, -7);
        fringe.quadTo(-34, -37, -4, -39);
        fringe.quadTo(33, -43, 29, 5);
        fringe.quadTo(11, 0, 5, -19);
        fringe.quadTo(-1, -10, -18, -12);
        fringe.lineTo(-15, -17);
        fringe.quadTo(-22, -9, -28, -7);
        fringe.close();
        mouth.moveTo(-12, 10);
        mouth.quadTo(-4, 13, 7, 9);
        mouth.cubicTo(8, 23, -10, 24, -12, 10);
        mouth.close();
    }

    public void draw(Canvas c, RectF area, long elapsed, boolean reduced) {
        float t = reduced ? 0 : elapsed % 8800L / 1000f;
        float out = clamp((t - 1.4f) / .51f, 0, 1);
        float back = clamp((t - 4.14f) / .54f, 0, 1);
        float air = 4 * (out * (1 - out) + back * (1 - back));
        float bend = pulse(t, 1.03f, .42f) + pulse(t, 1.89f, .32f)
                + pulse(t, 3.77f, .42f) + pulse(t, 4.66f, .32f);
        float wave = hold(t, 5.42f, 6.02f, 7.32f, 7.97f);
        float sway = (float) Math.sin(t * Math.PI * 2 / 2.2);
        float lookDown = hold(t, .6f, 1f, 1.9f, 2.21f) + hold(t, 3.28f, 3.72f, 4.69f, 5.24f);
        float shut = blink(t, .47f) + blink(t, 2.97f) + blink(t, 5.33f) + blink(t, 8.11f);

        int start = c.save();
        c.translate(area.centerX(), area.bottom - 37);
        c.scale(.91f, .91f);
        // Warna petak mengikuti ikon Engklek di atas peta.
        tile(c, 0, -19, 0xFFF0E6FF);
        tile(c, -24, 0, 0xFFC3E8FE);
        tile(c, 24, 0, 0xFFFFDE99);
        tile(c, 0, 19, 0xFFC7F1D3);
        c.translate(24 - 48 * (out - back), 0);
        float shadow = 19 - 6 * air;
        c.drawOval(-shadow, -4, shadow, 4, fill(0x30356D7D));
        c.translate(6, -45 - 34 * air + 8 * bend);
        // Kaki bertumpu menekuk sebelum melompat dan saat mendarat.
        float ankle = 39 - 8 * bend - 5 * air;
        leg(c, 9, 4, 5 + 5 * air, 20, 27, 15 - 9 * air + 2 * sway, -55, 0xFF5843A5);
        leg(c, -8, 4, -10 - 10 * bend, ankle * .49f, -6, ankle, 13 * air, 0xFF7357C9);
        c.rotate(-3 + 2 * sway + air * 6 - wave * 4 + bend * 5);
        c.scale(1, 1 + .014f * sway - .035f * bend);
        arm(c, -1, -35 - 13 * air, -21 - 23 * air + 2 * sway);
        c.drawRoundRect(-21, -39, 21, 9, 12, 12, fill(HEM));
        c.drawRoundRect(-21, -41, 21, 4, 12, 12, fill(TEE));
        c.drawRoundRect(-12, -42, 10, -33, 6, 6, fill(0xFF8CEADD));
        c.drawCircle(-3, -16, 8.4f, fill(0xFFFFE797));
        c.drawCircle(-3, -16, 5.1f, fill(SUN));
        float flick = wave * (float) Math.sin((t - 6) * Math.PI * 3);
        arm(c, 1, -13 - 18 * air - 10 * wave, 8 + 3 * sway - 26 * air - 105 * wave + 21 * flick);
        c.translate(-2, -61 + 1.6f * bend);
        c.rotate(3 * sway + 7 * wave - 6 * lookDown);
        face(c, lookDown, shut, wave, air, sway);
        c.restoreToCount(start);
    }

    private void tile(Canvas c, float x, float y, int color) {
        c.drawRoundRect(x - 22, y - 5, x + 22, y + 11, 5, 5, fill(0xFFE2E8EC));
        c.drawRoundRect(x - 22, y - 8, x + 22, y + 8, 5, 5, fill(color));
    }

    private void leg(Canvas c, float hip, float top, float knee, float mid, float ankle,
                     float foot, float tilt, int color) {
        line(c, hip, top, knee, mid, 16, color);
        line(c, knee, mid, ankle, foot - 2, 14, color);
        int save = c.save();
        c.translate(ankle, foot);
        c.rotate(tilt);
        c.drawRoundRect(-7, -7, 7, 0, 2, 2, fill(0xFFA08FE6));
        c.drawRoundRect(-14, -4, 8, 6, 5, 5, fill(0xFFE43F5A));
        c.drawRoundRect(-14, -5, 8, 3, 5, 5, fill(0xFFFF6269));
        c.restoreToCount(save);
    }

    private void arm(Canvas c, int side, float upper, float lower) {
        int save = c.save();
        c.translate(side * 15, -31);
        c.scale(side, 1);
        c.rotate(upper);
        line(c, 0, 0, 14, 12, 16, side == 1 ? TEE : HEM);
        c.translate(14, 12);
        c.rotate(lower - upper);
        line(c, 0, 0, 18, 5, 11, SKIN);
        c.drawCircle(19, 5, 7.6f, fill(SKIN));
        c.drawCircle(16, -1, 3.6f, paint);
        c.restoreToCount(save);
    }

    private void face(Canvas c, float down, float shut, float wave, float air, float sway) {
        for (int side = -1; side <= 1; side += 2) {
            int save = c.save();
            c.translate(side * 25, -24);
            c.rotate(side * (8 * sway - 22 * air));
            c.drawCircle(side * 5, -11, 15, fill(HAIR));
            c.drawRoundRect(-10, -5, 10, 3, 4, 4, fill(SUN));
            c.restoreToCount(save);
        }
        c.drawRoundRect(-29, -34, 30, 15, 22, 22, fill(HAIR));
        c.drawCircle(24, 4, 8, fill(0xFFF39856));
        c.drawRoundRect(-26, -25, 24, 25, 18, 18, fill(0xFFF39A59));
        c.drawRoundRect(-26, -25, 20, 25, 18, 18, fill(SKIN));
        c.drawPath(fringe, fill(HAIR));
        line(c, 14, -19, 20, -25, 4, 0xFFFFD349);
        eye(c, -14, down, shut, wave);
        eye(c, 5, down, shut, wave);
        c.drawOval(-23, 7, -15, 11, fill(0xFFFA8957));
        c.drawOval(10, 7, 18, 11, paint);
        c.scale(1, .7f + .3f * Math.max(air, wave), 0, 10);
        c.drawPath(mouth, fill(0xFFA54442));
        line(c, -9, 12, 4, 12, 2.6f, 0xFFFFFBF3);
        c.drawOval(-6, 16, 4, 20, fill(0xFFFA8074));
    }

    private void eye(Canvas c, float x, float down, float shut, float wave) {
        int save = c.save();
        c.translate(x, .7f);
        float eyebrow = -10 - 1.7f * wave;
        c.drawArc(-5.5f, eyebrow, 5, eyebrow + 6, 206, 132, false, stroke(INK, 2.3f));
        if (shut > .8f) {
            c.drawArc(-5, -1, 5, 4, 196, 148, false, stroke(INK, 2.4f));
        } else {
            c.scale(1, 1 - shut);
            c.drawRoundRect(-6.6f, -5.8f, 6.6f, 6, 5, 5, fill(0xFFFFFBF3));
            c.translate(-1.8f + 1.7f * wave, 1.9f * down);
            c.drawOval(-3.3f, -3.7f, 3.3f, 3.9f, fill(INK));
        }
        c.restoreToCount(save);
    }

    private Paint fill(int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        return paint;
    }
    private Paint stroke(int color, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setColor(color);
        return paint;
    }
    private void line(Canvas c, float x, float y, float endX, float endY, float width, int color) {
        c.drawLine(x, y, endX, endY, stroke(color, width));
    }
}
