package id.nusmatika.feature.petakumpet;

/** Kemajuan tiap tahap. Menonton contoh tidak pernah menambah inventaris latihan siswa. */
public final class PetakUmpetSession {
    public enum Feedback { NONE, FOUND, MISS, INVALID, INCORRECT, CORRECT }
    public static final int REASON_LIMIT = 240;
    private static final int COUNT = PetakUmpetCatalog.ITEM_COUNT;
    private static final int ALL = PetakUmpetCatalog.ALL_ITEMS;
    private final int level;
    private int foundMask, built;
    private boolean counting, assembled, complete;
    private final PetakUmpetCatalog.Kind[] kinds;
    private final String[] answers = new String[PetakUmpetCatalog.Kind.values().length];
    private String practiceAnswer = "", reason = "";
    private String legacyCompletion;
    private Feedback feedback = Feedback.NONE;

    public PetakUmpetSession(int level) {
        if (level < 0 || level >= PetakUmpetCatalog.LEVEL_COUNT)
            throw new IllegalArgumentException("Tahap Petak Umpet");
        this.level = level;
        kinds = PetakUmpetCatalog.kinds(level);
        java.util.Arrays.fill(answers, "");
    }

    public int getLevel() { return level; }
    public int getFoundMask() { return foundMask; }
    public int built() { return built; }
    public boolean isComplete() { return complete; }
    public boolean isAssembled() { return assembled; }
    public boolean isCounting() { return counting; }
    public boolean isDemo() { return level == 0; }
    boolean allowsFreeSearch() { return level >= 2; }
    public boolean isSearch() { return !complete && foundMask != ALL; }
    public boolean isBuilding() { return level < 2 && !complete && foundMask == ALL && built < COUNT; }
    public boolean showsMarkers() { return isDemo() && isSearch(); }
    public boolean isFound(int item) {
        return PetakUmpetCatalog.validItem(item) && (foundMask & (1 << item)) != 0;
    }
    public int foundCount() { return Integer.bitCount(foundMask); }
    public int foundCount(PetakUmpetCatalog.Kind kind) { return PetakUmpetCatalog.count(level, kind, foundMask); }
    public Feedback getFeedback() { return feedback; }
    public String getAnswer(PetakUmpetCatalog.Kind kind) { return answers[kind.ordinal()]; }
    public String getPracticeAnswer() { return practiceAnswer; }
    public String getReason() { return reason; }

    // Pada Nambahi, bangun berikutnya hanya saran saat anak meminta petunjuk.
    int nextItem() {
        if (isSearch()) for (int i = 0; i < COUNT; i++) if (!isFound(i)) return i;
        return -1;
    }

    boolean nextExample() {
        if (!isDemo() || complete) return false;
        if (isSearch()) foundMask |= 1 << nextItem();
        else if (isBuilding()) built++;
        else return false;
        return true;
    }

    public boolean find(int item) {
        if (isDemo() || !isSearch()) return false;
        if (!PetakUmpetCatalog.validItem(item) || isFound(item)
                || (!allowsFreeSearch() && item != nextItem())) {
            feedback = Feedback.MISS;
            return false;
        }
        foundMask |= 1 << item;
        feedback = Feedback.FOUND;
        return true;
    }

    boolean placeGuided(PetakUmpetAssemblyModel model, int item, int x, int y) {
        if (level != 1 || !isBuilding() || model.placedCount() != built) return false;
        PetakUmpetGuide.Step step = PetakUmpetGuide.step(built);
        if (!step.matches(model, item, x, y) || !model.place(item, x, y)) return false;
        built++;
        model.selected = isBuilding() ? PetakUmpetGuide.step(built).item : -1;
        return true;
    }

    boolean beginCounting(PetakUmpetAssemblyModel model) {
        if (level < 2 || complete || counting || isSearch() || model.level != level || !model.isSolved()) return false;
        counting = true;
        return true;
    }

    // Menggeser keping tidak mengubah jumlah tiap jenis bangun. Simpan draf,
    // tetapi periksa lagi susunannya sebelum membuka formulir.
    void returnToBoard() {
        if (!canEdit()) return;
        counting = false;
        feedback = Feedback.NONE;
    }

    void editLayout() {
        if (level < 2 || complete) return;
        counting = assembled = false;
        java.util.Arrays.fill(answers, "");
        reason = "";
        feedback = Feedback.NONE;
    }

