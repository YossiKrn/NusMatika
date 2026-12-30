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
                assert s.degrees % 5 == 0 && s.travel > 0 && s.travel + 9.4 < 86;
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
        guided();
        drag();
        hints();
        ownPractice();
        System.out.println("Kelereng: tumbukan, arah, jenis sudut, 3N dan LKPD lulus.");
    }

    /** Bidikan bisa diambil, menempel hanya di kelereng merah, dan tidak selesai karena ketukan. */
    private static void drag() {
        KelerengLesson g = new KelerengLesson(1);
        KelerengDrag d = new KelerengDrag(g);
        for (int page = 0; page < 3; page++) {
            d.sync();
            assert d.active() && !d.grab(20, 20);
            double x = d.pathX(0), y = d.pathY(0), u = d.pathX(1), v = d.pathY(1);
            assert x > 12 && x < 308 && y > -12 && y < 238 && Math.hypot(u - x, v - y) > 45;
            assert Math.hypot(u - MarbleShot.X, v - MarbleShot.Y) < 1e-6;
            assert d.grab(x, y) && !d.move(x + 1, y) && !d.moved() && !d.drop();
            assert d.grab(x, y);
            d.move(x + (u - x) * .4, y + (v - y) * .4);
            assert d.moved() && !d.drop();
            d.sync();
            assert Math.hypot(d.pathX(0) - x, d.pathY(0) - y) > 10;
            x = d.pathX(0); y = d.pathY(0);
            assert d.grab(x + 3, y - 3) && d.move(u + 5, v - 2) && !d.move(u + 3, v - 3);
            assert d.drop() && d.aim() == g.current().station;
            g.guideAimed();
            d.sync();
            assert !d.active() && !d.grab(u, v);
            g.current().correct = true;
            g.next();
        }
        assert g.finished;
    }

    /** Petunjuk hanya di Nambahi, tiga langkah, berganti menurut langkahnya, dan hilang setelah benar. */
    private static void hints() {
        assert new KelerengLesson(0).hintText().isEmpty() && new KelerengLesson(1).hintText().isEmpty();
        for (int level = 2; level < 4; level++) {
            KelerengLesson g = new KelerengLesson(level);
            for (g.page = 0; g.page < g.steps.length; g.page++) {
                KelerengLesson.Step s = g.current();
                java.util.Set<String> seen = new java.util.HashSet<>();
                for (int state = 0; state < 4; state++) {
                    s.hit = state > 0;
                    s.ruler = Math.max(0, state - 1);
                    String text = g.hintText();
                    assert text.split("\n").length == 3 && text.startsWith("1. ");
                    seen.add(text);
                }
                assert seen.size() == (g.worksheet() ? 1 : 3);
                s.correct = true;
                assert g.hintText().isEmpty();
            }
        }
    }

    /** Level terakhir: tiga sudut diukur sendiri, lalu dua sudut berpasangan dengan angka baru. */
    private static void ownPractice() {
        KelerengLesson g = new KelerengLesson(3);
        int[] expected = {90, 135, 180, 120, 55}, sector = {-1, -1, -1, 2, 1};
        java.util.Set<Integer> kinds = new java.util.HashSet<>();
        for (int page = 0; page < expected.length; page++) {
            assert g.page == page && !g.finished && g.worksheet() == page > 2;
            KelerengLesson.Step s = g.current();
            if (!g.worksheet()) { s.aim = s.station; s.hit = g.shot().hit; assert s.hit && g.needsRuler(); s.ruler = 2; }
            assert !g.needsRuler();
            assert g.expected() == expected[page];
            int kind = KelerengLesson.kind(expected[page]);
            answer(g, expected[page], kind);
            if (g.worksheet()) {
                assert !g.check().isEmpty();
                s.sector = 0; assert !g.check().isEmpty();
                s.sector = sector[page];
                for (int old = 0; old < 5; old++) {
                    KelerengLesson before = new KelerengLesson(2);
                    before.page = old;
                    assert !before.worksheet() || before.given() != g.given();
                }
            }
            assert g.check().isEmpty();
            s.answer = String.valueOf(180 - expected[page]);
            assert expected[page] == 90 || !g.check().isEmpty();
            kinds.add(kind);
            g.next();
        }
        assert g.finished && kinds.size() == 4;
    }

    private static void guided() {
        KelerengLesson g = new KelerengLesson(1);
        int[] expected = {50, 90, 135};
        boolean[] position = new boolean[3];
        for (int page = 0; page < 3; page++) {
            assert g.guide() == KelerengLesson.Guide.AIM && !g.shot().hit;
            g.guideAimed();
            assert g.guide() == KelerengLesson.Guide.SHOOT && g.shot().hit && g.expected() == expected[page];
            g.guideAimed();
            assert g.guide() == KelerengLesson.Guide.SHOOT;
            assert g.chooseDegrees(expected[page]).isEmpty() && g.current().answer.isEmpty();
            g.current().hit = true;
            assert g.guide() == KelerengLesson.Guide.PLACE;
            g.current().ruler = 1;
            assert g.guide() == KelerengLesson.Guide.ALIGN;
            g.current().ruler = 2;
            assert g.guide() == KelerengLesson.Guide.READ;
            int[] values = g.degreeChoices();
            for (int i = 0; i < 3; i++) {
                if (values[i] == expected[page]) position[i] = true;
                else assert !g.chooseDegrees(values[i]).isEmpty() && g.guide() == KelerengLesson.Guide.READ;
                assert values[i] >= 0 && values[i] <= 180 && values[i] != values[(i + 1) % 3];
            }
            if (expected[page] != 90) assert g.chooseDegrees(180 - expected[page]).contains("kiri");
            assert g.chooseDegrees(expected[page]).isEmpty() && g.guide() == KelerengLesson.Guide.KIND;
            g.next();
            assert g.page == page && !g.finished;
            int kind = KelerengLesson.kind(expected[page]);
            assert !g.chooseKind(kind == 1 ? 2 : 1).isEmpty() && !g.current().correct;
            assert g.chooseKind(kind).isEmpty() && g.guide() == KelerengLesson.Guide.DONE;
            g.next();
        }
        assert g.finished && position[0] && position[1] && position[2];

        KelerengLesson old = new KelerengLesson(1);
        old.current().hit = true; old.current().aim = 56; old.current().ruler = 2; old.current().answer = "3";
        old.prepareGuide();
        assert old.guide() == KelerengLesson.Guide.AIM && old.current().answer.isEmpty();
        old.guideAimed(); old.steps[1].aim = old.steps[1].station;
        old.prepareGuide();
        assert old.guide() == KelerengLesson.Guide.SHOOT && old.steps[1].aim != old.steps[1].station;
        old.current().hit = true; old.current().ruler = 1;
        old.prepareGuide();
        assert old.guide() == KelerengLesson.Guide.ALIGN;

        KelerengLesson own = new KelerengLesson(3);
        assert own.measuring() && !own.guided() && !own.worksheet() && own.steps.length == 5 && new KelerengLesson(2).steps.length == 5 && own.current().aim != own.current().station;
        own.current().aim = own.current().station; own.current().hit = true;
        answer(own, 90, 2); own.current().correct = false;
        assert !own.check().isEmpty();
        own.current().ruler = 2;
        assert own.check().isEmpty();
        assert KelerengLesson.STAGES.length == 4;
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
        assert new KelerengLesson(3).niteniStep() == null;
    }

    private static void answer(KelerengLesson s,int degrees,int kind) {
        s.current().answer=String.valueOf(degrees);
        s.current().kind=kind;
        s.current().reason="Dua sinar membentuk sudut ini.";
        s.current().correct=true;
    }
}
