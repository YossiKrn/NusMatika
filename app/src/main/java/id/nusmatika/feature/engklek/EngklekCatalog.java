package id.nusmatika.feature.engklek;

/** Isi kegiatan 3N berdasarkan dokumen pemetaan CP, terpisah dari tampilan. */
public final class EngklekCatalog {
    public static final int OBSERVE = 0, BUILD = 1, OTHER_NET = 2, JUDGE = 3, GIFT = 4;
    public static final String[] STAGES = {"Niteni", "Nirokke", "Nambahi"};
    public static final String[] SUBTITLES = {
        "Amati dan lipat", "Pilih kotak dan lipat", "Cari pola dan pilih alasan"
    };
    public static final long CUBE = EngklekNet.cells(1, 1, 0, 2, 1, 2, 2, 2, 3, 2, 1, 3);
    public static final long BOX = CUBE;
    public static final long RECTANGLE = EngklekNet.cells(1, 1, 2, 1, 3, 1, 1, 2, 2, 2, 3, 2);
    public static final long SECOND_CUBE = EngklekNet.cells(1, 0, 1, 1, 1, 2, 1, 3, 0, 1, 2, 2);
    public static final String[] REASONS = {
        "Semua sisi pas dan kotaknya tertutup.",
        "Ada sisi yang bertumpuk.",
        "Ukuran sisinya tidak cocok.",
        "Ada kotak yang terpisah."
    };

    public static final class Task {
        public final int kind;
        public final boolean cuboid;
        public final String title, instruction, hint;
        public final long initial, reference;
        public final long[] options;
        public final int correctChoice, correctReason;

        Task(int kind, boolean cuboid, String title, String instruction, String hint,
                long initial, long reference, long[] options, int correctChoice, int correctReason) {
            this.kind = kind;
            this.cuboid = cuboid;
            this.title = title;
            this.instruction = instruction;
            this.hint = hint;
            this.initial = initial;
            this.reference = reference;
            this.options = options;
            this.correctChoice = correctChoice;
            this.correctReason = correctReason;
        }

        public boolean editable() { return kind == BUILD || kind == OTHER_NET; }
        public String solidName() { return cuboid ? "balok 3 × 2 × 1 satuan" : "kubus"; }
    }

    private static final Task[][] TASKS = {
        {
            observe(false, "Ayo buat kubus!", CUBE,
                    "Ketuk Lipat pola. Lihat 6 persegi menjadi kubus."),
            observe(true, "Ayo buat balok!", BOX,
                    "Lihat angka di tiap kotak. Ketuk Lipat pola dan cari sisi yang sama besar."),
            observe(false, "Bisakah jadi kubus?", RECTANGLE,
                    "Ketuk Lipat pola. Adakah sisi yang bertumpuk?")
        },
        {
            build(false, "Lengkapi kubus", without(CUBE, 1, 3), CUBE,
                    "Ketuk 1 kotak kosong untuk menutup kubus.", "Cari tempat untuk tutup kubus."),
            build(true, "Lengkapi balok", without(BOX, 1, 3), BOX,
                    "Ketuk 1 kotak kosong untuk menutup balok.", "Cari pasangan kotak berukuran 3 × 2."),
            build(false, "Tambah 2 kotak", without(without(CUBE, 1, 1), 1, 3), CUBE,
                    "Pilih 2 kotak kosong agar polanya bisa menjadi kubus.",
                    "Tempelkan kotak di tepi kotak lain. Jangan hanya di sudut."),
            build(true, "Tambah 3 kotak", EngklekNet.cells(0, 2, 1, 2, 2, 2), BOX,
                    "Pilih 3 kotak lagi untuk membuat balok.",
                    "Cari dua kotak 3 × 2 dan satu kotak 3 × 1."),
            build(false, "Buka kubus", 0, CUBE,
                    "Ketuk Buka kubus. Lihat letak keenam kotaknya.",
                    "Buat 4 kotak berjajar. Tambah 1 di atas dan 1 di bawah."),
            build(true, "Buka balok", 0, BOX,
                    "Ketuk Buka balok. Lihat ukuran tiap sisinya.",
                    "Pilih C1 sampai C4. Lalu pilih B2 dan D2.")
        },
        {
            new Task(OTHER_NET, false, "Cari pola kubus baru",
                    "Ketuk 6 kotak yang saling menempel. Buat satu pola yang berbeda dari contoh.",
                    "Susun 4 kotak dari atas ke bawah. Tambah 1 di kiri dan 1 di kanan.",
                    0, CUBE, null, -1, -1),
            judge(false, "Pola Rani", RECTANGLE, false, 1),
            judge(false, "Pola Bima", SECOND_CUBE, true, 0),
            new Task(GIFT, false, "Kotak kado Sari",
                    "Pola mana yang bisa menjadi kubus tertutup? Pilih A atau B, lalu pilih alasannya.",
                    "Bayangkan saat dilipat. Adakah sisi yang bertumpuk?",
                    0, 0, new long[]{RECTANGLE, SECOND_CUBE}, 1, 0),
            new Task(GIFT, true, "Kotak kado Doni",
                    "Doni ingin membuat balok 3 × 2 × 1. Pilih pola A atau B, lalu pilih alasannya.",
                    "Cari 3 pasang sisi yang sama besar.",
                    0, 0, new long[]{BOX, RECTANGLE}, 0, 0)
        }
    };

    private EngklekCatalog() { }
    public static int count(int level) { return TASKS[level].length; }
    public static Task task(int level, int index) { return TASKS[level][index]; }

    private static long without(long mask, int x, int y) {
        return mask & ~(1L << EngklekNet.index(x, y));
    }
    private static Task observe(boolean box, String title, long mask, String text) {
        return new Task(OBSERVE, box, title, text, "Perhatikan ke mana tiap warna bergerak.",
                mask, mask, null, -1, -1);
    }
    private static Task build(boolean box, String title, long initial, long reference,
            String text, String hint) {
        return new Task(BUILD, box, title, text, hint, initial, reference, null, -1, -1);
    }
    private static Task judge(boolean box, String title, long mask, boolean valid, int reason) {
        return new Task(JUDGE, box, title,
                "Bisakah pola ini dilipat menjadi " + (box ? "balok" : "kubus")
                        + " tertutup? Pilih jawaban dan alasannya.",
                "Bayangkan saat dilipat. Bisakah semua sisi menutup tanpa bertumpuk?",
                mask, mask, null, valid ? 1 : 0, reason);
    }
}
