package id.nusmatika.feature.balapkarung;

/** Lompatan balap karung: caranya berbeda, tetapi waktu sampainya selalu tepat. */
public final class SackRaceMotionTest {
    private static final int FRAMES = 2000;
    private static int assertions;

    public static void main(String[] args) {
        SackRaceMotion.Pose p = new SackRaceMotion.Pose();
        float[] highest = new float[4];
        for (int style = 0; style < 4; style++) for (float finish : new float[]{1.875f, 2, 2.5f, 3.75f, 7.5f}) {
            float before = 0, lift = 0;
            for (int i = 0; i <= FRAMES; i++) {
                SackRaceMotion.race(style, finish * i / FRAMES, finish, false, p);
                float moved = p.progress - before;
                check(moved >= -1e-5f && moved < .02f && p.progress <= 1 + 1e-5f, "moves forward without skipping");
                check(moved < .003f || p.lift > 0 || lift > 0, "the sack only advances in the air");
                check(p.lift >= 0 && p.lift < 41 && Math.abs(p.lift - lift) < 2, "smooth height inside its lane");
                before = p.progress;
                lift = p.lift;
                highest[style] = Math.max(highest[style], lift);
            }
            check(before > .999f && lift < .1f, "lands on the finish line exactly on time");
            for (float after = 0; after < 4; after += .02f) {
                SackRaceMotion.race(style, finish + after, finish, false, p);
                check(p.progress == 1, "stays at the finish line");
            }
            SackRaceMotion.race(style, -.4f, finish, false, p);
            check(p.progress == 0, "waits behind the starting line");
            SackRaceMotion.race(style, finish / 2, finish, true, p);
            check(p.lift == 0 && Math.abs(p.progress - .5f) < 1e-4f, "reduced motion slides without hopping");
        }
        everyRace(p);
        check(highest[SackRaceMotion.STRONG] > highest[SackRaceMotion.MIXED]
                && highest[SackRaceMotion.MIXED] > highest[SackRaceMotion.QUICK]
                && highest[SackRaceMotion.QUICK] > highest[SackRaceMotion.TIRED], "every style has its own height");
        SackRaceMotion.waiting(1, 2, 60, false, p);
        check(p.lift == 0 && p.progress == 0, "waits on the ground");
        SackRaceMotion.waiting(1, 2, .23f, false, p);
        check(p.lift > 5, "the picked racer hops");
        System.out.println("PASS: sack race motion, " + assertions + " assertions");
    }
    /** Di semua ronde tidak ada yang sampai hanya dengan satu dua lompatan. */
    private static void everyRace(SackRaceMotion.Pose p) {
        TebakJuaraSession race = new TebakJuaraSession();
        for (int round = 0; round < 7; round++) {
            if (round == 3) race = TebakJuaraSession.watch();
            if (round == 4) race = TebakJuaraSession.typed();
            float faster = Math.max(1, race.longestSeconds() / SackRaceMotion.RACE_SECONDS);
            for (int racer = 0; racer < 4; racer++) {
                float finish = race.seconds(racer) / faster, landed = 0;
                int style = race.rank(racer) - 1, hops = 0;
                boolean up = false;
                for (int i = 0; i <= FRAMES; i++) {
                    SackRaceMotion.race(style, finish * i / FRAMES, finish, false, p);
                    if (up && (p.lift <= 0 || i == FRAMES)) {
                        hops++;
                        check(p.progress - landed <= .21f, "one hop covers at most a fifth of the track");
                        landed = p.progress;
                    }
                    up = p.lift > 0;
                }
                check(hops >= 5 && hops == SackRaceMotion.jumps(style, finish), "every racer needs several hops");
                check(finish / hops > .26f, "hops stay slow enough to follow");
            }
            if (round != 3) TebakJuaraTest.win(race);
        }
    }
    private static void check(boolean value, String message) { assertions++; if (!value) throw new AssertionError(message); }
}
