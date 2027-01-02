package id.nusmatika.core.karakter;

/** Periksa lipatan dan posisi tangan tanpa memerlukan Android. */
public final class RaniPaperMotionTest {
    public static void main(String[] args) {
        RaniPaperMotion pose = new RaniPaperMotion();
        pose.set(0, false);
        assert pose.left.x == 28 && pose.right.x == 28 && pose.rim == 37;
        assert pose.topY > 0 && pose.gazeX < 0 && pose.down == 1;
        pose.set(540, false);
        checkReach(pose, -1);
        float reachingHeight = pose.torsoScale;
        pose.set(1550, false);
        assert pose.left.x == 0 && pose.right.x == 28;
        pose.set(2000, false);
        assert pose.gazeX > 0 && pose.down == 1;
        pose.set(2230, false);
        checkReach(pose, 1);
        pose.set(3400, false);
        assert pose.left.x == 0 && pose.right.x == 0 && pose.rim == 37;
        assert pose.bodyTilt == 0 && pose.headTilt == 0 && pose.faceTurn == 0;
        pose.set(4370, false);
        assert pose.torsoScale < reachingHeight && pose.bow > 1 : "Rani menekan lipatan terakhir";
        pose.set(4500, false);
        assert pose.rim == 19 && pose.baseY == RaniPaperMotion.FLOOR;
        pose.set(5300, false);
        assert pose.show > 0 && pose.show < 1;
        assert pose.torsoScale > reachingHeight && pose.down > .9f : "Badan tegak sebelum menatap pemain";
        pose.set(6300, false);
        assert pose.show == 1 && pose.topY < 0 && pose.baseY < 0;
        assert pose.down == 0 && pose.gazeX == 0;
        assert pose.bow == 0 && pose.faceTurn == 0 && pose.torsoScale == 1;
        assert Math.abs(pose.bodyTilt) < 3 && Math.abs(pose.headTilt) < 10;
        pose.set(8600, false);
        assert pose.show == 0 && pose.rim == 19 && pose.down == 1;
        for (int t = 0; t < RaniPaperMotion.LOOP; t += 10) {
            pose.set(t, false);
            checkCorner(pose.left);
            checkCorner(pose.right);
            assert pose.rim >= 19 && pose.rim <= 37;
            assert pose.left.gripX + pose.right.gripX >= 12 : "Kedua tangan bertumpuk";
            if (pose.rim < 37) assert pose.left.x == 0 && pose.right.x == 0;
            if (pose.show > 0) {
                assert pose.rim == 19 : "Topi terangkat sebelum selesai dilipat";
                assert pose.left.turned && pose.right.turned;
                assert pose.left.gripY == pose.right.gripY;
                assert pose.rimY <= pose.left.gripY && pose.left.gripY <= pose.baseY;
            } else {
                assert pose.baseY == RaniPaperMotion.FLOOR && pose.down == 1;
            }
            float base = pose.baseY, gaze = pose.gazeX;
            float head = pose.headTilt, body = pose.bodyTilt;
            assert Math.abs(Math.hypot(pose.shoulderX(1) - pose.shoulderX(-1),
                    pose.shoulderY(1) - pose.shoulderY(-1)) - 28) < .001;
            float x = pose.left.gripX, y = pose.left.gripY;
            float u = pose.right.gripX, v = pose.right.gripY;
            pose.set(t + 10, false);
            assert Math.abs(pose.baseY - base) < 1;
            assert Math.abs(pose.gazeX - gaze) < .1f;
            assert Math.abs(pose.bodyTilt - body) < .4f;
            assert Math.abs(pose.headTilt - head) < .6f;
            assert Math.hypot(pose.left.gripX - x, pose.left.gripY - y) < 2;
            assert Math.hypot(pose.right.gripX - u, pose.right.gripY - v) < 2;
            pose.set(t, true);
            assert pose.left.x == 0 && pose.right.x == 0 && pose.rim == 19;
            assert pose.show == 1 && pose.shut == 0 && pose.spark == 0;
            assert pose.down == 0 && pose.gazeX == 0;
            assert pose.bow == 0 && pose.faceTurn == 0 && pose.torsoScale == 1;
        }
        System.out.println("RaniPaperMotionTest passed");
    }

    private static void checkReach(RaniPaperMotion pose, int side) {
        assert side * pose.gazeX > 0 && side * pose.faceTurn > 0;
        assert side * pose.bodyTilt > 0 && side * pose.headTilt > side * pose.bodyTilt;
        assert pose.shoulderY(side) > pose.shoulderY(-side) : "Bahu turun ke arah tangan yang melipat";
    }

    private static void checkCorner(RaniPaperMotion.Corner corner) {
        assert corner.x >= 0 && corner.x <= 28 && Math.abs(corner.x + corner.y - 28) < .001f;
        assert corner.gripX >= 6 && corner.gripX <= 28;
        // Saat diangkat, tangan berada di depan dada dan tidak menutupi wajah.
        assert corner.gripY >= -10 && corner.gripY <= 34;
    }
}
