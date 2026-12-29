package id.nusmatika.feature.kelereng;

/** Equal circles on the playing field. Angles increase counterclockwise from the right. */
final class MarbleShot {
    static final double X = 160, Y = 112, R = 9, START_DISTANCE = 94;
    final double startX, startY, inX, inY, contactX, contactY;
    final double normalX, normalY, endX, endY, blueEndX, blueEndY, travel;
    final boolean hit;
    final int degrees;

    MarbleShot(double station, double aim) {
        startX = X - START_DISTANCE * cos(station);
        startY = Y + START_DISTANCE * sin(station);
        double aimedX = cos(aim), aimedY = -sin(aim);
        double dx = X - startX, dy = Y - startY;
        double along = dx * aimedX + dy * aimedY;
        double offset = dx * aimedY - dy * aimedX;
        double chord = 4 * R * R - offset * offset;
        hit = along > 0 && chord > 0;
        if (hit) {
            double rawDistance = along - Math.sqrt(chord);
            double rawNormal = bearing(dx - aimedX * rawDistance, dy - aimedY * rawDistance);
            // Aim assistance uses the same 5° divisions as the protractor. Recompute
            // the contact point as well, so the preview, impact and outgoing ray agree.
            double snapped = 5 * Math.round(rawNormal / 5);
            double relative = Math.IEEEremainder(snapped - station, 360);
            double normalAngle = station + Math.max(-75, Math.min(75, relative));
            normalX = cos(normalAngle); normalY = -sin(normalAngle);
            contactX = X - 2 * R * normalX; contactY = Y - 2 * R * normalY;
            double length = Math.hypot(contactX - startX, contactY - startY);
            inX = (contactX - startX) / length; inY = (contactY - startY) / length;
        } else {
            inX = aimedX; inY = aimedY;
            double path = Math.min(toEdge(startX, inX, R + 2, 320 - R - 2),
                    toEdge(startY, inY, R + 2, 226 - R - 2));
            contactX = startX + inX * path; contactY = startY + inY * path;
            normalX = 0; normalY = 0;
        }
        double projected = Math.max(0, inX * normalX + inY * normalY);
        // Berhenti sebelum skala busur supaya garisnya tidak tertutup.
        travel = 70 * projected;
        endX = X + travel * normalX;
        endY = Y + travel * normalY;
        blueEndX = contactX + (hit ? 45 * (inX - projected * normalX) : 0);
        blueEndY = contactY + (hit ? 45 * (inY - projected * normalY) : 0);
        degrees = (int) Math.round(Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, normalX)))));
    }

    static double cos(double degrees) { return Math.cos(Math.toRadians(degrees)); }
    static double sin(double degrees) { return Math.sin(Math.toRadians(degrees)); }
    static double bearing(double dx, double dy) { return Math.toDegrees(Math.atan2(-dy, dx)); }

    private static double toEdge(double start, double direction, double low, double high) {
        if (Math.abs(direction) < 1e-8) return Double.POSITIVE_INFINITY;
        return ((direction > 0 ? high : low) - start) / direction;
    }
}
