package id.nusmatika.dakon;

import android.app.Activity;
import android.content.Intent;

/** Peta dua level; tahap Niteni dan Nirokke berada di dalam Level 1. */
public final class PetakUmpetMapActivity extends LearningPathMapActivity {
    @Override protected LearningPathStore createLearningStore() { return new GeometryLevelStore(new PetakUmpetStore(this)); }
    @Override protected String courseTitle() { return "Petak Umpet"; }
    @Override protected int levelCount() { return 2; }
    @Override protected String levelTitle(int level) { return "Level " + (level + 1); }
    @Override protected String levelSubtitle(int level) { return level == 0 ? "Niteni dan Nirokke" : "Segera hadir"; }
    @Override protected String levelDescription(int level) { return level == 0 ? "Kenali bangun yang mengintip, lalu cari lagi di tempat persembunyian berbeda." : "Level ini sedang disiapkan."; }
    @Override protected String lockedLevelMessage(int level) { return "Level 2 sedang disiapkan dan belum bisa dimainkan."; }
    @Override protected Class<? extends Activity> lessonActivity() { return PetakUmpetActivity.class; }
    @Override protected Intent lessonIntent(int level) { return super.lessonIntent(level).putExtra("showStages", true); }
    @Override protected boolean hiddenShapeCourse() { return true; }
    @Override protected float nodeStep() { return 160f; }
}
