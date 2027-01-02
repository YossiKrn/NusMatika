package id.nusmatika.core.karakter;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import static id.nusmatika.core.karakter.CharacterMotion.blink;
import static id.nusmatika.core.karakter.CharacterMotion.hold;
import static id.nusmatika.core.karakter.CharacterMotion.pulse;
import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.path;
import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.shape;

/** Rani menghadap jalur saat melompat, dan menghadap pemain saat menunjukkan origami. */
public final class RaniArtwork {
    public static final float HEIGHT = 160f;
    private static final int HAIR = 0xFF502D24, HAIR_DARK = 0xFF40221D, INK = 0xFF472620;
    private static final int SKIN = 0xFFFFB36F, SHADE = 0xFFF39751, SUN = 0xFFFFC438;
    private static final int TEE = 0xFF0BB59E, TRIM = 0xFF008E83, PANTS = 0xFF7658CD;
    private static final int SHOE = 0xFFFF5E70, SOLE = 0xFFD83E59;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path leg = new Path();

    // Belahan poni dan pipi tidak simetris karena wajah menghadap ke arah jalur misi.
    private static final Path HAIR_BACK = path("M-27 5 C-35 -16 -25 -37 -4 -39 "
            + "C18 -42 33 -29 32 -7 C32 6 27 16 17 20 Q-15 22 -27 5Z");
    private static final Path BUN = path("M-10 3 C-17 -2 -15 -12 -10 -14 "
            + "C-9 -21 1 -23 6 -19 C14 -21 19 -11 15 -6 C18 2 7 9 0 6 Q-7 8 -10 3Z");
    private static final Path TIE = path("M-4 -6 Q4 -4 7 4 Q8 8 4 8 Q0 1 -6 -2 Q-8 -5 -4 -6Z");
    private static final Path BUN_LIGHT = path("M-8 -14 Q-6 -21 4 -17 Q-3 -17 -8 -10Z");
    private static final Path LOCK = path("M-23 -18 C-19 -27 -14 -31 -3 -31 "
            + "C1 -31 -4 -25 -8 -24 Q-6 -26 -6 -27 Q-16 -26 -23 -18Z");
    private static final Path NOSE = path("M-2 5 Q-6 8 -1 8");
    private static final Path FACE = path("M-26 -6 C-25 -21 -13 -27 1 -26 "
            + "C17 -25 23 -14 23 -1 C23 15 12 26 -2 26 C-17 26 -28 14 -26 -6Z");
    private static final Path CHEEK = path("M16 -16 C25 -9 25 7 17 16 Q11 24 1 25.8 "
            + "C14 20 20 4 16 -16Z");
    private static final Path FRINGE = path("M-28 -2 C-32 -17 -26 -34 -6 -37 "
            + "C15 -40 32 -27 29 -4 Q28 4 21 7 C20 -1 16 -3 13 -7 Q9 -12 8 -19 "
            + "C3 -12 -6 -10 -14 -12 Q-10 -14 -9 -17 Q-16 -11 -24 -11 Q-25 -5 -28 -2Z");
    // Tampak depan untuk pose duduk. Sumbu wajah dan belahan poni berada di x = 0.
    private static final Path FRONT_HAIR = path("M0 -39 C-22 -39 -32 -24 -30 -5 "
            + "Q-29 10 -17 18 Q0 25 17 18 Q29 10 30 -5 C32 -24 22 -39 0 -39Z");
    private static final Path FRONT_FACE = path("M0 -26 C-16 -26 -25 -16 -25 -2 "
            + "C-25 14 -14 26 0 26 C14 26 25 14 25 -2 C25 -16 16 -26 0 -26Z");
    private static final Path FRONT_FRINGE = path("M0 -37.5 C-23 -37.5 -34 -18 -25 3 "
            + "Q-22 0 -21 -9 Q-16 -10 -11 -15 Q-11 -13 -14 -11 "
            + "Q-5 -12 0 -20 Q5 -13 15 -11 Q12 -13 11 -16 "
            + "Q16 -11 21 -9 Q22 0 25 3 C34 -18 23 -37.5 0 -37.5Z");
    private static final Path BROW = path("M-5 1 C-3 -2 1 -2.7 5 -.5 Q6 .3 5 1 "
            + "Q.5 -.5 -4 2 Q-5 2 -5 1Z");
    private static final Path SMILE = path("M-9 0 Q.5 3 9 -1 C10 -1.5 11 -.5 10 1.5 "
            + "C6 12 -6 12 -10 2 Q-11 -.5 -9 0Z");
    private static final Path TEETH = path("M-8 .4 Q.5 3 8 -.6 C6 3 0 4 -5 2.7 Q-7 2 -8 .4Z");
    private static final Path TONGUE = path("M-3 8 Q0 4 6 5.7 Q2 10 -3 8Z");

