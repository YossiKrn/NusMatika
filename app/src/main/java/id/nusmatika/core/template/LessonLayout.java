package id.nusmatika.core.template;

/** Ukuran pendamping dan batas lebar untuk judul, soal, papan serta tombol. */
final class LessonLayout {
    static final int GAP = 12, INSET = 12;

    private LessonLayout() { }

    static int sideMargin(int widthDp) {
        return Math.max(16, (widthDp - 480) / 2);
    }

    static int portraitHeight(int widthDp, int heightDp, float fontScale) {
        if (widthDp < 360 || heightDp < 680 || fontScale > 1.15f) return 60;
        return heightDp >= 820 ? 78 : 70;
    }

    static int portraitWidth(int heightDp, boolean cat) {
        return cat ? heightDp - 4 : Math.round(heightDp * .76f);
    }

    /** Dimensi terukur dalam piksel. Gunakan gulir sebelum sasaran sentuh terlalu kecil. */
    static int boardWidth(int width, int height, int available, float density) {
        int fit = Math.round(width * (float) Math.max(0, available) / height);
        int limit = Math.min(width, Math.round(460 * density));
        return Math.min(limit, Math.max(Math.round(300 * density), fit));
    }
}
