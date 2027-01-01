package id.nusmatika.feature.petakumpet;

/** Setiap benda yang ditemukan menjadi satu keping di papan dan satu bangun saat dihitung. */
public final class PetakUmpetCatalog {
    public enum Kind {
        BALOK("Balok"), KUBUS("Kubus"), LIMAS("Limas"), PRISMA("Prisma"), TABUNG("Tabung");
        private final String label;
        Kind(String label) { this.label = label; }
        public String label() { return label; }
    }
    public static final int ITEM_COUNT = 6;
    public static final int ALL_ITEMS = (1 << ITEM_COUNT) - 1;
    public static final float SCENE_WIDTH = 360f, SCENE_HEIGHT = 310f;

    public static final class Piece {
        public final Kind kind;
        public final int x, y, z, width, depth, height;
        private Piece(Kind kind, int x, int y, int z, int width, int depth, int height) {
            this.kind=kind; this.x=x; this.y=y; this.z=z;
            this.width=width; this.depth=depth; this.height=height;
        }
        public String label() { return kind.label(); }
        public double volume() {
            double box = width * depth * height;
            switch (kind) {
                case LIMAS: return box / 3;
                case PRISMA: return box / 2;
                case TABUNG: return box * Math.PI / 4;
                default: return box;
            }
        }
    }

    public static final class Bounds {
        public final float left, top, right, bottom;
        Bounds(float left, float top, float right, float bottom) {
            this.left=left; this.top=top; this.right=right; this.bottom=bottom;
        }
        public boolean contains(float x,float y) {
            return x>=left && x<=right && y>=top && y<=bottom;
        }
        public float centerX() { return (left+right)*.5f; }
        public float centerY() { return (top+bottom)*.5f; }
    }

    private static Piece block(int x, int z, boolean upright) {
        return new Piece(Kind.BALOK, x, 0, z, upright ? 1 : 2, 1, upright ? 2 : 1);
    }
    private static Piece unit(Kind kind, int x, int z) {
        return new Piece(kind, x, 0, z, 1, 1, 1);
    }
    // x dari kiri, z dari alas. Indeks keping tetap sama meskipun urutan pencarian bebas.
    private static final Piece[][] TARGETS = {
        { block(0, 0, false), unit(Kind.KUBUS, 0, 5), block(2, 0, false),
          block(0, 1, true), unit(Kind.KUBUS, 4, 0), block(0, 3, true) },
        { block(0, 1, true), unit(Kind.KUBUS, 1, 0), unit(Kind.PRISMA, 0, 3),
          block(1, 1, true), unit(Kind.KUBUS, 0, 0), unit(Kind.PRISMA, 1, 3) },
        { block(0, 0, false), unit(Kind.KUBUS, 2, 0), unit(Kind.TABUNG, 1, 1),
          block(1, 2, true), unit(Kind.TABUNG, 1, 4), unit(Kind.LIMAS, 1, 5) },
        { block(1, 0, true), unit(Kind.KUBUS, 0, 0), unit(Kind.TABUNG, 2, 0),
          unit(Kind.PRISMA, 1, 2), unit(Kind.LIMAS, 2, 1), unit(Kind.LIMAS, 0, 1) }
    };
    public static final int LEVEL_COUNT = TARGETS.length + 2;
    private static final String[] TITLES = {"gerbang", "gerbang", "huruf L", "rumah", "menara", "istana"};
    private static final int[][] SPOTS = {
        {2, 4, 0, 3, 5, 1}, {3, 5, 1, 0, 2, 4}, {5, 1, 3, 0, 4, 2}
    };
    // Front-face top-left positions; lessons use different hiding places.
    private static final float[][][] POSITIONS = {
        {{41,177},{276,147},{141,195},{41,254},{279,246},{166,273}},
        {{249,198},{106,261},{74,132},{190,150},{26,218},{191,235}}
    };
    private static final String[][] LOCATIONS = {
        {"di balik semak dekat pohon", "di balik pot dekat sekolah", "di balik pagar kecil dekat bangku",
            "di balik rumput kiri", "di balik semak kanan", "di balik rumput depan"},
        {"di balik pagar kanan", "di balik pot di depan", "di balik semak dekat pohon",
            "di balik semak dekat pintu", "di balik rumput dekat pot kiri", "di balik semak tengah"}
    };

