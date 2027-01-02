package id.nusmatika.core.karakter;

import static id.nusmatika.core.karakter.CharacterMotion.blink;
import static id.nusmatika.core.karakter.CharacterMotion.hold;
import static id.nusmatika.core.karakter.CharacterMotion.mix;
import static id.nusmatika.core.karakter.CharacterMotion.pulse;

/** Topi dilipat di depan kaki Rani. Tangan, kertas, dan tatapan memakai satu garis waktu. */
final class RaniPaperMotion {
    static final int LOOP = 11600;
    static final float FLOOR = 29f;
    final Corner left = new Corner(), right = new Corner();
    float rim, show, breath, shut, spark, gazeX, down;
    float hipY, torsoScale, bodyTilt, headTilt, bow, faceTurn;
    private float sinTilt, cosTilt;
    float baseY, topY, rimY, rimX;
    private float depth, height;

    // Pangkal lipatan biru menjadi poros saat kedua tangan mengangkat topi.
    private float projectY(float row, float above) {
        return baseY + (row - 28) * depth - above * height;
    }

    private float projectX(float x, float row) {
        return x * (1 + .004f * (row - 28) * (1 - show));
    }

    static final class Corner {
        float x, y, tipX, tipY, gripX, gripY;
        boolean turned;

        void fold(RaniPaperMotion p, float turn, float pinch, float hem) {
            // Jarak ujung ke garis lipat diagonal adalah 28 / akar dua.
            x = 14 * (1 + (float) Math.cos(Math.PI * turn));
            y = 28 - x;
            float above = (float) (14 * Math.sqrt(2) * Math.sin(Math.PI * turn));
            tipX = p.projectX(x, y);
            tipY = p.projectY(y, above);
            turned = tipY > mix(p.topY, p.baseY, tipX / 28);
            // Tangan yang tidak melipat menahan tepi kertas. Sisakan ruang untuk jari di tengah.
            gripX = mix(mix(p.projectX(24, 24), p.rimX - 6, hem), Math.max(6, tipX), pinch);
            gripY = mix(mix(p.projectY(24, 0), p.rimY, hem), tipY, pinch);
        }
    }

    void set(long elapsed, boolean reduced) {
        float t = reduced ? 6.7f : elapsed % LOOP / 1000f;
        float foldLeft = hold(t, .32f, 1.38f, 9.92f, 10.98f);
        float foldRight = hold(t, 2.02f, 3.08f, 9.92f, 10.98f);
        float hem = hold(t, 3.26f, 3.71f, 4.38f, 4.70f)
                + hold(t, 8.54f, 8.89f, 9.50f, 9.88f);
        float turn = hold(t, 3.73f, 4.35f, 8.90f, 9.49f);
        rim = 28 + 9 * (float) Math.cos(Math.PI * turn);

        // Ratakan lipatan terakhir sebelum mengangkat. Buka kembali hanya sesudah menyentuh lantai.
        show = hold(t, 4.76f, 5.74f, 7.54f, 8.50f);
        breath = (float) Math.sin(6 * Math.PI * t * 1000 / LOOP);
        double angle = Math.toRadians(mix(28, 86, show));
        depth = (float) Math.sin(angle);
        height = (float) Math.cos(angle);
        baseY = mix(FLOOR, -4 + breath, show);
        topY = projectY(0, 0);
        rimY = projectY(rim, 9 * (float) Math.sin(Math.PI * turn));
        rimX = projectX(28, rim);
        left.fold(this, foldLeft, 1 - hold(t, 1.49f, 2.01f, 9.50f, 9.91f), hem);
        right.fold(this, foldRight, hold(t, 1.51f, 1.98f, 3.12f, 3.65f)
                + hold(t, 9.50f, 9.91f, 10.98f, 11.52f), hem);

        // Wajah mendahului bahu saat meraih sudut, lalu mengikuti ujung kertas ke tengah.
        float reach = hold(t, 1.70f, 2.23f, 2.51f, 3.30f) - hold(t, .04f, .54f, .82f, 1.55f);
        faceTurn = hold(t, 1.50f, 2.02f, 2.34f, 3.03f) - hold(t, 0, .34f, .63f, 1.30f);
        float press = pulse(t, 1.01f, .70f) + pulse(t, 2.69f, .72f) + pulse(t, 4.03f, .76f);
        float bend = 1 - hold(t, 4.56f, 5.59f, 7.65f, 8.61f);
        down = 1 - hold(t, 5.26f, 5.76f, 7.30f, 7.82f);
        bow = .65f * bend + .35f * down + .17f * press;
        hipY = 5 * bend + breath;
        torsoScale = 1 - .22f * bend - .055f * press;
        bodyTilt = 7.5f * reach + 2.5f * show;
        headTilt = bodyTilt + 6 * faceTurn - (1 - down) * (9 + 3 * pulse(t, 5.60f, .88f));
        double tilt = Math.toRadians(bodyTilt);
        sinTilt = (float) Math.sin(tilt);
        cosTilt = (float) Math.cos(tilt);

        float followLeft = 1 - hold(t, 1.30f, 1.80f, 11.00f, 11.54f);
        float followRight = hold(t, 1.53f, 1.95f, 3.12f, 3.52f);
        gazeX = down * (.054f * (right.tipX * followRight - left.tipX * followLeft) + .5f * reach);
        shut = blink(t, 1.56f) + blink(t, 3.52f) + blink(t, 5.39f)
                + blink(t, 7.57f) + blink(t, 9.70f);
        spark = pulse(t, 5.61f, .83f);
    }

    // Putar pangkal lengan bersama baju, tanpa mengubah posisi jari di kertas.
    float shoulderX(int side) {
        return side * 14 * cosTilt + 31 * torsoScale * sinTilt;
    }

    float shoulderY(int side) {
        return hipY + side * 14 * sinTilt - 31 * torsoScale * cosTilt;
    }
}
