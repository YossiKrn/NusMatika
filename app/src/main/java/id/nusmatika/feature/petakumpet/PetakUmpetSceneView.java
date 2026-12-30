package id.nusmatika.feature.petakumpet;

import id.nusmatika.core.ui.DakonArtwork;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import java.util.function.IntConsumer;

import static id.nusmatika.feature.petakumpet.PetakUmpetMotion.between;
import static id.nusmatika.feature.petakumpet.PetakUmpetMotion.mix;

/** Gerakan ketuk, angkat, lalu kumpulkan. Hanya latihan yang menerima jawaban siswa. */
final class PetakUmpetSceneView extends FrameLayout {
    private final PetakUmpetSession session;
    private final int stage;
    private final Button[] targets = new Button[PetakUmpetGuide.COUNT];
    private final PetakUmpetArtwork art;
    private final DakonArtwork ink;
    private final PetakUmpetMotion motion;
    private int moving = -1;
    private boolean hint;

    PetakUmpetSceneView(Context context, PetakUmpetSession session, Typeface font, IntConsumer answer) {
        super(context);
        this.session = session;
        // Katalog menentukan pasangan lokasi dan bangun untuk setiap susunan.
        stage = session.getLevel();
        art = new PetakUmpetArtwork(context, font);
        ink = new DakonArtwork(context);
        motion = new PetakUmpetMotion(this);
        setWillNotDraw(false);
        if (session.isDemo()) {
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
            return;
        }
        setSoundEffectsEnabled(false);
        setOnClickListener(v -> answer.accept(-1));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        for (int i = 0; i < targets.length; i++) {
            final int item = i;
            Button button = targets[i] = new Button(context);
            button.setBackgroundColor(Color.TRANSPARENT);
            button.setStateListAnimator(null);
            button.setElevation(0);
            button.setPadding(0, 0, 0, 0);
            button.setContentDescription(PetakUmpetCatalog.piece(stage, i).label()
                    + " " + PetakUmpetCatalog.location(stage, i));
            button.setSoundEffectsEnabled(false);
            button.setOnClickListener(v -> answer.accept(item));
            addView(button);
        }
        refreshTargets();
    }

    private void refreshTargets() {
        if (session.isDemo()) return;
        for (int i = 0; i < targets.length; i++) {
            targets[i].setVisibility(session.isFound(i) ? GONE : VISIBLE);
            targets[i].setEnabled(moving < 0);
        }
    }

    // Titik tengah sama dengan ujung bangun yang disentuh tangan Raka.
    boolean tutorialBounds(Rect out) {
        if (!session.isDemo() || !session.isSearch() || moving >= 0 || getWidth() == 0) return false;
        PetakUmpetCatalog.Bounds spot = PetakUmpetHiding.visible(stage, session.nextItem());
        float scale = getWidth() / PetakUmpetCatalog.SCENE_WIDTH;
        int h = Math.round(48 * getResources().getDisplayMetrics().density);
        int w = Math.max(h, Math.round((spot.right - spot.left + 12) * scale));
        int x = Math.round(spot.centerX() * scale - w / 2f);
        int y = Math.round(spot.centerY() * scale - h / 2f);
        out.set(x, y, x + w, y + h);
        return out.intersect(0, 0, getWidth(), getHeight());
    }

    void demonstrate(Runnable done) {
        moving = session.nextItem();
        setContentDescription("Contoh Raka mengambil " + PetakUmpetCatalog.piece(stage, moving).label()
                + " " + PetakUmpetCatalog.location(stage, moving));
        motion.play(2550, done);
    }

    void collect(int item, Runnable done) {
        moving = item;
        hint = false;
        refreshTargets();
        motion.play(640, () -> {
            moving = -1;
            refreshTargets();
            invalidate();
            done.run();
        });
    }

