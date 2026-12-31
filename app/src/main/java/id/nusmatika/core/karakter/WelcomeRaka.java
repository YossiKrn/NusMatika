package id.nusmatika.core.karakter;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.path;
import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.shape;

/** Raka's side leap in the opening illustration. */
final class WelcomeRaka {
    private WelcomeRaka() {}

    private static final int SKIN = 0xFFC68455, HAIR = 0xFF533225, INK = 0xFF432A26;
    private static final int TEE = 0xFFFFAA00, RIB = 0xFFE99005, DENIM = 0xFF238CCB;
    private static final int CUFF = 0xFF4FAADB, SHOE = 0xFFFA5968, SOLE = 0xFFDB4659;
    private static final float TORSO_ANGLE = -40f;

    // Model-sheet contours projected into head or shoe space at authoring time.
    private static final Path FACE = path(
            "M -23 -3 C -23 -21 -15 -28 0 -28 C 16 -28 23 -20 23 -3 "
            + "C 23 15 15 26 0 26 C -15 26 -23 15 -23 -3 Z");
    private static final Path EAR = path(
            "M 20.88 2.09 C 22.28 -0.23 25.6 -0.42 27.55 1.68 C 29.62 3.86 29.48 7.79 27.94 10.15 "
            + "C 26.52 12.37 23.73 13.64 21.56 12.47 C 19.27 11.26 19.18 5.16 20.88 2.09 Z");
    private static final Path CURLS = path(
            "M -28.37 -7.6 C -31.82 -7.31 -34.57 -9.88 -34.23 -13.44 "
            + "C -34.13 -15.81 -32.92 -17.91 -30.89 -19.44 C -33.05 -20.41 -33.97 -22.76 -33.26 -25.57 "
            + "C -32.01 -30.48 -26.81 -34.39 -20.74 -34.14 C -21.97 -37.23 -20.32 -40.26 -17.02 -41.44 "
            + "Q -18.03 -39.77 -17.88 -37.37 C -16.01 -40.96 -12.66 -43.61 -8.34 -43.47 "
            + "C -4.75 -43.55 -1.63 -41.84 0.94 -40 C 2.56 -43.91 6.47 -46.28 10.45 -46 "
            + "C 13.64 -45.96 16.27 -43.39 17.48 -40.13 C 21.21 -41.2 25.13 -39.74 27.37 -36.77 "
            + "C 29.23 -34.39 29.51 -31.39 27.95 -28.9 C 31.16 -28.9 33.68 -25.44 33.81 -21.87 "
            + "Q 32.63 -23.12 30.53 -23.71 C 34.33 -18.16 31.84 -13.5 26.96 -10.78 "
            + "C 27.85 -6.11 26.44 -1.88 24.35 0.59 Q 22.58 0.68 20.75 2.76 Q 21.14 -3.67 21.14 -10.96 "
            + "Q 18.45 -12.36 17.29 -16.48 C 14.01 -12.95 8.84 -12.86 5.77 -16.19 "
            + "Q 4.84 -17.17 4.25 -18.52 C 0.48 -14.54 -7.32 -14.61 -11.23 -20.29 "
            + "C -11.35 -16.54 -14.28 -13.57 -17.81 -12.71 Q -18.78 -9.56 -21.99 -7.57 L -21.18 2.73 "
            + "Q -22.64 0.63 -26.01 0.49 Q -28.41 -2.74 -28.37 -7.6 Z");
    private static final Path CURL_SWEEP = path(
            "M -29 -17 C -26 -29 -15 -23 -6 -33 Q -8 -27 -13 -25 "
            + "C -7 -24 2 -27 8 -34 C 3 -20 -17 -25 -23 -18 Q -24 -20 -23 -21 Q -27 -20 -29 -17 Z");
    private static final Path BROW = path(
            "M 6.29 -10.23 C 8.96 -11.72 13.25 -11.51 16.26 -9.19 Q 17.48 -8.24 16.78 -7.46 "
            + "Q 16.16 -6.81 15.13 -7.51 C 12.54 -9.3 9.56 -9.6 7.07 -8.95 "
            + "C 5.85 -8.58 5.4 -9.68 6.29 -10.23 Z");
    private static final Path SMILE = path(
            "M -9.77 12.23 C -6.95 13.42 -3.34 14.31 0.14 14.28 C 3.5 14.22 6.32 13.31 9 12.01 "
            + "C 10.15 11.42 11.03 12.39 10.62 13.53 C 8.95 17.99 4.92 20.73 0.05 20.81 "
            + "C -4.71 20.87 -8.81 18.35 -10.7 14.22 Q -11.66 11.84 -9.77 12.23 Z");
    private static final Path TEETH = path(
            "M -8.43 13.25 Q 0.11 16.72 8.45 12.95 Q 7.25 14.91 4.79 15.61 Q -0.74 17.35 -5.91 15.27 "
            + "Q -7.72 14.55 -8.43 13.25 Z");
    private static final Path TONGUE = path(
            "M -1.7 20.43 C 0.03 18.32 3.28 17.6 6.51 18.46 Q 2.87 21.42 -1.7 20.43 Z");
    private static final Path SHOE_BASE = path(
            "M 172.9 102.43 C 168.99 102.03 164.59 100.97 162.85 99.37 Q 161.28 98.03 162.04 96.09 "
            + "C 163 93.93 164.32 93.25 164.33 90.81 C 164.37 88.69 162.65 86.33 161.86 84.19 "
            + "C 160.93 81.71 162.22 80.24 164.32 79.11 C 165.86 78.07 166.38 75.99 167.81 74.07 "
            + "C 169.6 71.54 171.81 70.22 174.38 69.85 Q 177.69 69.23 178.47 71.21 "
            + "Q 179.19 73.16 179.19 76.04 L 179.19 96.48 Q 179.19 100.82 178.16 102.03 "
            + "Q 177.48 102.88 174.91 102.64 Z");
    private static final Path SHOE_UPPER = path(
            "M 172.9 102.43 C 168.99 102.03 164.59 100.97 162.85 99.37 Q 161.28 98.03 162.04 96.09 "
            + "C 163 93.93 164.32 93.25 164.33 90.81 C 164.37 88.69 162.65 86.33 161.86 84.19 "
            + "C 160.93 81.71 162.22 80.24 164.32 79.11 C 165.86 78.07 166.38 75.99 167.81 74.07 "
            + "C 169.6 71.54 171.81 70.22 174.38 69.85 C 176.3 75.91 176.62 91.87 174.25 102.51 Z");
    private static final Path SHOE_RIM = path(
            "M 167.92 101.5 Q 164.19 100.59 162.85 99.37 Q 161.28 98.03 162.04 96.09 "
            + "C 163 93.93 164.32 93.25 164.33 90.81 C 164.37 88.69 162.65 86.33 161.86 84.19 "
            + "C 160.93 81.71 162.22 80.24 164.32 79.11 Q 164.91 78.72 165.48 77.98 "
            + "C 164.55 80.78 164.66 83.07 166.09 85.6 C 167.43 87.85 168.28 89.28 168.21 91.2 "
            + "C 168.1 93.73 166.31 95.27 166.14 97.43 Q 165.86 99.66 167.92 101.5 Z");

