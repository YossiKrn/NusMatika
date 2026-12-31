package id.nusmatika.core.data;

/** Shared map progress contract; each game retains its own lesson data. */
public interface LearningPathStore {
    int currentLevel();
    boolean isUnlocked(int level);
    boolean isCompleted(int level);
    boolean hasSession(int level);
    boolean isSessionComplete(int level);
    String progressTitle(int level);
    void restartSession(int level);

    /** Kemajuan tetap tersimpan ketika siswa keluar di tengah sesi pengulangan. */
    default boolean readyToReplay(int level) {
        return isCompleted(level) && (!hasSession(level) || isSessionComplete(level));
    }

    /** Satu label untuk titik di peta, tombol saat diketuk dan pembaca layar. */
    default String mapAction(int level) {
        if (!isUnlocked(level)) return "Terkunci";
        if (readyToReplay(level)) return "Ulangi";
        if (level == 0 && !isCompleted(0)) return "Mulai";
        return "Lanjut";
    }
}
