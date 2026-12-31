package id.nusmatika.feature.petakumpet;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.DakonArtwork;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

import static id.nusmatika.feature.petakumpet.PetakUmpetMotion.between;
import static id.nusmatika.feature.petakumpet.PetakUmpetMotion.mix;

/** Contoh terpisah dari kisi. Ukuran dan target sentuh mengikuti koordinat yang sama. */
final class PetakUmpetAssemblyRenderer {
    static final float WIDTH = 360, HEIGHT = 350, UNIT = 36, LEFT = 96, TOP = 14;
    static final int RESULT_HEIGHT = 196;
    private static final int COUNT = PetakUmpetGuide.COUNT;
    private final int TEAL = AppTheme.pick(0xFF097E79, 0xFF79E1C7);
    private static final DashPathEffect DASH = new DashPathEffect(new float[]{6, 4}, 0);
    private final PetakUmpetAssemblyModel model;
    private final PetakUmpetSession session;
    private final PetakUmpetArtwork art;
    private final DakonArtwork ink;
    private final PetakUmpetMotion motion;
    private final RectF[] slots = new RectF[COUNT];
    private final int[] order = new int[COUNT];
    /** Bangun yang dibahas lampu petunjuk, atau -1. */
    int hinted = -1;

    PetakUmpetAssemblyRenderer(Context context, PetakUmpetAssemblyModel model,
            PetakUmpetSession session, Typeface font, PetakUmpetMotion motion) {
        this.model = model;
        this.session = session;
        this.motion = motion;
        art = new PetakUmpetArtwork(context, font);
        ink = new DakonArtwork(context);
        for (int i = 0; i < COUNT; i++) {
            float x = 5 + i * 59;
            slots[i] = new RectF(x, 283, x + 55, 346);
        }
    }

    boolean isInTray(float x, float y) { return x >= 0 && x <= WIDTH && y >= 277 && y <= HEIGHT; }
    RectF traySlot(int item) { return slots[item]; }
    RectF face(int item) { return grid(model.x[item], model.y[item], model.w[item], model.h[item]); }

    private RectF grid(float x, float y, float width, float height) {
        return new RectF(LEFT + x * UNIT, TOP + y * UNIT,
                LEFT + (x + width) * UNIT, TOP + (y + height) * UNIT);
    }

    boolean targetContains(float x, float y) {
        if (!session.isBuilding()) return false;
        PetakUmpetGuide.Step step = PetakUmpetGuide.step(session.built());
        RectF box = grid(step.x, step.y, step.width, step.height);
        box.inset(-6, -6);
        return box.contains(x, y);
    }

    private int row(int i, boolean target) { return target ? model.targetY(i) : model.y[i]; }
    private int column(int i, boolean target) { return target ? model.targetX(i) : model.x[i]; }

    private void sortByDepth(boolean target) {
        for (int i = 0; i < COUNT; i++) {
            int j = i;
            while (j > 0 && (row(order[j - 1], target) < row(i, target)
                    || row(order[j - 1], target) == row(i, target)
                    && column(order[j - 1], target) > column(i, target))) {
                order[j] = order[j - 1];
                j--;
            }
            order[j] = i;
        }
    }

