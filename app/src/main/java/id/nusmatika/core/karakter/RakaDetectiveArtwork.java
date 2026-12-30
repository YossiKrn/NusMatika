package id.nusmatika.core.karakter;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

import java.io.IOException;
import java.io.InputStream;

import static id.nusmatika.core.karakter.CharacterMotion.blink;
import static id.nusmatika.core.karakter.CharacterMotion.hold;
import static id.nusmatika.core.karakter.CharacterMotion.mix;
import static id.nusmatika.core.karakter.CharacterMotion.pulse;
import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.path;
import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.shape;

/** Detektif Raka. Wajah asli dari atlas Petak Umpet, dengan pose berbasis sendi. */
final class RakaDetectiveArtwork {
    static final long DURATION = 9600;
    private static final int SKIN = 0xFFC68455, SHADE = 0xFFAC653D, INK = 0xFF422724;
    private static final int NAVY = 0xFF183667, BLUE = 0xFF2456AC, LAPEL = 0xFF3978D6;
    private static final int LEATHER = 0xFF884124, TAN = 0xFFB85D2A, GOLD = 0xFFFFBC36;
    private static final int CREAM = 0xFFFFFAE9, ORANGE = 0xFFFF6936;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Bitmap face;
    private final RectF faceBounds = new RectF(-34.05f, -39.2f, 34.05f, 24.64f);
    private final Path contour = new Path();

