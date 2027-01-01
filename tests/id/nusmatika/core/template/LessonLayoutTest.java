package id.nusmatika.core.template;

/** Ukuran dalam dp. Instruksi boleh bertambah tinggi dan papan tetap bisa digulir. */
public final class LessonLayoutTest {
    public static void main(String[] args) {
        int cases = 0;
        for (int width : new int[]{320, 360, 393, 412, 600, 800}) {
            for (int height : new int[]{568, 640, 740, 915, 1024}) {
                for (float font : new float[]{1f, 1.3f, 2f}) {
                    int content = width - LessonLayout.sideMargin(width) * 2;
                    assert content <= 481 && content <= width - 32 : "Batasi lebar baris dan pertahankan tepi";
                    int size = LessonLayout.portraitHeight(width, height, font);
                    assert size >= 60 && size <= 78 : "Pendamping terlihat tanpa mendominasi papan";
                    if (width < 360 || height < 680 || font > 1.15f) assert size == 60;
                    for (boolean cat : new boolean[]{true, false}) {
                        int portrait = LessonLayout.portraitWidth(size, cat);
                        assert content - portrait - LessonLayout.GAP - 2 * LessonLayout.INSET - 1 >= 190
                                : "Ruang instruksi terlalu sempit";
                    }
                    int board = LessonLayout.boardWidth(content, 400, height - 395, 1);
                    assert board >= Math.min(300, content) && board <= Math.min(460, content);
                    float dense = LessonLayout.boardWidth(content * 3, 1200, (height - 395) * 3, 3) / 3f;
                    assert Math.abs(board - dense) <= 1 : "Kerapatan layar mengubah proporsi";
                    cases++;
                }
            }
        }
        assert LessonLayout.boardWidth(340, 390, 0, 1) == 300 : "Gulir saat ruang terbatas";
        assert LessonLayout.boardWidth(480, 380, 600, 1) == 460 : "Papan tablet tetap terjangkau";
        assert LessonLayout.boardWidth(360, 400, 360, 1) == 324 : "Ikuti rasio papan";
        System.out.println("LessonLayoutTest passed: " + cases + " layouts");
    }
}
