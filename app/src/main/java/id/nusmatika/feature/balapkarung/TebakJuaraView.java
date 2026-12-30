package id.nusmatika.feature.balapkarung;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.karakter.BaraTutor;
import id.nusmatika.core.karakter.CharacterMotion;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.GameStyle;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.Build;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.accessibility.AccessibilityEvent;
import java.util.Collections;

/** Papan Tebak juaranya. Nirokke dipandu: ketuk angka yang menyala, lalu pilih hasilnya. Nambahi mengetik sendiri. */
final class TebakJuaraView extends BalapCanvas {
    private static final int INPUT = 205;
    /** Nomor kendali pilihan jawaban pertama. */
    private static final int CHOICE = 30;
    private static final float SLOT_TOP = 583, SLOT_WIDTH = 92, SLOT_HEIGHT = 32, CHOICE_TOP = 621, CHOICE_WIDTH = 104, CHOICE_HEIGHT = 40;
    private static final long FLY_MILLIS = 280, SHAKE_MILLIS = 400;
    /** Ketukan ganda tidak ikut menekan tombol berikutnya. */
    static final long TAP_DELAY = 600;

    private final TebakJuaraSession session;
    private final RaceTrack track;
    private final RectF flyFrom = new RectF();
    private long tick = SystemClock.uptimeMillis(), clock, changedAt, flySince = -FLY_MILLIS, wrongSince = -SHAKE_MILLIS;
    private boolean running = true;

    TebakJuaraView(Context context, TebakJuaraSession session, BaraTutor bara, Host host) {
        super(context, bara, host);
        this.session = session;
        track = new RaceTrack(art);
    }

