package id.nusmatika.feature.dakon;

import id.nusmatika.core.data.LearningPathStore;
import id.nusmatika.core.peta.LearningPathMapActivity;

import android.app.Activity;

/** Dakon metadata over the shared approved learning path. */
public final class DakonMapActivity extends LearningPathMapActivity {
    @Override protected boolean useTariOnMap() { return true; }
    @Override protected LearningPathStore createLearningStore() { return new DakonLearningStore(this); }
    @Override protected String courseTitle() { return "Dakon"; }
    @Override protected int levelCount() { return DakonMapCatalog.count(); }
    @Override protected String levelTitle(int level) { return DakonMapCatalog.title(level); }
    @Override protected String levelSubtitle(int level) { return DakonMapCatalog.subtitle(level); }
    @Override protected Class<? extends Activity> lessonActivity() { return DakonLearningActivity.class; }
}
