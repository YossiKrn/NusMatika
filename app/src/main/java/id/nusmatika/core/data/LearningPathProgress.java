package id.nusmatika.core.data;

/** Maps stored 3N stages to preparation followed by Nambahi levels. */
public class LearningPathProgress implements LearningPathStore {
    public static final int NODE_COUNT = 3;
    private final LearningPathStore stages;
    private final int challenges;
    public LearningPathProgress(LearningPathStore stages, int challenges) {
        if (challenges < 1 || challenges > 2) throw new IllegalArgumentException("challenges");
        this.stages = stages;
        this.challenges = challenges;
    }
    public int lessonStage(int node) { return node > 0 && node <= challenges ? node + 1 : -1; }
    private boolean preparationComplete() { return stages.isCompleted(0) && stages.isCompleted(1); }
    @Override public int currentLevel() {
        if (!preparationComplete()) return 0;
        for (int node = 1; node <= challenges; node++) if (!isCompleted(node)) return node;
        return challenges;
    }
    @Override public boolean isUnlocked(int node) {
        return node == 0 || lessonStage(node) >= 0 && preparationComplete()
                && stages.isUnlocked(lessonStage(node));
    }
    @Override public boolean isCompleted(int node) {
        return node == 0 ? preparationComplete()
                : isUnlocked(node) && stages.isCompleted(lessonStage(node));
    }
    @Override public boolean hasSession(int node) {
        return node == 0 ? stages.hasSession(0) || stages.hasSession(1)
                : lessonStage(node) >= 0 && stages.hasSession(lessonStage(node));
    }
    @Override public boolean isSessionComplete(int node) {
        return node == 0 ? stages.isSessionComplete(0) && stages.isSessionComplete(1)
                : lessonStage(node) >= 0 && stages.isSessionComplete(lessonStage(node));
    }
    @Override public String progressTitle(int node) {
        if (node == 0) return "Niteni: " + stageProgress(0) + "\nNirokke: "
                + (stages.isUnlocked(1) ? stageProgress(1) : "Selesaikan Niteni dahulu");
        if (lessonStage(node) < 0) return "Segera hadir";
        return isSessionComplete(node) ? "Level " + node + " selesai"
                : stages.progressTitle(lessonStage(node));
    }
    private String stageProgress(int stage) {
        return stages.progressTitle(stage).replace("Level selesai", "Tahap selesai");
    }
    @Override public void restartSession(int node) {
        if (node == 0) {
            stages.restartSession(0);
            if (stages.isUnlocked(1)) stages.restartSession(1);
        } else if (isUnlocked(node)) stages.restartSession(lessonStage(node));
    }
}
