package id.nusmatika.core.karakter;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

import static id.nusmatika.core.karakter.CharacterMotion.*;
import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.path;

/** The approved Nara guide, rendered with articulated paths from the original 2D rig. */
final class NaraGuideArtwork {
    private static final int INK = 0xFF48251F;
    private static final int MOUTH = 0xFFA52F25;
    private static final Shader HAIR = gradient(65, 40, 267, 211, 0xFF48251F, 0xFF3D211D);
    private static final Shader SKIN = gradient(111, 95, 239, 248, 0xFFFF9A4C, 0xFFF78A40);
    private static final Shader SHIRT = gradient(103, 212, 227, 281, 0xFF008E88, 0xFF00847E);
    private static final Shader SHORTS = gradient(110, 278, 228, 319, 0xFF1152D4, 0xFF1048C5);

    private static final Path HAIR_OUTLINE = path("M 95 72 C 105 35 124 18 159 18 L 189 18 C 222 18 240 35 246 72 C 269 77 280 95 280 119 L 280 137 C 293 153 293 172 287 188 Q 280 210 257 210 L 77 210 C 52 210 44 196 44 174 L 44 163 C 44 151 49 141 55 135 L 55 116 C 55 92 69 75 95 72 Z");
    private static final Path SHIRT_OUTLINE = path("M 115 203 L 208 203 Q 233 205 234 232 L 234 274 Q 234 283 224 283 L 108 283 L 108 250 L 82 241 L 88 224 Q 96 203 115 203 Z");
    private static final Path SHORTS_OUTLINE = path("M 108 273 L 234 273 L 234 302 Q 234 317 219 317 L 185 317 Q 174 317 171 306 L 165 306 Q 161 317 151 317 L 124 317 Q 108 317 108 302 Z");
    private static final Path FACE = path("M 109 118 C 159 120 190 108 204 82 L 214 82 C 230 82 240 95 240 113 L 240 184 Q 240 206 219 206 L 120 206 Q 99 206 99 185 L 99 147 L 109 139 Z");
    private static final Path LEFT_EYE = path("M 134 139 Q 134 124 150 122 L 160 122 Q 175 122 176 138 L 176 152 Q 176 168 161 168 L 150 168 Q 134 168 134 152 Z");
    private static final Path RIGHT_EYE = path("M 182 131 Q 182 116 197 115 L 203 115 Q 219 115 219 132 L 219 148 Q 219 165 203 165 L 198 165 Q 182 165 182 149 Z");
    private static final Path RIGHT_BROW = path("M 190 106 Q 200 95 212 100");
    private static final Path LEFT_LID = path("M 137 145 Q 154 148 172 144");
    private static final Path RIGHT_LID = path("M 185 140 Q 200 143 216 139");
    private static final Path REST_SMILE = path("M 174 176 Q 183 180 188 171");
    private static final Path BRIGHT_SMILE = path("M 162 175 Q 179 181 198 167 Q 197 191 181 192 Q 169 191 162 175 Z");
    private static final Path TEETH = path("M 165 176 Q 182 180 196 170 Q 194 177 190 179 Q 177 185 167 180 Z");
    private static final Path TONGUE = path("M 174 189 Q 180 181 190 186 Q 187 192 181 192 Z");

    static final class Motion {
        float shift, drop, tilt, stretch, head, headDrop;
        float gaze, down, brow, blink, chin, handLift, handSweep, smile;

