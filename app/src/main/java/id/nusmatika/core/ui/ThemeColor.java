package id.nusmatika.core.ui;

import android.content.Context;

/** Warna utama pilihan pengguna. Tanda jawaban benar tetap memakai DakonArtwork.GREEN. */
public enum ThemeColor {
    HIJAU("Hijau", 0xFF58CC02, 0xFF46A302, 0xFF4A9500, 0xFF89E219,
            0xFFE2FFC7, 0xFFF4FBEF, 0xFF9BCC76, 0xFF2D4C1E, 0xFF476337),
    BIRU("Biru", 0xFF1CB0F6, 0xFF1488C2, 0xFF0F78AE, 0xFF6FD0FB,
            0xFFE3F6FF, 0xFFF0F9FE, 0xFF84C9EA, 0xFF17435A, 0xFF3A6073),
    PINK("Pink", 0xFFF472D0, 0xFFC94FA8, 0xFFB03490, 0xFFFAA8E3,
            0xFFFFEAF9, 0xFFFEF3FB, 0xFFE9A3D3, 0xFF5A2149, 0xFF754766);

    private static final String KEY = "warna";
    private static ThemeColor current = HIJAU;
    public final String label;
    /** Muka tombol, bibir gelapnya, tulisan di atas putih, dan kilau. */
    public final int face, edge, ink, light;
    /** Tulisan kecil di atas muka; lalu dasar, garis, judul, dan keterangan kotak level. */
    public final int caption, paper, border, title, note;

    ThemeColor(String label, int face, int edge, int ink, int light,
               int caption, int paper, int border, int title, int note) {
        this.label = label;
        this.face = face;
        this.edge = edge;
        this.ink = ink;
        this.light = light;
        this.caption = caption;
        this.paper = paper;
        this.border = border;
        this.title = title;
        this.note = note;
    }
    public static ThemeColor current() { return current; }
    public static void load(Context context) {
        String saved = AppTheme.preferences(context).getString(KEY, HIJAU.name());
        for (ThemeColor color : values()) if (color.name().equals(saved)) current = color;
    }
    public static void choose(Context context, ThemeColor color) {
        current = color;
        AppTheme.preferences(context).edit().putString(KEY, color.name()).apply();
    }
    public int panel() {
        if (!AppTheme.dark()) return paper;
        switch (this) {
            case BIRU: return 0xFF173C55;
            case PINK: return 0xFF472D48;
            default: return 0xFF223E32;
        }
    }

    public int heading() { return AppTheme.pick(title, caption); }
    public int detail() { return AppTheme.pick(note, AppTheme.muted()); }
    public int link() { return AppTheme.pick(ink, light); }
}
