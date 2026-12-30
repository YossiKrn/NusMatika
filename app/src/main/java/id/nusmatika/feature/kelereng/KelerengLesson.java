package id.nusmatika.feature.kelereng;

import id.nusmatika.core.template.NiteniStep;

final class KelerengLesson {
    /** Level ke-4 mengukur sendiri tanpa panduan, lalu mencari sudut berpasangan. */
    static final String[] STAGES = {"Niteni", "Nirokke", "Nambahi", "Nambahi"};
    static final String[] KINDS = {"Nol", "Lancip", "Siku-siku", "Tumpul", "Lurus"};
    static final int[] STATIONS = {50, 90, 135, 180, 0};
    static final int COUNT = 3;
    /** Bidikan awal Nirokke sengaja melenceng supaya digeser dulu. */
    private static final int GUIDE_OFF = 35;
    /** Langkah Nirokke yang dipandu, urut dari atas. */
    enum Guide {AIM, SHOOT, PLACE, ALIGN, READ, KIND, DONE}
    private static final NiteniStep AIM = new NiteniStep("Lihat bidikan",
            "Kelereng biru akan menyentil kelereng merah. Lihat garis biru untuk tahu arah sentilannya.");
    private static final NiteniStep FLICK = new NiteniStep("Lihat sentilan",
            "Amati kelereng merah setelah tersentil. Ke mana ia menggelinding?");
    private static final NiteniStep MEASURE = new NiteniStep("Lihat busur",
            "Kita akan mengukur sudut dari garis 0° di kanan sampai ke jejak merah.");
    private static final NiteniStep FINISH = new NiteniStep("Selesai",
            "Sudut yang kita ukur besarnya 50°. Ini sudut lancip karena lebih kecil dari 90°.");
    final int level;
    final Step[] steps;
    int page;
    boolean finished;

    static final class Step {
        int station, ruler, kind = -1, sector = -1;
        double aim;
        boolean hit, correct;
        String answer = "", reason = "";
        /** Soal sudut berpasangan: besar sudut A, atau 0 bila sudutnya diukur dari sentilan. */
        private int given;
        private boolean opposite;

        Step(int station, boolean demonstration) {
            this.station = station;
            aim = station + (demonstration ? 0 : 15);
        }
        void resetShot() {
            hit = false;
            correct = false;
            ruler = 0;
            kind = -1;
            answer = "";
            reason = "";
        }
    }

    KelerengLesson(int level) {
        this.level = level;
        steps = new Step[level < 2 ? COUNT : 5];
        for (int i = 0; i < steps.length; i++) {
            // Level ke-4 melewati 50° yang sudah diukur di Nirokke.
            int station = level == 1 ? STATIONS[i] : level == 3 && i < 3 ? STATIONS[i + 1] : level == 2 && i == 3 ? 135 : 50;
            steps[i] = new Step(station, level == 0);
            if (guided()) steps[i].aim += GUIDE_OFF - 15;
        }
        if (level == 0) {
            steps[2].hit = true;
            steps[2].ruler = 2;
        } else if (level == 2) {
            pair(1, 40, true);
            pair(2, 65, false);
            pair(4, 110, true);
        } else if (level == 3) {
            pair(3, 120, true);
            pair(4, 125, false);
        }
    }

    private void pair(int index, int given, boolean opposite) {
        steps[index].given = given;
        steps[index].opposite = opposite;
    }

    Step current() { return steps[page]; }
    boolean guided() { return level == 1; }
    boolean measuring() { return level == 1 || level == 3; }
    NiteniStep niteniStep() {
        if (level != 0 || finished) return null;
        if (page == 0) return AIM;
        if (page == 1) return current().hit ? MEASURE : FLICK;
        return FINISH;
    }
    MarbleShot shot() { return new MarbleShot(current().station, current().aim); }
    /** Level ke-4: busur dipasang lewat tombol utama sebelum jawabannya diperiksa. */
    boolean needsRuler() { return level == 3 && !worksheet() && current().hit && current().ruler < 2; }
    boolean worksheet() { return current().given > 0; }
    boolean opposite() { return current().opposite; }
    int given() { return current().given; }
    int expected() { return worksheet() ? (opposite() ? given() : 180 - given()) : shot().degrees; }

    static int kind(int angle) {
        if (angle == 0) return 0;
        if (angle < 90) return 1;
        if (angle == 90) return 2;
        return angle < 180 ? 3 : 4;
    }

    // Sectors A–D follow the four rays counterclockwise, starting at the reference ray.
    static int sectorAt(double bearing, int given) {
        double a = (bearing % 360 + 360) % 360;
        if (a < given) return 0;
        if (a < 180) return 1;
        return a < 180 + given ? 2 : 3;
    }
    static double sectorMid(int sector, int given) {
        return (sector / 2) * 180 + given / 2.0 + (sector % 2) * 90;
    }