    void draw(Canvas c, int active, boolean moved, boolean sticky, float rawX, float rawY) {
        boolean guided = session.getLevel() < 2;
        PetakUmpetGuide.Step step = session.isBuilding() ? PetakUmpetGuide.step(session.built()) : null;
        float t = motion.at();
        boolean demo = step != null && session.isDemo();
        boolean preview = step != null && (demo || motion.playing());
        boolean landed = demo && t >= 1;
        drawReference(c, guided, model.placedCount() + (landed ? 1 : 0));
        ink.round(c, 86, 0, 272, 276, 16, AppTheme.pick(0xFFEEF7F5, 0xFF1A3540));
        ink.stroke(AppTheme.pick(0xFFCCDFDB, 0xFF385963), 1);
        for (int i = 0; i <= 7; i++) {
            c.drawLine(LEFT + i * UNIT, TOP, LEFT + i * UNIT, TOP + 7 * UNIT, ink.paint);
            c.drawLine(LEFT, TOP + i * UNIT, LEFT + 7 * UNIT, TOP + i * UNIT, ink.paint);
        }
        sortByDepth(false);
        for (int i : order) {
            if (model.placed[i] && !(i == active && moved)) {
                drawPiece(c, face(i), i, 6, model.selected == i);
            }
        }
        if (hinted >= 0 && model.placed[hinted]) drawHint(c, face(hinted), 5);
        for (int i = 0; i < COUNT; i++) {
            RectF slot = slots[i];
            boolean selected = model.selected == i && !landed;
            ink.round(c, slot.left, slot.top, slot.width(), slot.height(), 12,
                    model.placed[i] || landed && i == step.item ? AppTheme.pick(0xFFEEF3F4, AppTheme.surface())
                    : selected ? AppTheme.pick(0xFFE2F5ED, 0xFF21453F) : AppTheme.pick(0xFFFFF4DD, 0xFF493C30));
            if (selected) {
                ink.stroke(TEAL, 2);
                c.drawRoundRect(slot, 12, 12, ink.paint);
            }
            if (model.placed[i] || landed && i == step.item) {
                float x = slot.centerX(), y = slot.centerY();
                ink.stroke(0xFF699D80, 3);
                c.drawLine(x - 7, y, x - 2, y + 5, ink.paint);
                c.drawLine(x - 2, y + 5, x + 8, y - 5, ink.paint);
            } else if (!(i == active && moved) && !(preview && i == step.item)) {
                drawPiece(c, centered(slot.centerX() - 2, slot.centerY() + 2,
                        model.w[i] * 19, model.h[i] * 19), i, 4, false);
                if (i == hinted) drawHint(c, slot, 12);
            }
        }
        if (step != null && !landed) drawTarget(c, step);
        if (preview) drawMove(c, step, t);
        if (active >= 0 && moved) {
            float px = sticky ? Math.round(rawX) : rawX;
            float py = sticky ? Math.round(rawY) : rawY;
            drawPiece(c, grid(px, py, model.w[active], model.h[active]), active, 6, true);
        }
    }

    private void drawHint(Canvas c, RectF box, float radius) {
        ink.stroke(AppTheme.pick(0xFFD9480F, 0xFFFFA94D), 3.5f);
        ink.paint.setPathEffect(DASH);
        c.drawRoundRect(box, radius, radius, ink.paint);
        ink.paint.setPathEffect(null);
    }

    private void drawTarget(Canvas c, PetakUmpetGuide.Step step) {
        RectF goal = grid(step.x, step.y, step.width, step.height);
        goal.inset(2, 2);
        ink.fill(AppTheme.pick(0xFFB9E6D9, 0xFF255C56));
        c.drawRoundRect(goal, 5, 5, ink.paint);
        ink.stroke(TEAL, 2);
        ink.paint.setPathEffect(DASH);
        c.drawRoundRect(goal, 5, 5, ink.paint);
        ink.paint.setPathEffect(null);
    }

    private void drawMove(Canvas c, PetakUmpetGuide.Step step, float t) {
        RectF from = slots[step.item];
        RectF to = grid(step.x, step.y, step.width, step.height);
        float drag = between(t, .33f, .89f);
        float unit = mix(19, UNIT, between(t, .30f, .55f));
        float cx = mix(from.centerX() - 2, to.centerX(), drag);
        float cy = mix(from.centerY() + 2, to.centerY(), drag) - 18 * (float) Math.sin(Math.PI * drag);
        int item = step.item;
        c.save();
        if (step.needsTurn(model)) c.rotate(-90 * between(t, .06f, .31f), cx, cy);
        if (drag >= 1) {
            c.restore();
            drawPiece(c, to, item, 6, false);
        } else {
            drawPiece(c, centered(cx, cy, unit * model.w[item], unit * model.h[item]),
                    item, mix(4, 6, drag), false);
            c.restore();
        }
        if (motion.playing() && t < .95f) motion.point(c, cx, cy + 2, .82f);
    }

