package id.nusmatika.core.karakter;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.*;

/** Nara in the opening illustration, holding the rolled rim of her sack. */
final class WelcomeNara {
    private WelcomeNara() {}
    private static final int SKIN=0xFFFB9347, TEE=0xFF008A84;
    private static final int HAIR=0xFF45241E, INK=0xFF48251F;
    private static final Path BACK = path(
            "M169 18 C202 18 231 27.5 249.5 48.3 C262.9 63.4 269 83.4 268.6 105 C268.3 122.1 266.2 136.2 "
            + "272.8 152.9 C276.4 162 280.9 170.3 280.6 179.3 C280.2 194.9 270.5 207.1 255.9 212 C241.4 216.9 "
            + "226.4 211.7 216.2 201 C203 193 183.1 191.9 166.3 193.1 C150.1 194.2 135.9 197.1 125.6 203.3 "
            + "C115.9 214.4 100.6 218.6 86.3 213.3 C67 206.2 54.1 191.4 54.3 175.1 C54.5 161.4 60.9 149 64.5 "
            + "136.1 C67.9 124.1 65.3 110.1 66 98.6 C67.4 75.5 75.6 56.9 90.3 43.5 C109.1 26.3 138.5 18 169 "
            + "18Z ");
    private static final Path EAR = path(
            "M-5 -12 C-1.5 -18.1 7.4 -19.4 13 -15.1 C19.5 -10.2 19 -1.6 15.7 5.8 C12.7 12.7 7.1 17.4 1.8 "
            + "16.1 C-4.2 14.6 -7.6 7.1 -8.3 .3 C-8.7 -4.9 -7.5 -9.1 -5 -12Z ");
    private static final Path FACE = path(
            "M100.1 133.7 C99.2 113.3 106.4 94.7 120.6 81.6 C134.9 68.4 153.6 62 174 62 C205.5 62 228.9 "
            + "78.6 237.4 102.3 C242.3 116 242.8 135.3 240.3 150.6 C237.9 165.4 232.2 178.6 222.9 188.7 "
            + "C209.9 202.8 191.8 210.1 175.6 210.5 C158.2 210.9 139.5 203.3 125.5 191.9 C111.9 180.8 103.7 "
            + "165.4 101.1 149.7 C100.3 144.5 100.3 139.2 100.1 133.7Z ");
    private static final Path FRINGE = path(
            "M77.8 102.5 C76.7 74.1 94.8 48.9 122.2 36.7 C148.7 24.9 182.7 25.5 208.7 34.1 C233 42.1 250.2 "
            + "62.7 251.8 86.8 C252.8 103.6 249.4 117.8 245.5 127.1 C244.2 130.2 242 132.9 239.2 134.1 C239.6 "
            + "122.8 236.5 112.5 232.2 102.5 C227.4 91.1 217.4 84.3 206 80.3 C194 97 169 105 143 108 "
            + "C132 110 121 110 112 109 C112 122 109.2 131.3 104.2 137.1 C102.2 139.4 99.6 "
            + "141.3 96.7 142 C96.4 135.6 93.6 130.7 89.5 126.5 C82.7 119.5 78.1 111.1 77.8 102.5Z ");
    private static final Path HAIR_SWEEP = path(
            "M 86 98 Q 95 45 158 39 Q 126 45 111 68 Q 131 54 148 56 Q 107 69 86 98 Z");
    private static final Path BROW = path("M -13 2 Q -2 -7 12 0");
    private static final Path SMILE = path("M 153 173 Q 175 181 199 166 C 202 179 192 195 177 195 Q 159 195 153 173 Z");
    private static final Path TEETH = path("M 155 174 Q 177 180 196 169 Q 193 177 183 180 Q 169 184 155 174 Z");
    private static final Path TONGUE = path("M 169 192 Q 180 183 192 184 Q 187 195 177 194 Z");

