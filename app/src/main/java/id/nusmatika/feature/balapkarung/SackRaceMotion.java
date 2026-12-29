package id.nusmatika.feature.balapkarung;

import static id.nusmatika.core.karakter.CharacterMotion.*;

/** Lompatan balap karung: jongkok, terbang, lalu mendarat. Karung diam selama menyentuh tanah. */
final class SackRaceMotion {
    /** Lama balapan bagi pemain paling lambat, cukup untuk beberapa lompatan sang juara. */
    static final float RACE_SECONDS = 7.5f;
    /** Cara melompat menurut urutan juara. */
    static final int STRONG = 0, QUICK = 1, MIXED = 2, TIRED = 3;
    /** Tiap cara mengulang polanya sampai garis akhir: lama, jauh, tinggi, dan bagian waktu di tanah. */
    private static final float[][] TIME = {{.38f}, {.29f}, {.36f, .36f, .5f}, {.52f, .52f, .9f}};
    private static final float[][] FAR = {{1}, {1}, {1, 1, 1.6f}, {1, 1, .8f}};
    private static final float[][] LIFT = {{21}, {10}, {9, 9, 18}, {8, 8, 6}};
    private static final float[][] GROUND = {{.28f}, {.25f}, {.3f, .3f, .34f}, {.42f, .42f, .64f}};
    private static final float[] TIP = {7, 4, 6, 5};

    private static final float[] HEIGHT = {14, 19, 12.5f, 16};
    private static final float[] CONTACT = {.74f, .68f, .72f, .78f};
    private static final float[] PREVIEW_TIP = {5, 9, 4, 3};

    static final class Pose {
        float lift, stretch, lean, head, headY, gaze, blink, brow, smile, progress;

        void reset() {
            lift = stretch = lean = head = headY = gaze = blink = brow = smile = progress = 0;
        }
    }

    private SackRaceMotion() {}

    static void preview(int actor, float phase, boolean reduced, Pose p) {
        p.reset();
        if (!reduced) hop(actor, phase, .65f, p);
    }

    /** Menunggu di garis awal; pemain yang baru dipilih melonjak dua kali di tempat. */
    static void waiting(int actor, float idle, float sincePick, boolean reduced, Pose p) {
        p.reset();
        if (reduced) return;
        p.stretch = .012f * (float) Math.sin(idle * 2.3f + actor * 1.7f);
        p.blink = blink((idle + actor * .77f) % 3.8f, 1.52f);
        float up = pulse(sincePick, .06f, .34f) + .6f * pulse(sincePick, .42f, .3f);
        float down = pulse(sincePick, 0, .1f) + pulse(sincePick, .36f, .1f) + .7f * pulse(sincePick, .7f, .16f);
        p.lift = 15 * up;
        p.stretch += .05f * up - .07f * down;
        p.smile = hold(sincePick, 0, .15f, 1.2f, 1.6f);
        p.brow = 1.6f * p.smile;
    }

    /** {@code seconds} negatif berarti masih bersiap, dan lebih dari {@code finish} berarti sudah sampai. */
    static void race(int style, float seconds, float finish, boolean reduced, Pose p) {
        p.reset();
        p.progress = clamp(seconds / finish, 0, 1);
        if (reduced) return;
        if (seconds < 0) ready(seconds, p);
        else if (seconds < finish) jump(style, seconds, finish, p);
        else arrived(style, seconds - finish, p);
    }

    private static void ready(float seconds, Pose p) {
        float up = pulse(seconds, -.62f, .32f);
        p.lift = 5 * up;
        p.stretch = .03f * up - .05f * pulse(seconds, -.3f, .3f);
        p.gaze = ease((seconds + .7f) / .3f);
        p.brow = p.gaze;
    }

    /** Jumlah lompatan yang paling pas dengan lama balapan. */
    static int jumps(int style, float finish) {
        int count = 0;
        float total = 0;
        while (count == 0 || total + TIME[style][count % TIME[style].length] / 2 < finish) {
            total += TIME[style][count % TIME[style].length];
            count++;
        }
        return count;
    }

