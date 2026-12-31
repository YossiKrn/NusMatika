package id.nusmatika.feature.engklek;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Mencari bagian yang bolong, bertumpuk, atau kelebihan pada bangun yang sudah terlipat. */
final class EngklekFoldCheck {
    /** Persegi panjang pada sisi bangun: pojok, dua rusuk, dan arah ke luar. */
    static final class Patch {
        final int[] origin, across, down, normal;
        Patch(int[] origin, int[] across, int[] down, int[] normal) {
            this.origin = origin; this.across = across; this.down = down; this.normal = normal;
        }
        int area() { return length(across) * length(down); }
        private static int length(int[] v) { return Math.abs(v[0] + v[1] + v[2]); }
    }

    final List<Patch> holes = new ArrayList<>(), doubled = new ArrayList<>(), extra = new ArrayList<>();
    /** Titik tengah dan jarak terjauhnya, agar bangun berputar di tempat. */
    final double[] center = new double[3];
    final double radius;

    EngklekFoldCheck(EngklekNet.Result net, boolean cuboid) {
        List<int[]> squares = new ArrayList<>();
        int[] low = {99, 99, 99}, high = {-99, -99, -99};
        int[][] origins = new int[EngklekNet.COLUMNS * EngklekNet.ROWS][];
        for (EngklekNet.Face face : net.faces) {
            int width = EngklekNet.width(cuboid, face.cell), height = EngklekNet.height(cuboid, face.cell);
            int[] origin = {0, 0, 0};
            if (face.parent >= 0) {
                int[] from = origins[face.parent];
                EngklekNet.Face parent = null;
                for (EngklekNet.Face other : net.faces) if (other.cell == face.parent) parent = other;
                if (face.direction == 0) origin = move(from, parent.across, EngklekNet.width(cuboid, parent.cell));
                else if (face.direction == 1) origin = move(from, face.across, -width);
                else if (face.direction == 2) origin = move(from, parent.down, EngklekNet.height(cuboid, parent.cell));
                else origin = move(from, face.down, -height);
            }
            origins[face.cell] = origin;
            int[] far = move(move(origin, face.across, width), face.down, height);
            for (int axis = 0; axis < 3; axis++) {
                low[axis] = Math.min(low[axis], Math.min(origin[axis], far[axis]));
                high[axis] = Math.max(high[axis], Math.max(origin[axis], far[axis]));
            }
            // Titik tengah tiap persegi satuan, dikali dua agar tetap bilangan bulat.
            for (int i = 0; i < width; i++) for (int j = 0; j < height; j++)
                squares.add(move(move(move(origin, origin, 1), face.across, 2 * i + 1), face.down, 2 * j + 1));
        }
        List<int[]> once = new ArrayList<>(), twice = new ArrayList<>();
        for (int[] square : squares) {
            if (!holds(once, square)) once.add(square);
            else if (!holds(twice, square)) twice.add(square);
        }
        addPlanes(doubled, twice);
        if (!net.valid && net.faces.size() == 6) compare(once, low, high, cuboid);
        for (Patch hole : holes) {
            int[] far = move(move(hole.origin, hole.across, 1), hole.down, 1);
            for (int axis = 0; axis < 3; axis++) {
                low[axis] = Math.min(low[axis], Math.min(hole.origin[axis], far[axis]));
                high[axis] = Math.max(high[axis], Math.max(hole.origin[axis], far[axis]));
            }
        }
        double square = 0;
        for (int axis = 0; axis < 3 && !net.faces.isEmpty(); axis++) {
            center[axis] = (low[axis] + high[axis]) / 2.0;
            square += Math.pow((high[axis] - low[axis]) / 2.0, 2);
        }
        radius = Math.sqrt(square);
    }

