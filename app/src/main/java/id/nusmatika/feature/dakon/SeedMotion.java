package id.nusmatika.feature.dakon;

/** Gerak biji: jatuh saat ditaruh, terangkat saat dihapus. Tiap lubang punya waktunya sendiri. */
public final class SeedMotion {
    public static final long MILLIS = 300;
    /** Tinggi awal jatuh, tinggi pantulan, dan tinggi terangkat. */
    public static final float FALL = 28, BOUNCE = 3.5f, LIFT = 24;
    private static final float LAND = .56f;

    private final long[] since = new long[25];
    private final int[] count = new int[25];
    private final int[] lifted = new int[25];
    private final boolean[] moving = new boolean[25];

    // bandingkan isi lubang sebelum dan sesudah, lalu gerakkan biji yang bertambah atau berkurang
    public void change(int hole, int[] before, int[] after, long now) {
        if (before.length == after.length) return;
        since[hole] = now;
        count[hole] = after.length;
        lifted[hole] = after.length < before.length ? before[before.length - 1] : -1;
        moving[hole] = true;
    }
    // jenis biji yang sedang terangkat, atau -1 bila bijinya jatuh
    public int lifted(int hole) { return lifted[hole]; }
    // 0 baru mulai, 1 sudah diam; isi lubang yang berubah menghentikan geraknya
    public float progress(int hole, int seeds, long now) {
        if (!moving[hole]) return 1;
        float time = (now - since[hole]) / (float) MILLIS;
        if (count[hole] != seeds || time >= 1) {
            moving[hole] = false;
            return 1;
        }
        return Math.max(0, time);
    }
    // jarak biji di atas tempatnya
    public static float height(float time) {
        if (time >= 1) return 0;
        if (time < LAND) {
            float fall = time / LAND;
            return FALL * (1 - fall * fall);
        }
        float hop = (time - LAND) / (1 - LAND);
        return BOUNCE * 4 * hop * (1 - hop);
    }
    // biji muncul membesar supaya tidak tiba-tiba ada
    public static float size(float time) {
        float grow = Math.min(1, time / .3f);
        return .55f + .45f * grow * (2 - grow);
    }
    // biji yang dihapus naik sambil mengecil sampai hilang
    public static float liftHeight(float time) { return LIFT * time * (2 - time); }
    public static float liftSize(float time) { return Math.max(0, 1 - time * time); }
    // biji lama memberi tempat, atau merapat kembali
    public static float slide(float time) {
        float move = Math.min(1, time / LAND);
        return move * move * (3 - 2 * move);
    }
}
