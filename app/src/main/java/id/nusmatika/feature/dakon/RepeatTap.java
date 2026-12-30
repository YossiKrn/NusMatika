package id.nusmatika.feature.dakon;

/** Satu ketukan yang terbaca dua kali di lubang yang sama tetap dihitung satu. */
final class RepeatTap {
    static final long MILLIS = 450;
    private int last;
    private long since;

    /** Benar bila ketukan ini hanya ulangan. Ketukan beruntun terus dianggap satu sampai ada jeda. */
    boolean repeated(int hole, long now) {
        boolean again = hole == last && now - since < MILLIS;
        last = hole;
        since = now;
        return again;
    }
}