    void seatedHead(Canvas c, RaniPaperMotion pose) {
        float turn = pose.faceTurn, bow = pose.bow;
        for (int side = -1; side <= 1; side += 2) {
            c.save();
            c.scale(side, 1);
            c.translate(25 - 3 * side * turn, -24.5f);
            bun(c, 26 - 4 * turn + side * 7 * pose.breath);
            c.translate(1 + 2 * side * turn, 0);
            shape(c, paint, TIE, SUN);
            c.restore();
        }
        shape(c, paint, FRONT_HAIR, HAIR_DARK);
        for (int side = -1; side <= 1; side += 2) {
            c.save();
            c.scale(side, 1);
            c.translate(24.5f - side * turn, 5 - 2 * bow);
            c.drawOval(-5, -6, 5, 6, fill(SKIN));
            c.drawOval(-2, -2.5f, 2, 2.5f, fill(SHADE));
            c.restore();
        }

        // Bayangan di bawah dagu melebar ke sisi yang menjauh saat Rani menoleh.
        c.save();
        c.translate(1.2f * turn, 0);
        shape(c, paint, FRONT_FACE, SHADE);
        c.translate(.8f * turn, -1.35f);
        c.scale(.97f, 1);
        shape(c, paint, FRONT_FACE, SKIN);
        c.restore();
        c.save();
        c.translate(1.8f * turn, 1.5f * bow);
        shape(c, paint, FRONT_FRINGE, HAIR);
        hairDetails(c, -2);
        c.restore();

        float down = 1.27f * pose.down, cheer = .8f * (1 - pose.down);
        c.translate(4.5f * turn, 1.4f * down + 3.7f * bow);
        c.scale(1 - .055f * Math.abs(turn), 1 - .1f * bow);
        for (int side = -1; side <= 1; side += 2) {
            float size = .97f - .09f * Math.max(0, side * turn);
            eye(c, side * 8.8f, 0, size, down, pose.shut, cheer, pose.gazeX);
            float cheek = side * (16 - 1.5f * bow) - 1.5f * turn;
            c.drawOval(cheek - 3.5f, 7, cheek + 3.5f, 10, fill(0xFFFA915E));
        }
        c.translate(1.2f * turn, 0);
        c.drawArc(-1.9f, 4.5f, 1.9f, 7.7f, 20, 140, false, stroke(0xFFE98947, 1.1f));
        c.translate(-turn, 10);
        smile(c, cheer, bow);
    }

    private void bun(Canvas c, float angle) {
        c.save();
        c.rotate(angle);
        shape(c, paint, BUN, HAIR_DARK);
        c.translate(.4f, -1.6f);
        shape(c, paint, BUN, HAIR);
        shape(c, paint, BUN_LIGHT, 0xFF6B4030);
        c.restore();
    }

    private void hairDetails(Canvas c, float clipY) {
        shape(c, paint, LOCK, 0xFF613729);
        line(c, 16, -14 + clipY, 22, -20 + clipY, 3.2f, SUN);
        line(c, 20, -11 + clipY, 24, -15 + clipY, 2.5f, 0xFFFFDD76);
    }

