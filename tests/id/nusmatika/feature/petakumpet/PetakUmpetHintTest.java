package id.nusmatika.feature.petakumpet;

import java.util.Random;

public final class PetakUmpetHintTest {
    private static int checks;
    private static void check(boolean ok, String label) {
        checks++;
        if (!ok) throw new AssertionError(label);
    }

    /** Ikuti petunjuk terus: susunan apa pun harus selesai, satu bangun setiap kali. */
    private static void follow(PetakUmpetAssemblyModel m, String label) {
        int misplaced = 0;
        for (int step = 0; step <= 2 * PetakUmpetAssemblyModel.COUNT; step++) {
            String before = m.encode();
            PetakUmpetHint hint = PetakUmpetHint.arrange(m);
            check(before.equals(m.encode()), label + ": petunjuk tidak mengubah papan");
            check(!hint.text.isEmpty() && hint.text.split("\n").length <= 3, label + ": teks petunjuk");
            if (hint.item < 0) {
                check(m.isSolved(), label + ": selesai hanya bila susunannya benar");
                return;
            }
            check(!m.isSolved(), label + ": susunan benar tidak disalahkan");
            if (hint.misplaced) {
                check(m.placed[hint.item], label + ": yang salah ada di papan");
                m.placed[hint.item] = false;
                misplaced++;
            } else {
                check(!m.placed[hint.item], label + ": yang berikutnya masih di baki");
                if (hint.turn) check(m.rotate(hint.item), label + ": bisa diputar");
                check(m.place(hint.item, hint.x, hint.y), label + ": tempatnya kosong");
            }
        }
        throw new AssertionError(label + ": petunjuk berputar-putar, " + misplaced + " dipindah");
    }

    /** Susunan contoh pada letak ox, oy; hanya bangun dalam mask yang dipasang. */
    private static PetakUmpetAssemblyModel example(int level, int dx, int dy, int mask) {
        PetakUmpetAssemblyModel m = new PetakUmpetAssemblyModel(level);
        for (int i = 0; i < PetakUmpetAssemblyModel.COUNT; i++) if ((mask & 1 << i) != 0) {
            if (m.h[i] != m.targetHeight(i)) m.rotate(i);
            if (!m.place(i, m.targetX(i) + dx, m.targetY(i) + dy)) return null;
        }
        return m;
    }

    private static PetakUmpetSession counting(int level) {
        PetakUmpetSession s = new PetakUmpetSession(level);
        for (int i = 0; i < 6; i++) s.find(i);
        check(s.beginCounting(example(level, 0, 0, 63)), "mulai menghitung");
        return s;
    }

    public static void main(String[] args) {
        for (int level = 2; level < PetakUmpetCatalog.LEVEL_COUNT; level++) {
            follow(new PetakUmpetAssemblyModel(level), "papan kosong " + level);
            // Sebagian contoh, di letak mana pun, belum ada yang salah.
            for (int mask = 0; mask < 64; mask++) for (int dx = -2; dx <= 2; dx++) for (int dy = -1; dy <= 1; dy++) {
                PetakUmpetAssemblyModel m = example(level, dx, dy, mask);
                if (m == null || example(level, dx, dy, 63) == null) continue;
                check(!PetakUmpetHint.arrange(m).misplaced, "bagian yang benar tidak disalahkan");
                follow(m, "sebagian " + level);
            }
        }
        // Satu bangun yang salah tempat ditunjuk, bukan yang lain.
        PetakUmpetAssemblyModel house = example(3, 0, 0, 63 & ~4);
        check(house.place(2, 0, 0), "atap salah tempat");
        PetakUmpetHint hint = PetakUmpetHint.arrange(house);
        check(hint.misplaced && hint.item == 2, "atap yang salah ditunjuk");
        check(hint.text.contains("prisma"), "nama bangunnya disebut");

        // Kubus menyisakan lubang yang tidak bisa diisi pada huruf L.
        PetakUmpetAssemblyModel letter = new PetakUmpetAssemblyModel(2);
        check(letter.rotate(0) && letter.rotate(2) && letter.rotate(3), "balok tegak");
        check(letter.place(1, 1, 0) && letter.place(0, 1, 1) && letter.place(4, 1, 3)
                && letter.place(2, 1, 4), "huruf L sebagian");
        follow(letter, "huruf L");

        // Balok yang masih mendatar diberi tahu supaya diputar.
        PetakUmpetAssemblyModel lying = example(5, 0, 0, 2);
        hint = PetakUmpetHint.arrange(lying);
        check(hint.item == 0 && hint.turn && hint.text.contains("tegak"), "balok perlu diputar");

        Random random = new Random(77);
        for (int trial = 0; trial < 3000; trial++) {
            int level = 2 + trial % 4;
            PetakUmpetAssemblyModel m = new PetakUmpetAssemblyModel(level);
            for (int move = random.nextInt(14); move > 0; move--) {
                int item = random.nextInt(6);
                if (random.nextBoolean()) m.rotate(item);
                m.place(item, random.nextInt(7), random.nextInt(7));
            }
            follow(m, "acak " + level);
        }

        // Menghitung: bahas isian yang kosong dulu, lalu yang salah, lalu alasannya.
        for (int level = 2; level < PetakUmpetCatalog.LEVEL_COUNT; level++) {
            PetakUmpetSession s = counting(level);
            PetakUmpetCatalog.Kind[] kinds = PetakUmpetCatalog.kinds(level);
            for (PetakUmpetCatalog.Kind kind : kinds) {
                String text = PetakUmpetHint.count(s);
                check(text.contains(kind.label().toLowerCase()), "petunjuk membahas " + kind);
                check(!text.matches("(?s).*\\d.*"), "jumlahnya tidak dibocorkan");
                s.setAnswer(kind, "9");
            }
            check(PetakUmpetHint.count(s).contains(kinds[0].label().toLowerCase()), "isian salah dibahas");
            for (PetakUmpetCatalog.Kind kind : kinds) s.setAnswer(kind, "" + s.foundCount(kind));
            check(PetakUmpetHint.count(s).contains("alasan"), "terakhir tentang alasan");
        }
        System.out.println("PetakUmpetHintTest passed: " + checks + " checks");
    }
}
