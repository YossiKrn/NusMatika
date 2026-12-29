package id.nusmatika.feature.petakumpet;

import id.nusmatika.core.template.NiteniStep;

/** Satu urutan untuk peragaan dan latihan. Tantangan L tidak memakai kunci gerbang. */
final class PetakUmpetGuide {
    static final int COUNT = PetakUmpetCatalog.ITEM_COUNT;

    static final class Step {
        final int item, x, y, width, height;
        final String example, instruction;

        Step(int item, int x, int y, boolean upright, String example, String instruction) {
            this.item = item;
            this.x = x;
            this.y = y;
            this.width = !upright && isBlock(item) ? 2 : 1;
            this.height = upright ? 2 : 1;
            this.example = example;
            this.instruction = instruction;
        }

        boolean needsTurn(PetakUmpetAssemblyModel model) {
            return model.h[item] != height;
        }

        boolean matches(PetakUmpetAssemblyModel model, int id, int column, int row) {
            return id == item && !model.placed[id] && !needsTurn(model)
                    && column == x && row == y && model.fits(id, x, y, width, height);
        }
    }

    private static final Step[] GATE = {
        new Step(1, 1, 5, false,
                "Aku taruh kubus pertama di kiri. Ini kaki gerbang kita.",
                "Tarik kubus yang ditandai ke petak kiri. Kamu juga bisa mengetuk petak tujuan."),
        new Step(4, 4, 5, false,
                "Kubus kedua di kanan. Ada dua petak kosong untuk jalan masuk.",
                "Letakkan kubus kedua di kanan. Sisakan dua petak kosong di tengah."),
        new Step(3, 1, 3, true,
                "Aku putar balok sampai tegak, lalu kutaruh di atas kubus kiri.",
                "Letakkan balok tegak di atas kubus kiri."),
        new Step(5, 4, 3, true,
                "Balok ini juga kuputar. Sekarang kedua tiang sama tinggi.",
                "Letakkan balok tegak di atas kubus kanan."),
        new Step(0, 1, 2, false,
                "Balok mendatar menempel di atas tiang kiri. Kita mulai membuat atap.",
                "Geser balok mendatar ke atas tiang kiri."),
        new Step(2, 3, 2, false,
                "Balok terakhir kusambungkan ke atap. Lihat, gerbangnya sudah utuh!",
                "Sambungkan balok terakhir ke ujung atap di kanan.")
    };

    private static final NiteniStep[] SEARCH = {
        new NiteniStep("Cari balok", "Lihat semak di kiri. Raka akan menunjukkan cara menemukan balok yang mengintip."),
        new NiteniStep("Cari kubus", "Lihat di balik pot. Coba bedakan kubus ini dari balok yang lebih panjang."),
        new NiteniStep("Intip pagar", "Perhatikan celah pagar. Sedikit warna kuning bisa membantumu menemukan balok."),
        new NiteniStep("Lihat rumput", "Cari ujung balok di rumput kiri. Meski tertutup, bagian panjangnya masih terlihat."),
        new NiteniStep("Cari kubus", "Amati semak di kanan. Kubus biru ini akan menjadi kaki gerbang yang kedua."),
        new NiteniStep("Cari balok terakhir", "Lihat rumput di depan. Setelah balok ini ditemukan, kita punya 6 bangun untuk membuat gerbang.")
    };
    private static final NiteniStep[] ASSEMBLE = {
        new NiteniStep("Pasang kubus", "Lihat Raka meletakkan kubus di kiri. Kubus ini menjadi kaki gerbang."),
        new NiteniStep("Pasang kaki kanan", "Kubus kedua dipasang di kanan. Ruang di tengahnya menjadi jalan masuk."),
        new NiteniStep("Putar balok", "Lihat balok diputar sampai berdiri. Balok itu menjadi tiang kiri."),
        new NiteniStep("Pasang tiang kanan", "Balok kedua juga harus berdiri agar kedua tiang sama tinggi."),
        new NiteniStep("Pasang atap", "Balok ini diletakkan mendatar di atas tiang kiri untuk membuat atap."),
        new NiteniStep("Sambung atap", "Balok terakhir menghubungkan atap dengan tiang kanan. Gerbangnya pun lengkap!")
    };
    private static final NiteniStep COUNTING = new NiteniStep("Lihat cara mengisi",
            "Saat giliranmu, ketik jumlah tiang di kotak angka. Lalu tulis caramu menghitung di kotak alasan.");
    private static final NiteniStep FINISH = new NiteniStep("Selesai",
            "Ada 1 tiang di kiri dan 1 di kanan. Jadi, ada 2 tiang. Di Nirokke, giliranmu mencoba!");