    // Hip-local coordinates. Both edges taper evenly toward the ankle.
    private static final Path STRAIGHT_LEG = path(
            "M -10 0 Q -10 -11 3 -10.5 L 57 -7.5 L 57 7.5 L 3 10.5 Q -10 11 -10 0 Z");
    private static final Path FAR_CUFF = path(
            "M 50 -8 Q 54 -9 59 -8 Q 60 0 59 8 Q 54 9 50 8 Q 49 0 50 -8 Z");
    private static final Path HEEL = path(
            "M 82 120 Q 74 112 70 119 C 67 123 67 130 62 135 "
            + "C 56 142 60 148 66 148 Q 72 148 76 139 L 85 127 Z");
    private static final Path HEEL_SOLE = path(
            "M 60 143 Q 64 147 69 141 L 81 121 L 85 127 L 76 141 Q 73 149 65 148 Q 60 147 60 143 Z");
    private static final Path SHIN = path(
            "M 81 115 C 96 116 106 121 118 121 L 120 139 C 106 142 91 140 75 134 Q 75 125 81 115 Z");
    private static final Path NEAR_CUFF = path(
            "M 74 133 Q 75 123 79 116 Q 80 114 82 115 L 90 117 "
            + "Q 85 126 84 137 Q 84 138 82 138 L 75 136 Q 73 136 74 133 Z");
    private static final Path BENT_LEG = path(
            "M 74 101 Q 75 84 93 86 C 101 94 117 108 125 121 "
            + "C 133 134 122 146 109 138 C 96 130 76 117 74 101 Z");
    // Front of the shirt, centred on the collar between the two shoulders.
    private static final Path SHIRT = path(
            "M -21 7 C -21 -3 -13 -5 0 -5 C 13 -5 21 -3 21 7 Q 22 17 20 25 "
            + "C 18 32 11 34 0 34 C -11 34 -18 32 -20 25 Q -22 17 -21 7 Z");
    private static final Path COLLAR = path(
            "M -11 -2 C -11 12 11 12 11 -2 Q 0 4 -11 -2 Z");
    private static final Path HEM = path(
            "M -20 25 C -17 32 17 32 20 25 C 18 32 11 34 0 34 C -11 34 -18 32 -20 25 Z");
    private static final Path RAISED_ARM = path(
            "M 72 59 Q 84 44 89 30 C 84 22 89 15 95 15 C 103 14 107 21 105 27 "
            + "C 112 29 107 36 100 36 Q 96 53 85 65 Z");
    private static final Path FAR_SLEEVE = path(
            "M 66 68 Q 73 55 77 46 Q 79 43 82 45 Q 90 48 94 54 Q 96 57 93 62 "
            + "Q 89 71 82 78 Z");
    private static final Path FAR_SLEEVE_EDGE = path(
            "M 94 54 Q 96 57 93 62 Q 89 71 82 78 L 79 72 Q 90 64 94 54 Z");
    private static final Path REACHING_ARM = path(
            "M 49 91 Q 34 100 24 103 C 20 96 13 98 14 103 C 4 105 7 118 16 119 "
            + "Q 23 121 29 114 Q 43 111 56 104 Z");
    private static final Path SLEEVE = path(
            "M 56 83 Q 48 87 40 93 Q 37 95 39 99 Q 45 102 47 110 Q 48 113 52 112 "
            + "Q 61 109 67 103 Z");
    private static final Path SLEEVE_EDGE = path(
            "M 47 110 Q 55 107 63 98 L 67 103 Q 61 109 52 112 Q 48 113 47 110 Z");