    RakaDetectiveArtwork(AssetManager assets) throws IOException {
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
        // Satukan lapisan wajah sekali saja. Pusat mata kiri ada di (152,175) pada gambar ini.
        Bitmap atlas;
        try (InputStream in = assets.open("raka/petak-atlas.webp")) {
            atlas = BitmapFactory.decodeStream(in);
        }
        if (atlas == null || atlas.getWidth() != 1024 || atlas.getHeight() != 932)
            throw new IOException("Atlas Raka tidak sesuai");
        face = Bitmap.createBitmap(304, 285, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(face);
        part(c, atlas, 597, 3, 291, 186, 6, 3);       // rambut belakang
        part(c, atlas, 568, 855, 25, 41, 224, 170);   // telinga
        part(c, atlas, 294, 855, 42, 52, 36, 164);
        part(c, atlas, 205, 3, 201, 224, 60, 56);     // wajah
        part(c, atlas, 590, 247, 261, 144, 25, 16);   // ikal dan poni
        part(c, atlas, 795, 557, 146, 73, 68, 65);
        part(c, atlas, 786, 791, 44, 59, 37, 102);
        part(c, atlas, 874, 855, 16, 17, 198, 200);  // hidung
        face.setHasMipMap(true);
    }

    private static void part(Canvas c, Bitmap atlas, int x, int y, int w, int h, int left, int top) {
        c.drawBitmap(atlas, new Rect(x, y, x + w, y + h), new Rect(left, top, left + w, top + h), null);
    }

    private static final Path BROW = path("M-5 0 Q-1 -3 4 -.4 C6 1 5 2 4 1.5 Q0 0 -4 1.4 Q-6 2 -5 0Z");
    private static final Path SMILE = path("M-7 0 Q0 2 6 -1 C8 -1 7 2 5 4 C1 9 -6 6 -7 0Z");
    private static final Path TEETH = path("M-6 .2 Q0 2 5 -1 Q2 3 -3 2Z");
    private static final Path TONGUE = path("M-2 5.5 Q0 3 4 4 Q2 7 -2 5.5Z");

    private void eye(Canvas c, float x, float width, float gaze, float down, float shut,
                     float raise, float magnify) {
        int save = c.save();
        c.translate(x, .75f);
        c.scale(width, 1);
        c.save();
        c.translate(0, -8.2f - raise);
        c.rotate(x > 0 ? 6 : -5);
        shape(c, paint, BROW, INK);
        c.restore();
        if (shut > .78f) {
            c.drawArc(-5, -2, 5, 2, 15, 150, false, stroke(INK, 1.5f));
        } else {
            c.scale(1 + magnify * .62f, (1 - shut) * (1 + magnify * .49f));
            c.drawOval(-5.4f, -5.1f, 5.4f, 5.3f, fill(0xFFFFFAF4));
            c.translate(gaze, down);
            c.drawOval(-2.4f, -2.65f, 2.4f, 2.65f, fill(INK));
            c.drawCircle(-.8f, -1.1f, .6f, fill(0xFFFFFFFF));
        }
        c.restoreToCount(save);
    }

    private void head(Canvas c, float tilt, float gaze, float down, float shut, float inspect, float found) {
        int save = c.save();
        c.translate(0, -64);
        c.rotate(tilt);
        c.drawBitmap(face, null, faceBounds, fill(0xFFFFFFFF));
        eye(c, 0, 1, gaze, down, Math.max(shut, inspect), 1.6f * found, 0);
        eye(c, 15.3f, .82f, gaze, down, shut, 1.5f * found + 1.4f * inspect, inspect);
        c.translate(9 - 2 * inspect, 13 + inspect);
        c.scale(.76f + .32f * found - .24f * inspect, .57f + .64f * found);
        shape(c, paint, SMILE, 0xFF803C32);
        shape(c, paint, TEETH, CREAM);
        shape(c, paint, TONGUE, 0xFFFA8576);
        c.restoreToCount(save);
    }

    private static final Path SHOE = path("M-7 0 Q-7 -5 -3 -5 Q2 -3 7 -4 "
            + "Q8 0 12 1 Q17 2 16 7 Q12 10 -6 8 Q-8 6 -7 0Z");
    private static final Path SOLE = path("M-7 5 Q5 6 16 5 Q17 9 13 9 L-5 9 Q-9 9 -7 5Z");
    private static final Path CUFF = path("M-8 -9 Q0 -8 8 -10 L8 -4 Q1 -2 -8 -3Z");

    private void leg(Canvas c, int side, float bend) {
        int save = c.save();
        c.scale(side, 1);
        float knee = 12 + bend * (side > 0 ? 7 : -3.5f);
        float ankle = side < 0 ? 13 : 15;
        c.translate(0, -51 + bend * 9);
        float height = 42 - 9 * bend;
        float mid = height * .48f;
        contour.rewind();
        contour.moveTo(-2, -3);
        contour.lineTo(16, -4);
        contour.cubicTo(18, 8, knee + 10, mid - 5, knee + 9, mid + 2);
        contour.quadTo(knee + 9, mid + 6, ankle + 7, height - 6);
        contour.quadTo(ankle, height - 4, ankle - 7, height - 6);
        contour.quadTo(knee - 8, mid + 5, knee - 8, mid + 3);
        contour.quadTo(0, 13, -2, 9);
        contour.close();
        c.drawPath(contour, fill(side < 0 ? 0xFFD9A55E : 0xFFB87940));
        c.translate(ankle, height);
        shape(c, paint, SHOE, LEATHER);
        shape(c, paint, SOLE, 0xFF522D27);
        line(c, 4, -2, 1, .5f, 1.6f, CREAM);
        line(c, 8, 0, 5, 2, 1.6f, CREAM);
        shape(c, paint, CUFF, side < 0 ? 0xFFF6C87C : 0xFFE8AD64);
        c.restoreToCount(save);
    }

    private static final Path JACKET = path("M-14 -39 Q-9 -44 6 -43 Q19 -42 19 -30 "
            + "C19 -17 23 -8 22 5 Q20 9 9 8 L5 3 L1 9 Q-12 10 -21 6 "
            + "C-19 -5 -24 -30 -14 -39Z");
    private static final Path PANEL = path("M5 -14 L14 -38 Q20 -37 19 -26 L23 4 "
            + "Q20 9 9 8 L5 3Z");
    private static final Path SHIRT = path("M-9 -42 L13 -42 L6 -15Z");
    private static final Path LAPELS = path("M-9 -42 L-15 -34 L-8 -32 L-12 -28 L6 -12Z "
            + "M12 -41 L18 -34 L14 -31 L17 -28 L6 -12Z");
    private static final Path SCARF = path("M-8 -43 Q4 -40 13 -44 Q13 -36 6 -33 "
            + "L10 -26 L6 -22 L3 -31 Q0 -26 -6 -26 L-3 -34 Q-11 -36 -8 -43Z");
    private static final Path BAG = path("M-11 -6 Q-11 -9 -8 -9 L9 -9 Q12 -9 12 -5 "
            + "L11 7 Q11 10 7 10 L-8 10 Q-12 10 -12 6Z");
    private static final Path FLAP = path("M-12 -6 Q-12 -10 -9 -10 L10 -10 Q13 -10 13 -7 "
            + "L12 -1 Q0 5 -12 0Z");

    private void jacket(Canvas c, float sway) {
        c.drawOval(-7, -50, 9, -35, fill(SHADE));
        shape(c, paint, JACKET, BLUE);
        shape(c, paint, PANEL, 0xFF1C498D);
        shape(c, paint, SHIRT, CREAM);
        shape(c, paint, LAPELS, LAPEL);
        line(c, 13, -37, -21, -1, 5.4f, LEATHER);
        line(c, 13, -37, -21, -1, 3.5f, TAN);
        shape(c, paint, SCARF, 0xFFDB4625);
        c.drawOval(-7, -42, 12, -33, fill(ORANGE));
        c.drawCircle(3, -34, 3.4f, fill(0xFFFF9144));
        c.drawCircle(6, -9, 1.7f, fill(GOLD));
        c.drawCircle(6, -1, 1.7f, paint);
        line(c, 12, -4, 18, -5, 2.1f, LAPEL);
        c.save();
        c.translate(-18, 0);
        c.rotate(10 + sway);
        shape(c, paint, BAG, LEATHER);
        shape(c, paint, FLAP, TAN);
        c.drawRoundRect(-2, -2, 3, 4, 1.2f, 1.2f, fill(GOLD));
        c.restore();
    }

    private void sleeve(Canvas c, float shoulderX, float elbowX, float elbowY,
                        float wristX, float wristY, int color) {
        line(c, shoulderX, -32, elbowX, elbowY, 15.5f, color);
        line(c, elbowX, elbowY, wristX, wristY, 13.5f, color);
        float angle = (float) Math.atan2(wristY - elbowY, wristX - elbowX);
        c.save();
        c.translate(wristX, wristY);
        c.rotate((float) Math.toDegrees(angle));
        c.drawRoundRect(-3, -6.9f, 3, 6.9f, 1.5f, 1.5f, fill(LAPEL));
        c.drawRoundRect(2, -5.6f, 6, 5.6f, 1.5f, 1.5f, fill(CREAM));
        c.restore();
    }

    private void point(Canvas c, float found) {
        float elbowX = -25 - 3 * found + 22 * found * (1 - found), elbowY = -17 - 8 * found;
        double angle = Math.toRadians(-29 + 187 * found);
        float wristX = elbowX - 12 * (float) Math.sin(angle);
        float wristY = elbowY + 12 * (float) Math.cos(angle);
        sleeve(c, -13, elbowX, elbowY, wristX, wristY, BLUE);
        int save = c.save();
        c.translate(wristX, wristY);
        c.rotate((float) Math.toDegrees(angle));
        line(c, -3, 9, -3, 11 + 9 * Math.max(0, found * 3 - 2), 5, SKIN);
        c.drawOval(-6, 4, 6, 16, fill(SKIN));
        c.drawOval(-7, 5, 0, 11, fill(SKIN));
        c.restoreToCount(save);
    }

    private static final Path GLINT = path("M0 -7 Q1 -1 5 0 Q1 1 0 7 Q-1 1 -5 0 Q-1 -1 0 -7Z");
    private void sparkle(Canvas c, float x, float y, float size) {
        if (size < .01f) return;
        c.save();
        c.translate(x, y);
        c.scale(size, size);
        shape(c, paint, GLINT, GOLD);
        c.restore();
    }

    // Lensa, gagang, dan tangan mengikuti satu poros. Gagang selalu masuk ke genggaman.
    private void glass(Canvas c, float x, float y, float tilt, float inspect) {
        int save = c.save();
        c.translate(x, y);
        c.rotate(tilt);
        float scale = 1 - .16f * inspect;
        float radius = 14.2f * scale;
        line(c, 0, radius + 3, 0, 34, 6.8f, NAVY);
        line(c, 0, radius + 3, 0, 19, 5.5f, GOLD);
        line(c, 0, 32, 0, 34, 5.5f, GOLD);
        c.drawOval(-7, 19, 6.8f, 31, fill(SHADE));
        c.drawOval(-7, 18, 5.7f, 29, fill(SKIN));
        line(c, -5, 23, -.5f, 20, 4.6f, SKIN);
        line(c, 2, 24, 5, 24, 1, SHADE);
        c.scale(scale, scale);
        fill(0xFF79DBFF).setAlpha(Math.round(90 - 65 * inspect));
        c.drawCircle(0, 0, 13.5f, paint);
        c.drawCircle(0, 0, 14.2f, stroke(NAVY, 4.1f));
        c.drawCircle(0, 0, 14.2f, stroke(GOLD, 2.1f));
        c.drawArc(-10, -10, 10, 10, 178 - tilt, 61, false, stroke(0xFFFAFFFE, 2.5f));
        c.drawArc(-10, -10, 10, 10, 252 - tilt, 8, false, stroke(0xFFFAFFFE, 2.1f));
        c.drawArc(-10, -10, 10, 10, 24 - tilt, 35, false, stroke(0xB0FFFFFF, 1.7f));
        c.restoreToCount(save);
    }

    void draw(Canvas c, long elapsed) {
        float t = elapsed % DURATION / 1000f;
        float breath = (float) Math.sin(t * Math.PI * 2 / 2.4);
        float lift = hold(t, .64f, 1.68f, 2.97f, 4.03f);
        float inspect = hold(t, 1.23f, 1.72f, 2.94f, 3.35f);
        float search = hold(t, 3.14f, 4.28f, 5.75f, 6.68f);
        float sweep = hold(t, 4.18f, 5.47f, 5.82f, 6.47f);
        float found = hold(t, 5.98f, 6.78f, 8.08f, 9.07f);
        float nod = pulse(t, 5.59f, .55f) + .65f * pulse(t, 7.28f, .56f);
        float shut = blink(t, .43f) + blink(t, 3.64f) + blink(t, 5.95f) + blink(t, 8.6f);
        float bend = .82f * search + .27f * nod;
        float tilt = -2 + 1.5f * breath + 5 * lift + 11 * search - 3 * found;
        float headAngle = 1 - 4 * lift + 5 * search - 3 * found + 5 * nod;
        float gaze = 1.65f - lift - 1.25f * found;
        float down = 1.7f * search + .35f * nod;

        int save = c.save();
        c.translate(53, 165);
        c.drawOval(-28, -4, 32, 5, fill(0x19354A63));
        c.drawOval(-23, -3, 26, 3.5f, fill(0x10354A63));
        leg(c, 1, bend);
        leg(c, -1, bend);
        c.translate(0, -51 + 9 * bend);
        c.rotate(tilt);
        c.scale(1, 1 + .012f * breath + .026f * found);

        // Saat mengintip, pusat kaca mengikuti posisi mata di kepala yang miring.
        float eyeY = -63.25f + 15.3f * (float) Math.sin(Math.toRadians(headAngle));
        float glassX = mix(46 - 6 * search + 7 * sweep, 16.5f, lift);
        float glassY = mix(-48 + 1.6f * breath + 23 * search - 6 * sweep + 5 * found, eyeY - 1, lift);
        float angle = mix(25 + 9 * search, -23, lift);
        float gripX = glassX - 25 * (float) Math.sin(Math.toRadians(angle));
        float gripY = glassY + 25 * (float) Math.cos(Math.toRadians(angle));
        sleeve(c, 13, 20 + search * 3, -16 + 9 * search, gripX - 5, gripY + 4, NAVY);
        jacket(c, 3 * breath - 8 * search);
        point(c, found);
        head(c, headAngle, gaze, down, shut, inspect, found);
        glass(c, glassX, glassY, angle, inspect);
        sparkle(c, glassX + 10, glassY - 11, .8f * pulse(t, 2.04f, .63f) + pulse(t, 5.27f, .61f));
        sparkle(c, -37, -66, pulse(t, 6.52f, 1.04f));
        sparkle(c, -28, -71, .5f * pulse(t, 6.79f, .86f));
        c.restoreToCount(save);
    }

    private Paint fill(int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        return paint;
    }

    private Paint stroke(int color, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setColor(color);
        return paint;
    }

    private void line(Canvas c, float x, float y, float x2, float y2, float width, int color) {
        c.drawLine(x, y, x2, y2, stroke(color, width));
    }
}