    // Saat contoh selesai, tawarkan aksi berikutnya tanpa menutup kesempatan untuk mengulang.
    static NiteniStep demoPrompt(PetakUmpetSession session, boolean afterExample) {
        if (session.isSearch()) {
            int item = session.nextItem();
            if (afterExample) {
                do { item++; } while (item < COUNT && session.isFound(item));
            }
            return item < COUNT ? SEARCH[item] : ASSEMBLE[0];
        }
        if (session.isBuilding()) {
            int part = session.built() + (afterExample ? 1 : 0);
            return part < COUNT ? ASSEMBLE[part] : COUNTING;
        }
        return afterExample ? FINISH : COUNTING;
    }

    // Indeks sama dengan bangun pada katalog. Kalimat pendek juga dibacakan oleh Raka.
    private static final String[] EXAMPLES = {
        "Hai, aku Raka! Lihat di balik semak kiri. Balok ini panjangnya dua kali lebarnya.",
        "Di balik pot ada kubus. Semua rusuknya sama panjang.",
        "Aku ketuk bagian yang mengintip di balik pagar. Ternyata ini balok!",
        "Rumput kiri menutupi sebagian balok. Bagian yang panjang masih terlihat.",
        "Di semak kanan ada kubus lagi. Keenam sisinya berbentuk persegi.",
        "Balok terakhir ada di rumput depan. Ayo susun keenam temuan ini menjadi gerbang!"
    };
    private static final String[] CLUES = {
        "Sekarang giliranmu! Ketuk balok yang mengintip di balik pagar kanan.",
        "Cari kubus di balik pot di bagian bawah halaman.",
        "Lihat dekat pohon. Ada balok di balik semak. Ketuk bagian yang terlihat.",
        "Temukan balok yang mengintip dari semak dekat pintu sekolah.",
        "Cari kubus di balik rumput dekat pot kiri.",
        "Masih ada satu balok di balik semak tengah. Coba temukan!"
    };

    private PetakUmpetGuide() { }
    static int uprightCount() {
        int count = 0;
        for (Step step : GATE) if (step.height == 2) count++;
        return count;
    }
    static Step step(int index) { return GATE[index]; }
    static String searchLine(int item, boolean demo) {
        return demo ? EXAMPLES[item] : CLUES[item];
    }
    static String searchLine(int level, int item) {
        if (level <= 2) return searchLine(item, level == 0);
        String kind = PetakUmpetCatalog.piece(level, item).label().toLowerCase(java.util.Locale.ROOT);
        return "Cari " + kind + " " + PetakUmpetCatalog.location(level, item) + ".";
    }
    static boolean isBlock(int item) {
        return PetakUmpetCatalog.piece(item).kind == PetakUmpetCatalog.Kind.BALOK;
    }

    /** Gerbang selalu direkonstruksi dari jumlah langkah yang sudah benar. */
    static PetakUmpetAssemblyModel build(int completed) {
        if (completed < 0 || completed > COUNT) throw new IllegalArgumentException("Langkah gerbang");
        PetakUmpetAssemblyModel model = new PetakUmpetAssemblyModel();
        for (int i = 0; i < completed; i++) {
            Step step = step(i);
            if (step.needsTurn(model)) model.rotate(step.item);
            if (!model.place(step.item, step.x, step.y)) throw new IllegalStateException("Pola gerbang");
        }
        if (completed < COUNT) model.selected = step(completed).item;
        return model;
    }
}
