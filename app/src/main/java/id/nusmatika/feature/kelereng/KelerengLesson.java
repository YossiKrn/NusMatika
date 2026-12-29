package id.nusmatika.feature.kelereng;

import id.nusmatika.core.template.NiteniStep;

final class KelerengLesson {
    static final String[] STAGES = {"Niteni", "Nirokke", "Nambahi"};
    static final String[] KINDS = {"Nol", "Lancip", "Siku-siku", "Tumpul", "Lurus"};
    static final int[] STATIONS = {50, 90, 135, 180, 0};
    static final int COUNT = 3;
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
        steps = new Step[level == 2 ? 5 : COUNT];
        for (int i = 0; i < steps.length; i++) {
            steps[i] = new Step(level == 1 ? STATIONS[i] : i == 3 ? 135 : 50, level == 0);
        }
        if (level == 0) {
            steps[2].hit = true;
            steps[2].ruler = 2;
        }
    }

    Step current() { return steps[page]; }
    NiteniStep niteniStep() {
        if (level != 0 || finished) return null;
        if (page == 0) return AIM;
        if (page == 1) return current().hit ? MEASURE : FLICK;
        return FINISH;
    }
    MarbleShot shot() { return new MarbleShot(current().station, current().aim); }
    boolean worksheet() { return level == 2 && (opposite() || page == 2); }
    boolean opposite() { return page == 1 || page == 4; }
    int given() { return page == 4 ? 110 : page == 1 ? 40 : 65; }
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
            if (page == 2 && s.sector != 1 && s.sector != 3)
                return "Cari tetangga A yang bersamanya membentuk garis lurus.";
        } else {
            if (!s.hit) return "Sentil hingga kelereng merah bergerak.";
            if (level == 1 && s.ruler < 2) return "Pasang busur dan sejajarkan tanda 0°.";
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

    void next() {
        if (level == 0) {
            if (page == 1 && !current().hit) return;
        } else if (!current().correct) return;
        if (page + 1 < steps.length) page++;
        else finished = true;
    }
}
