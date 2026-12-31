package id.nusmatika.feature.petakumpet;

import id.nusmatika.feature.petakumpet.PetakUmpetCatalog.Kind;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Petunjuk Nambahi. Hanya membahas satu bangun, bukan seluruh susunannya. */
final class PetakUmpetHint {
    private static final int COUNT = PetakUmpetAssemblyModel.COUNT;

    /** Bangun yang ditandai di papan, atau -1 bila semuanya sudah pas. */
    final int item;
    /** Sudah di papan tetapi letaknya salah; bila tidak, bangun ini masih di baki. */
    final boolean misplaced;
    final boolean turn;
    final int x, y;
    /** Satu langkah per baris. */
    final String text;

    private PetakUmpetHint(int item, boolean misplaced, boolean turn, int x, int y, String text) {
        this.item = item;
        this.misplaced = misplaced;
        this.turn = turn;
        this.x = x;
        this.y = y;
        this.text = text;
    }

    /** Satu tempat pada susunan yang benar. */
    private static final class Spot {
        final Kind kind;
        final int x, y, w, h;
        Spot(Kind kind, int x, int y, int w, int h) {
            this.kind = kind; this.x = x; this.y = y; this.w = w; this.h = h;
        }
        boolean holds(PetakUmpetAssemblyModel m, int i) {
            return m.placed[i] && m.kind(i) == kind && m.x[i] == x && m.y[i] == y && m.w[i] == w && m.h[i] == h;
        }
        Spot moved(int dx, int dy) { return new Spot(kind, x + dx, y + dy, w, h); }
    }

    static PetakUmpetHint arrange(PetakUmpetAssemblyModel m) {
        Spot[] goal = nearest(m);
        int[] owner = new int[COUNT];
        boolean[] right = new boolean[COUNT];
        for (int s = 0; s < COUNT; s++) {
            owner[s] = -1;
            for (int i = 0; i < COUNT; i++) if (goal[s].holds(m, i)) {
                owner[s] = i;
                right[i] = true;
            }
        }
        for (int i = 0; i < COUNT; i++) if (m.placed[i] && !right[i]) return move(m, goal, owner, i);

        // Mulai dari bawah, lalu dari kiri, supaya bangun di atasnya punya tumpuan.
        int next = -1;
        for (int s = 0; s < COUNT; s++) {
            if (owner[s] >= 0) continue;
            int lower = next < 0 ? 1 : goal[s].y + goal[s].h - goal[next].y - goal[next].h;
            if (lower > 0 || lower == 0 && goal[s].x < goal[next].x) next = s;
        }
        if (next < 0) return new PetakUmpetHint(-1, false, false, 0, 0,
                "Semua bangun sudah pas.\nTekan Periksa susunan.");
        Spot spot = goal[next];
        int item = -1;
        for (int i = 0; i < COUNT; i++) {
            if (m.placed[i] || m.kind(i) != spot.kind) continue;
            if (item < 0 || m.h[item] != spot.h && m.h[i] == spot.h) item = i;
        }
        boolean turn = m.h[item] != spot.h;
        return new PetakUmpetHint(item, false, turn, spot.x, spot.y,
                "Ambil " + name(spot.kind) + " bergaris jingga di bawah papan."
                        + (turn ? "\n" + turnLine(spot) : "") + "\n" + place(goal, owner, spot));
    }

    private static PetakUmpetHint move(PetakUmpetAssemblyModel m, Spot[] goal, int[] owner, int item) {
        Spot other = null;
        boolean turn = true;
        for (int s = 0; s < COUNT; s++) {
            if (owner[s] >= 0 || goal[s].kind != m.kind(item)) continue;
            other = goal[s];
            turn &= goal[s].h != m.h[item];
        }
        turn &= other != null;
        return new PetakUmpetHint(item, true, turn, 0, 0,
                "Lihat " + name(m.kind(item)) + " bergaris jingga di papan. Letaknya belum pas."
                        + (turn ? "\n" + turnLine(other) : "")
                        + "\nBandingkan dengan contoh, lalu geser ke tempat lain.");
    }

    private static String turnLine(Spot spot) {
        return "Tekan Putar supaya balok itu " + (spot.h > 1 ? "berdiri tegak." : "mendatar.");
    }

    /** Tempatnya disebut dari bangun yang sudah pas di sebelahnya. */
    private static String place(Spot[] goal, int[] owner, Spot spot) {
        for (int s = 0; s < COUNT; s++)
            if (owner[s] >= 0 && goal[s].y == spot.y + spot.h
                    && goal[s].x < spot.x + spot.w && spot.x < goal[s].x + goal[s].w)
                return "Taruh di atas " + name(goal[s].kind) + ", seperti di contoh.";
        for (int s = 0; s < COUNT; s++) {
            if (owner[s] < 0 || goal[s].y + goal[s].h != spot.y + spot.h) continue;
            boolean after = goal[s].x + goal[s].w == spot.x;
            if (after || spot.x + spot.w == goal[s].x)
                return "Taruh di sebelah " + (after ? "kanan " : "kiri ") + name(goal[s].kind) + ", sejajar di bawah.";
        }
        return "Taruh di bagian paling bawah, seperti di contoh.";
    }

