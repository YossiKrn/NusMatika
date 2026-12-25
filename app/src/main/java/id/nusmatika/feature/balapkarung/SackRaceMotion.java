package id.nusmatika.feature.balapkarung;

import static id.nusmatika.core.karakter.CharacterMotion.*;

/** Each takeoff, landing and reaction is posed independently of race distance. */
final class SackRaceMotion {
    private static final float[] RATE = {1.16f, 1.34f, 1.08f, 1.22f};
    private static final float[] HEIGHT = {14, 19, 12.5f, 16};
    private static final float[] CONTACT = {.74f, .68f, .72f, .78f};
    private static final float[] TIP = {5, 9, 4, 3};
    private static final float[] PHASE = {.03f, .29f, .12f, .48f};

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

    static void race(int actor, float seconds, float finish, float afterRace,
                     float idleTime, boolean reduced, Pose p) {
        p.reset();
        p.progress=clamp(seconds/finish,0,1);
        if (reduced) return;
        float remaining = finish - seconds;
        if (remaining > 0) {
            // Whole strides end on the finish line. Both axes share a phase:
            // the sack is momentarily planted, then advances during the hop.
            int steps=Math.max(1,Math.round(finish*RATE[actor]));
            double cycle=(double)seconds*steps/finish;
            double angle=2*Math.PI*(cycle-Math.floor(cycle));
            float air=(float)(.5-.5*Math.cos(angle));
            p.progress=(float)((cycle-Math.sin(angle)/(2*Math.PI))/steps);
            p.lift=HEIGHT[actor]*air;
            float weight=ease(seconds/.35f)*ease(remaining/.35f);
            p.stretch=(.021f*air-.019f*(1-air))*weight;
            p.lean=-2.4f*air;
            p.head=-.26f*p.lean;
            p.gaze=weight;
            p.smile=.25f*air;
            // Scanning the clock between idle time and race time caused
            // repeated blinks at takeoff after the player waited at the start.
            p.blink=weight*blink((seconds+actor*.77f)%3.8f,1.52f);
            return;
        }

        float age = -remaining + afterRace;
        float compress = pulse(age, 0, .36f);
        float lift = actor == 0 ? pulse(age, .36f, .77f)
                : actor == 1 ? pulse(age, .35f, .68f) + .7f * pulse(age, 1.03f, .60f) : 0;
        float relief = hold(age, .08f, .41f, 1.76f, 2.52f);
        float nod = pulse(age, .52f, .64f) + (actor == 3 ? .55f * pulse(age, 1.21f, .58f) : 0);
        p.lift = lift * (actor == 1 ? 11 : 8);
        p.stretch = .048f * lift - .072f * compress;
        p.lean = 6 * compress - TIP[actor] * lift - (actor == 2 ? 4 : 2) * relief;
        p.head = -p.lean * .6f + (actor == 3 ? -9 : 8) * nod;
        p.headY = 4 * compress - 2.5f * lift + 2 * nod;
        p.gaze = -1.7f * relief;
        p.blink = Math.max(blink(age, .23f), blink(age, 1.87f));
        p.brow = 1.9f * relief;
        p.smile = relief;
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
        p.lean = TIP[actor] * (.43f * gather - .73f * air + .57f * absorb) * weight;
        p.head = (-p.lean * .72f + TIP[actor] * .34f * recovery * weight);
        p.headY = (3.6f * absorb - 2.3f * air + 1.6f * gather) * weight;
        p.brow = (1.35f * air - .68f * gather) * weight;
        p.smile = (.45f * air + .21f * recovery) * weight;
    }
}