    boolean canEdit() { return level >= 2 && counting && !assembled && !complete; }
    private boolean canReview() { return level == 1 && built == COUNT && !complete; }

    private static boolean input(String text) {
        return text != null && text.length() <= 2 && text.matches("[0-9]*");
    }
    public void setPracticeAnswer(String text) {
        if (!canReview() || !input(text)) return;
        practiceAnswer = text;
        feedback = Feedback.NONE;
    }
    public void setAnswer(PetakUmpetCatalog.Kind kind, String text) {
        if (!canEdit() || !input(text) || foundCount(kind) == 0) return;
        answers[kind.ordinal()] = text;
        feedback = Feedback.NONE;
    }
    public void setReason(String text) {
        if (!(canReview() || canEdit()) || text == null || text.length() > REASON_LIMIT) return;
        reason = text;
        feedback = Feedback.NONE;
    }
    // Periksa bahwa ada uraian singkat. Isi alasan terbuka dibahas bersama guru.
    public boolean hasReason() {
        int words = 0, letters = 0;
        boolean inWord = false;
        for (int i = 0; i < reason.length(); i++) {
            char ch = reason.charAt(i);
            boolean part = Character.isLetterOrDigit(ch);
            if (part && !inWord) words++;
            if (Character.isLetter(ch)) letters++;
            inWord = part;
        }
        return words >= 2 && letters >= 2;
    }
    boolean hasAnswer() {
        if (level == 1) return !practiceAnswer.isEmpty();
        if (level < 2) return false;
        for (PetakUmpetCatalog.Kind kind : kinds) if (getAnswer(kind).isEmpty()) return false;
        return true;
    }

    Feedback checkAnswers() {
        if (!canEdit()) return feedback;
        if (!hasAnswer() || !hasReason()) feedback = Feedback.INVALID;
        else feedback = answersCorrect() ? Feedback.CORRECT : Feedback.INCORRECT;
        return feedback;
    }

    boolean assemble(PetakUmpetAssemblyModel model) {
        if (!canEdit() || feedback != Feedback.CORRECT || model.level != level || !model.isSolved()) return false;
        assembled = true;
        return true;
    }

    boolean finishPractice(int upright) {
        if (!canReview() || !hasReason() || !hasAnswer()
                || upright != Integer.parseInt(practiceAnswer) || upright != PetakUmpetGuide.uprightCount())
            return false;
        complete = true;
        return true;
    }

    public boolean finish() {
        if (level == 1 || complete || (level < 2 ? foundMask != ALL || built != COUNT : !assembled)) return false;
        complete = true;
        return true;
    }

    PetakUmpetCatalog.Kind countToReview() {
        for (PetakUmpetCatalog.Kind kind : kinds) {
            if (getAnswer(kind).isEmpty()) return kind;
        }
        for (PetakUmpetCatalog.Kind kind : kinds) {
            if (Integer.parseInt(getAnswer(kind)) != foundCount(kind)) return kind;
        }
        return null;
    }

    private boolean answersCorrect() {
        return level >= 2 && countToReview() == null;
    }

    /** PU4 menyimpan juga isian sebagian dan alasan, termasuk pemisah dan baris baru. */
    public String encode() {
        // Simpan kelulusan lama tanpa mengarang alasan yang belum pernah ditulis.
        if (legacyCompletion != null) return legacyCompletion;
        StringBuilder data = new StringBuilder("PU4|").append(level).append('|').append(foundMask)
                .append('|').append(built).append('|').append(counting ? 1 : 0)
                .append('|').append(assembled ? 1 : 0).append('|').append(complete ? 1 : 0)
                .append('|').append(practiceAnswer).append('|').append(hex(reason));
        for (String answer : answers) data.append('|').append(answer);
        return data.toString();
    }

