package id.nusmatika.feature.balapkarung;

/** Level Nirokke "Tebak juaranya": tiga ronde yang dipandu. Anak mengetuk dua angka, memilih hasilnya, lalu balapan.
 *  Niteni memakai balapan yang sama tanpa berhitung, lihat {@link #watch()}.
 *  Nambahi memakainya tanpa panduan: jawaban diketik dan satuan dipilih sendiri, lihat {@link #typed()}. */
public final class TebakJuaraSession {
    public static final int ROUNDS = 3, RACERS = 4, NO_PICK = -1, CHOICES = 3;
    /** Ronde pertama belum menebak juara, cukup memakai data Tari. */
    public static final int GUIDE = 3;
    /** Balapan untuk diamati di Niteni: semua datanya terlihat. */
    private static final int WATCH = ROUNDS;
    /** Baris data pertama untuk Nambahi. */
    private static final int TYPED = WATCH + 1;
    /** Dipandu: COLLECT, CHOOSE, lalu READY. Tanpa panduan: ANSWER saja. */
    public enum Phase { PICK, COLLECT, CHOOSE, ANSWER, READY, RACE, RESULT, COMPLETE }
    /** Tiga yang pertama juga jenis pilihan jawaban. */
    public enum Wrong { NONE, OPERATION, UNIT, NO_UNIT, NUMBER, BOTH }

    static final String[] UNITS = {"m", "detik", "m/detik"};
    private static final int MAX_DIGITS = 4;
    private static final BalapKarungSession.Quantity[] UNKNOWN = {
        BalapKarungSession.Quantity.DISTANCE, BalapKarungSession.Quantity.SPEED, BalapKarungSession.Quantity.TIME, null
    };
    private static final String[] TITLES = {"Berapa jaraknya?", "Siapa paling cepat?", "Siapa sampai duluan?", "Kenali balap karung"};
    private static final int[] DISTANCES = {12, 24, 12, 12, 30, 36, 60};
    /** Kecepatan Bima, Raka, Nara, dan Tari di tiap ronde. */
    private static final int[][] SPEEDS = {{2, 3, 1, 4}, {2, 3, 6, 4}, {4, 3, 2, 1}, {3, 6, 2, 4},
            {3, 2, 6, 5}, {6, 3, 4, 2}, {4, 6, 5, 3}};

    private final boolean typed;
    private int round, pick, collected, wrongChoice;
    private Phase phase;
    private String answer, unit;
    private Wrong typedWrong;

    public TebakJuaraSession() { this(false); }
    private TebakJuaraSession(boolean typed) {
        this.typed = typed;
        reset();
    }

    public static TebakJuaraSession watch() {
        TebakJuaraSession race = new TebakJuaraSession();
        race.openRound(WATCH);
        return race;
    }
    public boolean isWatching() { return round == WATCH; }
    public static TebakJuaraSession typed() { return new TebakJuaraSession(true); }
    public boolean isTyped() { return typed; }

    public void reset() {
        unit = "";
        openRound(0);
    }
    private void openRound(int next) {
        round = next;
        pick = next == 0 ? GUIDE : NO_PICK;
        phase = next == 0 ? firstStep() : Phase.PICK;
        collected = 0;
        wrongChoice = -1;
        answer = "";
        typedWrong = Wrong.NONE;
    }

    private Phase firstStep() { return isWatching() ? Phase.READY : typed ? Phase.ANSWER : Phase.COLLECT; }
    private int row() { return typed ? TYPED + round : round; }

    public int getRound() { return round; }
    public int getPick() { return pick; }
    public Phase getPhase() { return phase; }
    public boolean isComplete() { return phase == Phase.COMPLETE; }

