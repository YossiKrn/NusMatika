package id.nusmatika.dakon;

import android.app.Activity;

/** Keeps older showStages intents working with the shared preparation screen. */
final class GeometryStageMenu {
    private final Activity activity;
    private final LearningCourse course;
    GeometryStageMenu(Activity activity, boolean engklek) {
        this.activity = activity;
        course = engklek ? LearningCourse.ENGKLEK : LearningCourse.PETAK;
    }
    void render() { LearningStageMenuActivity.show(activity, course); }
}
