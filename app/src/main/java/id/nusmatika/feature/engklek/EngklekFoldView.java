package id.nusmatika.feature.engklek;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.GameStyle;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Pratinjau 3D: setiap bidang berputar pada engsel rusuknya, bukan gambar pengganti. */
public final class EngklekFoldView extends View {
    private static final int WRONG = 0xFFCB374F;
    boolean showState = true;
    /** Bangun yang sudah terlipat boleh diputar, dan bagian bolongnya ditandai. */
    boolean turnable;
    public interface Host { void onFoldFinished(boolean folded); }
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Host host;
    private long mask = -1;
    private boolean cuboid;
    private float fraction;
    private ValueAnimator animation;
    private EngklekNet.Result result;
    private EngklekFoldCheck check;
    // Putaran dari jari: bagian nyata, lalu sumbunya.
    private double turnW = 1;
    private V turnAxis = new V(0, 0, 0);
    private float touchX, touchY;
    private boolean turning, skipMove;

    public EngklekFoldView(Context context) { this(context, closed -> { }); }

    public EngklekFoldView(Context context, Host host) {
        super(context);
        this.host = host;
        paint.setTypeface(EngklekUi.font(context));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }
    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthSpec),
                MeasureSpec.getMode(heightSpec) == MeasureSpec.EXACTLY ? MeasureSpec.getSize(heightSpec)
                        : EngklekUi.dp(getContext(), turnable ? 280 : 240));
    }
    public void setPattern(long next, boolean box, boolean initiallyClosed) {
        if (mask == next && cuboid == box) return;
        stop();
        mask = next;
        cuboid = box;
        result = EngklekNet.inspect(mask, cuboid);
        check = new EngklekFoldCheck(result, cuboid);
        resetTurn();
        fraction = initiallyClosed ? 1 : 0;
        describe();
        invalidate();
    }
    public boolean closed() { return fraction > .5f; }
    public boolean moving() { return animation != null; }
    public void animateFold(boolean closed) {
        stop();
        if (result == null || result.faces.size() != 6) return;
        ValueAnimator value = ValueAnimator.ofFloat(fraction, closed ? 1 : 0);
        animation = value;
        value.setDuration(1300);
        value.addUpdateListener(frame -> { fraction = (float) frame.getAnimatedValue(); invalidate(); });
        value.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;
            @Override public void onAnimationCancel(Animator animator) { cancelled = true; }
            @Override public void onAnimationEnd(Animator animator) {
                animation = null;
                if (fraction == 0) resetTurn();
                describe();
                if (!cancelled) host.onFoldFinished(closed);
            }
        });
        value.start();
    }
    void finishAnimation() {
        if (animation != null) animation.end();
    }
    public void stop() {
        if (animation != null) animation.cancel();
        animation = null;
    }
    private void describe() {
        setContentDescription("Pratinjau " + (cuboid ? "balok" : "kubus")
                + (closed() ? " terlipat. " : " terbuka. ")
                + (result != null ? result.message : "")
                + (canTurn() ? wrongParts() + " Geser untuk memutar." : ""));
    }
    private String wrongParts() {
        return (check.holes.isEmpty() ? "" : " Masih ada yang bolong.")
                + (check.doubled.isEmpty() ? "" : " Ada sisi yang bertumpuk.")
                + (check.extra.isEmpty() ? "" : " Ada sisi yang kelebihan.");
    }

    private boolean canTurn() {
        return turnable && fraction == 1 && !moving() && result != null && result.faces.size() == 6;
    }
    private void resetTurn() {
        turnW = 1;
        turnAxis = new V(0, 0, 0);
        turning = false;
    }
    /** Bagian depan bangun mengikuti arah geseran jari. */
    private void turn(double right, double down) {
        double amount = Math.hypot(right, down);
        if (amount == 0) return;
        V axis = DOWN.times(right / amount).plus(RIGHT.times(-down / amount));
        axis = axis.times(Math.sin(amount / 2) / Math.sqrt(axis.dot(axis)));
        double w = Math.cos(amount / 2), nextW = w * turnW - axis.dot(turnAxis);
        V next = turnAxis.times(w).plus(axis.times(turnW)).plus(axis.cross(turnAxis));
        double size = Math.sqrt(nextW * nextW + next.dot(next));
        turnW = nextW / size;
        turnAxis = next.times(1 / size);
        invalidate();
    }
    @SuppressLint("ClickableViewAccessibility") // Geseran saja, tidak ada ketukan.
    @Override public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            turning = canTurn() && Math.hypot(event.getX() - getWidth() / 2f, event.getY() - getHeight() / 2f)
                    < getHeight() / 2f;
            skipMove = true;
            // Halaman tidak ikut bergulir saat bangunnya diputar.
            if (turning) getParent().requestDisallowInterceptTouchEvent(true);
        }
        if (!turning) return super.onTouchEvent(event);
        if (action == MotionEvent.ACTION_MOVE && !skipMove) {
            double reach = getHeight() * .4;
            turn((event.getX() - touchX) / reach, (event.getY() - touchY) / reach);
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) turning = false;
        // Jari kedua atau yang terangkat tidak boleh membuat bangunnya melompat.
        skipMove = action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_POINTER_UP;
        touchX = event.getX();
        touchY = event.getY();
        return true;
    }

    private static final class V {
        final double x, y, z;
        V(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
        V plus(V v) { return new V(x + v.x, y + v.y, z + v.z); }
        V times(double scalar) { return new V(x * scalar, y * scalar, z * scalar); }
        V cross(V v) { return new V(y * v.z - z * v.y, z * v.x - x * v.z, x * v.y - y * v.x); }
        static V of(int[] v) { return new V(v[0], v[1], v[2]); }
        double dot(V v) { return x * v.x + y * v.y + z * v.z; }
        V rotate(V axis, double angle) {
            return times(Math.cos(angle)).plus(axis.cross(this).times(Math.sin(angle)))
                    .plus(axis.times(axis.dot(this) * (1 - Math.cos(angle))));
        }
    }
    // Arah kanan, bawah, dan ke mata pada layar; sesuai dengan proyeksi px dan py.
    private static final V RIGHT = new V(.867, 0, -.498), DOWN = new V(.227, .890, .396),
            TO_EYE = new V(.45, -.463, .783);

    private static final class Panel {
        int cell;
        // Tanda untuk bagian yang bolong atau bertumpuk.
        String mark;
        V normal;
        V origin, across, down;
        V[] vertices;
        double depth;
    }

    private List<Panel> panels() {
        List<Panel> panels = new ArrayList<>();
        Map<Integer, Panel> indexed = new HashMap<>();
        double angle = fraction * Math.PI / 2;
        for (EngklekNet.Face face : result.faces) {
            Panel panel = new Panel();
            panel.cell = face.cell;
            Panel parent = indexed.get(face.parent);
            if (parent == null) {
                panel.origin = new V(0, 0, 0);
                panel.across = new V(1, 0, 0);
                panel.down = new V(0, 1, 0);
            } else {
                int direction = face.direction;
                panel.across = direction < 2 ? parent.across.rotate(parent.down,
                        direction == 0 ? angle : -angle) : parent.across;
                panel.down = direction >= 2 ? parent.down.rotate(parent.across,
                        direction == 2 ? -angle : angle) : parent.down;
                if (direction == 0) panel.origin = parent.origin.plus(parent.across.times(
                        EngklekNet.width(cuboid, parent.cell)));
                else if (direction == 1) panel.origin = parent.origin.plus(panel.across.times(
                        -EngklekNet.width(cuboid, panel.cell)));
                else if (direction == 2) panel.origin = parent.origin.plus(parent.down.times(
                        EngklekNet.height(cuboid, parent.cell)));
                else panel.origin = parent.origin.plus(panel.down.times(-EngklekNet.height(cuboid, panel.cell)));
            }
            V width = panel.across.times(EngklekNet.width(cuboid, panel.cell));
            V height = panel.down.times(EngklekNet.height(cuboid, panel.cell));
            panel.vertices = new V[]{panel.origin, panel.origin.plus(width),
                    panel.origin.plus(width).plus(height), panel.origin.plus(height)};
            V center = panel.origin.plus(width.times(.5)).plus(height.times(.5));
            panel.depth = center.dot(TO_EYE);
            panel.normal = panel.across.cross(panel.down);
            panels.add(panel);
            indexed.put(face.cell, panel);
        }
        if (!turnable) return panels;
        if (fraction == 1 && !moving()) {
            for (EngklekFoldCheck.Patch hole : check.holes) panels.add(mark(hole, "Bolong"));
            for (EngklekFoldCheck.Patch twice : check.doubled) panels.add(mark(twice, "Bertumpuk"));
            for (EngklekFoldCheck.Patch extra : check.extra) panels.add(mark(extra, "Kelebihan"));
        }
        double length = Math.sqrt(turnAxis.dot(turnAxis));
        if (length < 1e-6) return panels;
        V axis = turnAxis.times(1 / length), center = center();
        double turned = 2 * Math.atan2(length, turnW);
        if (turned > Math.PI) turned -= 2 * Math.PI;
        for (Panel panel : panels) {
            V middle = new V(0, 0, 0);
            for (int i = 0; i < 4; i++) {
                V arm = panel.vertices[i].plus(center.times(-1));
                panel.vertices[i] = arm.rotate(axis, turned * fraction).plus(center);
                middle = middle.plus(panel.vertices[i].times(.25));
            }
            panel.normal = panel.normal.rotate(axis, turned * fraction);
            panel.depth = middle.dot(TO_EYE);
        }
        return panels;
    }
    private V center() { return new V(check.center[0], check.center[1], check.center[2]); }
    private static Panel mark(EngklekFoldCheck.Patch patch, String text) {
        Panel panel = new Panel();
        panel.mark = text;
        V origin = V.of(patch.origin), across = V.of(patch.across), down = V.of(patch.down);
        panel.vertices = new V[]{origin, origin.plus(across), origin.plus(across).plus(down), origin.plus(down)};
        panel.normal = V.of(patch.normal);
        panel.depth = origin.plus(across.plus(down).times(.5)).dot(TO_EYE);
        return panel;
    }

    /** Dari belakang ke depan. Titik tengah saja tidak cukup bila ada sisi yang bolong. */
    private static List<Panel> backToFront(List<Panel> panels) {
        List<Panel> waiting = new ArrayList<>(panels), order = new ArrayList<>();
        waiting.sort(Comparator.comparingDouble(panel -> panel.depth));
        while (!waiting.isEmpty()) {
            Panel next = waiting.get(0);
            for (Panel candidate : waiting) {
                boolean free = true;
                for (Panel other : waiting) free &= candidate == other || behind(candidate, other)
                        // Sisi yang sebidang memakai urutan tetap agar warnanya tidak berkedip.
                        && (!behind(other, candidate) || panels.indexOf(candidate) < panels.indexOf(other)
                        || !samePlane(candidate, other));
                if (free) { next = candidate; break; }
            }
            waiting.remove(next);
            order.add(next);
        }
        return order;
    }
    private static boolean behind(Panel back, Panel front) {
        return onSide(back, front, -1) || onSide(front, back, 1);
    }
    private static boolean samePlane(Panel a, Panel b) {
        return onSide(a, b, 1) && onSide(a, b, -1);
    }
    /** Apakah semua titik ada di sisi belakang (-1) atau depan (1) dari bidang itu? */
    private static boolean onSide(Panel points, Panel plane, int side) {
        V normal = plane.normal.times(plane.normal.dot(TO_EYE) < 0 ? -side : side);
        for (V vertex : points.vertices)
            if (vertex.plus(plane.vertices[0].times(-1)).dot(normal) < -1e-6) return false;
        return true;
    }
    // Saat terbuka, arah dan ukuran sisi sama seperti pada papan pilihan.
    private double px(V v) { return v.x - fraction * (v.x * .13 + v.z * .50); }
    private double py(V v) { return v.y + fraction * (-v.y * .10 + v.x * .23 + v.z * .40); }

    /** Gambar dan sasaran ketuk memakai proyeksi yang sama, bahkan sebelum bingkai pertama digambar. */
    private final class Projection {
        final float inset = EngklekUi.dp(getContext(), 24);
        final double scale, offsetX, offsetY;

        Projection(List<Panel> panels) {
            double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
            double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
            for (Panel panel : panels) for (V vertex : panel.vertices) {
                minX = Math.min(minX, px(vertex)); maxX = Math.max(maxX, px(vertex));
                minY = Math.min(minY, py(vertex)); maxY = Math.max(maxY, py(vertex));
            }
            double fit = Math.min((getWidth() - inset * 2) / Math.max(.1, maxX - minX),
                    (getHeight() - inset * 3) / Math.max(.1, maxY - minY));
            double middleX = (minX + maxX) * .5, middleY = (minY + maxY) * .5;
            float centerY = (getHeight() - inset) / 2f;
            if (turnable) {
                // Ukuran dan titik tengahnya tetap, ke mana pun bangunnya diputar.
                V center = center();
                double room = (Math.min(getWidth(), getHeight()) / 2f - inset * 1.1) / Math.max(.1, check.radius);
                fit += (Math.min(fit, room) - fit) * fraction;
                middleX += (px(center) - middleX) * fraction;
                middleY += (py(center) - middleY) * fraction;
                centerY += inset / 2 * fraction;
            }
            scale = fit;
            offsetX = getWidth() / 2f - middleX * scale;
            offsetY = centerY - middleY * scale;
        }

        float x(V v) { return (float) (offsetX + px(v) * scale); }
        float y(V v) { return (float) (offsetY + py(v) * scale); }

        void face(Panel panel, Path path) {
            path.rewind();
            path.moveTo(x(panel.vertices[0]), y(panel.vertices[0]));
            for (int i = 1; i < panel.vertices.length; i++)
                path.lineTo(x(panel.vertices[i]), y(panel.vertices[i]));
            path.close();
        }
    }

    boolean tutorialShape(Path out) {
        if (moving() || result == null || result.faces.size() != 6) return false;
        List<Panel> panels = panels();
        Projection projection = new Projection(panels);
        if (projection.scale <= 0) return false;
        Path face = new Path();
        // Satukan juga sisi yang bertumpuk agar tetap bisa diketuk pada contoh pola yang keliru.
        for (Panel panel : panels) {
            projection.face(panel, face);
            if (out.isEmpty()) out.set(face);
            else if (!out.op(face, Path.Op.UNION)) {
                out.rewind();
                return false;
            }
        }
        return !out.isEmpty();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        paint.setColor(AppTheme.pick(0xFFF5F8FC, AppTheme.surface()));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(0, 0, getWidth(), getHeight(), 24, 24, paint);
        if (result == null || result.faces.size() != 6) {
            label(canvas, "Pilih enam sisi yang tersambung untuk melihat lipatan.", getWidth() / 2f,
                    getHeight() / 2f, 11, AppTheme.muted());
            return;
        }
        List<Panel> panels = panels();
        Projection projection = new Projection(panels);
        if (turnable) panels = backToFront(panels);
        else panels.sort(Comparator.comparingDouble(panel -> panel.depth));
        Path path = new Path();
        for (Panel panel : panels) {
            projection.face(panel, path);
            if (panel.mark != null) {
                drawMark(canvas, panel, path, projection);
                continue;
            }
            int order = Long.bitCount(mask & ((1L << panel.cell) - 1));
            int color = EngklekUi.FACE_COLORS[order % 6];
            // Bagian dalam lebih gelap, jadi lubangnya mudah terlihat.
            paint.setColor(turnable && panel.normal.dot(TO_EYE) < 0 ? GameStyle.darker(color) : color);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawPath(path, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(EngklekUi.dp(getContext(), 1.5f));
            paint.setColor(!result.valid && fraction > .8f ? WRONG : EngklekUi.INK);
            canvas.drawPath(path, paint);
            if (cuboid && fraction < .01f) {
                V center = panel.vertices[0].plus(panel.vertices[2]).times(.5);
                String size = EngklekNet.width(true, panel.cell) + "×" + EngklekNet.height(true, panel.cell);
                label(canvas, size, projection.x(center),
                        projection.y(center) + EngklekUi.dp(getContext(), 4), 12, EngklekUi.INK);
            }
        }
        if (!showState && !moving()) return;
        String state = fraction < .01f ? "Pola terbuka"
                : fraction < .99f ? "Lihat gerak sisinya" : result.valid ? "Semua sisi menutup" : "Belum bisa menutup";
        if (canTurn()) label(canvas, "Geser untuk memutar", getWidth() / 2f, projection.inset * .8f, 12, AppTheme.muted());
        label(canvas, state, getWidth() / 2f, getHeight() - projection.inset / 2, 13,
                fraction > .99f && !result.valid ? AppTheme.pick(0xFFCB374F, 0xFFFF9AA1) : AppTheme.pick(EngklekUi.INK, AppTheme.text()));
    }
    private void drawMark(Canvas canvas, Panel panel, Path path, Projection projection) {
        boolean hole = panel.mark.equals("Bolong");
        if (hole) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0x24E5484D);
            canvas.drawPath(path, paint);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(EngklekUi.dp(getContext(), 2.5f));
        paint.setColor(AppTheme.pick(WRONG, 0xFFFF7A84));
        float dash = EngklekUi.dp(getContext(), 6);
        paint.setPathEffect(new DashPathEffect(new float[]{dash, dash * .7f}, 0));
        canvas.drawPath(path, paint);
        paint.setPathEffect(null);
        // Tulisan hanya muncul saat bagiannya cukup menghadap ke mata.
        double facing = panel.normal.dot(TO_EYE);
        if (hole ? facing < .35 : Math.abs(facing) < .35) return;
        V middle = panel.vertices[0].plus(panel.vertices[2]).times(.5);
        float x = projection.x(middle), y = projection.y(middle), high = EngklekUi.dp(getContext(), 10);
        paint.setTextSize(EngklekUi.dp(getContext(), 12));
        float half = paint.measureText(panel.mark) / 2 + high * .7f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(GameStyle.WRONG_PAPER);
        canvas.drawRoundRect(x - half, y - high, x + half, y + high, high, high, paint);
        label(canvas, panel.mark, x, y + high * .4f, 12, GameStyle.WRONG_INK);
    }
    private void label(Canvas canvas, String text, float x, float y, int size, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(EngklekUi.dp(getContext(), size));
        canvas.drawText(text, x, y, paint);
    }
    @Override protected void onDetachedFromWindow() { stop(); super.onDetachedFromWindow(); }
}