    public BalapKarungSession.Quantity unknown() { return UNKNOWN[round]; }
    public String title() { return TITLES[round]; }
    public int distance() { return DISTANCES[row()]; }
    public int speed(int racer) { return SPEEDS[row()][racer]; }
    public int seconds(int racer) { return distance() / speed(racer); }
    public int longestSeconds() {
        int longest = 0;
        for (int racer = 0; racer < RACERS; racer++) longest = Math.max(longest, seconds(racer));
        return longest;
    }
    /** Urutan sampai di garis akhir, mulai dari 1. */
    public int rank(int racer) {
        int rank = 1;
        for (int other = 0; other < RACERS; other++) if (seconds(other) < seconds(racer)) rank++;
        return rank;
    }
    public int winner() {
        for (int racer = 0; racer < RACERS; racer++) if (rank(racer) == 1) return racer;
        throw new IllegalStateException("Ronde tanpa juara");
    }
    /** Soal untuk pemain yang dipilih. */
    public BalapKarungSession.Question question() {
        int racer = pick == NO_PICK ? GUIDE : pick;
        return new BalapKarungSession.Question(unknown(), distance(), speed(racer), seconds(racer), "");
    }
    static String name(BalapKarungSession.Quantity quantity) {
        return quantity == BalapKarungSession.Quantity.DISTANCE ? "jarak"
                : quantity == BalapKarungSession.Quantity.SPEED ? "kecepatan" : "waktu";
    }
    public String quantityName() { return name(unknown()); }
    public String prompt() {
        return round == 0 ? "Berapa jarak lintasannya?"
                : "Berapa " + quantityName() + " " + BalapKarungSession.racerName(pick) + "?";
    }
    /** Nilai dan satuan milik pemain yang dipilih, misalnya "24 m". */
    public String value(BalapKarungSession.Quantity quantity) {
        int number = quantity == BalapKarungSession.Quantity.DISTANCE ? distance()
                : quantity == BalapKarungSession.Quantity.SPEED ? speed(pick) : seconds(pick);
        return number + " " + unit(quantity);
    }
    private static String unit(BalapKarungSession.Quantity quantity) {
        return quantity == BalapKarungSession.Quantity.DISTANCE ? "m"
                : quantity == BalapKarungSession.Quantity.SPEED ? "m/detik" : "detik";
    }

    // ---- langkah yang dipandu ----

    /** Dua bagian rumus, urut dari kiri. */
    public BalapKarungSession.Quantity part(int index) {
        if (index == 0) return unknown() == BalapKarungSession.Quantity.DISTANCE
                ? BalapKarungSession.Quantity.SPEED : BalapKarungSession.Quantity.DISTANCE;
        return unknown() == BalapKarungSession.Quantity.TIME
                ? BalapKarungSession.Quantity.SPEED : BalapKarungSession.Quantity.TIME;
    }
    /** Jumlah angka yang sudah masuk rumus. */
    public int getCollected() { return collected; }
    /** Bagian yang menyala dan harus diketuk, atau null. */
    public BalapKarungSession.Quantity target() { return phase == Phase.COLLECT ? part(collected) : null; }
    /** Hanya angka yang menyala diterima; ketukan lain tidak dihitung salah. */
    public boolean collect(BalapKarungSession.Quantity quantity) {
        if (phase != Phase.COLLECT || quantity != target()) return false;
        if (++collected == 2) phase = Phase.CHOOSE;
        return true;
    }
    /** Tempat jawaban benar berpindah-pindah, tetapi tetap sama untuk pemain yang sama. */
    private Wrong kind(int choice) { return Wrong.values()[(choice + 2 * CHOICES - (round * 2 + pick + 1) % CHOICES) % CHOICES]; }
    /** Pilihan jawaban: yang benar, salah operasi, dan salah satuan. */
    public String choice(int index) {
        BalapKarungSession.Quantity unknown = unknown();
        int right = question().expectedAnswer();
        switch (kind(index)) {
            case OPERATION:
                int first = part(0) == BalapKarungSession.Quantity.DISTANCE ? distance() : speed(pick);
                int second = part(1) == BalapKarungSession.Quantity.TIME ? seconds(pick) : speed(pick);
                return (unknown == BalapKarungSession.Quantity.DISTANCE ? first + second : first - second) + " " + unit(unknown);
            case UNIT:
                return right + " " + (unknown == BalapKarungSession.Quantity.TIME ? "m" : "detik");
            default:
                return right + " " + unit(unknown);
        }
    }
    /** Benar berarti balapan boleh dimulai. */
    public Wrong answer(int index) {
        if (phase != Phase.CHOOSE || index < 0 || index >= CHOICES) return getWrong();
        Wrong result = kind(index);
        wrongChoice = result == Wrong.NONE ? -1 : index;
        if (result == Wrong.NONE) phase = Phase.READY;
        return result;
    }
    /** Pilihan salah yang terakhir, atau -1. */
    public int getWrongChoice() { return wrongChoice; }
    public Wrong getWrong() { return typed ? typedWrong : wrongChoice < 0 ? Wrong.NONE : kind(wrongChoice); }
    public String wrongMessage() {
        switch (getWrong()) {
            case OPERATION: return unknown() == BalapKarungSession.Quantity.DISTANCE ? "Dikali, bukan ditambah" : "Dibagi, bukan dikurangi";
            case UNIT: return "Angka benar, cek satuan";
            case NO_UNIT: return "Pilih satuannya dulu";
            case NUMBER: return "Cek angkanya";
            case BOTH: return "Cek angka dan satuan";
            default: return "";
        }
    }
    /** Hasil hitungannya sudah ditemukan. */
    public boolean isSolved() {
        return phase == Phase.READY || phase == Phase.RACE || phase == Phase.RESULT || phase == Phase.COMPLETE;
    }

