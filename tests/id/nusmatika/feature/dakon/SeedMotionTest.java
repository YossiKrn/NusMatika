package id.nusmatika.feature.dakon;

/** Gerak biji harus mulus, berhenti tepat di tempatnya, dan tidak tertinggal. */
public final class SeedMotionTest {
    private static int assertions;

    private SeedMotionTest() { }

    public static void main(String[] args) {
        SeedMotion drop = new SeedMotion();
        int[] none = {}, one = {0}, two = {0, 1};
        check("lubang diam sejak awal", drop.progress(3, 1, 1000) == 1);
        drop.change(3, none, one, 1000);
        drop.change(4, one, two, 1100);
        check("mulai dari nol", drop.progress(3, 1, 1000) == 0);
        check("jam mundur tetap aman", drop.progress(3, 1, 900) == 0);
        check("lubang lain punya waktu sendiri", drop.progress(4, 2, 1100) == 0 && drop.progress(3, 1, 1100) > 0);
        check("selesai tepat waktu", drop.progress(3, 1, 1000 + SeedMotion.MILLIS) == 1);
        check("urungkan menghentikan gerak", drop.progress(4, 1, 1150) == 1 && drop.progress(4, 2, 1150) == 1);

        drop.change(5, two, two, 2000);
        check("isi sama tidak bergerak", drop.progress(5, 2, 2000) == 1);
        check("biji ditaruh berarti jatuh", drop.lifted(4) == -1);
        drop.change(4, two, one, 2000);
        check("biji terakhir yang terangkat", drop.lifted(4) == 1 && drop.progress(4, 1, 2000) == 0);
        drop.change(3, one, none, 2000);
        check("lubang yang jadi kosong tetap bergerak", drop.lifted(3) == 0 && drop.progress(3, 0, 2100) > 0 && drop.progress(3, 0, 2100) < 1);
        check("terangkat selesai tepat waktu", drop.progress(3, 0, 2000 + SeedMotion.MILLIS) == 1);

        float lift = SeedMotion.liftHeight(0), shrink = SeedMotion.liftSize(0);
        check("mulai dari tempatnya", lift == 0 && shrink == 1);
        for (int step = 1; step <= 1000; step++) {
            float nextLift = SeedMotion.liftHeight(step / 1000f), nextShrink = SeedMotion.liftSize(step / 1000f);
            check("naik mulus sambil mengecil", nextLift >= lift && nextLift - lift < .15f
                    && nextShrink <= shrink && shrink - nextShrink < .01f);
            lift = nextLift;
            shrink = nextShrink;
        }
        check("hilang tanpa sisa", shrink == 0);

        float height = SeedMotion.height(0), size = SeedMotion.size(0), slide = SeedMotion.slide(0);
        check("awal di atas lubang", height == SeedMotion.FALL && size > .5f && slide == 0);
        for (int step = 1; step <= 1000; step++) {
            float time = step / 1000f;
            float nextHeight = SeedMotion.height(time), nextSize = SeedMotion.size(time), nextSlide = SeedMotion.slide(time);
            check("tidak menembus lubang", nextHeight >= -.001f && nextHeight <= SeedMotion.FALL);
            check("tidak melompat", Math.abs(nextHeight - height) < .15f && Math.abs(nextSize - size) < .01f
                    && Math.abs(nextSlide - slide) < .01f);
            check("biji lama tidak mundur", nextSlide >= slide && nextSize >= size);
            height = nextHeight;
            size = nextSize;
            slide = nextSlide;
        }
        check("berhenti tepat di tempatnya", height == 0 && size == 1 && slide == 1);
        System.out.println("PASS: SeedMotion, " + assertions + " assertions");
    }
    private static void check(String name, boolean passed) {
        assertions++;
        if (!passed) throw new AssertionError(name);
    }
}
