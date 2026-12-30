package id.nusmatika.core.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.SparseArray;

import java.util.List;

// gaya semua permainan: huruf, warna, dan bentuk
public final class GameStyle {
    // warna
    public static final int INK = DakonArtwork.INK, MUTED = 0xFF606967, HINT = 0xFF6F6F6F;
    public static final int CLOSE = 0xFF858C88, LINE = 0xFFE5E5E5, PAPER = 0xFFF7F7F7;
    public static final int RIGHT_PAPER = 0xFFE8F8DA, RIGHT_INK = 0xFF2F6B00;
    public static final int WRONG_PAPER = 0xFFFFE9E9, WRONG_INK = 0xFFA02C2C;
    // tebal dan ukuran huruf
    public static final int REGULAR = 700, BOLD = 850;
    public static final int SMALL = 14, TITLE = 26, LABEL = 17, MESSAGE = 15, NUMBER = 19, WRITING = 16;
    // sudut kotak
    public static final int FIELD_RADIUS = 15, BUTTON_RADIUS = 14, MESSAGE_RADIUS = 14;
    // tinggi bibir tombol
    public static final int LIP = 4;

    private static final SparseArray<Typeface> fonts = new SparseArray<>();

    private GameStyle() { }

    // huruf Nunito
    public static Typeface font(Context context, int weight) {
        Typeface font = fonts.get(weight);
        if (font == null) {
            try {
                font = new Typeface.Builder(context.getAssets(), "fonts/Nunito.ttf")
                        .setFontVariationSettings("'wght' " + weight).build();
            } catch (RuntimeException error) {
                font = Typeface.create("sans-serif", weight >= REGULAR ? Typeface.BOLD : Typeface.NORMAL);
            }
            fonts.put(weight, font);
        }
        return font;
    }

    // ---- untuk halaman yang digambar di kanvas ----

    // tulisan kecil di atas judul
    public static void small(Canvas canvas, DakonArtwork art, String text, float x, float y, float width) {
        fit(canvas, art, text, x, y, width, SMALL, AppTheme.muted());
    }
    public static void title(Canvas canvas, DakonArtwork art, String text, float x, float y, float width) {
        fit(canvas, art, text, x, y, width, TITLE, AppTheme.text());
    }
    // judul kotak isian
    public static void label(Canvas canvas, DakonArtwork art, String text, float x, float y) {
        art.text(canvas, text, x, y, LABEL, BOLD, AppTheme.text(), false);
    }
    // mengecil bila terlalu panjang
    private static void fit(Canvas canvas, DakonArtwork art, String text, float x, float y, float width,
                            float size, int color) {
        art.text(canvas, "", x, y, size, BOLD, color, false);
        float needed = art.paint.measureText(text);
        art.text(canvas, text, x, y, needed > width ? size * width / needed : size, BOLD, color, false);
    }
    // kotak isian
    public static void field(Canvas canvas, DakonArtwork art, float x, float y, float width, float height, int line) {
        art.round(canvas, x, y, width, height, FIELD_RADIUS, AppTheme.field());
        art.stroke(line, 2);
        canvas.drawRoundRect(x, y, x + width, y + height, FIELD_RADIUS, FIELD_RADIUS, art.paint);
    }
    // kotak pesan hijau atau merah
    public static float messageHeight(int lines) { return lines * 20 + 18; }
    public static void message(Canvas canvas, DakonArtwork art, List<String> lines, float x, float y,
                               float width, float height, boolean right) {
        if (lines.isEmpty()) return;
        int ink = right ? RIGHT_INK : WRONG_INK;
        float side = Math.min(12, height * .3f), step = Math.min(20, height / lines.size());
        float size = Math.min(MESSAGE, step * .62f / .75f), widest = 0;
        art.text(canvas, "", x, y, size, BOLD, ink, false);
        for (String line : lines) widest = Math.max(widest, art.paint.measureText(line));
        if (widest > width - 2 * side) size *= (width - 2 * side) / widest;
        art.round(canvas, x, y, width, height, Math.min(MESSAGE_RADIUS, height / 2), right ? RIGHT_PAPER : WRONG_PAPER);
        float baseline = y + (height - step * lines.size()) / 2 + step / 2 + size * .35f;
        for (String line : lines) {
            art.text(canvas, line, x + side, baseline, size, BOLD, ink, false);
            baseline += step;
        }
    }
    // tombol putih timbul
    public static void raised(Canvas canvas, Paint paint, float x, float y, float width, float height, float down) {
        raised(canvas, paint, x, y, width, height, down, 2, AppTheme.line(), AppTheme.line(), AppTheme.surface());
    }
    // tombol timbul yang dipilih
    public static void raised(Canvas canvas, Paint paint, float x, float y, float width, float height, float down,
                              float line, int face, int edge, int paper) {
        float tall = height - LIP;
        round(canvas, paint, x, y + LIP, width, tall, BUTTON_RADIUS, edge);
        round(canvas, paint, x, y + down, width, tall, BUTTON_RADIUS, face);
        round(canvas, paint, x + line, y + line + down, width - 2 * line, tall - 2 * line, BUTTON_RADIUS - line, paper);
    }
    // warna bibir untuk warna muka
    public static int darker(int color) {
        return Color.rgb(Color.red(color) * 4 / 5, Color.green(color) * 4 / 5, Color.blue(color) * 4 / 5);
    }
    private static void round(Canvas canvas, Paint paint, float x, float y, float width, float height,
                              float radius, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawRoundRect(x, y, x + width, y + height, radius, radius, paint);
    }
}
