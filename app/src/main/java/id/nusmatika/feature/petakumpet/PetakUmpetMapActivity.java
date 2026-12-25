package id.nusmatika.feature.petakumpet;

import id.nusmatika.core.peta.LearningCourse;
import id.nusmatika.core.peta.LearningCourseMapActivity;

/** Course metadata for the shared learning map. */
public final class PetakUmpetMapActivity extends LearningCourseMapActivity {
    @Override protected LearningCourse course() { return LearningCourse.PETAK; }
}
