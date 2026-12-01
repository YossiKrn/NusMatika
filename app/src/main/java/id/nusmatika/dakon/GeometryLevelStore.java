package id.nusmatika.dakon;

/** Adapter peta: dua level; Level 1 memuat dua tahap, Level 2 belum diterbitkan. */
public final class GeometryLevelStore implements LearningPathStore {
    private final LearningPathStore stages;

    public GeometryLevelStore(LearningPathStore stages) { this.stages = stages; }
    @Override public int currentLevel() { return 0; }
    @Override public boolean isUnlocked(int level) { return level == 0; }
    @Override public boolean isCompleted(int level) {
        return level == 0 && stages.isCompleted(0) && stages.isCompleted(1);
    }
    @Override public boolean hasSession(int level) {
        return level == 0 && (stages.hasSession(0) || stages.hasSession(1));
    }
    @Override public boolean isSessionComplete(int level) {
        return level == 0 && stages.isSessionComplete(0) && stages.isSessionComplete(1);
    }
    @Override public String progressTitle(int level) {
        if (level != 0) return "Segera hadir";
        return "Niteni: " + stages.progressTitle(0).replace("Level selesai", "Tahap selesai") + "\nNirokke: "
                + stages.progressTitle(1).replace("Level selesai", "Tahap selesai");
    }
    @Override public void restartSession(int level) {
        if (level != 0) return;
        stages.restartSession(0);
        if (stages.isUnlocked(1)) stages.restartSession(1);
    }
}
