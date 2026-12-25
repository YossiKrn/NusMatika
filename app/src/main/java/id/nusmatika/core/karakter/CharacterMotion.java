package id.nusmatika.core.karakter;

/** Motion curves shared by the map and lesson artwork. */
public final class CharacterMotion {
    public enum Cue { IDLE, CORRECT, RETRY, COMPLETE }

    static final class TariPose {
        float x, y, lean, stretch;
        float shoulder, elbow, otherArm, legs;
        float head, headY, lookX, lookY, brow, blink, smile;

        void reset() {
            x = y = lean = stretch = shoulder = elbow = otherArm = legs = 0;
            head = headY = lookX = lookY = brow = blink = 0;
            smile = .55f;
        }
    }

    private CharacterMotion() {}

    private static final float[] TARI_BLINK_SECONDS = {1.2f, 3.89f, 8.35f, 10.7f, 14.85f, 17.55f, 21.8f, 24.66f};

    static void mapTari(float seconds, boolean reduced, TariPose p) {
        p.reset();
        if (reduced) {
            p.smile = 1;
            return;
        }
        float time = Math.max(0, seconds);
        float t = time % 26;
        p.stretch = .009f * sine(time * 1.9f + 3);
        p.y = 1.4f * sine(time * 1.5f + 3);
        float listen = hold(t, 1.9f, 2.7f, 4.58f, 5.63f);
        float point = hold(t, 5.75f, 6.31f, 8.58f, 9.53f);
        float accent = pulse(t, 6.21f, .45f) + .5f * pulse(t, 7.71f, .6f);
        float step = wiggle(t, 10.96f, 14.85f, 1);
        float wave = hold(t, 16.2f, 16.88f, 19.17f, 20.2f);
        float flick = wiggle(t, 16.87f, 19.16f, 2);
        float agree = pulse(t, 22.3f, .83f) + .52f * pulse(t, 23.18f, .61f);
        p.x = 2.3f * listen + 3.5f * point + 3 * step;
        p.y += 3 * listen - 4 * accent - 4.5f * Math.abs(step);
        p.lean = 6 * listen + 5 * point + 5 * step - 4 * wave;
        p.shoulder = 13 * listen - 16 * point - 9 * accent - 34 * wave + 4 * step;
        p.elbow = 22 * listen - 8 * point - 18 * wave + 21 * flick;
        p.otherArm = -18 * point - 10 * step + 9 * wave;
        p.legs = 11.5f * step + 3.5f * point - 4 * listen;
        p.head = 9 * listen - 8 * point - 5 * step + 10 * agree;
        p.headY = 1.8f * listen + 2 * agree;
        p.lookX = 3.5f * hold(t, 5.57f, 6.1f, 8.58f, 9.45f) - 2.5f * listen;
        p.lookY = 1.6f * listen - 1.9f * point;
        p.brow = 2.2f * listen + 1.5f * point + 1.6f * wave;
        p.smile = .44f + .54f * Math.max(wave, Math.max(agree, point));
        for (float center : TARI_BLINK_SECONDS) p.blink = Math.max(p.blink, blink(t, center));
    }

    public static float hold(float time, float start, float up, float down, float end) {
        return ease((time - start) / (up - start)) * ease((end - time) / (end - down));
    }

    public static float pulse(float time, float start, float duration) {
        return hold(time, start, start + duration * .45f, start + duration * .45f, start + duration);
    }

    static float wiggle(float time, float start, float end, int turns) {
        float t = (time - start) / (end - start);
        return sine(t * (float) (2 * Math.PI) * turns) * ease(t * 5) * ease((1 - t) * 5);
    }

    public static float ease(float value) {
        float t = clamp(value, 0, 1);
        return t * t * t * (t * (t * 6 - 15) + 10);
    }

    public static float blink(float time, float center) {
        return hold(time, center - .09f, center, center + .025f, center + .135f);
    }

    static float sine(float radians) { return (float) Math.sin(radians); }
    public static float mix(float a, float b, float amount) { return a + (b - a) * amount; }
    public static float clamp(float value, float low, float high) { return Math.max(low, Math.min(high, value)); }
}
