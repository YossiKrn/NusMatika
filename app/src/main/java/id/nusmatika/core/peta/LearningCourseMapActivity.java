package id.nusmatika.core.peta;

import id.nusmatika.core.data.LearningPathProgress;
import id.nusmatika.core.data.LearningPathStore;

import android.app.Activity;
import android.content.Intent;

/** The same preparation, level numbers and padlocks on all four maps. */
public abstract class LearningCourseMapActivity extends LearningPathMapActivity {
    protected abstract LearningCourse course();
    @Override protected LearningPathStore createLearningStore() {
        return new LearningPathProgress(course().stages(this), course().challenges);
    }
    @Override protected String courseTitle() { return course().title; }
    @Override protected int levelCount() { return LearningPathProgress.NODE_COUNT; }
    @Override protected boolean preparationCourse() { return true; }
    @Override protected String levelTitle(int node) { return node == 0 ? "Tahap Belajar" : "Level " + node; }
    @Override protected String levelSubtitle(int node) {
        if (node == 0) return "Niteni dan Nirokke";
        if (node > course().challenges) return "Segera hadir";
        return course() == LearningCourse.DAKON
                ? "Nambahi · " + (node == 1 ? "dua" : "tiga") + " bilangan" : "Nambahi";
    }
    @Override protected String levelDescription(int node) {
        return node == 0 ? "Amati pada Niteni, lalu coba sendiri pada Nirokke."
                : course().challengeDescription(node);
    }
    @Override protected String lockedLevelMessage(int node) {
        return node > course().challenges ? "Level ini sedang disiapkan."
                : node == 1 ? "Selesaikan Niteni dan Nirokke pada Tahap Belajar terlebih dahulu."
                : "Selesaikan Level 1 terlebih dahulu.";
    }
    @Override protected Class<? extends Activity> lessonActivity() { return course().lesson; }
    @Override protected Intent lessonIntent(int node) {
        return node == 0 ? new Intent(this, LearningStageMenuActivity.class)
                .putExtra("course", course().name()) : course().lessonIntent(this, node + 1);
    }
    @Override protected boolean sackRaceCourse() { return course() == LearningCourse.BALAP; }
    @Override protected boolean hiddenShapeCourse() { return course() == LearningCourse.PETAK; }
    @Override protected boolean engklekCourse() { return course() == LearningCourse.ENGKLEK; }
    @Override protected float nodeStep() { return 160f; }
}
