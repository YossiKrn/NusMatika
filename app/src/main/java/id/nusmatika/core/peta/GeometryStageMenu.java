package id.nusmatika.core.peta;

import android.app.Activity;

/** Keeps older showStages intents working with the shared preparation screen. */
public final class GeometryStageMenu {
    private final Activity activity;
    private final LearningCourse course;
    public GeometryStageMenu(Activity activity, boolean engklek) {
        this.activity = activity;
        course = engklek ? LearningCourse.ENGKLEK : LearningCourse.PETAK;
    }
    public void render() { LearningStageMenuActivity.show(activity, course); }
}