    private static void jump(int style, float seconds, float finish, Pose p) {
        float[] time = TIME[style], far = FAR[style];
        int count = jumps(style, finish), now = 0;
        float allTime = 0, allFar = 0;
        for (int i = 0; i < count; i++) {
            allTime += time[i % time.length];
            allFar += far[i % far.length];
        }
        float left = seconds * allTime / finish, done = 0;
        while (now < count - 1 && left >= time[now % time.length]) {
            left -= time[now % time.length];
            done += far[now % far.length];
            now++;
        }
        int kind = now % time.length;
        float t = clamp(left / time[kind], 0, 1), ground = GROUND[style][kind], tip = TIP[style];
        p.gaze = 1;
        p.brow = 1;
        if (t < ground) {
            float u = t / ground;
            float land = now == 0 ? 0 : 1 - ease(u / .5f);
            float gather = pulse(u, now == 0 ? 0 : .3f, now == 0 ? 1 : .7f);
            float deep = Math.min(1, LIFT[style][kind] / 25);
            p.progress = done / allFar;
            p.stretch = -(.05f + .07f * deep) * gather - .06f * land * (1 - land) * 4;
            p.lean = mix(now == 0 ? 0 : -tip, tip, ease(u));
            p.headY = 4 * gather;
            if (style == TIRED && kind == 2) {
                // Oleng sebentar sebelum melompat lagi.
                p.lean += 9 * (float) Math.sin(u * 3 * Math.PI) * (1 - u);
                p.blink = hold(u, .1f, .25f, .6f, .75f);
                p.brow = -1;
            }
        } else {
            float air = (t - ground) / (1 - ground), arc = 4 * air * (1 - air);
            p.progress = (done + far[kind] * mix(air, ease(air), .3f)) / allFar;
            p.lift = LIFT[style][kind] * arc;
            p.stretch = .05f * arc;
            p.lean = mix(tip, now == count - 1 ? 0 : -tip, air);
            p.headY = -2 * arc;
            p.smile = style == TIRED ? 0 : .8f * arc;
        }
        p.head = -.45f * p.lean;
    }

    private static void arrived(int style, float age, Pose p) {
        p.progress = 1;
        float land = pulse(age, 0, .3f);
        p.stretch = -.08f * land;
        p.headY = 4 * land;
        p.blink = blink((age + style) % 3.4f, 1.9f);
        if (style == STRONG) {
            // Juara terus melonjak kegirangan.
            float beat = age < .4f ? 0 : (age - .4f) % 1.1f, up = pulse(beat, .1f, .5f);
            p.lift = 13 * up;
            p.stretch += .05f * up - .06f * (pulse(beat, 0, .14f) + pulse(beat, .58f, .16f));
            p.smile = ease(age / .4f);
            p.brow = 1.9f * p.smile;
        } else if (style == TIRED) {
            float rest = ease((age - .2f) / .4f);
            p.lean = 5 * rest;
            p.headY += (3 + 1.2f * (float) Math.sin(age * 5)) * rest;
            p.brow = -rest;
        } else {
            p.lift = 8 * pulse(age, .36f, .6f);
            p.smile = hold(age, .1f, .4f, 1.8f, 2.5f);
        }
    }

    private static void hop(int actor, float cycle, float weight, Pose p) {
        float t = cycle - (float) Math.floor(cycle);
        float takeoff = .21f;
        float landing = CONTACT[actor];
        float gather = pulse(t, 0, takeoff);
        float airtime = clamp((t - takeoff) / (landing - takeoff), 0, 1);
        float wave = (float)Math.sin(Math.PI * airtime);
        float air = wave * wave;
        float absorb = pulse(t, landing, .97f - landing);
        float recovery = pulse(t, .86f, .14f);
        float taller = .92f + .08f * (float) Math.cos(cycle * Math.PI);
        p.lift = HEIGHT[actor] * taller * air * weight;
        p.stretch = (.038f * air - .04f * gather - .045f * absorb + .012f * recovery) * weight;
        p.lean = PREVIEW_TIP[actor] * (.43f * gather - .73f * air + .57f * absorb) * weight;
        p.head = (-p.lean * .72f + PREVIEW_TIP[actor] * .34f * recovery * weight);
        p.headY = (3.6f * absorb - 2.3f * air + 1.6f * gather) * weight;
        p.brow = (1.35f * air - .68f * gather) * weight;
        p.smile = (.45f * air + .21f * recovery) * weight;
    }
}
