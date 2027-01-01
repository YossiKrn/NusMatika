package id.nusmatika.feature.petakumpet;

import java.util.Random;

public final class AssemblyModelTest {
    private static int checks;
    private static void check(boolean ok, String label) {
        checks++;
        if (!ok) throw new AssertionError(label);
    }
    private static PetakUmpetAssemblyModel solved(int ox, int oy) {
        PetakUmpetAssemblyModel m = new PetakUmpetAssemblyModel();
        check(m.rotate(3) && m.rotate(5), "upright balok");
        check(m.place(0, ox, oy + 5), "base 1");
        check(m.place(1, ox, oy), "top cube");
        check(m.place(2, ox + 2, oy + 5), "base 2");
        check(m.place(3, ox, oy + 3), "upright 1");
        check(m.place(4, ox + 4, oy + 5), "end cube");
        check(m.place(5, ox, oy + 1), "upright 2");
        return m;
    }
    private static void checkDrop() {
        PetakUmpetAssemblyModel m = new PetakUmpetAssemblyModel();
        check(m.rotate(3) && m.place(3, 1, 2), "upright left block");
        String before = m.encode();
        check(m.dropCell(0, 1.44f, 3.04f) == 23, "small overlap snaps to the right edge of the L");
        check(m.dropCell(0, 2.07f, 2.96f) == 23, "same preview from the other direction");
        check(m.dropCell(0, 2.56f, 3.04f) == 23, "close a small gap before rounding to a detached cell");
        check(m.dropCell(0, 2.86f, 3.04f) == 23, "close one empty cell on a shared side");
        check(m.dropCell(0, 4f, 3f) == 25, "two blank cells still allow free placement");
        check(m.dropCell(0, 2f, 4f) == 30, "corner alone does not pull a block sideways");
        check(m.dropCell(0, 1f, 2f) == -1, "do not jump out of a fully occupied cell");
        check(m.dropCell(0, 6f, 1f) == -1, "no drop outside board");
        check(m.dropCell(0, 4f, 5f) == 39, "free placement away from other pieces");
        check(m.encode().equals(before), "preview and failed drops leave saved position intact");
        check(m.place(0, 2, 3) && m.adjacent(0, 2, 3), "both arms of L meet");
        check(m.dropCell(1, 2.06f, 2.56f) == 16, "cube attaches above horizontal arm");
        check(m.dropCell(1, 2f, 3.44f) == 30, "cube attaches below horizontal arm");
        check(m.dropCell(1, 1.43f, 3.03f) == -1, "no snapping into another occupied block");
        check(m.dropCell(3, .1f, 2f) == 15, "one blank column pulls the upright block back to the shared side");
        check(m.dropCell(3, .1f, .1f) == 0, "moving away from the row ignores the old position");
    }
    private static void checkStaggeredBlocks() {
        PetakUmpetAssemblyModel m = new PetakUmpetAssemblyModel();
        check(m.rotate(3) && m.place(3, 1, 2) && m.place(0, 2, 3) && m.place(2, 3, 2),
                "staggered horizontal blocks touching half the upright one");
        String saved = m.encode();
        check(m.dropCell(1, 3, 0) == 10, "blue cube above top block closes the one-cell gap");
        check(m.dropCell(1, 4, 0) == 11, "blue cube can join either half of the upper block");
        check(m.dropCell(1, 6, 2) == 19, "attach cube on the right");
        check(m.dropCell(1, 3, 5) == 31, "attach cube below the lower block");
        check(m.dropCell(1, 6, 6) == 48, "keep distant drops free");
        check(m.dropCell(1, 3, 2) == -1, "occupied cell stays unavailable");
        check(m.encode().equals(saved), "preview never moves existing blocks");
        check(m.place(1, 3, 0), "older snapshots may contain a detached cube");
        PetakUmpetAssemblyModel restored = PetakUmpetAssemblyModel.restore(m.encode());
        check(restored != null && restored.y[1] == 0 && restored.dropCell(1, 3, 0) == 10,
                "restore first, snap only when the user moves the cube");
        check(restored.tap(1, 3, 0) && restored.x[1] == 3 && restored.y[1] == 1,
                "tapping and dragging use the same snap position");
        check(restored.adjacent(1, 3, 1) && restored.placedCount() == 4, "blue cube now touches the upper block");
        PetakUmpetAssemblyModel single = new PetakUmpetAssemblyModel();
        check(single.place(4, 3, 3) && single.dropCell(1, 1, 3) == 23, "attach cube on the left");
        check(single.dropCell(1, 2, 2) == 16, "a diagonal corner has no facing side");
        check(single.dropCell(1, 3, 0) == 3, "two empty rows leave the cube where dropped");
        check(single.dropCell(1, 3, 3) == -1, "direct overlap must not jump across a piece");
        check(single.tap(0, 6, 6) && single.x[0] == 5 && single.y[0] == 6, "alternate end at the edge");
        check(single.place(2, 1, 5) && single.dropCell(1, 3, 5) == 38,
                "one direct connection takes priority over closing a gap elsewhere");
        PetakUmpetAssemblyModel tie = new PetakUmpetAssemblyModel();
        check(tie.place(1, 1, 3) && tie.place(4, 5, 3), "two facing cubes");
        check(tie.dropCell(3, 2, 3) == 23, "cannot shift a connected block into a neighbor");
        check(tie.dropCell(0, 0, 3) == -1, "never jump across the first cube");
        check(tie.rotate(0) && tie.dropCell(0, 2.8f, 3f) == 23 && tie.dropCell(0, 3.2f, 3f) == 25,
                "closer edge wins between two facing cubes");
        check(tie.dropCell(0, 3f, 3f) == 23, "stable tie break when both sides are equally close");
    }

