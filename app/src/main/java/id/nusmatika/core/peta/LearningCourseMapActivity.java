package id.nusmatika.core.peta;

import id.nusmatika.core.data.GeometryLevelStore;
import id.nusmatika.core.data.LearningPathProgress;
import id.nusmatika.core.data.LearningPathStore;
import id.nusmatika.feature.engklek.EngklekCatalog;
import id.nusmatika.feature.petakumpet.PetakUmpetCatalog;

import android.app.Activity;
import android.content.Intent;

/** Peta geometri membuka setiap misi langsung, tanpa menu persiapan. */
public abstract class LearningCourseMapActivity extends LearningPathMapActivity {
    protected abstract LearningCourse course();
    private GeometryLevelStore missions;
    @Override protected LearningPathStore createLearningStore() {
        LearningPathStore stages = course().stages(this);
        if (!course().hasMissions()) return new LearningPathProgress(stages, course().challenges);
        missions = hiddenShapeCourse() ? GeometryLevelStore.petakUmpet(stages) : GeometryLevelStore.engklek(stages);
        return missions;
    }
    @Override protected String courseTitle() { return course().title; }
    @Override protected int levelCount() {
        return course().hasMissions() ? GeometryLevelStore.MISSION_COUNT : LearningPathProgress.NODE_COUNT;
    }
    @Override protected boolean preparationCourse() { return !course().hasMissions(); }
    @Override protected boolean showNodeLabels() { return true; }
    @Override protected String progressCaption(int node) {
        if (!course().hasMissions()) return super.progressCaption(node);
        return "MISI " + (node + 1) + " DARI " + levelCount();
    }
    @Override protected String levelTitle(int node) {
        if (hiddenShapeCourse()) return PetakUmpetCatalog.levelTitle(node);
        if (engklekCourse()) return EngklekCatalog.STAGES[node];
        return node == 0 ? "Tahap Belajar" : "Level " + node;
    }
    @Override protected String levelSubtitle(int node) {
        if (hiddenShapeCourse()) return node == 0 ? "Amati contoh Raka" : node == 1 ? "Ikuti Raka"
                : node == 2 ? "Huruf L dan rumah" : "Menara dan istana";
        if (engklekCourse()) return EngklekCatalog.SUBTITLES[node];
        if (node == 0) return "Niteni dan Nirokke";
        if (node > course().challenges) return "Segera hadir";
        return course() == LearningCourse.DAKON
                ? "Nambahi · " + (node == 1 ? "dua" : "tiga") + " bilangan" : "Nambahi";
    }
    @Override protected String levelDescription(int node) {
        if (hiddenShapeCourse() && node >= 2 && !missions.isSessionComplete(node)) {
            int stage = missions.lessonStage(node);
            if (stage == 3 || stage == 5) {
                return (stage == 3 ? "Huruf L sudah jadi! Sekarang susun rumah."
                        : "Menara sudah jadi! Sekarang susun istana.")
                        + " Hitung tiap jenis bangun dan tulis caramu.";
            }
        }
        if (course().hasMissions()) return node < 2 ? course().phaseDescription(node)
                : course().challengeDescription(node - 1);
        return node == 0 ? "Amati pada Niteni, lalu coba sendiri pada Nirokke."
                : course().challengeDescription(node);
    }
    @Override protected String lockedLevelMessage(int node) {
        if (course().hasMissions() && node > 0) {
            String previous = node == 3 ? "misi " + levelSubtitle(2) : levelTitle(node - 1);
            return "Selesaikan " + previous + " dulu, ya.";
        }
        return node > course().challenges ? "Level ini sedang disiapkan."
                : node == 1 ? "Selesaikan Niteni dan Nirokke pada Tahap Belajar terlebih dahulu."
                : "Selesaikan Level 1 terlebih dahulu.";
    }
    @Override protected Class<? extends Activity> lessonActivity() { return course().lesson; }
    @Override protected Intent lessonIntent(int node) {
        if (course().hasMissions()) return course().lessonIntent(this, missions.lessonStage(node));
        return node == 0 ? new Intent(this, LearningStageMenuActivity.class)
                .putExtra("course", course().name()) : course().lessonIntent(this, node + 1);
    }
    @Override protected boolean sackRaceCourse() { return course() == LearningCourse.BALAP; }
    @Override protected boolean hiddenShapeCourse() { return course() == LearningCourse.PETAK; }
    @Override protected boolean engklekCourse() { return course() == LearningCourse.ENGKLEK; }
    @Override protected float nodeStep() { return course().hasMissions() ? 156f : 160f; }
}
