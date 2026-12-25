package id.nusmatika.core.data;

/** Compatibility adapter; existing stored stage numbers stay unchanged. */
public final class GeometryLevelStore extends LearningPathProgress {
    public GeometryLevelStore(LearningPathStore stages) { super(stages, 1); }
}