    void hint() {
        hint = true;
        motion.play(1050, this::invalidate);
    }
    boolean busy() { return moving >= 0 && motion.playing(); }
    void pause() { motion.pause(); }
    void resume() { motion.resume(); }
    void stop() { motion.cancel(); }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        setMeasuredDimension(w, w);
        if (session.isDemo()) return;
        float scale = w / 360f;
        int min = Math.round(48 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < targets.length; i++) {
            PetakUmpetCatalog.Bounds b = PetakUmpetHiding.visible(stage, i);
            int tw = Math.max(min, Math.round((b.right - b.left + 12) * scale));
            targets[i].measure(MeasureSpec.makeMeasureSpec(tw, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(min, MeasureSpec.EXACTLY));
        }
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        if (session.isDemo()) return;
        float scale = (r - l) / 360f;
        for (int i = 0; i < targets.length; i++) {
            PetakUmpetCatalog.Bounds box = PetakUmpetHiding.visible(stage, i);
            int w = targets[i].getMeasuredWidth(), h = targets[i].getMeasuredHeight();
            int x = Math.max(0, Math.min(r - l - w, Math.round(box.centerX() * scale - w / 2f)));
            int y = Math.max(0, Math.min(b - t - h, Math.round(box.centerY() * scale - h / 2f)));
            targets[i].layout(x, y, x + w, y + h);
        }
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float scale = getWidth() / 360f;
        c.save();
        c.scale(scale, scale);
        float t = motion.at();
        int seen = session.getFoundMask();
        boolean demo = session.isDemo();
        boolean lifted = moving >= 0 && (!demo || t >= .34f);
        if (moving >= 0) {
            if (t >= 1) seen |= 1 << moving;
            else seen &= ~(1 << moving);
        }
        art.scene(c, stage, seen, lifted ? moving : -1);
        for (int i = 0; i < targets.length; i++) {
            float x = 30 + i * 60;
            boolean found = (seen & (1 << i)) != 0;
            ink.round(c, x - 26, 317, 52, 40, 12, found ? 0xFFE9F7D9 : 0xFFF1F4F7);
            if (found) drawPiece(c, i, x, 337, 15);
            else ink.circle(c, x, 337, 3, 0xFFC5D1D6);
        }
        if (moving >= 0) drawExample(c, t, demo);
        else if (hint && session.isSearch()) {
            PetakUmpetCatalog.Bounds spot = PetakUmpetHiding.visible(stage, session.nextItem());
            motion.ring(c, spot.centerX(), spot.centerY(), 23 + 3 * (float) Math.sin(t * 12));
            motion.point(c, spot.centerX(), spot.centerY() + 3, 1);
        }
        c.restore();
    }

    private void drawExample(Canvas c, float t, boolean demo) {
        PetakUmpetCatalog.Bounds b = PetakUmpetHiding.visible(stage, moving);
        float x = b.centerX(), y = b.centerY();
        if (demo) {
            if (t < .34f) {
                motion.ring(c, x, y, 27 - 5 * between(t, .05f, .3f));
                motion.point(c, x, y + mix(16, 0, between(t, 0, .26f)), 1f);
                return;
            }
            if (t >= 1) {
                motion.ring(c, 30 + 60 * moving, 337, 19);
                if (!android.animation.ValueAnimator.areAnimatorsEnabled()) motion.point(c, x, y, .92f);
            }
        }
        if (t >= 1) return;
        float up = between(t, demo ? .34f : 0, demo ? .56f : .35f);
        float down = between(t, demo ? .74f : .35f, 1);
        float cx = mix(mix(x, demo ? 180 : x, up), 30 + 60 * moving, down);
        float cy = mix(mix(y, demo ? 93 : y - 54, up), 337, down);
        if (demo && up == 1 && down == 0) {
            ink.round(c, 95, 34, 170, 122, 24, 0xFFFFFFFF);
            ink.text(c, PetakUmpetCatalog.piece(stage, moving).label(), 180, 139, 16, 850, DakonArtwork.INK, true);
        }
        drawPiece(c, moving, cx, cy, mix(mix(22, demo ? 47 : 29, up), 15, down));
    }

    private void drawPiece(Canvas c, int item, float cx, float cy, float unit) {
        PetakUmpetCatalog.Kind kind = PetakUmpetCatalog.piece(stage, item).kind;
        float w = kind == PetakUmpetCatalog.Kind.BALOK ? unit * 2 : unit;
        float depth = unit * .3f;
        art.solid(c, cx - (w + depth) * .5f, cy - unit * .38f, w, unit, depth, kind, false);
    }
}
