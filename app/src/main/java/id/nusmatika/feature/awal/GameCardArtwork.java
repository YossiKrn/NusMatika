package id.nusmatika.feature.awal;

import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.WelcomeIcons;
import id.nusmatika.feature.balapkarung.SackRacerArtwork;
import id.nusmatika.feature.engklek.EngklekUi;
import id.nusmatika.feature.petakumpet.PetakUmpetArtwork;
import id.nusmatika.feature.petakumpet.PetakUmpetCatalog;

import static id.nusmatika.core.karakter.CharacterMotion.*;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;

/** Gambar kartu pemilih permainan, dengan gerakan pembuka singkat yang berakhir pada gambar diam. */
final class GameCardArtwork {
    /** Detik; setelah ini semua kartu sudah diam. */
    static final float DURATION = 2f;
    private static final float CARD_LEFT = 16, CARD_RIGHT = 344;

    /** Tiap biji melompat tiga kali dan berhenti pada lubang terakhir. */
    private static final int[][] SEED_HOLES = {{14, 8, 7, 1}, {15, 9, 10, 4}, {1, 0, 6, 12}, {22, 21, 20, 19}};
    private static final int JUMPS = 4;
    /** Lama lari dalam detik, jarak tiap lompatan, dan jeda mulai tiap pelari. */
    private static final float RUN = 1.9f, STRIDE = 50;
    private static final float[] LATE = {.06f, .15f, 0, .1f};
    private static final int TRACK = 0xFFF5D7B0;
    /** Semak: x dan ukuran. Kerikil: x, jarak di bawah garis, dan panjang. */
    private static final float[][] BUSHES = {{20, 17}, {118, 23}, {214, 15}, {300, 21}};
    private static final float[][] PEBBLES = {{10, 7, 9}, {66, 11, 5}, {121, 7, 12}, {178, 11, 8},
            {236, 7, 6}, {289, 11, 11}, {345, 8, 7}};
    /** Kolom dan baris petak, lalu urutan petak yang dilompati gacuk. */
    private static final int[][] CELLS = {{1, 0}, {0, 1}, {1, 1}, {2, 1}, {3, 1}, {1, 2}};
    private static final int[] HOP_CELLS = {4, 3, 0, 1, 5, 2};
    /** Jalur kaca pembesar: detik, x, y. */
    private static final float[][] LENS = {{0, -20, -24}, {.35f, -20, -24}, {.72f, -24, -58},
            {.86f, -24, -58}, {1.2f, 24, -20}, {1.36f, 24, -20}, {1.75f, 31, -48}};

    private final DakonArtwork art;
    private final PetakUmpetArtwork solids;
    private final WelcomeIcons icons;

    GameCardArtwork(Context context, Typeface font, DakonArtwork art) {
        this.art = art;
        solids = new PetakUmpetArtwork(context, font);
        icons = new WelcomeIcons(art);
    }

    void draw(Canvas canvas, int game, float top, float time) {
        if (game == 0) dakon(canvas, top, time);
        else if (game == 1) racers(canvas, top, time);
        else if (game == 2) marbles(canvas, top, time);
        else if (game == 3) hiddenShapes(canvas, top, time);
        else engklek(canvas, top, time);
    }

    private void dakon(Canvas canvas, float top, float time) {
        art.round(canvas, 36, top + 32, 188, 98, 15, 0xFFC68A34);
        art.round(canvas, 36, top + 28, 188, 98, 15, 0xFFFBD18A);
        for (int hole = 0; hole < 24; hole++) {
            float x = holeX(hole), y = holeY(hole, top);
            art.circle(canvas, x, y, 8.5f, 0xFFC68A34);
            art.circle(canvas, x, y + 1.3f, 6.8f, 0xFFFFF0D3);
        }
        for (int seed = 0; seed < SEED_HOLES.length; seed++) {
            int[] holes = SEED_HOLES[seed];
            float hops = Math.max(0, (time - seed * .1f) / .48f);
            int step = Math.min(holes.length - 2, (int) hops);
            float move = ease((hops - step) / .78f), air = arc(move);
            float x = mix(holeX(holes[step]), holeX(holes[step + 1]), move);
            float y = mix(holeY(holes[step], top), holeY(holes[step + 1], top), move);
            art.seed(canvas, x, y + 1.1f - 13 * air, seed < 2 ? 0 : 1, 4.4f * (1 + .25f * air));
        }
    }
    private static float holeX(int hole) { return 55 + (hole % 6) * 30f; }
    private static float holeY(int hole, float top) { return top + 44 + (hole / 6) * 21f; }