    private void drawReference(Canvas c, boolean gate, int placed) {
        ink.round(c, 1, 0, 78, 118, 14, AppTheme.pick(0xFFF0F5FB, AppTheme.surface()));
        ink.text(c, gate ? "Gerbang" : "Contoh", 40, 23, 13, 850, AppTheme.pick(0xFF3D6179, AppTheme.text()), true);
        if (gate) {
            for (int i = 0; i < COUNT; i++) {
                PetakUmpetGuide.Step s = PetakUmpetGuide.step(i);
                art.solid(c, 14 + (s.x - 1) * 12, 44 + (s.y - 2) * 12,
                        s.width * 12, s.height * 12, 4, model.kind(s.item), false);
            }
        } else if (session.getLevel() == 2) {
            // Pada huruf L, urutan balok dan kubus boleh berbeda dari contoh.
            Path silhouette = new Path();
            silhouette.moveTo(12, 37); silhouette.lineTo(23, 37);
            silhouette.lineTo(23, 92); silhouette.lineTo(67, 92);
            silhouette.lineTo(67, 103); silhouette.lineTo(12, 103); silhouette.close();
            ink.fill(0xFF60829C); c.drawPath(silhouette, ink.paint);
            ink.stroke(0xFFD9E6EF, 1);
            for (int i = 1; i <= 5; i++) c.drawLine(12, 37 + 11 * i, 23, 37 + 11 * i, ink.paint);
            for (int i = 1; i <= 4; i++) c.drawLine(12 + 11 * i, 92, 12 + 11 * i, 103, ink.paint);
        } else {
            // Untuk atap, tiang, dan menara, bentuk setiap bangun merupakan bagian pola.
            drawArrangement(c, true, 40, 73, 62, 72, 22);
        }
        ink.text(c, placed + "/" + COUNT, 40, 162, 21, 850, TEAL, true);
        ink.text(c, "dipasang", 40, 180, 12, 750, AppTheme.pick(0xFF536C74, AppTheme.muted()), true);
        int selected = model.selected;
        if (!gate && selected >= 0) {
            RectF sample = centered(37, 225, model.w[selected] * 23, model.h[selected] * 23);
            drawPiece(c, sample, selected, 5, false);
            ink.text(c, model.kind(selected).label(), 40, 268, 13, 850, TEAL, true);
        }
    }

    /** Ringkasan memakai hasil susunan siswa, termasuk urutan dan balok yang diputar. */
    void drawResult(Canvas c, float width) {
        ink.round(c, 1, 1, width - 2, RESULT_HEIGHT - 2, 18, AppTheme.pick(0xFFF0F8F7, AppTheme.surface()));
        drawArrangement(c, false, width / 2, RESULT_HEIGHT / 2f, WIDTH - 32, RESULT_HEIGHT - 30, 45);
    }

    private void drawArrangement(Canvas c, boolean target, float cx, float cy,
                                 float width, float height, float maxUnit) {
        int minX = PetakUmpetAssemblyModel.COLS, minY = PetakUmpetAssemblyModel.ROWS;
        int maxX = 0, maxY = 0;
        for (int i = 0; i < COUNT; i++) if (target || model.placed[i]) {
            int x = column(i, target), y = row(i, target);
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            maxX = Math.max(maxX, x + (target ? model.targetWidth(i) : model.w[i]));
            maxY = Math.max(maxY, y + (target ? model.targetHeight(i) : model.h[i]));
        }
        if (maxX <= minX || maxY <= minY) return;
        float size = Math.min(maxUnit, Math.min(width / (maxX - minX), height / (maxY - minY)));
        float depth = size * .22f;
        float left = cx - (size * (maxX - minX) + depth) * .5f;
        float top = cy - (size * (maxY - minY) - depth * .75f) * .5f;
        sortByDepth(target);
        for (int i : order) if (target || model.placed[i]) {
            float x = left + size * (column(i, target) - minX);
            float y = top + size * (row(i, target) - minY);
            int w = target ? model.targetWidth(i) : model.w[i];
            int h = target ? model.targetHeight(i) : model.h[i];
            art.solid(c, x, y, w * size, h * size, depth, model.kind(i), false);
        }
    }

    private static RectF centered(float cx, float cy, float w, float h) {
        return new RectF(cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2);
    }

    private void drawPiece(Canvas c, RectF face, int item, float depth, boolean selected) {
        art.solid(c, face.left, face.top, face.width(), face.height(), depth,
                model.kind(item), false);
        if (selected) {
            ink.stroke(TEAL, 2.5f);
            if (model.isBalok(item) || model.kind(item) == PetakUmpetCatalog.Kind.KUBUS) {
                c.drawRect(face, ink.paint);
            } else {
                ink.paint.setPathEffect(DASH);
                c.drawRoundRect(face, 5, 5, ink.paint);
                ink.paint.setPathEffect(null);
            }
        }
    }

    int hit(float x, float y, boolean placing) {
        sortByDepth(false);
        // Saat menaruh bangun, tepi petak kosong tetap milik petak itu sendiri.
        int passes = placing ? 1 : 2;
        for (int pass = 0; pass < passes; pass++) for (int j = COUNT - 1; j >= 0; j--) {
            int i = order[j];
            if (!model.placed[i]) continue;
            RectF face = face(i);
            if (pass == 1) face.inset(-6, -6);
            if (face.contains(x, y)) return i;
        }
        for (int i = 0; i < COUNT; i++) if (!model.placed[i] && slots[i].contains(x, y)) return i;
        return -1;
    }
}
