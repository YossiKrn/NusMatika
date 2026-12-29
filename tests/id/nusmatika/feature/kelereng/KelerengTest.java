package id.nusmatika.feature.kelereng;

public final class KelerengTest {
    public static void main(String[] args) {
        checkNiteni();
        for (int angle : new int[]{0, 40, 50, 90, 135, 180}) {
            MarbleShot direct = new MarbleShot(angle, angle);
            assert direct.hit && direct.degrees == angle;
            assert Math.abs(Math.hypot(direct.contactX - MarbleShot.X, direct.contactY - MarbleShot.Y) - 2 * MarbleShot.R) < .0001;
            assert Math.abs(direct.endX - MarbleShot.X - direct.travel * MarbleShot.cos(angle)) < .0001;
        }
        MarbleShot glance = new MarbleShot(50, 56);
        assert glance.hit && glance.degrees < 50 && glance.degrees > 0;
        assert !new MarbleShot(50, 72).hit;
        for (int station : KelerengLesson.STATIONS) {
            for(int i=-220; i<=220; i++) {
                MarbleShot s=new MarbleShot(station,station+i/10.0);
                if(!s.hit)continue;
                assert s.degrees % 5 == 0 && s.travel > 0;
                assert Math.abs(Math.hypot(s.normalX,s.normalY)-1)<1e-7;
                assert Math.abs((s.contactX-s.startX)*s.inY-(s.contactY-s.startY)*s.inX)<1e-7;
                assert Math.abs((s.blueEndX-s.contactX)*s.normalX+(s.blueEndY-s.contactY)*s.normalY)<1e-7;
            }
        }
        assert !new MarbleShot(50, 230).hit;
        assert new MarbleShot(-50, -50).degrees == 50;
        assert KelerengLesson.kind(0) == 0 && KelerengLesson.kind(1) == 1;
        assert KelerengLesson.kind(89) == 1 && KelerengLesson.kind(90) == 2;
        assert KelerengLesson.kind(91) == 3 && KelerengLesson.kind(179) == 3;
        assert KelerengLesson.kind(180) == 4;
        KelerengLesson s = new KelerengLesson(2);
        s.current().hit = true;
        s.current().aim = s.current().station;
        assert !s.check().isEmpty();
        answer(s,50,1); assert s.check().isEmpty();
        s.next();
        assert s.worksheet() && s.expected() == 40;
        answer(s,40,1);
        s.current().sector=0; assert !s.check().isEmpty();
        s.current().sector=2; assert s.check().isEmpty();
        s.next();
        assert s.expected() == 115;
        answer(s,115,3);
        s.current().sector=1; assert s.check().isEmpty();
        s.current().sector=3; assert s.check().isEmpty();
        s.current().sector=2; assert !s.check().isEmpty();
        s.current().sector=1; s.current().correct=true; s.next(); assert !s.finished && !s.worksheet() && s.page==3;
        s.current().aim=s.current().station; s.current().hit=true;
        answer(s,135,3); assert s.check().isEmpty(); s.next();
        assert s.page==4 && s.worksheet() && s.given()==110;
        answer(s,110,3); s.current().sector=1; assert !s.check().isEmpty();
        s.current().sector=2; assert s.check().isEmpty(); s.next(); assert s.finished;
        assert s.steps[1].reason.equals("Dua sinar membentuk sudut ini.");
        for (int sector=0; sector<4; sector++) {
            assert KelerengLesson.sectorAt(KelerengLesson.sectorMid(sector,65),65)==sector;
        }
        System.out.println("Kelereng: tumbukan, arah, jenis sudut, 3N dan LKPD lulus.");
    }

    private static void checkNiteni() {
        KelerengLesson tutorial = new KelerengLesson(0);
        assert tutorial.niteniStep().instruction().equals("Ketuk “Lihat bidikan”.");
        tutorial.next();
        assert tutorial.niteniStep().button.equals("Lihat sentilan");
        tutorial.next();
        assert tutorial.page == 1 && !tutorial.current().hit;
        tutorial.current().hit = tutorial.shot().hit;
        assert tutorial.niteniStep().button.equals("Lihat busur");
        tutorial.current().hit = false;
        assert tutorial.niteniStep().button.equals("Lihat sentilan");
        tutorial.current().hit = true;
        tutorial.next();
        assert tutorial.niteniStep().button.equals("Selesai");
        assert tutorial.niteniStep().purpose.contains(tutorial.expected() + "°");
        tutorial.next();
        assert tutorial.finished && tutorial.niteniStep() == null;
        assert new KelerengLesson(1).niteniStep() == null;
        assert new KelerengLesson(2).niteniStep() == null;
    }

    private static void answer(KelerengLesson s,int degrees,int kind) {
        s.current().answer=String.valueOf(degrees);
        s.current().kind=kind;
        s.current().reason="Dua sinar membentuk sudut ini.";
        s.current().correct=true;
    }
}
