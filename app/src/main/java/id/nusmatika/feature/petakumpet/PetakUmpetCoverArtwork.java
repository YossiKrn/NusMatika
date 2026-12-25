package id.nusmatika.feature.petakumpet;

import id.nusmatika.core.ui.DakonArtwork;

import android.graphics.Canvas;
import android.graphics.Path;

/** Objek depan digambar setelah bangun, sehingga bangun benar-benar tertutup sebagian. */
final class PetakUmpetCoverArtwork {
    private final DakonArtwork art;
    PetakUmpetCoverArtwork(DakonArtwork art) { this.art = art; }

    void draw(Canvas canvas, int stage, int item) {
        canvas.save();
        PetakUmpetCatalog.Bounds full = PetakUmpetCatalog.sceneBounds(stage, item);
        PetakUmpetCatalog.Bounds peek = PetakUmpetHiding.visible(stage, item);
        canvas.clipOutRect(peek.left, peek.top, peek.right, peek.bottom);
        float left = full.left - 7, right = full.right + 7;
        float front = full.top + (full.bottom - full.top) * .45f;
        float bottom = full.bottom + 8;
        int kind = PetakUmpetHiding.cover(stage, item);
        if (kind == PetakUmpetHiding.BUSH) {
            art.round(canvas, left, front + 4, right - left, bottom - front, 12, 0xFF4C934F);
            art.circle(canvas, left + 12, front + 6, 12, 0xFF68A85B);
            art.circle(canvas, left + 25, front + 4, 14, 0xFF79B966);
            art.circle(canvas, right - 12, front + 12, 14, 0xFF5CA356);
            // Foliage on the left hides most of that edge; the upper-right corner remains visible.
            art.circle(canvas, left + 8, front - 5, 10, 0xFF68A85B);
            art.circle(canvas, right - 22, bottom - 1, 5, 0xFF8FC66D);
        } else if (kind == PetakUmpetHiding.GRASS) {
            art.round(canvas, left, front + 6, right - left, bottom - front, 6, 0xFF7EAD58);
            for (int blade = 0; blade < 8; blade++) {
                float x = left + blade * (right - left) / 7;
                path(canvas, 0xFF689C4E, x - 5, bottom, x + 1, front - (blade % 3) * 2,
                        x + 8, bottom);
            }
        } else if (kind == PetakUmpetHiding.POT) {
            path(canvas, 0xFFD78968, left + 3, front + 3, right - 3, front + 3,
                    right - 8, bottom, left + 8, bottom);
            art.round(canvas, left, front, right - left, 7, 3, 0xFFF1AD83);
            art.stroke(0xFFB86C52, 1.3f);
            canvas.drawLine(left + 12, front + 11, right - 12, front + 11, art.paint);
        } else {
            art.round(canvas, left, front + 4, right - left, 6, 2, 0xFFD7C999);
            for (int plank = 0; plank < 5; plank++) {
                float x = left + plank * (right - left - 9) / 4;
                art.round(canvas, x, front, 9, bottom - front, 3, 0xFFFFF6D7);
            }
            art.round(canvas, left - 2, front + 14, right - left + 4, 5, 1, 0xFFE3CFA0);
        }
        canvas.restore();
    }
    private void path(Canvas canvas, int color, float... points) {
        Path shape = new Path();
        shape.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) shape.lineTo(points[i], points[i + 1]);
        shape.close();
        art.fill(color);
        canvas.drawPath(shape, art.paint);
    }
}
