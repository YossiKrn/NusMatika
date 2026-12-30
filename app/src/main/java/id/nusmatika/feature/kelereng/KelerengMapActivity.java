package id.nusmatika.feature.kelereng;

import id.nusmatika.core.data.LearningPathStore;
import id.nusmatika.core.peta.LearningPathMapActivity;

import android.app.Activity;

public final class KelerengMapActivity extends LearningPathMapActivity {
    private static final String[] TOPICS = {"Kelereng & jejak sudut", "Bidik dan ukur sudut", "Sudut berpasangan & LKPD", "Ukur & cari sudut sendiri"};
    @Override protected LearningPathStore createLearningStore() { return new KelerengStore(this); }
    @Override protected String courseTitle() { return "Kelereng"; }
    @Override protected int levelCount() { return KelerengLesson.STAGES.length; }
    @Override protected String levelTitle(int level) { return KelerengLesson.STAGES[level]; }
    @Override protected String levelSubtitle(int level) { return TOPICS[level]; }
    @Override protected Class<? extends Activity> lessonActivity() { return KelerengActivity.class; }
    @Override protected boolean marbleCourse() { return true; }
    @Override protected float nodeStep() { return 150f; }
}
