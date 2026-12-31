package id.nusmatika.feature.petakumpet;

/** Posisi memakai satuan kisi agar tetap sama ketika ukuran layar berubah. */
public final class PetakUmpetAssemblyModel {
    static final int COUNT = PetakUmpetCatalog.ITEM_COUNT, COLS = 7, ROWS = 7;
    static final float SNAP = .32f;
    final int[] x = new int[COUNT], y = new int[COUNT], w = new int[COUNT], h = new int[COUNT];
    final boolean[] placed = new boolean[COUNT];
    final int level;
    private final int targetLeft, targetBottom;
    int selected = -1;
    PetakUmpetAssemblyModel() { this(2); }
    PetakUmpetAssemblyModel(int level) {
        if (level < 2 || level >= PetakUmpetCatalog.LEVEL_COUNT)
            throw new IllegalArgumentException("Level papan");
        this.level = level;
        int width = 0, height = 0;
        for (int i = 0; i < COUNT; i++) {
            PetakUmpetCatalog.Piece p = target(i);
            width = Math.max(width, p.x + p.width);
            height = Math.max(height, p.z + p.height);
        }
        targetLeft = (COLS - width) / 2;
        targetBottom = (ROWS - height) / 2 + height;
        reset();
    }
    private PetakUmpetCatalog.Piece target(int item) { return PetakUmpetCatalog.piece(level, item); }
    PetakUmpetCatalog.Kind kind(int item) { return target(item).kind; }
    boolean isBalok(int i) { return kind(i) == PetakUmpetCatalog.Kind.BALOK; }
    int targetX(int item) { return targetLeft + target(item).x; }
    int targetY(int item) { return targetBottom - target(item).z - targetHeight(item); }
    int targetWidth(int item) { return target(item).width; }
    int targetHeight(int item) { return target(item).height; }
    void reset() {
        selected = -1;
        for (int i = 0; i < COUNT; i++) {
            placed[i] = false; x[i] = 0; y[i] = 0;
            w[i] = isBalok(i) ? 2 : 1; h[i] = 1;
        }
    }
    int placedCount() { int n = 0; for (boolean value : placed) if (value) n++; return n; }
    private boolean hasValidSize(int item) {
        if (!isBalok(item)) return w[item] == 1 && h[item] == 1;
        return w[item] == 2 && h[item] == 1 || w[item] == 1 && h[item] == 2;
    }
    boolean fits(int item, int px, int py, int pw, int ph) {
        if (px < 0 || py < 0 || px + pw > COLS || py + ph > ROWS) return false;
        for (int j = 0; j < COUNT; j++)
            if (j != item && placed[j] && px < x[j] + w[j] && px + pw > x[j]
                    && py < y[j] + h[j] && py + ph > y[j]) return false;
        return true;
    }
    boolean adjacent(int item, int px, int py) {
        for (int j = 0; j < COUNT; j++) {
            if (j == item || !placed[j]) continue;
            boolean vertical = (px + w[item] == x[j] || x[j] + w[j] == px)
                    && Math.min(py + h[item], y[j] + h[j]) > Math.max(py, y[j]);
            boolean horizontal = (py + h[item] == y[j] || y[j] + h[j] == py)
                    && Math.min(px + w[item], x[j] + w[j]) > Math.max(px, x[j]);
            if (vertical || horizontal) return true;
        }
        return false;
    }
    boolean magnet(int item, float px, float py) {
        int gx = Math.round(px), gy = Math.round(py);
        return Math.abs(px - gx) <= SNAP && Math.abs(py - gy) <= SNAP
                && fits(item, gx, gy, w[item], h[item]) && adjacent(item, gx, gy);
    }
    /** Sel yang sama untuk pratinjau dan lepas. Jangan mutasi papan selama diseret. */
    int dropCell(int item, float px, float py) {
        int gx = Math.round(px), gy = Math.round(py);
        if (gx < 0 || gy < 0 || gx + w[item] > COLS || gy + h[item] > ROWS) return -1;
        int cell = fits(item, gx, gy, w[item], h[item]) ? gy * COLS + gx : -1;
        if (cell >= 0 && adjacent(item, gx, gy)) return cell;

        // Tarik celah atau tumpang tindih kecil ke sisi terdekat. Posisi bebas
        // tetap bisa dipilih dengan menggeser sampai mendekati pusat petaknya.
        float best = .70f * .70f;
        for (int y = gy - 1; y <= gy + 1; y++) {
            for (int x = gx - 1; x <= gx + 1; x++) {
                float dx = x - px, dy = y - py, distance = dx * dx + dy * dy;
                if (distance < best && fits(item, x, y, w[item], h[item]) && adjacent(item, x, y)) {
                    best = distance;
                    cell = y * COLS + x;
                }
            }
        }
        return cell;
    }