    /** Susunan benar yang paling banyak cocok dengan papan; susunan boleh digeser utuh. */
    private static Spot[] nearest(PetakUmpetAssemblyModel m) {
        Spot[] best = null;
        int bestScore = Integer.MIN_VALUE;
        for (Spot[] plan : plans(m)) {
            for (int dx = -PetakUmpetAssemblyModel.COLS; dx <= PetakUmpetAssemblyModel.COLS; dx++)
                for (int dy = -PetakUmpetAssemblyModel.ROWS; dy <= PetakUmpetAssemblyModel.ROWS; dy++) {
                    Spot[] moved = new Spot[COUNT];
                    boolean inside = true;
                    int score = -Math.abs(dx) - Math.abs(dy);
                    for (int s = 0; s < COUNT; s++) {
                        Spot spot = moved[s] = plan[s].moved(dx, dy);
                        inside &= spot.x >= 0 && spot.y >= 0 && spot.x + spot.w <= PetakUmpetAssemblyModel.COLS
                                && spot.y + spot.h <= PetakUmpetAssemblyModel.ROWS;
                        for (int i = 0; i < COUNT; i++) if (spot.holds(m, i)) score += 100;
                    }
                    if (inside && score > bestScore) {
                        bestScore = score;
                        best = moved;
                    }
                }
        }
        return best;
    }

    private static List<Spot[]> plans(PetakUmpetAssemblyModel m) {
        List<Spot[]> plans = new ArrayList<>();
        Spot[] example = new Spot[COUNT];
        for (int i = 0; i < COUNT; i++)
            example[i] = new Spot(m.kind(i), m.targetX(i), m.targetY(i), m.targetWidth(i), m.targetHeight(i));
        plans.add(example);
        if (m.level == 2) {
            // Huruf L boleh diisi dengan urutan balok dan kubus yang berbeda.
            boolean[][] empty = new boolean[PetakUmpetAssemblyModel.COLS + 1][PetakUmpetAssemblyModel.ROWS + 1];
            for (Spot spot : example) mark(empty, spot, true);
            fill(empty, new Spot[COUNT], 0, 4, 2, plans);
        }
        return plans;
    }

    private static void fill(boolean[][] empty, Spot[] plan, int used, int baloks, int cubes, List<Spot[]> out) {
        for (int y = 0; y < PetakUmpetAssemblyModel.ROWS; y++) for (int x = 0; x < PetakUmpetAssemblyModel.COLS; x++) {
            if (!empty[x][y]) continue;
            Spot[] choices = {
                cubes > 0 ? new Spot(Kind.KUBUS, x, y, 1, 1) : null,
                baloks > 0 && empty[x + 1][y] ? new Spot(Kind.BALOK, x, y, 2, 1) : null,
                baloks > 0 && empty[x][y + 1] ? new Spot(Kind.BALOK, x, y, 1, 2) : null
            };
            for (Spot spot : choices) if (spot != null) {
                boolean cube = spot.kind == Kind.KUBUS;
                mark(empty, spot, false);
                plan[used] = spot;
                fill(empty, plan, used + 1, cube ? baloks : baloks - 1, cube ? cubes - 1 : cubes, out);
                mark(empty, spot, true);
            }
            return;
        }
        if (used == COUNT) out.add(plan.clone());
    }

    private static void mark(boolean[][] cells, Spot spot, boolean value) {
        for (int x = spot.x; x < spot.x + spot.w; x++)
            for (int y = spot.y; y < spot.y + spot.h; y++) cells[x][y] = value;
    }

    /** Petunjuk menghitung tidak menyebut jumlahnya. */
    static String count(PetakUmpetSession session) {
        Kind kind = session.countToReview();
        if (kind == null) return "Sekarang tulis alasanmu.\nBangun apa yang kamu hitung lebih dulu?"
                + "\nCeritakan caramu supaya tidak ada yang terhitung dua kali.";
        return "Cari semua " + name(kind) + ". " + looks(kind)
                + "\nTunjuk satu per satu sambil menghitung.\nTulis jumlahnya di kotak " + kind.label() + ".";
    }

    private static String looks(Kind kind) {
        switch (kind) {
            case BALOK: return "Bentuknya memanjang seperti kotak pensil.";
            case KUBUS: return "Semua sisinya persegi yang sama besar.";
            case LIMAS: return "Puncaknya runcing di satu titik.";
            case PRISMA: return "Bentuknya seperti atap rumah.";
            default: return "Bentuknya seperti kaleng.";
        }
    }

    private static String name(Kind kind) { return kind.label().toLowerCase(Locale.ROOT); }
}
