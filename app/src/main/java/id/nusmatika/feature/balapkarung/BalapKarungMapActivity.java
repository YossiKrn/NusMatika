package id.nusmatika.feature.balapkarung;

import id.nusmatika.core.data.LearningPathStore;
import id.nusmatika.core.peta.LearningPathMapActivity;

import android.app.Activity;
import android.content.Intent;

/** Three 3N stages using the same path artwork as Dakon. */
public final class BalapKarungMapActivity extends LearningPathMapActivity {
    private static final String[] TITLES = {"Niteni", "Nirokke", "Nambahi"};
    @Override protected LearningPathStore createLearningStore() { return new BalapLearningStore(this); }
    @Override protected String courseTitle() { return "Balap Karung"; }
    @Override protected int levelCount() { return TITLES.length; }
    @Override protected String levelTitle(int level) { return TITLES[level]; }
    @Override protected Class<? extends Activity> lessonActivity() { return BalapKarungActivity.class; }
    @Override protected Intent lessonIntent(int level) {
        return level == BalapKarungSession.NIROKKE ? new Intent(this, TebakJuaraActivity.class) : super.lessonIntent(level);
    }
    @Override protected boolean sackRaceCourse() { return true; }
}
