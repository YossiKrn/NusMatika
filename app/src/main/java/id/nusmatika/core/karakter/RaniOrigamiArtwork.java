package id.nusmatika.core.karakter;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import static id.nusmatika.core.karakter.CharacterMotion.mix;
import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.path;
import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.shape;

/** Rani duduk bersila dan melipat topi kertas khusus di samping petunjuk Engklek. */
final class RaniOrigamiArtwork {
    private static final Path KNEES = path("M-19 -4 C-37 -13 -45 7 -31 15 "
            + "Q-3 31 29 16 C46 7 36 -14 16 -4Z");
    private static final Path SHIN = path("M-35 7 Q-30 -1 -20 4 Q-1 12 18 9 "
            + "L21 20 Q-11 26 -29 16 Q-34 12 -35 7Z");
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
        float scale = Math.min(bounds.width() / 126, bounds.height() / 164);
        int saved = c.save();
        c.translate(bounds.centerX(), bounds.centerY() + 40 * scale);
        c.scale(-scale, scale);
        c.drawOval(-42, 12, 42, 31, fill(0x25432456));
        c.drawOval(-33, 21, 33, 37, fill(((int) (36 * (1 - pose.show)) << 24) | 0x00432456));
        shape(c, paint, KNEES, 0xFF5C43AD);
        rani.shoe(c, -26, 13, 8);
        shape(c, paint, SHIN, 0xFF8064D7);
        c.save();
        c.scale(-1, 1);
        rani.shoe(c, -24, 15, 10);
        c.restore();

        c.save();
        c.translate(0, pose.hipY);
        c.rotate(pose.bodyTilt);
        c.scale(1, pose.torsoScale);
        rani.shirt(c, -1 + 3 * pose.faceTurn);
        c.restore();

        paper(c);
        arm(c, -1, pose.left);
        arm(c, 1, pose.right);

        // Leher mengikuti kerah. Kepala bisa menoleh tanpa menggeser titik tumpunya.
        c.save();
        c.translate(0, pose.hipY);
        c.rotate(pose.bodyTilt);
        c.translate(-1.5f, -40 * pose.torsoScale);
        c.rotate(pose.headTilt - pose.bodyTilt);
        c.translate(0, -24 + 1.5f * pose.bow);
        c.scale(1, 1 - .06f * pose.bow);
        rani.seatedHead(c, pose);
        c.restore();

        if (pose.spark > 0) {
            c.translate(-34, pose.topY - 5);
            c.scale(pose.spark, pose.spark);
            shape(c, paint, STAR, 0xFFFFCA32);
        }
        c.restoreToCount(saved);
    }

    private void paper(Canvas c) {
        float base = pose.baseY;
        flap.rewind();
        flap.moveTo(0, pose.topY);
        flap.lineTo(28, base);
        flap.lineTo(-28, base);
        flap.close();
        shape(c, paint, flap, 0xFFA9E7FF);
        corner(c, -1, pose.left);
        corner(c, 1, pose.right);
        flap.rewind();
        flap.moveTo(-28, base);
        flap.lineTo(28, base);
        flap.lineTo(pose.rimX, pose.rimY);
        flap.lineTo(-pose.rimX, pose.rimY);
        flap.close();
        shape(c, paint, flap, pose.rimY < base ? 0xFF328CDC : 0xFF60BBF3);
        line(c, -28, base, 28, base, 1.6f, 0xFF2368A7);
        line(c, -pose.rimX, pose.rimY, pose.rimX, pose.rimY, 1.6f, 0xFFF1FBFF);
    }

    private void corner(Canvas c, int side, RaniPaperMotion.Corner tip) {
        float x = side * tip.tipX;
        flap.rewind();
        flap.moveTo(0, pose.topY);
        flap.lineTo(x, tip.tipY);
        flap.lineTo(side * 28, pose.baseY);
        flap.close();
        int paper = side < 0 ? 0xFFFFD951 : 0xFFFFB330;
        shape(c, paint, flap, tip.turned ? paper : 0xFFC9F2FF);
        line(c, 0, pose.topY, side * 28, pose.baseY, 1.4f, tip.turned ? 0xFFFFF1AD : 0xFF64B8E3);
        line(c, 0, pose.topY, x, tip.tipY, 1.6f, tip.turned ? 0xFFE38A26 : 0xFFEFFBFF);
        line(c, x, tip.tipY, side * 28, pose.baseY, 1.4f, tip.turned ? 0xFFE38A26 : 0xFF73B8E9);
    }

    private void arm(Canvas c, int side, RaniPaperMotion.Corner tip) {
        // Siku menekuk keluar di antara bahu dan jari agar lengan mengikuti tinggi kertas.
        float shoulderX = pose.shoulderX(side), shoulderY = pose.shoulderY(side);
        float x = side * tip.gripX, y = tip.gripY;
        float dx = x - shoulderX, dy = y - shoulderY;
        float length2 = dx * dx + dy * dy;
        float bend = Math.min(19, (float) Math.sqrt(Math.max(0, 27 * 27 - length2 / 4)));
        float normal = side * bend / (float) Math.sqrt(length2);
        // Ketika topi dipegang di depan tubuh, siku turun dan lengan bawah mengarah ke penonton.
        float elbowX = mix((x + shoulderX) / 2 + normal * dy, side * 33, pose.show);
        float elbowY = mix((y + shoulderY) / 2 - normal * dx, -6 + pose.breath, pose.show);
        line(c, shoulderX, shoulderY, elbowX, elbowY, 12, 0xFFF49752);
        line(c, shoulderX, shoulderY, mix(shoulderX, elbowX, .66f), mix(shoulderY, elbowY, .66f),
                17, 0xFF008E83);
        line(c, shoulderX, shoulderY, mix(shoulderX, elbowX, .56f), mix(shoulderY, elbowY, .56f),
                16, 0xFF0BB59E);
        line(c, elbowX, elbowY, x, y, 10, 0xFFF49752);
        line(c, elbowX, elbowY - 1, x, y - 1, 8, 0xFFFFB36F);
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
