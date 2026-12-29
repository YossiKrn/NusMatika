package id.nusmatika.feature.kelereng;

/** Geseran bidikan di Nirokke, dari arah yang melenceng ke kelereng merah. Koordinat papan. */
final class KelerengDrag {
    private static final double SLOP = 5;
    private final KelerengLesson lesson;
    private boolean ready, held, moved, snapped;
    private int page = -1;
    private double aim, grabX, grabY, downX, downY;
    /** Bagian peragaan yang sudah ditempuh, 0 sampai 1. */
    double demo;

    KelerengDrag(KelerengLesson lesson) { this.lesson = lesson; }

    /** Ronde baru mulai dari arah awalnya; ronde yang sama melanjutkan arah terakhir. */
    void sync() {
        boolean aiming = lesson.guide() == KelerengLesson.Guide.AIM;
        if (ready == aiming && page == lesson.page) return;
        ready = aiming;
        page = lesson.page;
        aim = lesson.current().aim;
        demo = 0;
        held = moved = snapped = false;
    }
    boolean active() { return ready; }
    boolean held() { return held; }
    boolean moved() { return moved; }
    boolean snapped() { return snapped; }
    double aim() { return at(demo); }

    /** Jalur dari arah sekarang (0) ke kelereng merah (1). */
    double pathX(double t) { return lesson.shot().startX + MarbleShot.START_DISTANCE * MarbleShot.cos(at(t)); }
    double pathY(double t) { return lesson.shot().startY - MarbleShot.START_DISTANCE * MarbleShot.sin(at(t)); }
    private double at(double t) { return aim + (lesson.current().station - aim) * t; }

    boolean grab(double x, double y) {
        demo = 0;
        if (!ready || Math.hypot(x - pathX(0), y - pathY(0)) > 28) return false;
        held = true;
        moved = snapped = false;
        downX = x; downY = y;
        grabX = pathX(0) - x; grabY = pathY(0) - y;
        return true;
    }
    /** Mengembalikan true tepat saat bidikan menempel di sasaran. */
    boolean move(double x, double y) {
        if (!held || !moved && Math.hypot(x - downX, y - downY) < SLOP) return false;
        moved = true;
        boolean before = snapped;
        int station = lesson.current().station;
        double bearing = MarbleShot.bearing(x + grabX - lesson.shot().startX, y + grabY - lesson.shot().startY);
        double off = Math.max(-60, Math.min(60, Math.IEEEremainder(bearing - station, 360)));
        snapped = Math.abs(off) <= 6;
        aim = snapped ? station : station + off;
        return snapped && !before;
    }
    /** Lepas. True bila sudah tepat di sasaran. */
    boolean drop() {
        held = false;
        return snapped;
    }
}