    // ---- tanpa panduan ----

    public String getAnswer() { return answer; }
    public String getUnit() { return unit; }
    public void setAnswer(String text) {
        if (phase != Phase.ANSWER) return;
        String next = digits(text) ? text : "";
        if (!next.equals(answer)) {
            answer = next;
            typedWrong = Wrong.NONE;
        }
    }
    public void selectUnit(String next) {
        if (phase != Phase.ANSWER || unitIndex(next) < 0 || next.equals(unit)) return;
        unit = next;
        typedWrong = Wrong.NONE;
    }
    public boolean canSubmit() { return phase == Phase.ANSWER && !answer.isEmpty(); }
    /** Benar berarti balapan langsung mulai; salah menyebut bagian yang perlu dicek. */
    public Wrong submit() {
        if (!canSubmit()) return typedWrong;
        boolean number = Integer.parseInt(answer) == question().expectedAnswer();
        boolean measured = question().unit().equals(unit);
        typedWrong = unit.isEmpty() ? Wrong.NO_UNIT : number ? measured ? Wrong.NONE : Wrong.UNIT
                : measured ? Wrong.NUMBER : Wrong.BOTH;
        if (typedWrong == Wrong.NONE) phase = Phase.RACE;
        return typedWrong;
    }
    public boolean numberWrong() { return typedWrong == Wrong.NUMBER || typedWrong == Wrong.BOTH; }
    public boolean unitWrong() { return typed && typedWrong != Wrong.NONE && typedWrong != Wrong.NUMBER; }
    /** Petunjuk segitiga hanya untuk soal yang tidak dipandu. */
    public boolean canHint() { return typed && (phase == Phase.PICK || phase == Phase.ANSWER); }

    // ---- balapan ----

    public boolean canPick() {
        return isWatching() ? phase != Phase.RACE : phase == Phase.PICK || round > 0 && phase == Phase.ANSWER;
    }
    public boolean choose(int racer) {
        if (!canPick() || racer < 0 || racer >= RACERS) return false;
        if (racer != pick) {
            pick = racer;
            answer = "";
            typedWrong = Wrong.NONE;
        }
        phase = firstStep();
        return true;
    }
    public boolean start() {
        if (phase != Phase.READY) return false;
        phase = Phase.RACE;
        return true;
    }
    public void finishRace() { if (phase == Phase.RACE) phase = Phase.RESULT; }
    /** Tetap benar setelah ronde terakhir ditutup. */
    public boolean isFinished() { return phase == Phase.RESULT || phase == Phase.COMPLETE; }
    public boolean won() { return isFinished() && (round == 0 || pick == winner()); }
    public String resultMessage() {
        if (!isFinished()) return "";
        if (round == 0) return "Lintasannya " + distance() + " m!";
        return won() ? BalapKarungSession.racerName(pick) + " juara 1!"
                : BalapKarungSession.racerName(winner()) + " sampai duluan";
    }
    /** Menang lanjut ke ronde berikutnya; kalah memilih jagoan lagi tanpa mengulang satuan. */
    public boolean advance() {
        if (phase != Phase.RESULT || isWatching()) return false;
        if (!won()) openRound(round);
        else if (round + 1 < ROUNDS) {
            unit = "";
            openRound(round + 1);
        } else phase = Phase.COMPLETE;
        return true;
    }