    boolean place(int item, int px, int py) {
        if (!fits(item, px, py, w[item], h[item])) return false;
        x[item] = px; y[item] = py; placed[item] = true;
        return true;
    }
    boolean rotate(int item) {
        if (!isBalok(item)) return false;
        int pw = h[item], ph = w[item];
        int px = Math.min(x[item], COLS - pw), py = Math.min(y[item], ROWS - ph);
        if (placed[item] && !fits(item, px, py, pw, ph)) return false;
        w[item] = pw; h[item] = ph; x[item] = px; y[item] = py;
        return true;
    }
    boolean isSolved() {
        if (placedCount() != COUNT) return false;
        int minX = COLS, bottom = 0;
        for (int i = 0; i < COUNT; i++) {
            if (!hasValidSize(i) || !fits(i, x[i], y[i], w[i], h[i])) return false;
            minX = Math.min(minX, x[i]);
            bottom = Math.max(bottom, y[i] + h[i]);
        }
        // Huruf L menerima semua cara mengisi siluet seperti sebelumnya. Pada tingkat
        // berikutnya jenis dan letak juga harus sesuai, tetapi keping sejenis boleh bertukar.
        for (int i = 0; i < COUNT; i++) {
            int left = x[i] - minX, base = bottom - y[i] - h[i];
            if (level == 2) {
                for (int dx = 0; dx < w[i]; dx++) for (int dz = 0; dz < h[i]; dz++)
                    if (!insideLetter(left + dx, base + dz)) return false;
            } else {
                boolean matches = false;
                for (int j = 0; j < COUNT; j++) {
                    PetakUmpetCatalog.Piece p = target(j);
                    if (p.kind == kind(i) && left == p.x && base == p.z
                            && w[i] == p.width && h[i] == p.height) {
                        matches = true;
                        break;
                    }
                }
                if (!matches) return false;
            }
        }
        return true;
    }
    private boolean insideLetter(int column, int z) {
        for (int i = 0; i < COUNT; i++) {
            PetakUmpetCatalog.Piece p = target(i);
            if (column >= p.x && column < p.x + p.width && z >= p.z && z < p.z + p.height) return true;
        }
        return false;
    }
    String encode() {
        StringBuilder s = new StringBuilder(level == 2 ? "DD1" : "DD2-" + level).append('|').append(selected);
        for (int i = 0; i < COUNT; i++)
            s.append('|').append(placed[i] ? 1 : 0).append(',').append(x[i]).append(',')
                    .append(y[i]).append(',').append(w[i]).append(',').append(h[i]);
        return s.toString();
    }
    static PetakUmpetAssemblyModel restore(String data) {
        if (data == null || data.length() > 240) return null;
        try {
            String[] parts = data.split("\\|", -1);
            if (parts.length != COUNT + 2) return null;
            int level = 2;
            if (!"DD1".equals(parts[0])) {
                if (!parts[0].matches("DD2-[3-9]")) return null;
                level = Integer.parseInt(parts[0].substring(4));
            }
            PetakUmpetAssemblyModel m = new PetakUmpetAssemblyModel(level);
            m.selected = Integer.parseInt(parts[1]);
            if (m.selected < -1 || m.selected >= COUNT) return null;
            for (int i = 0; i < COUNT; i++) {
                String[] p = parts[i + 2].split(",", -1);
                if (p.length != 5 || !("0".equals(p[0]) || "1".equals(p[0]))) return null;
                m.x[i] = Integer.parseInt(p[1]); m.y[i] = Integer.parseInt(p[2]);
                m.w[i] = Integer.parseInt(p[3]); m.h[i] = Integer.parseInt(p[4]);
                if (m.x[i] < 0 || m.y[i] < 0 || m.x[i] >= COLS || m.y[i] >= ROWS) return null;
                if (!m.hasValidSize(i)) return null;
                if ("1".equals(p[0]) && !m.place(i, m.x[i], m.y[i])) return null;
            }
            return m;
        } catch (IllegalArgumentException invalid) { return null; }
    }
}