    private static void checkPlayableDrops() {
        for (int n = 0; n < PetakUmpetGuide.COUNT; n++) {
            PetakUmpetAssemblyModel m = PetakUmpetGuide.build(n);
            PetakUmpetGuide.Step step = PetakUmpetGuide.step(n);
            if (step.needsTurn(m)) check(m.rotate(step.item), "turn gate post");
            check(m.dropCell(step.item, step.x, step.y) == step.y * 7 + step.x,
                    "guided target remains reachable, including separate gate feet");
        }
        for (int level = 2; level < PetakUmpetCatalog.LEVEL_COUNT; level++) {
            PetakUmpetAssemblyModel m = new PetakUmpetAssemblyModel(level);
            for (int n = 0; n < PetakUmpetGuide.COUNT; n++) {
                PetakUmpetHint hint = PetakUmpetHint.arrange(m);
                if (hint.turn) check(m.rotate(hint.item), "turn as suggested");
                check(m.tap(hint.item, hint.x, hint.y), "can follow each placement hint");
                check(m.x[hint.item] == hint.x && m.y[hint.item] == hint.y,
                        "do not snap away from the suggested destination");
            }
            check(m.isSolved(), "level remains solvable using tap controls");
        }
    }

    private static void checkLayers() {
        // Siku L, dua atap bergeser satu kolom dan kubus di atas ujung kanan.
        PetakUmpetCatalog.Bounds[] layout = {
                new PetakUmpetCatalog.Bounds(1, 2, 2, 4),
                new PetakUmpetCatalog.Bounds(2, 3, 4, 4),
                new PetakUmpetCatalog.Bounds(3, 2, 5, 3),
                new PetakUmpetCatalog.Bounds(2, 1, 4, 2),
                new PetakUmpetCatalog.Bounds(4, 1, 5, 2),
                null
        };
        int[] order = new int[layout.length];
        checkOrder(layout, order, 0, 1, 2, 3, 4);
        // Nomor keping dan posisi kosong tidak boleh mengubah lapisan.
        PetakUmpetCatalog.Bounds[] reversed = {null,layout[4],layout[3],layout[2],layout[1],layout[0]};
        checkOrder(reversed, order, 5, 4, 3, 2, 1);
        // Tiang kanan lebih rendah satu petak. Kedua balok tetap bersentuhan.
        layout[0] = new PetakUmpetCatalog.Bounds(2, 2, 3, 4);
        layout[1] = new PetakUmpetCatalog.Bounds(1, 1, 2, 3);
        layout[2] = layout[3] = layout[4] = null;
        checkOrder(layout, order, 1, 0);
        layout[0] = layout[1] = null;
        checkOrder(layout, order);
    }

    private static void checkOrder(PetakUmpetCatalog.Bounds[] faces, int[] order, int... expected) {
        check(PetakUmpetCatalog.assemblyDrawingOrder(faces, order) == expected.length, "visible faces");
        for (int i = 0; i < expected.length; i++) {
            check(order[i] == expected[i], "right and upper edges must be painted last at index " + i);
        }
    }

