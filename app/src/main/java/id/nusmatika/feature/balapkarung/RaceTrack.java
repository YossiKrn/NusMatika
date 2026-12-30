package id.nusmatika.feature.balapkarung;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.GameStyle;
import id.nusmatika.core.ui.ThemeColor;

import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Path;
import android.graphics.RectF;

/** Lintasan, pelari, dan jam balapan yang sama untuk Niteni dan Nirokke. */
final class RaceTrack {
    /** Nomor kendali pemain pertama. */
    static final int RACER = 10;
    /** Nomor kendali angka milik jagoan: jarak, kecepatan, lalu waktu. */
    static final int CHIP = 20;
    static final float NAMES_TOP = 590;
    private static final float START = 52, FINISH = 309, TOP = 213, HEIGHT = 318, GROUND = 268, LANE = 75, SIZE = .64f;
    private static final int WOOD = 0xFF795B3D;
    /** Jeda sebelum melompat. */
    private static final float READY_SECONDS = .7f;
    private static final int[] MEDALS = {0xFFFFC800, 0xFFC9D1D6, 0xFFE0A067, 0xFFFFFFFF};
    private static final int[] CONFETTI = {0xFFFF8585, 0xFF1CB0F6, 0xFFFFC800, 0xFF58CC02, 0xFFCE82FF};

    private final DakonArtwork art;
    private final DashPathEffect startDashes = new DashPathEffect(new float[]{4, 5}, 0);
    private final Path checker = new Path(), crown = new Path(), lane = new Path();
    private SackRacerArtwork.RaceSprites sprites;
    private float spriteScale;
    private final RectF[] chips = {new RectF(), new RectF(), new RectF()};
    private long raceMillis, pickMillis = Long.MAX_VALUE / 2;

    RaceTrack(DakonArtwork art) {
        this.art = art;
        for (int row = 0; row * 7 < HEIGHT - 28; row++) {
            float x = FINISH - 7 + row % 2 * 7, y = TOP + 8 + row * 7;
            checker.addRect(x, y, x + 7, Math.min(y + 7, TOP + HEIGHT - 20), Path.Direction.CW);
        }
        crown.moveTo(-10, 0); crown.lineTo(-11, -10); crown.lineTo(-5, -5); crown.lineTo(0, -13);
        crown.lineTo(5, -5); crown.lineTo(11, -10); crown.lineTo(10, 0); crown.close();
    }
    /** Siapkan gambar pelari sebelum halamannya terlihat. */
    void prepare(float scale) {
        if (scale <= 0 || sprites != null && scale == spriteScale) return;
        spriteScale = scale;
        sprites = new SackRacerArtwork.RaceSprites(scale * SIZE);
    }

    // ---- jam ----

    void begin() { raceMillis = 0; }
    void picked() { pickMillis = 0; }
    void skip(TebakJuaraSession race) {
        raceMillis = Math.max(raceMillis, Math.round((READY_SECONDS + length(race)) * 1000));
    }
    /** Benar tepat saat pemain terakhir sampai. */
    boolean tick(TebakJuaraSession race, long delta, boolean reduced) {
        pickMillis += delta;
        boolean racing = race.getPhase() == TebakJuaraSession.Phase.RACE;
        if (racing || race.getPhase() == TebakJuaraSession.Phase.RESULT) raceMillis += delta;
        if (!racing || !reduced && time() < length(race)) return false;
        skip(race);
        race.finishRace();
        return true;
    }
    /** Waktu soal yang berjalan selama satu detik di layar. */
    private static float speedUp(TebakJuaraSession race) { return Math.max(1, race.longestSeconds() / SackRaceMotion.RACE_SECONDS); }
    private static float length(TebakJuaraSession race) { return race.longestSeconds() / speedUp(race); }
    private float time() { return raceMillis / 1000f - READY_SECONDS; }

    /** Tulisan di samping Bara selama belum ada hasil. */
    String status(TebakJuaraSession race) {
        if (race.getPhase() == TebakJuaraSession.Phase.RACE)
            return time() < 0 ? "Bersiap..." : (int) Math.min(race.longestSeconds(), time() * speedUp(race)) + " detik";
        return race.getRound() == 0 ? "Bantu hitung, yuk!" : race.getPick() == TebakJuaraSession.NO_PICK ? "Pilih jagoanmu!"
                : "Jagoanmu " + BalapKarungSession.racerName(race.getPick());
    }