    private void mapHead(Canvas c, float down, float shut, float cheer, float bounce, float sway) {
        for (int side = -1; side <= 1; side += 2) {
            int save = c.save();
            c.scale(side, 1);
            c.translate(25, side < 0 ? -26 : -23);
            bun(c, 26 + bounce + side * 7 * sway);
            if (side > 0) c.translate(2, -1);
            shape(c, paint, TIE, SUN);
            c.restoreToCount(save);
        }
        shape(c, paint, HAIR_BACK, HAIR_DARK);
        c.drawOval(-30, -1, -22, 10, fill(SHADE));
        shape(c, paint, FACE, SKIN);
        shape(c, paint, CHEEK, SHADE);
        c.drawOval(17, -.5f, 29, 12, fill(SKIN));
        c.drawOval(21, 3, 26, 8, fill(SHADE));
        shape(c, paint, FRINGE, HAIR);
        hairDetails(c, 0);

        float gazeX = -1.7f + 1.3f * cheer;
        c.translate(-4 + 1.4f * cheer, 1.4f * down);
        eye(c, -9.4f, 0, .93f, down, shut, cheer, gazeX);
        eye(c, 8, .7f, 1, down, shut, cheer, gazeX);
        c.drawOval(-19, 7, -13, 10, fill(0xFFFA915E));
        c.drawOval(12, 7, 20, 10, paint);
        c.drawPath(NOSE, stroke(0xFFE98947, 1.1f));
        c.translate(-1, 10);
        smile(c, cheer, 0);
    }

    private void smile(Canvas c, float cheer, float bow) {
        c.rotate(4);
        c.scale(.87f + .15f * cheer - .15f * bow, .82f + .5f * cheer - .46f * bow);
        shape(c, paint, SMILE, 0xFF8F332A);
        shape(c, paint, TONGUE, 0xFFF27669);
        shape(c, paint, TEETH, 0xFFFFFBF3);
    }

    private void eye(Canvas c, float x, float y, float size, float down, float shut, float cheer, float gazeX) {
        int save = c.save();
        c.translate(x, y);
        c.scale(size, size);
        c.translate(0, -9 - 1.5f * cheer);
        shape(c, paint, BROW, INK);
        c.translate(0, 9 + 1.5f * cheer);
        if (shut > .78f) {
            c.drawArc(-5, -.8f, 5, 5, 192, 156, false, stroke(INK, 2.1f));
        } else {
            c.scale(1, 1 - shut);
            c.drawOval(-6.8f, -6.3f, 6.8f, 7.8f, fill(0xFFFFFEFA));
            c.translate(gazeX, .4f + 2 * down);
            c.drawOval(-3.45f, -4, 3.45f, 4.3f, fill(INK));
            c.drawCircle(-1, -1.8f, .95f, fill(0xFFFFFFFF));
        }
        c.restoreToCount(save);
    }

    private static final Path TEE_BODY = path("M-18 2 Q-22 0 -20 -9 C-17 -23 -24 -35 -11 -41 "
            + "Q1 -47 13 -40 C23 -35 15 -21 21 -7 Q25 2 19 4 Q-2 9 -18 2Z");
    private static final Path HEM = path("M-20 -4 Q-3 3 22 -3 Q24 3 19 5 "
            + "Q-1 10 -18 3 Q-21 2 -20 -4Z");
    private static final Path COLLAR = path("M-14 -40 Q-4 -45 7 -41 C8 -31 -14 -29 -14 -40Z");
    private static final Path SLEEVE = path("M-5 -5 C1 -12 11 -9 17 -7 Q21 -6 20 -3 "
            + "L19 6 Q18 10 14 10 C7 10 -5 9 -7 4 Q-9 -1 -5 -5Z");
    private static final Path HAND = path("M-3 -6 C4 -6 8 -4 13 -5 Q15 -10 18 -9 "
            + "Q20 -8 19 -6 C24 -8 30 -5 29 -2 Q31 1 29 3 C29 8 20 9 15 5 "
            + "Q8 7 -3 6 Q-8 1 -3 -6Z");

    private void arm(Canvas c, int side, float upper, float lower) {
        int save = c.save();
        c.translate(side * 13, -32);
        c.scale(side, 1);
        c.rotate(upper);
        c.save();
        c.translate(15, 1);
        c.rotate(lower - upper);
        shape(c, paint, HAND, side < 0 ? 0xFFFFAA63 : SKIN);
        c.restore();
        shape(c, paint, SLEEVE, side < 0 ? TRIM : TEE);
        line(c, 16, -5, 15, 7, 2.5f, side < 0 ? 0xFF30C9B1 : 0xFF6ADCC2);
        c.restoreToCount(save);
    }

    void shirt(Canvas c, float emblemX) {
        shape(c, paint, TEE_BODY, TEE);
        shape(c, paint, HEM, TRIM);
        shape(c, paint, COLLAR, 0xFF7DE3C9);
        c.drawOval(-12, -45, 5, -36, fill(SHADE));
        c.drawCircle(emblemX, -17, 7.7f, fill(0xFFFFE999));
        c.drawCircle(emblemX, -17, 4.9f, fill(SUN));
    }