    String check() {
        Step s = current();
        if (worksheet()) {
            if (s.sector < 0) return "Pilih daerah sudut pada gambar.";
            if (opposite() && s.sector != 2) return "Cari daerah yang tepat di seberang A.";
            if (!opposite() && s.sector != 1 && s.sector != 3)
                return "Cari tetangga A yang bersamanya membentuk garis lurus.";
        } else {
            if (!s.hit) return "Sentil hingga kelereng merah bergerak.";
            if (needsRuler()) return "Pasang busur dan sejajarkan tanda 0°.";
        }
        int a;
        try { a = Integer.parseInt(s.answer.trim()); }
        catch (NumberFormatException e) { return "Isi besar sudut dalam derajat."; }
        int expected = expected();
        int tolerance = (worksheet() || expected % 90 == 0) ? 0 : 2;
        if (a < 0 || a > 180 || Math.abs(a - expected) > tolerance || kind(a) != kind(expected))
            return worksheet() ? "Periksa lagi hubungan sudutnya." : "Baca dari 0° ke arah jejak merah.";
        if (s.kind != kind(expected))
            return "Periksa jenis sudutnya. Bandingkan dengan 90° dan 180°.";
        if (s.reason.trim().isEmpty()) return worksheet() ? "Tulis penjelasanmu dulu." : "Tulis alasan pilihanmu.";
        return "";
    }

    /** Petunjuk Nambahi sesuai langkah yang sedang dikerjakan; kosong bila tidak ada. */
    String hintText() {
        Step s = current();
        if (level < 2 || s.correct) return "";
        String kinds = "\n3. Kurang dari 90° lancip, tepat 90° siku-siku, lebih dari 90° tumpul.";
        if (opposite())
            return "1. Cari daerah yang tepat di seberang A.\n2. Dua sudut yang berseberangan selalu sama besar." + kinds;
        if (worksheet())
            return "1. Cari tetangga A yang bersamanya membentuk garis lurus.\n2. Garis lurus besarnya 180°. Jadi, kedua sudut itu berjumlah 180°." + kinds;
        if (!s.hit)
            return "1. Geser bidikan biru ke tengah kelereng merah.\n2. Kalau sulit, tekan Bidik pusat agar arahnya lurus.\n3. Tekan Sentil.";
        if (s.ruler < 2)
            return "1. Tekan Pasang busur supaya pusatnya di titik awal jejak merah.\n2. Tekan Sejajarkan 0° supaya garis 0° menempel di garis kanan.\n3. Baca angka pada busur di arah jejak merah.";
        return "1. Mulai dari 0° di kanan, lalu ikuti busur sampai ke jejak merah.\n2. Jarak antargaris pada busur 5°. Hitung dari angka terdekat."
                + "\n3. 0° nol, di bawah 90° lancip, 90° siku-siku, di atas 90° tumpul, 180° lurus.";
    }

    // ---- Nirokke yang dipandu ----

    Guide guide() {
        Step s = current();
        if (s.correct) return Guide.DONE;
        if (!s.hit) return s.aim == s.station ? Guide.SHOOT : Guide.AIM;
        if (s.ruler == 0) return Guide.PLACE;
        if (s.ruler == 1) return Guide.ALIGN;
        return s.answer.equals(String.valueOf(expected())) ? Guide.KIND : Guide.READ;
    }
    /** Bidikan sudah digeser tepat ke kelereng merah. */
    void guideAimed() { if (guide() == Guide.AIM) current().aim = current().station; }
    /** Sentilan panduan selalu lurus. Simpanan lama yang miring diulang. */
    void prepareGuide() {
        for (int i = 0; i < steps.length; i++) {
            Step s = steps[i];
            if (s.correct) continue;
            if (s.hit && shot(s.station, s.aim) != shot(s.station, s.station)) s.resetShot();
            boolean aimed = s.hit || i == page && s.aim == s.station;
            s.aim = aimed ? s.station : s.station + GUIDE_OFF;
        }
    }
    private static int shot(int station, double aim) { return new MarbleShot(station, aim).degrees; }
    /** Jawaban benar, bacaan dari sisi kiri, dan satu yang berdekatan; urutannya berganti tiap ronde. */
    int[] degreeChoices() {
        int right = expected(), other = 180 - right, near = right < 90 ? right + 10 : right + 15;
        if (right == 90) { other = 120; near = 60; }
        int[] values = {near, right, other};
        return new int[]{values[page % 3], values[(page + 1) % 3], values[(page + 2) % 3]};
    }
    /** Pesan bila salah, atau teks kosong bila tepat. */
    String chooseDegrees(int value) {
        if (guide() != Guide.READ) return "";
        if (value == expected()) {
            current().answer = String.valueOf(value);
            return "";
        }
        return expected() != 90 && value == 180 - expected()
                ? "Itu dibaca dari kiri. Mulai dari 0\u00b0 di kanan." : "Lihat angka tepat di jejak merah.";
    }
    String chooseKind(int kind) {
        if (guide() != Guide.KIND) return "";
        if (kind != kind(expected())) return "Lebih kecil, sama, atau lebih besar dari 90\u00b0?";
        current().kind = kind;
        current().correct = true;
        return "";
    }

    void next() {
        if (level == 0) {
            if (page == 1 && !current().hit) return;
        } else if (!current().correct) return;
        if (page + 1 < steps.length) page++;
        else finished = true;
    }
}