    // ---- sentuhan ----

    static int hit(TebakJuaraSession race, float x, float y) {
        if (!race.canPick() || x < 16 || x > 344) return -1;
        return y >= TOP && y < TOP + 4 * LANE ? RACER + (int) ((y - TOP) / LANE) : -1;
    }
    static int hitName(TebakJuaraSession race, float x, float y) {
        if (!race.canPick() || x < 16 || x > 344 || y < NAMES_TOP || y > NAMES_TOP + 52) return -1;
        return RACER + Math.min(3, (int) ((x - 16) / 83.5f));
    }
    /** Angka jagoan dengan daerah sentuh yang lebih luas dari gambarnya. */
    int hitChip(float x, float y) {
        for (int i = 0; i < chips.length; i++) if (chipBounds(CHIP + i).contains(x, y)) return CHIP + i;
        return -1;
    }
    RectF chip(int id) { return chips[id - CHIP]; }
    RectF chipBounds(int id) {
        RectF chip = chip(id);
        return new RectF(chip.left - 2, chip.top - 14, chip.right + 2, chip.bottom + 16);
    }
    static boolean isChip(int id) { return id >= CHIP && id < CHIP + 3; }
    static BalapKarungSession.Quantity quantity(int id) { return BalapKarungSession.Quantity.values()[id - CHIP]; }
    static boolean isRacer(int id) { return id >= RACER && id < RACER + TebakJuaraSession.RACERS; }
    static RectF bounds(int id) {
        return new RectF(16, TOP + (id - RACER) * LANE, 344, TOP + (id - RACER + 1) * LANE);
    }
    static String describe(TebakJuaraSession race, int id) {
        int racer = id - RACER;
        BalapKarungSession.Quantity unknown = race.unknown();
        return BalapKarungSession.racerName(racer) + (racer == race.getPick() ? ", jagoanmu" : "")
                + ", jarak " + race.distance() + " meter, "
                + (unknown == BalapKarungSession.Quantity.SPEED ? "kecepatan dicari" : "kecepatan " + race.speed(racer) + " meter per detik")
                + ", " + (unknown == BalapKarungSession.Quantity.TIME ? "waktu dicari" : "waktu " + race.seconds(racer) + " detik");
    }

    // ---- gambar ----

