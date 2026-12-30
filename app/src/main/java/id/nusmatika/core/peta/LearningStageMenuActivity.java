package id.nusmatika.core.peta;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.data.LearningPathStore;
import id.nusmatika.feature.engklek.EngklekUi;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

/** Two preparation stages inside the bottom map node, separate from numbered levels. */
public final class LearningStageMenuActivity extends Activity {
    private static final String[] NAMES = {"Niteni", "Nirokke"};
    private LearningCourse course;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        try { course = LearningCourse.valueOf(getIntent().getStringExtra("course")); }
        catch (IllegalArgumentException | NullPointerException invalid) { finish(); }
    }
    @Override protected void onResume() {
        super.onResume();
        if (course != null) show(this, course);
    }
    static void show(Activity activity, LearningCourse course) {
        // Tautan lama ke layar persiapan kini mengarah ke misi terpisah.
        if (course.hasMissions()) {
            course.openMap(activity);
            return;
        }
        LearningPathStore stages = course.stages(activity);
        LinearLayout page = EngklekUi.column(activity);
        EngklekUi.add(page, EngklekUi.button(activity, "‹ Peta " + course.title,
                () -> course.openMap(activity)), 0);
        EngklekUi.add(page, EngklekUi.text(activity, course.title + " · Tahap Belajar", 26, true), 20);
        EngklekUi.add(page, EngklekUi.text(activity,
                "Amati pada Niteni, lalu coba sendiri pada Nirokke sebelum masuk Level 1.", 17, false), 8);
        for (int stage = 0; stage < NAMES.length; stage++) {
            final int selected = stage;
            LinearLayout card = EngklekUi.column(activity);
            card.setBackground(EngklekUi.background(AppTheme.pick(0xFFF3F8EC, AppTheme.surface()), AppTheme.pick(0xFFD8E7C7, AppTheme.line()), activity));
            EngklekUi.add(card, EngklekUi.text(activity, NAMES[stage], 23, true), 0);
            EngklekUi.add(card, EngklekUi.text(activity, course.phaseDescription(stage), 16, false), 8);
            boolean available = stages.isUnlocked(stage);
            EngklekUi.add(card, EngklekUi.text(activity, available
                    ? stages.progressTitle(stage).replace("Level selesai", "Tahap selesai")
                    : "Selesaikan Niteni lebih dahulu.", 14, false), 8);
            String action = stages.isSessionComplete(stage) ? "Ulangi " + NAMES[stage]
                    : stages.hasSession(stage) ? "Lanjutkan " + NAMES[stage] : "Mulai " + NAMES[stage];
            Button button = EngklekUi.button(activity, available ? action : "Nirokke terkunci", () -> {
                if (stages.isSessionComplete(selected)) stages.restartSession(selected);
                activity.startActivity(course.lessonIntent(activity, selected));
            });
            button.setEnabled(available);
            button.setAlpha(available ? 1f : .45f);
            EngklekUi.add(card, button, 14);
            EngklekUi.add(page, card, 18);
        }
        if (stages.isCompleted(0) && stages.isCompleted(1)) {
            EngklekUi.add(page, EngklekUi.text(activity,
                    "Tahap Belajar selesai! Level 1 · Nambahi sudah terbuka.", 17, true), 20);
            EngklekUi.add(page, EngklekUi.button(activity, "Ke peta level",
                    () -> course.openMap(activity)), 12);
        }
        EngklekUi.install(activity, page);
    }
}