    @Override void setRunning(boolean active) {
        updateClock();
        running = active;
        tick = SystemClock.uptimeMillis();
        if (active) invalidate();
    }
    @Override void onEdited() { invalidate(); }
    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        track.prepare(scale());
    }
    private void updateClock() {
        long now = Math.max(tick, SystemClock.uptimeMillis());
        if (running) {
            clock += now - tick;
            if (track.tick(session, now - tick, host.isReducedMotion())) {
                changedAt = SystemClock.uptimeMillis();
                // Tombol diperbarui setelah gambar ini selesai.
                post(() -> {
                    host.playTap(session.won());
                    changed(session.resultMessage());
                });
            }
        }
        tick = now;
    }
    private void changed(String spoken) {
        host.onSessionChanged();
        if (!spoken.isEmpty()) announceForAccessibility(spoken);
        sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
        invalidate();
    }

    @Override boolean actionEnabled() { return session.isSolved() || session.canSubmit(); }
    @Override String actionLabel() {
        switch (session.getPhase()) {
            case PICK: return "Pilih jagoan dulu";
            case COLLECT: case CHOOSE: case ANSWER: case READY: return "Mulai balapan!";
            case RACE: return "Lewati";
            default: return !session.won() ? "Pilih jagoan lain" : session.isTyped() ? "Lanjut"
                    : session.getRound() + 1 < TebakJuaraSession.ROUNDS ? "Ronde berikutnya" : "Selesai";
        }
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        if (getWidth() == 0) return;
        updateClock();
        boolean reduced = host.isReducedMotion();
        c.save();
        c.scale(scale(), scale());
        boolean typed = session.isTyped();
        // Di Nambahi masih ada tiga soal cerita sesudahnya.
        drawHeader(c, (session.getRound() + (session.won() ? 1 : 0)) / (typed ? 6f : 3f), clock, reduced);
        GameStyle.small(c, art, (typed ? "Nambahi · " : "Ronde ") + (session.getRound() + 1) + (typed ? "/6" : "/3") + " · Cari " + session.quantityName(), 16, 76, 328);
        GameStyle.title(c, art, session.title(), 16, 112, 328);
        drawGuide(c, reduced);
        track.draw(c, session, clock, reduced);
        if (session.getPhase() == TebakJuaraSession.Phase.PICK) {
            GameStyle.label(c, art, "Ketuk salah satu pemain", 16, 574);
            track.drawNames(c, session, pressed);
        } else if (typed) drawAnswer(c);
        else {
            GameStyle.label(c, art, session.prompt(), 16, 570);
            drawFormula(c, reduced);
            if (session.getPhase() == TebakJuaraSession.Phase.CHOOSE) drawChoices(c, reduced);
        }
        drawAction(c, actionEnabled() ? 1 : 0);
        c.restore();
        if (running && isShown() && (!reduced || session.getPhase() == TebakJuaraSession.Phase.RACE)) postInvalidateOnAnimation();
    }
    /** Garis hijau setelah benar, merah pada bagian yang salah. Isiannya sendiri milik halaman. */
    private void drawAnswer(Canvas c) {
        GameStyle.label(c, art, session.prompt(), 16, 574);
        float top = RaceTrack.NAMES_TOP;
        GameStyle.field(c, art, 16, top, 328, 54, session.numberWrong() ? DakonArtwork.CORAL
                : session.isSolved() ? DakonArtwork.GREEN : AppTheme.line());
        if (!session.unitWrong()) return;
        art.stroke(DakonArtwork.CORAL, 2.5f);
        c.drawRoundRect(244.5f, top + 2.5f, 340.5f, top + 51.5f, 13, 13, art.paint);
    }
    /** Bara dan satu langkah berikutnya. */
    private void drawGuide(Canvas c, boolean reduced) {
        TebakJuaraSession.Phase phase = session.getPhase();
        boolean wrong = session.getWrong() != TebakJuaraSession.Wrong.NONE;
        boolean result = session.isFinished(), ready = phase == TebakJuaraSession.Phase.READY;
        boolean right = ready || result && session.won();
        bara.draw(c, new RectF(19, 126, 161, 198), clock, reduced, right ? BaraTutor.CHEER
                : result || wrong ? BaraTutor.PUZZLED : BaraTutor.LISTEN);
        drawKnown(c);
        if (result || ready || wrong) GameStyle.message(c, art, Collections.singletonList(result ? session.resultMessage()
                : ready ? "Benar, " + session.value(session.unknown()) + "!" : session.wrongMessage()), 147, 170, 197, 22, right);
        else art.text(c, instruction(), 157, 185, 17, GameStyle.BOLD, AppTheme.text(), false);
    }
    /** Dua angka yang sudah diketahui. Rumusnya tidak ditulis, supaya petunjuk tetap berguna. */
    private void drawKnown(Canvas c) {
        if (session.getPick() < 0) return;
        art.text(c, "Diketahui:", 157, 132, 12, GameStyle.BOLD, AppTheme.muted(), false);
        for (int i = 0; i < 2; i++) {
            BalapKarungSession.Quantity part = session.part(i);
            art.text(c, TebakJuaraSession.name(part) + " = " + session.value(part), 157, 148 + 16 * i, 14, GameStyle.BOLD, AppTheme.text(), false);
        }
    }
    private String instruction() {
        BalapKarungSession.Quantity target = session.target();
        if (target != null) return "Ketuk " + (target == BalapKarungSession.Quantity.DISTANCE ? "jaraknya, " + session.value(target)
                : TebakJuaraSession.name(target) + " " + BalapKarungSession.racerName(session.getPick()));
        return session.getPhase() == TebakJuaraSession.Phase.CHOOSE ? "Pilih hasilnya" : track.status(session);
    }
    /** Dua angka masuk ke rumus satu per satu, lalu hasilnya. */
    private void drawFormula(Canvas c, boolean reduced) {
        float fly = reduced ? 1 : Math.min(1, (SystemClock.uptimeMillis() - flySince) / (float) FLY_MILLIS);
        int flying = fly < 1 ? session.getCollected() - 1 : -1;
        for (int i = 0; i < 3; i++) {
            BalapKarungSession.Quantity part = i < 2 ? session.part(i) : session.unknown();
            boolean filled = i < 2 ? i < session.getCollected() && i != flying : session.isSolved();
            slot(c, slotLeft(i), filled ? session.value(part) : i == 2 ? "?" : TebakJuaraSession.name(part), filled,
                    part == session.target() || i == 2 && session.getPhase() == TebakJuaraSession.Phase.CHOOSE);
        }
        String operation = session.unknown() == BalapKarungSession.Quantity.DISTANCE ? "×" : "÷";
        art.text(c, operation, slotLeft(1) - 13, SLOT_TOP + 23, 20, GameStyle.BOLD, AppTheme.text(), true);
        art.text(c, "=", slotLeft(2) - 13, SLOT_TOP + 23, 20, GameStyle.BOLD, AppTheme.text(), true);
        if (flying < 0) return;
        float move = CharacterMotion.ease(fly), x = flyFrom.centerX() + (slotLeft(flying) + SLOT_WIDTH / 2 - flyFrom.centerX()) * move;
        float y = flyFrom.centerY() + (SLOT_TOP + SLOT_HEIGHT / 2 - flyFrom.centerY()) * move;
        float width = flyFrom.width() + (SLOT_WIDTH - flyFrom.width()) * move, height = flyFrom.height() + (SLOT_HEIGHT - flyFrom.height()) * move;
        art.round(c, x - width / 2, y - height / 2, width, height, 10, GameStyle.RIGHT_PAPER);
        art.text(c, session.value(session.part(flying)), x, y + 5, 11 + 5 * move, GameStyle.BOLD, GameStyle.RIGHT_INK, true);
    }
    private static float slotLeft(int index) { return 16 + index * (SLOT_WIDTH + 26); }
    private void slot(Canvas c, float x, String text, boolean filled, boolean active) {
        art.round(c, x, SLOT_TOP, SLOT_WIDTH, SLOT_HEIGHT, 11, filled ? GameStyle.RIGHT_PAPER : AppTheme.field());
        art.stroke(filled || active ? DakonArtwork.GREEN : AppTheme.line(), 2);
        c.drawRoundRect(x, SLOT_TOP, x + SLOT_WIDTH, SLOT_TOP + SLOT_HEIGHT, 11, 11, art.paint);
        art.text(c, text, x + SLOT_WIDTH / 2, SLOT_TOP + 21.5f, filled ? 16 : 14, GameStyle.BOLD,
                filled ? GameStyle.RIGHT_INK : AppTheme.muted(), true);
    }
    private void drawChoices(Canvas c, boolean reduced) {
        for (int i = 0; i < TebakJuaraSession.CHOICES; i++) {
            RectF box = contentBounds(CHOICE + i);
            boolean wrong = i == session.getWrongChoice();
            long time = SystemClock.uptimeMillis() - wrongSince;
            float x = box.left + (wrong && !reduced && time < SHAKE_MILLIS
                    ? (float) (Math.sin(time / 28.0) * 4 * (1 - time / (float) SHAKE_MILLIS)) : 0);
            float down = pressed == CHOICE + i ? GameStyle.LIP - 1 : 0;
            if (wrong) GameStyle.raised(c, art.paint, x, CHOICE_TOP, CHOICE_WIDTH, CHOICE_HEIGHT, down, 2,
                    DakonArtwork.CORAL, GameStyle.darker(DakonArtwork.CORAL), GameStyle.WRONG_PAPER);
            else GameStyle.raised(c, art.paint, x, CHOICE_TOP, CHOICE_WIDTH, CHOICE_HEIGHT, down);
            art.text(c, session.choice(i), x + CHOICE_WIDTH / 2, CHOICE_TOP + 23.5f + down, 16, GameStyle.BOLD,
                    wrong ? GameStyle.WRONG_INK : AppTheme.text(), true);
        }
    }

    @Override int hitContent(float x, float y) {
        switch (session.getPhase()) {
            case PICK:
                int lane = RaceTrack.hit(session, x, y);
                return lane < 0 ? RaceTrack.hitName(session, x, y) : lane;
            case ANSWER: return RaceTrack.hit(session, x, y);
            case COLLECT: return track.hitChip(x, y);
            case CHOOSE:
                // Sedikit lebih luas dari gambarnya agar mudah diketuk jari.
                if (x < 16 || x >= 344 || y < CHOICE_TOP - 5 || y > CHOICE_TOP + CHOICE_HEIGHT + 8) return -1;
                return CHOICE + (int) ((x - 16) * TebakJuaraSession.CHOICES / 328);
            default: return -1;
        }
    }
    @Override RectF contentBounds(int id) {
        if (id >= CHOICE) {
            float left = 16 + (id - CHOICE) * (CHOICE_WIDTH + 8);
            return new RectF(left, CHOICE_TOP, left + CHOICE_WIDTH, CHOICE_TOP + CHOICE_HEIGHT);
        }
        return RaceTrack.isChip(id) ? track.chipBounds(id) : RaceTrack.bounds(id);
    }
    /** Langkah yang sudah dipandu tidak memerlukan lampu petunjuk. */
    @Override boolean hasHint() { return session.isTyped(); }
    @Override BalapKarungSession.Quantity hintQuantity() { return session.canHint() ? session.unknown() : null; }
    @Override int[] controls() {
        switch (session.getPhase()) {
            case PICK: return new int[]{EXIT, HINT, SOUND, 10, 11, 12, 13, ACTION};
            case ANSWER: return session.canPick() ? new int[]{EXIT, HINT, SOUND, 10, 11, 12, 13, INPUT, ACTION}
                    : new int[]{EXIT, HINT, SOUND, INPUT, ACTION};
            case COLLECT: return new int[]{EXIT, SOUND, RaceTrack.CHIP + session.target().ordinal(), ACTION};
            case CHOOSE: return new int[]{EXIT, SOUND, CHOICE, CHOICE + 1, CHOICE + 2, ACTION};
            default: return new int[]{EXIT, SOUND, ACTION};
        }
    }
    @Override String contentLabel(int id) {
        if (id >= CHOICE) return session.choice(id - CHOICE);
        if (RaceTrack.isChip(id)) {
            BalapKarungSession.Quantity quantity = RaceTrack.quantity(id);
            return TebakJuaraSession.name(quantity) + " " + session.value(quantity);
        }
        return RaceTrack.describe(session, id);
    }
    @Override boolean activateContent(int id) {
        if (id == INPUT) {
            host.onRequestInput(false);
            return true;
        }
        if (RaceTrack.isRacer(id)) {
            boolean fresh = id - RaceTrack.RACER != session.getPick();
            if (!session.choose(id - RaceTrack.RACER)) return false;
            if (fresh) track.picked();
            changedAt = 0;
            changed(instruction());
            return true;
        }
        if (RaceTrack.isChip(id)) {
            BalapKarungSession.Quantity quantity = RaceTrack.quantity(id);
            if (!session.collect(quantity)) {
                reject();
                if (session.target() != null) announceForAccessibility(instruction());
                return false;
            }
            flyFrom.set(track.chip(id));
            flySince = SystemClock.uptimeMillis();
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            changed(instruction());
            return true;
        }
        if (id >= CHOICE && id < CHOICE + TebakJuaraSession.CHOICES) {
            if (session.getPhase() != TebakJuaraSession.Phase.CHOOSE) return false;
            boolean right = session.answer(id - CHOICE) == TebakJuaraSession.Wrong.NONE;
            if (!right) {
                wrongSince = SystemClock.uptimeMillis();
                reject();
            }
            host.playTap(right);
            changed(right ? "Benar, " + session.value(session.unknown()) : session.wrongMessage());
            return true;
        }
        if (id != ACTION || !actionEnabled()) return false;
        if (SystemClock.uptimeMillis() - changedAt < TAP_DELAY) return true;
        changedAt = SystemClock.uptimeMillis();
        switch (session.getPhase()) {
            case ANSWER:
                boolean right = session.submit() == TebakJuaraSession.Wrong.NONE;
                tick = changedAt;
                track.begin();
                if (!right) changedAt = 0;
                host.playTap(right);
                changed(right ? "Benar. Balapan dimulai." : session.wrongMessage());
                return true;
            case READY:
                tick = changedAt;
                track.begin();
                session.start();
                changed("Balapan dimulai.");
                return true;
            case RACE:
                track.skip(session);
                invalidate();
                return true;
            default:
                session.advance();
                changed(session.isComplete() ? "" : session.title());
                return true;
        }
    }
    private void reject() {
        performHapticFeedback(Build.VERSION.SDK_INT >= 30 ? HapticFeedbackConstants.REJECT : HapticFeedbackConstants.LONG_PRESS);
    }
}