    private static final Path SHIRT = path(
            "M -22 11 Q -24 -1 -19 -11 C -15 -17 -8 -17 1 -17 Q 15 -18 20 -11 Q 24 -4 22 12 Z");
    private static final Path NECK = path(
            "M -5 -24 L 7 -24 L 7 -15 C 7 -9 -5 -9 -5 -15 Z");
    // Mirrored around the torso, with the elbows behind the fabric and fingers over it.
    private static final Path ELBOW = path(
            "M 19 -10 C 31 -8 38 0 33 9 Q 31 13 24 14 L 23 5 L 19 -3 Z");
    private static final Path SLEEVE = path(
            "M 11 -16 Q 20 -16 28 -8 Q 29 -6 27 -4 Q 22 -1 21 4 C 13 4 16 -10 11 -16 Z");
    private static final Path HAND = path(
            "M 19 7 C 16 1 21 -1 25 2 Q 29 2 32 6 C 36 12 32 18 26 18 "
            + "C 20 18 16 14 19 7 Z");
    private static final Path GRIP = path(
            "M 18.6 7 Q 22 6 25 7 Q 26 8 24.5 8.5 Q 21 8 18.3 9 Z");
    private static final Path SACK = path(
            "M -27 7 Q -25 13 -29 25 C -34 42 -31 53 -17 57 C -7 60 13 60 22 55 "
            + "C 33 49 32 36 29 25 Q 26 14 27 7 Z");
    private static final Path SIDE_FOLD = path(
            "M 15 11 C 17 20 13 22 13 29 Q 17 22 19 29 C 25 45 15 54 -1 54 "
            + "Q -23 55 -30 45 C -27 55 -19 59 1 59 C 24 59 36 54 29 25 Q 26 14 27 7 Z");
    private static final Path LIGHT_FOLD = path(
            "M -17 11 Q -13 17 -18 28 C -21 37 -19 46 -12 49 Q -17 42 -12 32 Q -9 22 -12 13 Z");
    private static final Path RIM_SHADOW = path(
            "M -27 10 Q 0 15 27 10 L 27 15 Q 0 22 -27 15 Z");
    private static final Path RIM = path(
            "M -22 2 Q 0 6 22 2 Q 26 7 25 13 Q 0 19 -25 13 Q -26 7 -22 2 Z");

    static void drawSack(Canvas c, Paint p, float breath, float follow, float gaze,
                         float blink, float expression) {
        c.save();
        c.translate(0, -2.5f * follow);
        shape(c, p, SHIRT, TEE);
        for (int side = -1; side <= 1; side += 2) {
            c.save();
            c.scale(side, 1);
            shape(c, p, ELBOW, SKIN);
            shape(c, p, SLEEVE, 0xFF00827C);
            c.restore();
        }
        fill(p, 0xFF00716C);
        c.drawOval(-8, -17, 10, -9, p);
        shape(c, p, NECK, SKIN);
        c.save();
        c.translate(2, -39 + breath);
        c.rotate(-6 + follow * 5, 0, 7);
        head(c, p, gaze, blink, expression);
        c.restore();

        shape(c, p, SACK, 0xFFE6B25B);
        shape(c, p, SIDE_FOLD, 0xFFC68A3D);
        shape(c, p, LIGHT_FOLD, 0xFFF5CB78);
        shape(c, p, RIM_SHADOW, 0xFFCF9245);
        shape(c, p, RIM, 0xFFF1C26A);
        for (int side = -1; side <= 1; side += 2) {
            c.save();
            c.scale(side, 1);
            shape(c, p, HAND, SKIN);
            shape(c, p, GRIP, 0xFFE57C35);
            c.restore();
        }
        c.restore();
    }

    private static void head(Canvas c, Paint p, float gaze, float blink, float expression) {
        c.scale(.31f, .315f);
        c.translate(-166, -142);
        shape(c, p, BACK, HAIR);
        c.save(); c.translate(101, 154.8f); c.scale(-1, 1); shape(c, p, EAR, SKIN); c.restore();
        c.save(); c.translate(236.5f, 154.8f); shape(c, p, EAR, SKIN); c.restore();
        shape(c, p, FACE, SKIN);
        shape(c, p, FRINGE, HAIR);
        shape(c, p, HAIR_SWEEP, 0xFF573027);
        eye(c, p, 148, 146, gaze, blink);
        eye(c, p, 201, 143, gaze, blink);
        c.scale(1, .42f + .58f * expression, 179, 173);
        shape(c, p, SMILE, 0xFFA52F25);
        shape(c, p, TONGUE, 0xFFF67F62);
        shape(c, p, TEETH, 0xFFFFF9ED);
    }

    private static void eye(Canvas c, Paint p, float x, float y, float gaze, float blink) {
        c.save();
        c.translate(x, y);
        c.save();
        c.translate(0, -26);
        fill(p, INK);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(7);
        c.drawPath(BROW, p);
        c.restore();

        c.save();
        c.scale(1, 1 - .93f * blink);
        int alpha = Math.round(255 * Math.min(1, (1 - blink) / .26f));
        fill(p, 0xFFFFFDFC);
        p.setAlpha(alpha);
        c.drawOval(-20, -20, 20, 20, p);
        c.translate(gaze * 2.6f - 1, 1);
        fill(p, INK);
        p.setAlpha(alpha);
        c.drawOval(-9, -11, 9, 11, p);
        c.restore();
        if (blink > .65f) {
            fill(p, INK);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(4);
            p.setAlpha(Math.round(255 * (blink - .65f) / .35f));
            c.drawArc(-15, -4, 15, 4, 10, 160, false, p);
        }
        c.restore();
    }
}
