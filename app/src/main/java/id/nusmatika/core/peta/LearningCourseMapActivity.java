package id.nusmatika.core.peta;

import id.nusmatika.core.data.LearningPathProgress;
import id.nusmatika.core.data.LearningPathStore;
import id.nusmatika.feature.petakumpet.PetakUmpetCatalog;

import android.app.Activity;
import android.content.Intent;

/** Satu jalur bersama. Jika tahap ditampilkan terpisah, nomor simpul sama dengan nomor sesi. */
public abstract class LearningCourseMapActivity extends LearningPathMapActivity {
    protected abstract LearningCourse course();
    private boolean separateStages() { return course() == LearningCourse.PETAK; }
    @Override protected LearningPathStore createLearningStore() {
        if (separateStages()) return course().stages(this);
        return new LearningPathProgress(course().stages(this), course().challenges);
    }
    @Override protected String courseTitle() { return course().title; }
    @Override protected int levelCount() {
        return separateStages() ? course().challenges + 2 : LearningPathProgress.NODE_COUNT;
    }
    @Override protected boolean preparationCourse() { return !separateStages(); }
    @Override protected boolean showNodeLabels() { return true; }
    @Override protected String progressCaption(int node) {
        if (!separateStages()) return super.progressCaption(node);
        return node < 2 ? "TAHAP BELAJAR " + (node + 1) + " DARI 2"
                : "LEVEL " + (node - 1) + " DARI " + course().challenges;
    }
    @Override protected String levelTitle(int node) {
        if (separateStages()) return PetakUmpetCatalog.levelTitle(node);
        return node == 0 ? "Tahap Belajar" : "Level " + node;
    }
    @Override protected String levelSubtitle(int node) {
        if (separateStages()) return node == 0 ? "Amati contoh Raka" : node == 1 ? "Ikuti Raka"
                : "Susun " + PetakUmpetCatalog.title(node);
        if (node == 0) return "Niteni dan Nirokke";
        if (node > course().challenges) return "Segera hadir";
        return course() == LearningCourse.DAKON
                ? "Nambahi · " + (node == 1 ? "dua" : "tiga") + " bilangan" : "Nambahi";
    }
    @Override protected String levelDescription(int node) {
        if (separateStages()) return node < 2 ? course().phaseDescription(node)
                : course().challengeDescription(node - 1);
        return node == 0 ? "Amati pada Niteni, lalu coba sendiri pada Nirokke."
                : course().challengeDescription(node);
    }
    @Override protected String lockedLevelMessage(int node) {
        if (separateStages() && node > 0) return "Selesaikan " + levelTitle(node - 1) + " dulu, ya.";
        return node > course().challenges ? "Level ini sedang disiapkan."
                : node == 1 ? "Selesaikan Niteni dan Nirokke pada Tahap Belajar terlebih dahulu."
                : "Selesaikan Level 1 terlebih dahulu.";
    }
    @Override protected Class<? extends Activity> lessonActivity() { return course().lesson; }
    @Override protected Intent lessonIntent(int node) {
        if (separateStages()) return course().lessonIntent(this, node);
        return node == 0 ? new Intent(this, LearningStageMenuActivity.class)
                .putExtra("course", course().name()) : course().lessonIntent(this, node + 1);
    }
    @Override protected boolean sackRaceCourse() { return course() == LearningCourse.BALAP; }
    @Override protected boolean hiddenShapeCourse() { return course() == LearningCourse.PETAK; }
    @Override protected boolean engklekCourse() { return course() == LearningCourse.ENGKLEK; }
    @Override protected float nodeStep() { return 160f; }
}