    /** Langkah 0 sampai 3. Balapan yang belum dilanjutkan dibuka lagi tepat sebelum mulai. */
    public String encode() {
        if (typed) return "TM1|" + round + '|' + (pick + 1) + '|' + (isComplete() ? 1 : 0) + '|' + answer + '|' + (unitIndex(unit) + 1);
        return "TJ2|" + round + '|' + (pick + 1) + '|' + (isComplete() ? 1 : 0) + '|' + (isSolved() ? 3 : collected);
    }
    /** Simpanan TJ1, saat jawabannya masih diketik, tetap pada ronde dan jagoannya tetapi hitungannya diulang. */
    public static TebakJuaraSession restore(String encoded) {
        TebakJuaraSession fresh = new TebakJuaraSession();
        if (encoded == null) return fresh;
        String[] fields = encoded.split("\\|", -1);
        boolean old = fields.length == 6 && "TJ1".equals(fields[0]);
        if (!old && (fields.length != 5 || !"TJ2".equals(fields[0]))) return fresh;
        int round = field(fields[1], ROUNDS - 1), pick = field(fields[2], RACERS) - 1;
        int complete = field(fields[3], 1), step = old ? 0 : field(fields[4], 3);
        if (round < 0 || pick < NO_PICK || complete < 0 || step < 0 || round == 0 && pick != GUIDE
                || pick == NO_PICK && step > 0) return fresh;
        TebakJuaraSession saved = new TebakJuaraSession();
        saved.openRound(round);
        saved.pick = pick;
        saved.collected = Math.min(2, step);
        if (complete == 1) {
            if (round != ROUNDS - 1 || pick != saved.winner() || !old && step != 3) return fresh;
            saved.collected = 2;
            saved.phase = Phase.COMPLETE;
        } else if (pick != NO_PICK) saved.phase = step == 3 ? Phase.READY : step == 2 ? Phase.CHOOSE : Phase.COLLECT;
        return saved;
    }
    public static TebakJuaraSession restoreTyped(String encoded) {
        TebakJuaraSession fresh = typed();
        if (encoded == null) return fresh;
        String[] fields = encoded.split("\\|", -1);
        if (fields.length != 6 || !"TM1".equals(fields[0]) || !digits(fields[4]) && !fields[4].isEmpty()) return fresh;
        int round = field(fields[1], ROUNDS - 1), pick = field(fields[2], RACERS) - 1;
        int complete = field(fields[3], 1), unit = field(fields[5], UNITS.length) - 1;
        if (round < 0 || pick < NO_PICK || complete < 0 || unit < -1 || round == 0 && pick != GUIDE
                || pick == NO_PICK && !fields[4].isEmpty()) return fresh;
        TebakJuaraSession saved = typed();
        saved.openRound(round);
        saved.pick = pick;
        saved.unit = unit < 0 ? "" : UNITS[unit];
        saved.answer = fields[4];
        if (complete == 1) {
            if (round != ROUNDS - 1 || pick != saved.winner()) return fresh;
            saved.phase = Phase.COMPLETE;
        } else if (pick != NO_PICK) saved.phase = Phase.ANSWER;
        return saved;
    }
    private static int unitIndex(String unit) {
        for (int i = 0; i < UNITS.length; i++) if (UNITS[i].equals(unit)) return i;
        return -1;
    }
    private static boolean digits(String text) {
        if (text == null || text.isEmpty() || text.length() > MAX_DIGITS) return false;
        for (int i = 0; i < text.length(); i++) if (text.charAt(i) < '0' || text.charAt(i) > '9') return false;
        return true;
    }
    /** Satu angka 0 sampai {@code maximum}; selain itu bernilai sangat kecil agar ditolak. */
    private static int field(String text, int maximum) {
        int value = text.length() == 1 ? text.charAt(0) - '0' : -1;
        return value >= 0 && value <= maximum ? value : Integer.MIN_VALUE + 1;
    }
}
