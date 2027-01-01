package id.nusmatika.core.karakter;

import static id.nusmatika.core.karakter.CharacterMotion.blink;
import static id.nusmatika.core.karakter.CharacterMotion.hold;
import static id.nusmatika.core.karakter.CharacterMotion.mix;
import static id.nusmatika.core.karakter.CharacterMotion.pulse;

/** Kertas 56 × 37 dengan dua lipatan diagonal dan satu lipatan mendatar. */
final class RaniPaperMotion {
    static final int LOOP = 8400;
    final Corner left = new Corner(), right = new Corner();
    float rim, show, lean, breath, shut, spark;

    static final class Corner {
        float x, y, gripX, gripY;

        // Putar ujung kertas 180° terhadap garis lipat. Sumbu kedua sisi dicerminkan saat digambar.
        void fold(float turn, float pinch, float hem, float rim) {
            x = 14 * (1 + (float) Math.cos(Math.PI * turn));
            y = 28 - x;
            // Jari mengikuti sudut kertas, lalu bergeser keluar untuk meratakan lipatan.
            gripX = mix(26 - 4 * hem, Math.max(6.3f, x), pinch);
            gripY = mix(mix(22, rim - 1, hem), y + 2 - y / 7, pinch);
        }
    }

    void set(long elapsed, boolean reduced) {
        float t = reduced ? 5.5f : elapsed % LOOP / 1000f;
        float foldLeft = hold(t, .24f, 1.38f, 6.76f, 7.75f);
        float foldRight = hold(t, 1.94f, 3.08f, 6.76f, 7.75f);
        float hem = hold(t, 3.51f, 3.82f, 4.42f, 4.72f)
                + hold(t, 5.82f, 6.04f, 6.41f, 6.66f);
        rim = 28 + 9 * (float) Math.cos(Math.PI * hold(t, 3.83f, 4.39f, 6.04f, 6.41f));
        left.fold(foldLeft, 1 - hold(t, 1.38f, 1.90f, 6.41f, 6.76f), hem, rim);
        right.fold(foldRight, hold(t, 1.51f, 1.94f, 3.08f, 3.56f)
                + hold(t, 6.41f, 6.76f, 7.75f, 8.31f), hem, rim);
        show = hold(t, 4.46f, 5.04f, 5.84f, 6.35f);
        lean = hold(t, .02f, .57f, 1.25f, 1.87f) - hold(t, 1.78f, 2.30f, 2.98f, 3.57f);
        breath = (float) Math.sin(4 * Math.PI * t / 8.4);
        shut = blink(t, 1.59f) + blink(t, 3.66f) + blink(t, 6.05f);
        spark = pulse(t, 4.86f, .56f);
    }
}