    public static PetakUmpetSession restore(int level, String encoded) {
        PetakUmpetSession fresh = new PetakUmpetSession(level);
        if (encoded == null || encoded.length() > 4 * REASON_LIMIT + 100) return fresh;
        String[] f = encoded.split("\\|", -1);
        if (f.length < 2) return fresh;
        try {
            if (number(f[1], PetakUmpetCatalog.LEVEL_COUNT - 1) != level) return fresh;
            PetakUmpetSession s = new PetakUmpetSession(level);
            if ("PU4".equals(f[0])) {
                if (f.length != 9 + s.answers.length) return fresh;
                s.foundMask = number(f[2], ALL);
                s.built = number(f[3], COUNT);
                s.counting = number(f[4], 1) == 1;
                s.assembled = number(f[5], 1) == 1;
                s.complete = number(f[6], 1) == 1;
                if (!input(f[7])) return fresh;
                s.practiceAnswer = f[7];
                s.reason = unhex(f[8]);
                for (PetakUmpetCatalog.Kind kind : PetakUmpetCatalog.Kind.values()) {
                    String value = f[9 + kind.ordinal()];
                    if (!input(value) || !value.isEmpty() &&
                            (level < 2 || s.foundMask != ALL || s.foundCount(kind) == 0)) return fresh;
                    s.answers[kind.ordinal()] = value;
                }
                if (!s.validSnapshot()) return fresh;
            } else {
                if (!s.loadLegacy(f)) return fresh;
                if (s.complete) s.legacyCompletion = encoded;
            }
            if (s.assembled) s.feedback = Feedback.CORRECT;
            return s;
        } catch (IllegalArgumentException invalid) { return fresh; }
    }

    private boolean validSnapshot() {
        if (level < 2) {
            if (assembled || counting || built > 0 && foundMask != ALL || complete && built != COUNT)
                return false;
            if (isDemo() || built < COUNT) return practiceAnswer.isEmpty() && reason.isEmpty();
            return !complete || hasReason() && hasAnswer() && Integer.parseInt(practiceAnswer) == PetakUmpetGuide.uprightCount();
        }
        if (built != 0 || !practiceAnswer.isEmpty() || complete && !assembled) return false;
        if (!counting) return !assembled && (foundMask == ALL || reason.isEmpty());
        return foundMask == ALL && (!assembled || answersCorrect() && hasReason());
    }

    private boolean loadLegacy(String[] f) {
        boolean first = f.length == 7 && "PU1".equals(f[0]);
        boolean searched = level == 2 && f.length == 9 && "PU3".equals(f[0]);
        if (level > 2 || !(first || searched || f.length == 9 && "PU2".equals(f[0]))) return false;
        foundMask = number(f[2], ALL);
        String blocks = unhex(f[3]), cubes = unhex(f[4]);
        assembled = number(f[5], 1) == 1;
        complete = number(f[6], 1) == 1;
        if (!first) {
            built = number(f[7], COUNT);
            counting = number(f[8], 1) == 1;
        }
        if (level < 2) {
            if (first && complete) built = COUNT;
            return !assembled && !counting && blocks.isEmpty() && cubes.isEmpty()
                    && (built == 0 || foundMask == ALL) && (!complete || built == COUNT);
        }
        if (built != 0 || complete && !assembled || foundMask != ALL && (!searched || counting || assembled)
                || blocks.isEmpty() != cubes.isEmpty()) return false;
        if (!blocks.isEmpty()) {
            number(blocks, COUNT);
            number(cubes, COUNT);
            answers[PetakUmpetCatalog.Kind.BALOK.ordinal()] = blocks;
            answers[PetakUmpetCatalog.Kind.KUBUS.ordinal()] = cubes;
        }
        if (assembled && !answersCorrect()) return false;
        if (first) {
            counting = assembled;
            if (!complete) java.util.Arrays.fill(answers, "");
        }
        if (!counting && (assembled || hasAnswer())) return false;
        if (!complete) assembled = false;
        // Sebelum PU3, inventaris Nambahi terisi otomatis. Pertahankan hitungan yang sudah dimulai.
        if (!searched && !counting) foundMask = 0;
        return true;
    }

    private static int number(String text, int maximum) {
        if (text.isEmpty() || text.length() > 2) throw new IllegalArgumentException();
        int n = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') throw new IllegalArgumentException();
            n = n * 10 + (c - '0');
        }
        if (n > maximum) throw new IllegalArgumentException();
        return n;
    }

    private static String hex(String text) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            String digits = Integer.toHexString(text.charAt(i));
            out.append("0000", 0, 4 - digits.length()).append(digits);
        }
        return out.toString();
    }

    private static String unhex(String text) {
        if (text.length() % 4 != 0 || text.length() > 4 * REASON_LIMIT || !text.matches("[0-9a-fA-F]*"))
            throw new IllegalArgumentException();
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i += 4)
            out.append((char) Integer.parseInt(text.substring(i, i + 4), 16));
        return out.toString();
    }
}