        void blend(Motion a, Motion b, float weight) {
            shift=mix(a.shift,b.shift,weight);drop=mix(a.drop,b.drop,weight);
            tilt=mix(a.tilt,b.tilt,weight);stretch=mix(a.stretch,b.stretch,weight);
            head=mix(a.head,b.head,weight);headDrop=mix(a.headDrop,b.headDrop,weight);
            gaze=mix(a.gaze,b.gaze,weight);down=mix(a.down,b.down,weight);
            brow=mix(a.brow,b.brow,weight);blink=mix(a.blink,b.blink,weight);
            chin=mix(a.chin,b.chin,weight);handLift=mix(a.handLift,b.handLift,weight);
            handSweep=mix(a.handSweep,b.handSweep,weight);smile=mix(a.smile,b.smile,weight);
        }
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    NaraGuideArtwork() {
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    static void sample(float seconds, Cue cue, float age, boolean reduced, Motion m) {
        float t = reduced ? 0 : seconds % 24f;
        float side = hold(t, 5.1f, 5.95f, 7.24f, 8.27f);
        float think = hold(t, 8.45f, 9.5f, 15.75f, 17.2f);
        float notice = hold(t, 20.3f, 21.0f, 22.0f, 23.3f);
        float touch = pulse(t, 10.38f, 1.48f) + .65f * pulse(t, 13.2f, 1.34f);
        float nod = pulse(t, 17.43f, .73f) + .48f * pulse(t, 18.28f, .65f);
        float breath = sine(seconds * 1.23f);
        m.shift = 2 * side + 4 * think - 3.5f * notice;
        m.drop = 3 * think + 1.9f * nod;
        m.tilt = -2.4f * side + 4.6f * think - 3.7f * notice;
        m.stretch = -.045f * think + (reduced ? 0 : .007f * breath);
        m.head = -5.5f * side + 3.6f * think + 3.9f * touch + 6 * nod + 6 * notice;
        m.headDrop = 3.7f * think + 4 * nod + touch;
        m.gaze = 6.2f * hold(t, 4.93f, 5.58f, 7.24f, 8.24f) - 5.8f * notice;
        m.down = 10.2f * hold(t, 8.24f, 9.35f, 15.65f, 17.07f) + touch;
        m.brow = 2.6f * side - 1.6f * think + 2.4f * notice;
        m.blink = Math.max(Math.max(blink(t, 2.92f), blink(t, 7.73f)),
                Math.max(Math.max(blink(t, 12.51f), blink(t, 17.34f)), blink(t, 22.15f)));
        m.chin = .87f + .13f * think - .34f * notice + .1f * touch;
        m.handLift = .22f * notice + .032f * think * breath;
        m.handSweep = 0;
        m.smile = .23f * nod + .15f * notice;

        if (cue == Cue.IDLE) return;
        float attention = reduced ? 0 : hold(age, 0, .38f, cue == Cue.COMPLETE ? 3.1f : 1.23f,
                cue == Cue.COMPLETE ? 4.05f : 1.95f);
        m.shift *= 1 - attention;
        m.drop *= 1 - attention;
        m.tilt *= 1 - attention;
        m.head *= 1 - attention;
        m.headDrop *= 1 - attention;
        m.gaze *= 1 - attention;
        m.down *= 1 - attention;
        m.brow *= 1 - attention;
        if (cue == Cue.RETRY) {
            // A patient search glance and a small dip, suitable for trying again.
            float mull = reduced ? 0 : hold(age, .18f, .68f, 1.18f, 1.93f);
            m.chin = mix(m.chin, 1, attention);
            m.tilt += 4.9f * mull;
            m.head -= 5.5f * mull;
            m.down += 7.5f * mull;
            m.brow += 2.6f * mull;
            m.smile = mix(m.smile, .34f, attention);
        } else {
            float agree = reduced ? 0 : pulse(age, .24f, .64f) + .6f * pulse(age, 1.04f, .6f);
            m.head += 8 * agree;
            m.headDrop += 5.2f * agree;
            m.brow += 3.8f * attention;
            m.chin = mix(m.chin, .12f, attention);
            m.smile = reduced ? 1 : mix(m.smile, 1, attention);
            if (cue == Cue.COMPLETE) {
                m.handLift += .96f * attention;
                m.handSweep = reduced ? 0 : wiggle(age, .58f, 2.97f, 3);
                m.tilt -= 4 * attention;
            } else {
                m.handLift += .43f * attention;
            }
        }
    }

    void draw(Canvas canvas, RectF bounds, Motion m) {
        float scale = Math.min(bounds.width() / 320, bounds.height() / 360);
        int frame = canvas.save();
        canvas.translate(bounds.centerX() - 160 * scale, bounds.centerY() - 180 * scale);
        canvas.scale(scale, scale);
        fill(0x13004C49);
        canvas.drawOval(91, 345, 237, 355, paint);

        fill(SKIN);
        canvas.drawRoundRect(121, 307, 136, 335, 7.5f, 7.5f, paint);
        canvas.drawRoundRect(184, 307, 199, 335, 7.5f, 7.5f, paint);
        fill(0xFF00665F);
        canvas.drawRoundRect(103, 327, 154, 348, 10.5f, 10.5f, paint);
        canvas.drawRoundRect(166, 327, 217, 348, 10.5f, 10.5f, paint);
        fill(SHORTS);
        canvas.drawPath(SHORTS_OUTLINE, paint);

        canvas.translate(m.shift, m.drop);
        canvas.rotate(m.tilt, 166, 279);
        canvas.scale(1, 1 + m.stretch, 166, 279);

        // The upper arm, elbow and hand share a connected moving chain.
        float reach = clamp(m.handLift, 0, 1);
        float shoulder = (float) Math.toRadians(mix(20, 80, reach));
        float forearm = (float) Math.toRadians(mix(18, 121, reach) + m.handSweep * 27);
        float elbowX = 101 - 34 * sine(shoulder);
        float elbowY = 236 + 34 * (float) Math.cos(shoulder);
        float handX = elbowX - 24 * sine(forearm);
        float handY = elbowY + 24 * (float) Math.cos(forearm);
        brush(SKIN, 31);
        canvas.drawLine(101, 236, elbowX, elbowY, paint);
        canvas.drawLine(elbowX, elbowY, handX, handY, paint);

        int head = canvas.save();
        setHead(canvas, m);
        fill(HAIR);
        canvas.drawPath(HAIR_OUTLINE, paint);
        canvas.restoreToCount(head);

        fill(SKIN);
        canvas.drawRoundRect(148, 190, 196, 220, 13, 13, paint);
        fill(SHIRT);
        canvas.drawPath(SHIRT_OUTLINE, paint);
        brush(SKIN, 29);
        canvas.drawLine(219, 229, 226, 248, paint);

        head = canvas.save();
        setHead(canvas, m);
        fill(SKIN);
        canvas.drawOval(79, 136, 119, 178, paint);
        canvas.drawOval(220, 136, 258, 178, paint);
        canvas.drawPath(FACE, paint);
        eye(canvas, LEFT_EYE, LEFT_LID, 155, 145, 155, 145.5f, m);
        eye(canvas, RIGHT_EYE, RIGHT_LID, 200.5f, 140, 200.5f, 140, m);
        stroke(INK, 10);
        canvas.drawLine(134, 126 - m.brow, 163, 123 - m.brow * .75f, paint);
        canvas.translate(0, -2 - m.brow * .75f);
        canvas.drawPath(RIGHT_BROW, paint);
        canvas.translate(0, 2 + m.brow * .75f);
        fill(0x24F6813B);
        canvas.drawOval(119, 168, 135, 176, paint);
        canvas.drawOval(214, 166, 228, 174, paint);
        mouth(canvas, m.smile);
        canvas.restoreToCount(head);

        // Solve the chin contact in torso coordinates after rotating the head.
        float radians = (float) Math.toRadians(m.head);
        float chinX = 166 + 35 * (float) Math.cos(radians) - 6 * sine(radians);
        float chinY = 209 + m.headDrop + 35 * sine(radians) + 6 * ((float) Math.cos(radians) - 1);
        float contact = clamp(m.chin, 0, 1);
        brush(SKIN, 30);
        canvas.drawLine(226, 248, mix(236, chinX, contact), mix(280, chinY, contact), paint);
        canvas.restoreToCount(frame);
    }

    private void setHead(Canvas c, Motion m) {
        c.translate(0, m.headDrop);
        c.rotate(m.head, 166, 203);
    }

    private void eye(Canvas canvas, Path shape, Path lid, float cx, float cy,
                     float pupilX, float pupilY, Motion m) {
        int saved = canvas.save();
        canvas.scale(1, 1 - .955f * m.blink, cx, cy);
        float alpha = 1 - ease((m.blink - .46f) / .43f);
        fill(0xFFFFFDFC);
        paint.setAlpha(Math.round(255 * alpha));
        canvas.drawPath(shape, paint);
        canvas.clipPath(shape);
        float x = pupilX + clamp(m.gaze, -9, 9);
        float y = pupilY + clamp(m.down, -5, 10.8f);
        fill(0xFF49271F);
        paint.setAlpha(Math.round(255 * alpha));
        canvas.drawOval(x - 8.8f, y - 11.7f, x + 8.8f, y + 11.7f, paint);
        canvas.restoreToCount(saved);
        stroke(0xFF6C3B25, 3.4f);
        paint.setAlpha(Math.round(255 * ease((m.blink - .5f) / .39f)));
        canvas.drawPath(lid, paint);
    }

    private void mouth(Canvas canvas, float smile) {
        float open = ease(smile);
        stroke(MOUTH, 5.5f);
        paint.setAlpha(Math.round(255 * (1 - open)));
        canvas.drawPath(REST_SMILE, paint);
        if (open <= 0) return;
        int saved = canvas.save();
        canvas.scale(.58f + .42f * open, .43f + .57f * open, 181, 174);
        fill(0xFF812F24);
        paint.setAlpha(Math.round(255 * open));
        canvas.drawPath(BRIGHT_SMILE, paint);
        fill(0xFFFF7866);
        paint.setAlpha(Math.round(255 * open));
        canvas.drawPath(TONGUE, paint);
        fill(0xFFFFF9EE);
        paint.setAlpha(Math.round(255 * open));
        canvas.drawPath(TEETH, paint);
        canvas.restoreToCount(saved);
    }

    private static Shader gradient(float x, float y, float endX, float endY, int start, int end) {
        return new LinearGradient(x, y, endX, endY, start, end, Shader.TileMode.CLAMP);
    }

    private void fill(int color) {
        paint.setShader(null);
        paint.setColor(color);
        paint.setStyle(Paint.Style.FILL);
    }

    private void fill(Shader shader) {
        fill(0xFFFFFFFF);
        paint.setShader(shader);
    }

    private void stroke(int color, float width) {
        fill(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
    }

    private void brush(Shader shader, float width) {
        stroke(0xFFFFFFFF, width);
        paint.setShader(shader);
    }
}
