package id.nusmatika.core.karakter;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.path;
import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.shape;

/** Rani duduk bersila dan melipat topi kertas khusus di samping petunjuk Engklek. */
final class RaniOrigamiArtwork {
    private static final Path KNEES = path("M-19 -4 C-37 -13 -45 7 -31 15 "
            + "Q-3 31 29 16 C46 7 36 -14 16 -4Z");
    private static final Path SHIN = path("M-35 7 Q-30 -1 -20 4 Q-1 12 18 9 "
            + "L21 20 Q-11 26 -29 16 Q-34 12 -35 7Z");
    private static final Path SHEET = path("M0 0 L28 28 L-28 28Z");
    private static final Path STAR = path("M0 -8 Q1 -1 6 0 Q1 1 0 8 Q-1 1 -6 0 Q-1 -1 0 -8Z");
    private final RaniArtwork rani = new RaniArtwork();
    private final RaniPaperMotion pose = new RaniPaperMotion();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path flap = new Path();

    RaniOrigamiArtwork() {
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    void draw(Canvas c, RectF bounds, long elapsed, boolean reduced) {
        pose.set(elapsed, reduced);
        float scale = Math.min(bounds.width() / 110, bounds.height() / 154);
        int saved = c.save();
        c.translate(bounds.centerX(), bounds.centerY() + 47 * scale);
        c.scale(-scale, scale);
        c.drawOval(-36, 18, 36, 27, fill(0x28432456));
        shape(c, paint, KNEES, 0xFF5C43AD);
        rani.shoe(c, -25, 13, 8);
        shape(c, paint, SHIN, 0xFF8064D7);
        c.save();
        c.scale(-1, 1);
        rani.shoe(c, -22, 15, 10);
        c.restore();

        c.translate(0, pose.breath - 2 * pose.show);
        rani.shirt(c);
        c.save();
        c.translate(-2 - 3 * pose.lean, -65 - 3 * pose.show);
        c.rotate(4 - 7 * pose.lean + 4 * pose.show);
        rani.head(c, 1 - pose.show, pose.shut, .65f * pose.show, 4 * pose.lean, pose.breath);
        c.restore();

        // Kertas dan kedua tangan bergerak dalam koordinat yang sama agar sudutnya tetap terjepit.
        c.translate(-2, -31 - 7 * pose.show);
        c.rotate(5 * pose.lean - 3 * pose.show);
        for (int side = -1; side <= 1; side += 2) {
            float shoulder = 7 * pose.show;
            line(c, side * 25, 11 + shoulder, side * 34, 21, 12, 0xFFF49752);
            line(c, side * 14, shoulder, side * 25, 11 + shoulder, 17, 0xFF008E83);
            line(c, side * 14, shoulder, side * 24, 9 + shoulder, 15, 0xFF0BB59E);
        }
        shape(c, paint, SHEET, 0xFFA9E7FF);
        corner(c, -1, pose.left);
        corner(c, 1, pose.right);
        float edge = pose.rim;
        c.drawRect(-28, Math.min(edge, 28), 28, Math.max(edge, 28),
                fill(edge < 28 ? 0xFF328CDC : 0xFF60BBF3));
        line(c, -28, 28, 28, 28, 1.6f, 0xFF2368A7);
        line(c, -28, edge, 28, edge, 1.6f, 0xFFF1FBFF);
        hand(c, -1, pose.left);
        hand(c, 1, pose.right);
        if (pose.spark > 0) {
            c.translate(-37, -1);
            c.scale(pose.spark, pose.spark);
            shape(c, paint, STAR, 0xFFFFCA32);
        }
        c.restoreToCount(saved);
    }

    private void corner(Canvas c, int side, RaniPaperMotion.Corner tip) {
        float x = side * tip.x;
        boolean turned = tip.x < 14;
        flap.rewind();
        flap.moveTo(0, 0);
        flap.lineTo(x, tip.y);
        flap.lineTo(side * 28, 28);
        flap.close();
        int paper = side < 0 ? 0xFFFFD951 : 0xFFFFB330;
        shape(c, paint, flap, turned ? paper : 0xFFC9F2FF);
        line(c, 0, 0, side * 28, 28, 1.4f, turned ? 0xFFFFF1AD : 0xFF64B8E3);
        line(c, 0, 0, x, tip.y, 1.6f, turned ? 0xFFE38A26 : 0xFFEFFBFF);
        line(c, x, tip.y, side * 28, 28, 1.4f, turned ? 0xFFE38A26 : 0xFF73B8E9);
    }

    private void hand(Canvas c, int side, RaniPaperMotion.Corner tip) {
        float x = side * tip.gripX, y = tip.gripY;
        line(c, side * 34, 21, x, y, 10, 0xFFF49752);
        line(c, side * 34, 20, x, y - 1, 8, 0xFFFFB36F);
        c.drawCircle(x, y, 5.8f, fill(0xFFFFBA7A));
        line(c, x + side, y, x - side * 2, y - 3, 4, 0xFFFFD29A);
    }

    private Paint fill(int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        return paint;
    }

    private void line(Canvas c, float x, float y, float endX, float endY, float width, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setColor(color);
        c.drawLine(x, y, endX, endY, paint);
    }
}
