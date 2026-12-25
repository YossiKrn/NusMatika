package id.nusmatika.core.karakter;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.path;
import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.shape;

/** The standing Raka model in the welcome illustration's authored side leap. */
final class WelcomeRaka {
    private WelcomeRaka() {}

    private static final int SKIN = 0xFFC68455, HAIR = 0xFF49291F, INK = 0xFF432A26;
    private static final int TEE = 0xFFFFAA00, RIB = 0xFFE99005, DENIM = 0xFF238CCB;
    private static final int CUFF = 0xFF4FAADB, SHOE = 0xFFFA5968, SOLE = 0xFFDB4659;

    // Model-sheet contours projected into head or shoe space at authoring time.
    private static final Path FACE = path(
            "M -21.17 -16.22 C -20.74 -23.37 -15.98 -27.02 -9.22 -27.75 Q 0 -29.06 9.22 -27.75 "
            + "C 15.98 -27.02 20.74 -23.37 21.17 -16.22 C 22.18 -10.08 21.89 -0.45 21.31 5.83 "
            + "C 21 11.96 20.02 16.49 17.4 20.01 C 14.16 24.12 7.5 26.59 0 26.59 "
            + "C -7.5 26.59 -14.16 24.12 -17.4 20.01 C -20.02 16.49 -21 11.96 -21.31 5.83 "
            + "C -21.89 -0.45 -22.18 -10.08 -21.17 -16.22 Z");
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

    private static final Path HEM = path("M 76 103 Q 84 99 89 91 Q 88 96 82 102 Q 78 106 72 107 Z");
    static void shirtTrim(Canvas c,Paint p) { shape(c,p,HEM,RIB); }

    static void shoe(Canvas c,Paint p) {
        shape(c,p,SHOE_BASE,SOLE);
        shape(c,p,SHOE_UPPER,SHOE);
        shape(c,p,SHOE_RIM,0xFFE94D60);
    }

    static void head(Canvas c,Paint p,float expression) {
        shape(c,p,EAR,SKIN);
        c.save(); c.scale(-1,1); shape(c,p,EAR,SKIN); c.restore();
        shape(c,p,FACE,SKIN); shape(c,p,CURLS,HAIR);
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
