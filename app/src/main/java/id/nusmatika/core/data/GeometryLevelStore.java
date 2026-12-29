package id.nusmatika.core.data;

/** Empat misi di peta. Nomor sesi lama tetap dipakai agar papan dan jawaban tersimpan. */
public final class GeometryLevelStore implements LearningPathStore {
    public static final int MISSION_COUNT = 4;
    private final LearningPathStore stages;
    // Batas awal tiap misi, diikuti batas akhir seluruh sesi.
    private final int[] starts;

    public static GeometryLevelStore petakUmpet(LearningPathStore stages) {
        // Niteni, Nirokke, huruf L + rumah, menara + istana.
        return new GeometryLevelStore(stages, 0, 1, 2, 4, 6);
    }
    public static GeometryLevelStore engklek(LearningPathStore stages) {
        return new GeometryLevelStore(stages, 0, 1, 2, 3, 4);
    }

    private GeometryLevelStore(LearningPathStore stages, int... starts) {
        this.stages = stages;
        this.starts = starts;
    }
    private boolean valid(int node) { return node >= 0 && node < MISSION_COUNT; }

    public int lessonStage(int node) {
        if (!valid(node)) return -1;
        for (int i = starts[node]; i < starts[node + 1]; i++) {
            if (!stages.isCompleted(i) || stages.hasSession(i) && !stages.isSessionComplete(i)) return i;
        }
        return starts[node];
    }
    @Override public int currentLevel() {
        for (int node = 0; node < MISSION_COUNT; node++) if (!isCompleted(node)) return node;
        return MISSION_COUNT - 1;
    }
    @Override public boolean isUnlocked(int node) {
        return valid(node) && stages.isUnlocked(starts[node]);
    }
    @Override public boolean isCompleted(int node) {
        if (!valid(node)) return false;
        for (int i = starts[node]; i < starts[node + 1]; i++) if (!stages.isCompleted(i)) return false;
        return true;
    }
    @Override public boolean hasSession(int node) {
        if (!isUnlocked(node)) return false;
        for (int i = starts[node]; i < starts[node + 1]; i++) {
            if (stages.hasSession(i) || stages.isCompleted(i)) return true;
        }
        return false;
    }
    @Override public boolean isSessionComplete(int node) {
        if (!isCompleted(node)) return false;
        for (int i = starts[node]; i < starts[node + 1]; i++) {
            if (stages.hasSession(i) && !stages.isSessionComplete(i)) return false;
        }
        return true;
    }
    @Override public String progressTitle(int node) {
        if (!isUnlocked(node)) return "Terkunci";
        return isSessionComplete(node) ? "Misi selesai" : stages.progressTitle(lessonStage(node));
    }
    @Override public void restartSession(int node) {
        if (!isUnlocked(node)) return;
        for (int i = starts[node]; i < starts[node + 1]; i++) {
            if (stages.isUnlocked(i)) stages.restartSession(i);
        }
    }
}