    static void drawLeap(Canvas c, Paint p, float gesture, float follow, float expression) {
        c.save();
        c.translate(-92, -84);
        c.save();
        c.translate(94, 94);
        c.rotate(3 - 2 * follow);
        shape(c, p, STRAIGHT_LEG, DENIM);
        shape(c, p, FAR_CUFF, CUFF);
        c.translate(58, 0);
        c.scale(.84f, .84f);
        c.rotate(-6);
        c.translate(-163, -91);
        shape(c, p, SHOE_BASE, SOLE);
        shape(c, p, SHOE_UPPER, SHOE);
        shape(c, p, SHOE_RIM, 0xFFE94D60);
        c.restore();

        // The returning shin passes behind the knee, leaving the heel visible.
        shape(c, p, HEEL, SHOE);
        shape(c, p, HEEL_SOLE, SOLE);
        shape(c, p, SHIN, DENIM);
        shape(c, p, NEAR_CUFF, CUFF);
        // Only the fold directly behind the thigh receives its shadow.
        c.save();
        c.clipPath(SHIN);
        c.translate(-3, 3);
        shape(c, p, BENT_LEG, 0xFF1977B6);
        c.restore();
        shape(c, p, BENT_LEG, DENIM);
        c.save();
        c.rotate(2 * gesture, 80, 66);
        shape(c, p, RAISED_ARM, SKIN);
        shape(c, p, FAR_SLEEVE, TEE);
        shape(c, p, FAR_SLEEVE_EDGE, RIB);
        c.restore();
        c.save();
        c.rotate(2.5f * gesture, 50, 92);
        shape(c, p, REACHING_ARM, SKIN);
        shape(c, p, SLEEVE, TEE);
        shape(c, p, SLEEVE_EDGE, RIB);
        c.restore();

        c.translate(65, 79);
        c.rotate(TORSO_ANGLE);
        shape(c, p, SHIRT, TEE);
        shape(c, p, HEM, RIB);
        shape(c, p, COLLAR, RIB);
        c.rotate(follow * 2);
        c.translate(0, -21);
        c.scale(1.08f, 1.02f);
        head(c, p, expression);
        c.restore();
    }

    private static void head(Canvas c,Paint p,float expression) {
        shape(c,p,EAR,SKIN);
        c.save(); c.scale(-1,1); shape(c,p,EAR,SKIN); c.restore();
        shape(c,p,FACE,SKIN); shape(c,p,CURLS,HAIR); shape(c,p,CURL_SWEEP,0xFF664030);
        for(int sign=-1;sign<=1;sign+=2) {
            c.save(); c.scale(sign,1); shape(c,p,BROW,INK); c.restore();
            float x=sign*9.5f;
            WelcomeCharacterArtwork.fill(p,INK); p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2.6f); c.drawArc(x-6.2f,-2.4f,x+6.2f,6.1f,205,130,false,p);
        }
        c.save(); c.scale(1.14f,1.25f*(.7f+.3f*expression),0,13);
        shape(c,p,SMILE,0xFF813A33); shape(c,p,TONGUE,0xFFEA7867);
        shape(c,p,TEETH,0xFFFFF7EA); c.restore();
    }
}
