package id.nusmatika.feature.balapkarung;

/** Pure lesson-path state. Completion history survives replay of any unlocked node. */
public final class BalapLearningProgress {
    public static final int LEVEL_COUNT = 3;
    /** Level Nirokke memakai Tebak juaranya. */
    private static final int RACE = BalapKarungSession.NIROKKE;
    private final String[] snapshots = new String[LEVEL_COUNT];
    private int completedMask;
    /** Tiga balapan pembuka Nambahi, atau null bila belum dimulai. */
    private String typedRace;

    public BalapLearningProgress(String[] encodedSessions, int completed) { this(encodedSessions, completed, null); }
    public BalapLearningProgress(String[] encodedSessions, int completed, String typedRace) {
        if (typedRace != null) this.typedRace = TebakJuaraSession.restoreTyped(typedRace).encode();
        for (int level = 0; level < LEVEL_COUNT; level++) {
            if ((completed & (1 << level)) == 0) break;
            completedMask |= 1 << level;
        }

        if (encodedSessions != null) {
            for (int level = 0; level < Math.min(LEVEL_COUNT, encodedSessions.length); level++) {
                String encoded = encodedSessions[level];
                if (level == RACE) {
                    // Latihan Nirokke lama tidak dipakai lagi; Tebak juaranya mulai dari ronde pertama.
                    if (encoded != null && encoded.startsWith("TJ")) snapshots[level] = TebakJuaraSession.restore(encoded).encode();
                } else if (encoded != null && !encoded.isEmpty()) {
                    BalapKarungSession restored = BalapKarungSession.restoreForLevel(level, encoded);
                    // A damaged snapshot is treated as fresh, while earned unlocks remain.
                    snapshots[level] = restored.encode();
                }
            }
        }
    }

    public BalapKarungSession loadSession(int level) {
        requireLevel(level);
        return BalapKarungSession.restoreForLevel(level, snapshots[level]);
    }

    public void saveSession(BalapKarungSession session) {
        int level = session.getLevel(); requireLevel(level);
        if (!isUnlocked(level)) return;
        if (level != RACE) snapshots[level] = session.encode();
        if (session.isLevelComplete()) completedMask |= 1 << level;
    }

    public TebakJuaraSession loadRace() { return TebakJuaraSession.restore(snapshots[RACE]); }
    public TebakJuaraSession loadTypedRace() { return TebakJuaraSession.restoreTyped(typedRace); }
    /** Balapan Nambahi dikerjakan lebih dulu, kecuali soal ceritanya sudah terlanjur dimulai. */
    public boolean needsTypedRace() {
        return !loadTypedRace().isComplete()
                && loadSession(BalapKarungSession.NAMBAHI).encode().equals(BalapKarungSession.forLevel(BalapKarungSession.NAMBAHI).encode());
    }
    public String encodedTypedRace() { return typedRace; }
    public void saveRace(TebakJuaraSession session) {
        if (session.isTyped()) {
            if (isUnlocked(BalapKarungSession.NAMBAHI)) typedRace = session.encode();
            return;
        }
        if (!isUnlocked(RACE)) return;
        snapshots[RACE] = session.encode();
        if (session.isComplete()) completedMask |= 1 << RACE;
    }

    public void restartSession(int level) {
        requireLevel(level);
        if (level == BalapKarungSession.NAMBAHI) typedRace = null;
        if (isUnlocked(level)) snapshots[level] = level == RACE ? new TebakJuaraSession().encode()
                : BalapKarungSession.forLevel(level).encode();
    }

    public boolean hasSession(int level) { return validLevel(level)
            && (snapshots[level] != null || level == BalapKarungSession.NAMBAHI && typedRace != null); }
    public boolean isCompleted(int level) { return validLevel(level) && (completedMask & (1 << level)) != 0; }
    public boolean isSessionComplete(int level) { return hasSession(level)
            && (level == RACE ? loadRace().isComplete() : loadSession(level).isLevelComplete()); }
    public boolean isUnlocked(int level) {
        if (!validLevel(level)) return false;
        int previous = (1 << level) - 1;
        return (completedMask & previous) == previous;
    }
    public int currentLevel() {
        for (int level = 0; level < LEVEL_COUNT; level++) if (!isCompleted(level)) return level;
        return LEVEL_COUNT - 1;
    }
    public String progressTitle(int level) {
        requireLevel(level);
        if (!hasSession(level)) return "Siap dimulai";
        if (level == RACE) return loadRace().isComplete() ? "Level selesai"
                : "Ronde " + (loadRace().getRound() + 1) + " dari " + TebakJuaraSession.ROUNDS;
        BalapKarungSession session = loadSession(level);
        if (session.isLevelComplete()) return "Level selesai";
        if (level == BalapKarungSession.NAMBAHI)
            return "Soal " + (needsTypedRace() ? loadTypedRace().getRound() + 1 : TebakJuaraSession.ROUNDS + session.getIndex() + 1) + " dari 6";
        return session.isTriangleTutorial() ? session.isTriangleLineIntro() ? "Kenali garis JKW" : "Contoh JKW · " + (session.getTriangleExampleIndex() + 1) + "/3"
                : "Kenali balap karung";
    }
    public int getCompletedMask() { return completedMask; }
    public String encodedSession(int level) { requireLevel(level); return snapshots[level]; }

    private static boolean validLevel(int level) { return level >= 0 && level < LEVEL_COUNT; }
    private static void requireLevel(int level) {
        if (!validLevel(level)) throw new IllegalArgumentException("Unknown Balap Karung level");
    }
}