    /** Bandingkan dengan bangun utuh yang paling cocok: mana yang belum tertutup, mana yang keluar batas. */
    private void compare(List<int[]> covered, int[] low, int[] high, boolean cuboid) {
        int[][] sizes = cuboid ? new int[][]{{3, 2, 1}, {3, 1, 2}, {2, 3, 1}, {2, 1, 3}, {1, 3, 2}, {1, 2, 3}}
                : new int[][]{{1, 1, 1}};
        int best = -1;
        int[] corner = null, size = null;
        for (int[] trial : sizes)
            for (int x = low[0] - trial[0] + 1; x < high[0]; x++)
                for (int y = low[1] - trial[1] + 1; y < high[1]; y++)
                    for (int z = low[2] - trial[2] + 1; z < high[2]; z++) {
                        int[] at = {x, y, z};
                        int score = 0;
                        boolean[] whole = {true, true, true, true, true, true};
                        for (int[] square : covered) if (side(square, at, trial) >= 0) score += 10;
                        for (int side = 0; side < 6; side++) {
                            for (int[] square : sideSquares(at, trial, side)) whole[side] &= holds(covered, square);
                            if (whole[side]) score++;
                        }
                        if (score > best) { best = score; corner = at; size = trial; }
                    }
        if (corner == null) return;
        for (int side = 0; side < 6; side++) {
            List<int[]> missing = new ArrayList<>();
            for (int[] square : sideSquares(corner, size, side)) if (!holds(covered, square)) missing.add(square);
            addPatches(holes, missing, side / 2, side % 2 == 0 ? -1 : 1);
        }
        List<int[]> outside = new ArrayList<>();
        for (int[] square : covered) if (side(square, corner, size) < 0) outside.add(square);
        addPlanes(extra, outside);
    }

    private static void addPlanes(List<Patch> out, List<int[]> squares) {
        while (!squares.isEmpty()) {
            int axis = normalAxis(squares.get(0)), level = squares.get(0)[axis];
            List<int[]> plane = new ArrayList<>();
            for (int[] square : squares) if (normalAxis(square) == axis && square[axis] == level) plane.add(square);
            squares.removeAll(plane);
            addPatches(out, plane, axis, 1);
        }
    }

    private static int side(int[] square, int[] corner, int[] size) {
        int axis = normalAxis(square), end = square[axis] / 2 - corner[axis];
        if (end != 0 && end != size[axis]) return -1;
        for (int other = 0; other < 3; other++) {
            if (other != axis && (square[other] < 2 * corner[other]
                    || square[other] > 2 * (corner[other] + size[other]))) return -1;
        }
        return axis * 2 + (end == 0 ? 0 : 1);
    }
    private static List<int[]> sideSquares(int[] corner, int[] size, int side) {
        int axis = side / 2, u = (axis + 1) % 3, v = (axis + 2) % 3;
        List<int[]> squares = new ArrayList<>();
        for (int i = 0; i < size[u]; i++) for (int j = 0; j < size[v]; j++) {
            int[] square = new int[3];
            square[axis] = 2 * (corner[axis] + side % 2 * size[axis]);
            square[u] = 2 * (corner[u] + i) + 1;
            square[v] = 2 * (corner[v] + j) + 1;
            squares.add(square);
        }
        return squares;
    }

    /** Satukan persegi satuan menjadi satu persegi panjang bila bentuknya memungkinkan. */
    private static void addPatches(List<Patch> out, List<int[]> squares, int axis, int outward) {
        if (squares.isEmpty()) return;
        int u = (axis + 1) % 3, v = (axis + 2) % 3;
        int minU = 99, minV = 99, maxU = -99, maxV = -99;
        for (int[] square : squares) {
            minU = Math.min(minU, square[u]); maxU = Math.max(maxU, square[u]);
            minV = Math.min(minV, square[v]); maxV = Math.max(maxV, square[v]);
        }
        int wide = (maxU - minU) / 2 + 1, tall = (maxV - minV) / 2 + 1;
        if (wide * tall != squares.size()) {
            for (int[] square : squares) addPatches(out, Collections.singletonList(square), axis, outward);
            return;
        }
        int[] origin = new int[3], across = new int[3], down = new int[3], normal = new int[3];
        origin[axis] = squares.get(0)[axis] / 2;
        origin[u] = (minU - 1) / 2;
        origin[v] = (minV - 1) / 2;
        across[u] = wide;
        down[v] = tall;
        normal[axis] = outward;
        out.add(new Patch(origin, across, down, normal));
    }
    private static int normalAxis(int[] square) {
        for (int axis = 0; axis < 3; axis++) if (square[axis] % 2 == 0) return axis;
        throw new IllegalArgumentException("Bukan persegi satuan");
    }
    private static boolean holds(List<int[]> squares, int[] wanted) {
        for (int[] square : squares) if (Arrays.equals(square, wanted)) return true;
        return false;
    }
    private static int[] move(int[] from, int[] direction, int steps) {
        return new int[]{from[0] + direction[0] * steps, from[1] + direction[1] * steps, from[2] + direction[2] * steps};
    }
}