    private static final Path RAISED_LEG = path("M-2 -2 C-4 9 -6 26 5 28 "
            + "C13 29 20 22 27 20 L24 6 Q21 6 16 9 Q18 1 14 -5Z");
    private static final Path SNEAKER = path("M-15 4 Q-18 0 -12 -3 Q-6 -5 -5 -8 "
            + "Q-3 -9 0 -6 Q4 -3 7 -6 Q11 -5 9 4 Q2 8 -15 4Z");
    private static final Path OUTSOLE = path("M-16 2 C-8 4 2 3 9 2 Q10 7 6 7 "
            + "L-11 7 Q-16 7 -16 2Z");
    private static final Path CUFF = path("M-7 -12 Q0 -10 7 -12 L7 -3 Q1 -2 -7 -3Z");

    void shoe(Canvas c, float x, float y, float angle) {
        int save = c.save();
        c.translate(x, y);
        c.rotate(angle);
        shape(c, paint, CUFF, 0xFFAA91E9);
        shape(c, paint, SNEAKER, SHOE);
        shape(c, paint, OUTSOLE, SOLE);
        line(c, -6, -4, -4, -2, 1.8f, 0xFFFFEDD5);
        line(c, -9, -2, -7, 0, 1.8f, 0xFFFFEDD5);
        c.restoreToCount(save);
    }

    private void legs(Canvas c, float air, float bend, float sway) {
        int save = c.save();
        c.rotate(-16 * air + 5 * sway + 7 * bend, 8, 3);
        shape(c, paint, RAISED_LEG, 0xFF5C43AD);
        shoe(c, 32, 12, -105);
        c.restoreToCount(save);

        // Lutut bergerak ke depan saat menekuk. Telapak tetap menempel di petak.
        float knee = -11 - 8 * bend - 4 * air;
        float ankle = 42 - 9 * bend - 5 * air;
        float mid = ankle * .51f;
        leg.rewind();
        leg.moveTo(-17, -5);
        leg.cubicTo(-16, 7, knee - 10, mid - 6, knee - 9, mid + 2);
        leg.quadTo(knee - 8, mid + 7, -13, ankle - 7);
        leg.quadTo(-6, ankle - 5, 1, ankle - 7);
        leg.quadTo(knee + 8, mid, knee + 10, mid - 3);
        leg.cubicTo(1, 8, 11, 13, 17, 5);
        leg.lineTo(15, -5);
        leg.close();
        c.drawPath(leg, fill(PANTS));
        shoe(c, -6, ankle, 15 * air);
    }

    public RaniArtwork() {
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    /** Peta dan papan mengatur lintasan kaki. Nilai air adalah tinggi relatif lompatan (0–1). */
    public void draw(Canvas c, float t, float air) {
        float bend = pulse(t, 1.03f, .42f) + pulse(t, 1.89f, .32f)
                + pulse(t, 3.77f, .42f) + pulse(t, 4.66f, .32f);
        float wave = hold(t, 5.42f, 6.02f, 7.32f, 7.97f);
        float flick = wave * (float) Math.sin((t - 6) * Math.PI * 3);
        float sway = (float) Math.sin(t * Math.PI * 2 / 2.2);
        float down = hold(t, .6f, 1f, 1.9f, 2.21f) + hold(t, 3.28f, 3.72f, 4.69f, 5.24f);
        float shut = blink(t, .47f) + blink(t, 2.97f) + blink(t, 5.33f) + blink(t, 8.11f);

        int save = c.save();
        c.translate(6, -49 + 9 * bend);
        legs(c, air, bend, sway);
        c.rotate(-5 + 2.5f * sway + 6 * air - 3 * wave - 6 * bend);
        c.scale(1, 1 + .012f * sway - .03f * bend);
        arm(c, -1, 19 - 31 * air + 6 * sway, -10 - 17 * air + 4 * sway + 12 * bend);
        shirt(c, -4);
        arm(c, 1, 36 + 6 * sway - 42 * air - 36 * wave, 20 - 44 * air - 96 * wave + 18 * flick);
        c.translate(-3, -64 + 2 * bend);
        c.rotate(6 + 3 * sway + 5 * wave - 9 * down);
        mapHead(c, down, shut, Math.max(air, wave), 14 * bend - 17 * air, sway);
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