    private PetakUmpetCatalog() { }
    public static Piece piece(int item) { return piece(2, item); }
    public static Piece piece(int level, int item) {
        requireScene(level);
        requireItem(item);
        return TARGETS[Math.max(2, level) - 2][item];
    }
    public static Kind[] kinds(int level) {
        java.util.EnumSet<Kind> kinds = java.util.EnumSet.noneOf(Kind.class);
        for (int i = 0; i < ITEM_COUNT; i++) kinds.add(piece(level, i).kind);
        return kinds.toArray(new Kind[kinds.size()]);
    }
    public static String title(int level) { requireScene(level); return TITLES[level]; }
    static int spot(int level, int item) {
        requireScene(level);
        requireItem(item);
        return level < 3 ? item : SPOTS[level - 3][item];
    }

    /** Arah proyeksi ke kanan atas. Gambar tetangga kiri dan bawah sebelum mukanya. */
    static int assemblyDrawingOrder(Bounds[] faces, int[] order) {
        int pending = 0, count = 0;
        for (int i = 0; i < faces.length; i++) {
            if (faces[i] != null) pending |= 1 << i;
        }
        while (pending != 0) {
            int next = -1;
            for (int i = 0; i < faces.length; i++) {
                if ((pending & (1 << i)) == 0) continue;
                Bounds f = faces[i];
                boolean blocked = false;
                for (int j = 0; j < faces.length; j++) {
                    if ((pending & (1 << j)) == 0 || i == j) continue;
                    Bounds other = faces[j];
                    // Sudut kanan atas juga bisa terkena proyeksi walau hanya bertemu di satu titik.
                    boolean left = other.right == f.left && other.bottom > f.top && other.top <= f.bottom;
                    boolean below = other.top == f.bottom && other.left < f.right && other.right >= f.left;
                    if (left || below) {
                        blocked = true;
                        break;
                    }
                }
                if (!blocked && (next < 0 || f.left < faces[next].left
                        || f.left == faces[next].left && f.bottom > faces[next].bottom)) next = i;
            }
            // Susunan sah di kisi tidak bersiklus. Tetap batasi iterasi jika data rusak.
            if (next < 0) next = Integer.numberOfTrailingZeros(pending);
            order[count++] = next;
            pending &= ~(1 << next);
        }
        return count;
    }

    public static boolean validItem(int item) { return item>=0 && item<ITEM_COUNT; }
    public static int count(Kind kind,int mask) {
        return count(2, kind, mask);
    }
    public static int count(int level, Kind kind, int mask) {
        int count=0;
        for(int i=0;i<ITEM_COUNT;i++) if((mask & (1<<i))!=0 && piece(level,i).kind==kind) count++;
        return count;
    }
    public static Bounds sceneBounds(int level,int item) {
        int slot = spot(level, item);
        float[] position = POSITIONS[Math.min(1, level)][slot];
        float x=position[0],y=position[1];
        float width=piece(level,item).kind==Kind.BALOK?44:25;
        return new Bounds(x,y-9,x+width+10,y+25);
    }
    public static String location(int level,int item) {
        int slot = spot(level, item);
        return LOCATIONS[Math.min(level, 1)][slot];
    }
    public static int hitItem(int level,float x,float y) {
        requireScene(level);
        for(int item=ITEM_COUNT-1;item>=0;item--) if(sceneBounds(level,item).contains(x,y))return item;
        return -1;
    }
    public static String levelTitle(int level) {
        return level == 0 ? "Niteni" : level == 1 ? "Nirokke"
                : level >= 2 && level < LEVEL_COUNT ? "Nambahi" : "";
    }
    private static void requireItem(int item) { if(!validItem(item))throw new IllegalArgumentException("Unknown hidden piece"); }
    private static void requireScene(int level) { if(level<0||level>=LEVEL_COUNT)throw new IllegalArgumentException("Not a search lesson"); }
}