    public static void main(String[] args) {
        checkLayers();
        checkDrop();
        checkStaggeredBlocks();
        checkPlayableDrops();
        PetakUmpetAssemblyModel m = new PetakUmpetAssemblyModel();
        check(m.placedCount() == 0 && !m.isSolved(), "empty board cannot pass");
        check(!m.rotate(1) && m.w[1] == 1 && m.h[1] == 1, "cube cannot change type");
        check(m.place(0, 1, 5), "first placement");
        check(m.magnet(2, 3.15f, 5.1f), "near full side magnet");
        check(!m.magnet(2, 3.4f, 5), "outside magnetic radius");
        check(!m.magnet(2, 3, 6), "corner contact is not side contact");
        check(!m.magnet(2, 1, 5), "overlap is not magnet");
        check(m.place(2, 3, 5) && m.adjacent(2, 3, 5), "attached piece");
        check(m.place(2, 4, 2), "attached piece can be pulled away");
        check(!m.adjacent(2, 4, 2) && m.x[0] == 1 && m.y[0] == 5,
                "detach moves only selected piece");
        int oldX = m.x[2], oldY = m.y[2];
        check(!m.place(2, 1, 5) && m.x[2] == oldX && m.y[2] == oldY,
                "overlap rejected without losing old position");
        check(!m.place(2, -1, 2) && !m.place(2, 6, 2), "outside board rejected");
        m = new PetakUmpetAssemblyModel();
        check(m.place(0, 0, 0) && m.place(1, 0, 1), "rotation fixture");
        check(!m.rotate(0) && m.w[0] == 2 && m.h[0] == 1, "blocked rotation rejected");
        m.placed[1] = false;
        check(m.rotate(0) && m.w[0] == 1 && m.h[0] == 2, "free rotation accepted");

        for (int x = 0; x <= 2; x++) for (int y = 0; y <= 1; y++) {
            m = solved(x, y);
            check(m.isSolved(), "valid L is translation independent");
            m.selected = 5;
            String snapshot = m.encode();
            PetakUmpetAssemblyModel restored = PetakUmpetAssemblyModel.restore(snapshot);
            check(restored != null && snapshot.equals(restored.encode()) && restored.isSolved(),
                    "layout and selection restored");
            // Interchange the two cubes without changing the occupied solid.
            int cx = m.x[1], cy = m.y[1];
            m.x[1] = m.x[4]; m.y[1] = m.y[4]; m.x[4] = cx; m.y[4] = cy;
            check(m.isSolved(), "identical pieces interchangeable");
            m.placed[4] = false;
            check(!m.isSolved(), "missing collected piece cannot pass");
            check(m.place(4, 6, 0) && !m.isSolved(), "all pieces alone do not prove correct shape");
        }
        m.reset();
        check(m.placedCount() == 0 && m.selected == -1 && m.w[3] == 2 && !m.isSolved(), "reset");
        check(PetakUmpetAssemblyModel.restore(null) == null, "null snapshot");
        check(PetakUmpetAssemblyModel.restore("DD1|7") == null, "invalid selection");
        String invalid = solved(0, 0).encode().replace("1,2,5,2,1", "1,0,5,2,1");
        check(PetakUmpetAssemblyModel.restore(invalid) == null, "overlapping snapshot rejected");
        invalid = new PetakUmpetAssemblyModel().encode().replace("0,0,0,2,1", "0,0,0,3,1");
        check(PetakUmpetAssemblyModel.restore(invalid) == null, "wrong dimensions rejected");

        Random random = new Random(318);
        for (int trial = 0; trial < 250; trial++) {
            m = new PetakUmpetAssemblyModel();
            for (int move = 0; move < 30; move++) {
                int item = random.nextInt(6);
                if (random.nextBoolean()) m.rotate(item);
                m.place(item, random.nextInt(9) - 1, random.nextInt(9) - 1);
                for (int i = 0; i < 6; i++)
                    if (m.placed[i]) check(m.fits(i, m.x[i], m.y[i], m.w[i], m.h[i]), "no overlap after edits");
                PetakUmpetAssemblyModel roundTrip =
                        PetakUmpetAssemblyModel.restore(m.encode());
                check(roundTrip != null && m.encode().equals(roundTrip.encode()), "random layout persistence");
            }
        }
        System.out.println("AssemblyModelTest passed: " + checks + " checks");
    }
}

