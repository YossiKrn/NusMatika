package id.nusmatika.core.karakter;

/** Periksa lipatan dan posisi tangan tanpa memerlukan Android. */
public final class RaniPaperMotionTest {
    public static void main(String[] args) {
        RaniPaperMotion pose = new RaniPaperMotion();
        pose.set(0, false);
        assert pose.left.x == 28 && pose.right.x == 28 && pose.rim == 37;
        pose.set(1550, false);
        assert pose.left.x == 0 && pose.right.x == 28;
        pose.set(3400, false);
        assert pose.left.x == 0 && pose.right.x == 0 && pose.rim == 37;
        pose.set(5300, false);
        assert pose.rim == 19 && pose.show == 1;
        for (int t = 0; t < RaniPaperMotion.LOOP; t += 10) {
            pose.set(t, false);
            checkCorner(pose.left);
            checkCorner(pose.right);
            assert pose.rim >= 19 && pose.rim <= 37;
            assert pose.left.gripX + pose.right.gripX >= 12 : "Kedua tangan bertumpuk";
            if (pose.rim < 37) assert pose.left.x == 0 && pose.right.x == 0;
            float x = pose.left.gripX, y = pose.left.gripY;
            float u = pose.right.gripX, v = pose.right.gripY;
            pose.set(t + 10, false);
            assert Math.hypot(pose.left.gripX - x, pose.left.gripY - y) < 2;
            assert Math.hypot(pose.right.gripX - u, pose.right.gripY - v) < 2;
            pose.set(t, true);
            assert pose.left.x == 0 && pose.right.x == 0 && pose.rim == 19;
            assert pose.show == 1 && pose.shut == 0 && pose.spark == 0;
        }
        System.out.println("RaniPaperMotionTest passed");
    }

    private static void checkCorner(RaniPaperMotion.Corner corner) {
        assert corner.x >= 0 && corner.x <= 28 && Math.abs(corner.x + corner.y - 28) < .001f;
        assert corner.gripX >= 6 && corner.gripX <= 28;
        assert corner.gripY >= 0 && corner.gripY <= 37;
    }
}