    void draw(Canvas c, TebakJuaraSession race, long clock, boolean reduced) {
        int pick = race.getPick();
        boolean result = race.isFinished();
        art.round(c, 16, TOP + 6, 328, HEIGHT, 24, 0xFFD4AA73);
        art.round(c, 16, TOP, 328, HEIGHT, 24, 0xFFF5D7A8);
        if (pick != TebakJuaraSession.NO_PICK) {
            float bottom = GROUND + pick * LANE + 18, top = pick == 0 ? TOP : bottom - LANE;
            float round = pick == 0 ? 22 : 0;
            lane.rewind();
            lane.addRoundRect(18, pick == 0 ? TOP + 2 : top, 342, bottom,
                    new float[]{round, round, round, round, 0, 0, 0, 0}, Path.Direction.CW);
            art.fill(0xFFFFEBC8);
            c.drawPath(lane, art.paint);
        }
        drawRuler(c, race, race.getRound() > 0 || race.isSolved());
        art.round(c, FINISH - 7, TOP + 8, 14, HEIGHT - 28, 0, 0xFFFFF8EB);
        art.fill(0xFF4A4038);
        c.drawPath(checker, art.paint);
        art.stroke(0xFFC29761, 2);
        art.paint.setPathEffect(startDashes);
        c.drawLine(START, TOP + 8, START, TOP + HEIGHT - 20, art.paint);
        art.paint.setPathEffect(null);
        for (int i = 0; i < 3; i++) if (pick < 0 || i != pick && i != pick - 1) {
            art.stroke(0xFFFFF4DE, 2);
            c.drawLine(30, GROUND + i * LANE + 19, 330, GROUND + i * LANE + 19, art.paint);
        }
        for (int racer = 0; racer < TebakJuaraSession.RACERS; racer++) drawRacer(c, race, racer, clock, reduced);
        if (result && race.won() && !reduced) drawConfetti(c, time() - length(race));
    }
    /** Pada ronde pertama panjang lintasan baru terlihat setelah dihitung. */
    private void drawRuler(Canvas c, TebakJuaraSession race, boolean known) {
        float base = TOP + HEIGHT - 6;
        if (!known) {
            art.text(c, "0", START, base, 10.5f, GameStyle.BOLD, WOOD, true);
            art.text(c, "?", FINISH + 2, base, 12, 900, 0xFFA05A00, true);
            return;
        }
        int length = race.distance(), step = length / 6;
        for (int metre = 0; metre <= length; metre += step) {
            float x = START + (FINISH - START) * metre / length;
            art.stroke(0xBFFFFAEE, 1.4f);
            art.paint.setColor(0xBFFFFAEE);
            c.drawLine(x, TOP + 6, x, TOP + HEIGHT - 18, art.paint);
            boolean last = metre == length;
            art.text(c, metre + (last ? " m" : ""), x + (last ? 4 : 0), base, 10.5f, GameStyle.BOLD, WOOD, true);
        }
    }
    private void drawRacer(Canvas c, TebakJuaraSession race, int racer, long clock, boolean reduced) {
        boolean result = race.isFinished();
        boolean moving = result || race.getPhase() == TebakJuaraSession.Phase.RACE, chosen = racer == race.getPick();
        float ground = GROUND + racer * LANE, finish = race.seconds(racer) / speedUp(race), time = time();
        int rank = race.rank(racer);
        if (moving) SackRacerArtwork.drawRace(c, sprites, racer, rank - 1, START, FINISH - START, ground, SIZE, time, finish, reduced);
        else SackRacerArtwork.drawWaiting(c, sprites, racer, START, ground, SIZE, clock * .001f,
                chosen ? pickMillis * .001f : 60, reduced);
        String name = BalapKarungSession.racerName(racer);
        if (chosen) {
            art.round(c, 20, ground + 4, 36, 14, 7, ThemeColor.current().ink);
            art.text(c, name, 38, ground + 15, 11, 900, 0xFFFFFFFF, true);
        } else art.text(c, name, 22, ground + 14, 11.5f, GameStyle.BOLD, WOOD, false);
        if (!moving) {
            if (race.getRound() > 0 || racer == TebakJuaraSession.GUIDE) drawData(c, race, racer, ground, clock, reduced);
            return;
        }
        if (time < finish) return;
        String text = race.seconds(racer) + " detik" + (result ? " · " + race.speed(racer) + " m/detik" : "");
        art.text(c, "", 0, 0, 12.5f, 900, 0, false);
        float width = art.paint.measureText(text) + 16, x = FINISH - 22 - width;
        art.round(c, x, ground - 34, width, 22, 11, rank == 1 ? GameStyle.RIGHT_INK
                : race.getRound() > 0 && chosen ? GameStyle.WRONG_INK : GameStyle.INK);
        art.text(c, text, x + width / 2, ground - 18.5f, 12.5f, 900, 0xFFFFFFFF, true);
        art.circle(c, FINISH + 24, ground - 8, 9, MEDALS[rank - 1]);
        art.stroke(0x403C2814, 1.2f);
        art.paint.setColor(0x403C2814);
        c.drawCircle(FINISH + 24, ground - 8, 9, art.paint);
        art.text(c, Integer.toString(rank), FINISH + 24, ground - 3.7f, 12, 900, GameStyle.INK, true);
        if (rank == 1) {
            c.save();
            c.translate(FINISH, ground - 49 - SackRacerArtwork.lift() * SIZE);
            art.fill(0xFFFFC800);
            c.drawPath(crown, art.paint);
            art.stroke(0xFFE0A000, 1.5f);
            c.drawPath(crown, art.paint);
            c.restore();
        }
    }
    /** Jarak, kecepatan, dan waktu; yang dicari diberi tanda tanya. */
    private void drawData(Canvas c, TebakJuaraSession race, int racer, float ground, long clock, boolean reduced) {
        String[] values = {race.distance() + " m", race.speed(racer) + " m/detik", race.seconds(racer) + " detik"};
        float x = 84;
        boolean chosen = racer == race.getPick();
        for (int i = 0; i < values.length; i++) {
            boolean unknown = race.unknown() != null && i == race.unknown().ordinal() && !(chosen && race.isSolved());
            String text = unknown ? race.quantityName() + " ?" : values[i];
            art.text(c, "", 0, 0, 11, GameStyle.BOLD, 0, false);
            float width = art.paint.measureText(text) + 14;
            art.round(c, x, ground - 50, width, 20, 10, unknown ? 0xFFFFF3C4 : 0xFFFFFFFF);
            if (unknown) {
                art.stroke(0xFFE0A800, 1.5f);
                c.drawRoundRect(x, ground - 50, x + width, ground - 30, 10, 10, art.paint);
            }
            art.text(c, text, x + width / 2, ground - 36, 11, GameStyle.BOLD, GameStyle.INK, true);
            if (chosen) {
                chips[i].set(x, ground - 50, x + width, ground - 30);
                if (race.target() != null && race.target().ordinal() == i) drawCue(c, chips[i], clock, reduced);
            }
            x += width + 4;
        }
    }
    /** Garis hijau dan panah pada angka yang harus diketuk, seperti lubang di Dakon. */
    private void drawCue(Canvas c, RectF chip, long clock, boolean reduced) {
        float pulse = reduced ? 0 : (float) Math.sin(clock / 320.0), out = 2.5f + pulse * .8f;
        art.stroke(0xFF58CC02, 2.6f);
        art.paint.setAlpha(205 + (int) (50 * pulse));
        c.drawRoundRect(chip.left - out, chip.top - out, chip.right + out, chip.bottom + out, 12, 12, art.paint);
        art.paint.setAlpha(255);
        float x = chip.centerX(), top = chip.bottom + 6 + Math.max(0, pulse) * 2;
        art.stroke(0xFF3C8A00, 2.4f);
        c.drawLine(x, top, x, top + 11, art.paint);
        c.drawLine(x - 4, top + 4.5f, x, top, art.paint);
        c.drawLine(x + 4, top + 4.5f, x, top, art.paint);
    }
    private void drawConfetti(Canvas c, float time) {
        if (time < 0 || time > 2.2f) return;
        for (int i = 0; i < 34; i++) {
            float x = 30 + i * 97 % 300, y = 205 + time * (90 + i * 53 % 110) - i % 5 * 18;
            if (y < TOP || y > 525) continue;
            c.save();
            c.translate(x + (float) Math.sin(time * 5 + i) * 6, y);
            c.rotate((float) Math.toDegrees(time * 4 + i));
            art.fill(CONFETTI[i % CONFETTI.length]);
            art.paint.setAlpha(Math.round(255 * (1 - time / 2.2f)));
            c.drawRect(-3, -2, 3, 2, art.paint);
            c.restore();
        }
        art.paint.setAlpha(255);
    }
    /** Empat tombol nama; yang dipilih memakai warna tema. */
    void drawNames(Canvas c, TebakJuaraSession race, int pressed) {
        ThemeColor theme = ThemeColor.current();
        for (int racer = 0; racer < TebakJuaraSession.RACERS; racer++) {
            float x = 16 + racer * 83.5f, down = pressed == RACER + racer ? GameStyle.LIP - 1 : 0;
            boolean chosen = racer == race.getPick();
            if (chosen) GameStyle.raised(c, art.paint, x, NAMES_TOP, 77.5f, 52, down, 2, theme.face, GameStyle.darker(theme.face), theme.panel());
            else GameStyle.raised(c, art.paint, x, NAMES_TOP, 77.5f, 52, down);
            art.text(c, BalapKarungSession.racerName(racer), x + 38.75f, NAMES_TOP + 29 + down, 15, GameStyle.BOLD,
                    chosen ? theme.link() : AppTheme.text(), true);
        }
    }
}
