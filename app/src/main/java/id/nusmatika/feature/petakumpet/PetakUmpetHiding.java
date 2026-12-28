package id.nusmatika.feature.petakumpet;

/** Daerah yang mengintip; dipakai bersama oleh gambar penutup dan target sentuh. */
public final class PetakUmpetHiding {
    public static final int BUSH = 0, GRASS = 1, POT = 2, FENCE = 3;
    private static final int[][] COVERS = {
        {BUSH, POT, FENCE, GRASS, BUSH, GRASS},
        {FENCE, POT, BUSH, BUSH, GRASS, BUSH}
    };
    private PetakUmpetHiding() { }
    public static int cover(int stage, int item) {
        int spot = PetakUmpetCatalog.spot(stage, item);
        return COVERS[Math.min(1, stage)][spot];
    }
    public static PetakUmpetCatalog.Bounds visible(int stage, int item) {
        PetakUmpetCatalog.Bounds full = PetakUmpetCatalog.sceneBounds(stage, item);
        float width = full.right - full.left, height = full.bottom - full.top;
        PetakUmpetCatalog.Kind kind = PetakUmpetCatalog.piece(stage, item).kind;
        boolean narrow = kind != PetakUmpetCatalog.Kind.BALOK && kind != PetakUmpetCatalog.Kind.KUBUS;
        float inset = narrow ? .10f : cover(stage, item) == BUSH ? .35f : .08f;
        return new PetakUmpetCatalog.Bounds(full.left + width * inset, full.top + 2,
                full.right - 3, full.top + height * (narrow ? .53f : .42f));
    }
}
