package id.nusmatika.feature.awal;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.DakonArtwork;

import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Path;
import android.graphics.RectF;

/** Gerigi membulat abu-abu dengan bibir gelap seperti tombol dan kartu permainan. */
final class GearArtwork {
    private static final int FACE = 0xFF949494, LIP = 0xFF707070;
    private final Path shape = new Path();

    GearArtwork() {
        shape.addCircle(0, 0, 9.8f, Path.Direction.CW);
        Path tooth = new Path();
        tooth.addRoundRect(new RectF(-3.3f, -13.4f, 3.3f, -6), 2.2f, 2.2f, Path.Direction.CW);
        Matrix turn = new Matrix();
        for (int i = 0; i < 8; i++) {
            Path turned = new Path();
            turn.setRotate(i * 45);
            tooth.transform(turn, turned);
            shape.op(turned, Path.Op.UNION);
        }
    }
    void draw(Canvas canvas, DakonArtwork art, float x, float y, boolean pressed) {
        canvas.save();
        canvas.translate(x, y);
        canvas.save();
        canvas.translate(0, 2.6f);
        art.fill(LIP);
        canvas.drawPath(shape, art.paint);
        canvas.restore();
        canvas.translate(0, pressed ? 2 : 0);
        art.fill(FACE);
        canvas.drawPath(shape, art.paint);
        art.circle(canvas, 0, 0, 4.9f, LIP);
        art.circle(canvas, 0, .9f, 4, AppTheme.background());
        canvas.restore();
    }
}