    /** Pelari melompat ke kanan dan kamera mengikuti, sehingga tanah dan semak yang bergeser ke kiri. */
    private void racers(Canvas canvas, float top, float time) {
        float ground = top + 124, camera = JUMPS * STRIDE * travel(time / RUN);
        float moving = ease(time / .25f) * ease((RUN - time) / .3f);
        canvas.save();
        canvas.clipRect(CARD_LEFT, top, CARD_RIGHT, top + 140);
        if (moving > 0) {
            int bush = blend(TRACK, 0xFFEBC48D, moving), pebble = blend(TRACK, 0xFFDDB079, moving);
            for (float[] shape : BUSHES) {
                float x = scroll(shape[0], camera * .45f), size = shape[1];
                art.circle(canvas, x - size * .8f, ground, size * .7f, bush);
                art.circle(canvas, x, ground, size, bush);
                art.circle(canvas, x + size * .9f, ground, size * .6f, bush);
            }
            // Bagian bawah semak ditutup warna kartu agar tampak tumbuh dari garis tanah.
            art.round(canvas, CARD_LEFT, ground, CARD_RIGHT - CARD_LEFT, 16, 0, TRACK);
            for (float[] stone : PEBBLES) {
                float x = scroll(stone[0], camera);
                art.stroke(pebble, 3f);
                canvas.drawLine(x, ground + stone[1], x + stone[2], ground + stone[1], art.paint);
            }
        }
        art.stroke(0xFFE4BB85, 3f);
        canvas.drawLine(mix(40, CARD_LEFT, moving), ground, mix(292, CARD_RIGHT, moving), ground, art.paint);
        for (int racer = 0; racer < 4; racer++) {
            float jumps = clamp((time - LATE[racer]) / .43f, 0, JUMPS);
            int step = Math.min(JUMPS - 1, (int) jumps);
            // Hanya sebagian kecil selisihnya dipakai agar barisan tetap rapi dan tidak berhimpitan.
            float run = STRIDE * (step + ease((jumps - step - .2f) / .54f));
            SackRacerArtwork.draw(canvas, racer, 70 + racer * 60f + .3f * (run - camera), top + 121,
                    .65f, jumps, jumps == 0 || jumps == JUMPS);
        }
        canvas.restore();
    }
    /** Laju rata dengan awal dan akhir yang halus, dari 0 sampai 1. */
    private static float travel(float value) {
        float t = clamp(value, 0, 1), ramp = .18f, speed = 1 / (1 - ramp);
        if (t < ramp) return speed * t * t / (2 * ramp);
        if (t > 1 - ramp) return 1 - speed * (1 - t) * (1 - t) / (2 * ramp);
        return speed * (t - ramp / 2);
    }
    private static float scroll(float x, float camera) {
        float span = CARD_RIGHT - CARD_LEFT + 60, shifted = (x - camera) % span;
        return CARD_LEFT - 30 + (shifted < 0 ? shifted + span : shifted);
    }
    private static int blend(int from, int to, float amount) {
        return Color.rgb(Math.round(mix(Color.red(from), Color.red(to), amount)),
                Math.round(mix(Color.green(from), Color.green(to), amount)),
                Math.round(mix(Color.blue(from), Color.blue(to), amount)));
    }

    private void marbles(Canvas canvas, float top, float time) {
        float degrees = mix(mix(mix(0, 130, ease(time / .6f)), 30, ease((time - .65f) / .5f)),
                60, ease((time - 1.2f) / .45f));
        canvas.save();
        canvas.translate(170, top + 74);
        canvas.scale(1.85f, 1.85f);
        icons.marbleAngle(canvas, degrees);
        canvas.restore();
    }

    /** Kaca pembesar mencari; bangun muncul saat dilewati. */
    private void hiddenShapes(Canvas canvas, float top, float time) {
        canvas.save();
        canvas.translate(150, top + 129);
        canvas.scale(1.4f, 1.4f);
        solid(canvas, -40, 0, 47, 25, PetakUmpetCatalog.Kind.BALOK, time - .15f);
        solid(canvas, -40, -25, 25, 47, PetakUmpetCatalog.Kind.BALOK, time - .5f);
        solid(canvas, 10, 0, 25, 25, PetakUmpetCatalog.Kind.KUBUS, time - 1);
        int leg = 1;
        while (leg < LENS.length - 1 && time > LENS[leg][0]) leg++;
        float[] from = LENS[leg - 1], to = LENS[leg];
        float move = ease((time - from[0]) / (to[0] - from[0]));
        float x = mix(from[1], to[1], move), y = mix(from[2], to[2], move);
        art.stroke(0xFF777777, 3);
        canvas.drawCircle(x, y, 13, art.paint);
        canvas.drawLine(x + 9, y + 10, x + 19, y + 20, art.paint);
        canvas.restore();
    }
    private void solid(Canvas canvas, float x, float bottom, float width, float height,
                       PetakUmpetCatalog.Kind kind, float time) {
        float shown = ease(time / .4f);
        if (shown <= 0) return;
        canvas.save();
        if (shown < 1) canvas.clipRect(x - 2, bottom - height - 12, x + width + 12, bottom + 1);
        solids.solid(canvas, x, bottom - height + (1 - shown) * (height + 9), width, height, 10, kind, false);
        canvas.restore();
    }

    /** Gacuk melompat melewati semua petak; petak yang diinjak sedikit mengecil. */
    private void engklek(Canvas canvas, float top, float time) {
        float hops = Math.max(0, (time - .1f) / .3f);
        int step = Math.min(HOP_CELLS.length - 2, (int) hops);
        for (int index = 0; index < CELLS.length; index++) {
            float press = 0;
            for (int hop = 1; hop < HOP_CELLS.length; hop++)
                if (HOP_CELLS[hop] == index) press = 2.6f * pulse(hops, hop - .3f, .8f);
            float x = 58 + CELLS[index][0] * 37f, y = top + 22 + CELLS[index][1] * 37f;
            art.round(canvas, x + press, y + press, 33 - 2 * press, 33 - 2 * press, 5, EngklekUi.FACE_COLORS[index]);
        }
        float move = ease((hops - step) / .8f);
        int[] from = CELLS[HOP_CELLS[step]], to = CELLS[HOP_CELLS[step + 1]];
        art.circle(canvas, 76 + 37 * mix(from[0], to[0], move),
                top + 39 + 37 * mix(from[1], to[1], move) - 15 * arc(move), 8, 0xFFE86435);
    }

    private static float arc(float move) { return 4 * move * (1 - move); }
}
