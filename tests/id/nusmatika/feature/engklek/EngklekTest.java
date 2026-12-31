package id.nusmatika.feature.engklek;

import id.nusmatika.core.template.NiteniStep;

public final class EngklekTest {
    private static int checks;
    private static void verify(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        long[] hexominoes = {34636833L,1082403L,1082465L,1084449L,33891L,35875L,99363L,33831L,35937L,34017L,2196513L,3171L,1127L,1251L,68643L,3111L,68705L,1253L,1505L,2165793L,72737L,199713L,138273L,2275L,6243L,67809L,71777L,198753L,2277L,2529L,137313L,4577L,8673L,67810L,71778L};
        java.util.Set<String> valid = new java.util.HashSet<>();
        for (long mask : hexominoes) {
            EngklekNet.Result result = EngklekNet.inspect(mask, false);
            if (result.valid) valid.add(EngklekNet.canonical(mask));
        }
        verify(valid.size() == 11, "All 35 free hexominoes yield exactly 11 cube nets");
        verify(EngklekNet.inspect(EngklekCatalog.CUBE, false).valid, "Cube sample valid");
        verify(EngklekNet.inspect(EngklekCatalog.BOX, true).valid, "Measured cuboid sample valid");
        verify(EngklekNet.inspect(EngklekCatalog.SECOND_CUBE, false).valid, "Second cube valid");
        verify(!EngklekNet.canonical(EngklekCatalog.CUBE).equals(
                EngklekNet.canonical(EngklekCatalog.SECOND_CUBE)), "Alternative cube is distinct");
        verify(!EngklekNet.inspect(EngklekCatalog.RECTANGLE, false).valid, "Rectangle cannot fold");
        verify(!EngklekNet.inspect(EngklekCatalog.SECOND_CUBE, true).valid,
                "Valid cube topology with incompatible measured faces rejected as cuboid");
        verify(!EngklekNet.inspect(EngklekNet.cells(0,0,1,1,2,2,3,3,4,4,4,5),false).valid,
                "Corner-only contacts are disconnected");
        verify(EngklekCatalog.STAGES.length == 4 && EngklekCatalog.SUBTITLES.length == 4,
                "Four separately playable missions");
        verify(EngklekCatalog.STAGES[0].equals("Niteni") && EngklekCatalog.STAGES[1].equals("Nirokke")
                && EngklekCatalog.STAGES[2].equals("Nambahi") && EngklekCatalog.STAGES[3].equals("Nambahi")
                && !EngklekCatalog.SUBTITLES[2].equals(EngklekCatalog.SUBTITLES[3]), "Named missions with distinct topics");
        for (int stage=0; stage<EngklekCatalog.STAGES.length; stage++) {
            EngklekSession session = new EngklekSession(stage);
            for (int task=0;task<EngklekCatalog.count(stage);task++) {
                verify(!session.advance(), "No advance before answer");
                EngklekCatalog.Task item=session.task();
                if (stage == 3) {
                    verify(item.cuboid, "Second Nambahi uses measured faces throughout");
                    for (int earlier=0; earlier<EngklekCatalog.count(2); earlier++) {
                        verify(!item.title.equals(EngklekCatalog.task(2,earlier).title), "Different question from first Nambahi");
                    }
                    if (item.kind == EngklekCatalog.JUDGE) {
                        verify(EngklekNet.inspect(item.initial, false).valid, "Shape alone is plausible");
                        verify(EngklekNet.inspect(item.initial, true).valid == (item.correctChoice == 1),
                                "Judgement follows physical face dimensions");
                        verify(item.correctReason == (item.correctChoice == 1 ? 0 : 2), "Explain fit or size mismatch");
                    } else if (item.kind == EngklekCatalog.GIFT) {
                        for (int option=0; option<2; option++) {
                            verify(EngklekNet.inspect(item.options[option], false).valid, "Both options fold as cube nets");
                            verify(EngklekNet.inspect(item.options[option], true).valid == (item.correctChoice==option),
                                    "Exactly one option fits the specified box");
                        }
                    } else {
                        verify(item.kind == EngklekCatalog.BUILD && Long.bitCount(item.initial)==3
                                && EngklekNet.inspect(item.reference, true).valid, "Complete a new measured net");
                    }
                }
                if (item.kind==EngklekCatalog.OBSERVE) {
                    NiteniStep fold=EngklekCatalog.observationPrompt(task, false, false);
                    NiteniStep open=EngklekCatalog.observationPrompt(task, true, false);
                    NiteniStep done=EngklekCatalog.observationPrompt(task, false, true);
                    verify(fold.instruction().equals("Ketuk pola berwarna.") &&
                            open.button.equals(new String[]{"kubus","balok","bangun yang terlipat"}[task]),
                            "point to the visible net or folded object");
                    verify(!open.instruction().contains("“") && done.instruction().contains("“"),
                            "quote button labels only on the navigation step");
                    verify(done.button.equals(task+1 == EngklekCatalog.count(0) ? "Selesai" : "Lanjut"),
                            "only the last prompt finishes the tutorial");
                    verify(EngklekCatalog.observationPrompt(task, true, true) == open,
                            "a replayed fold still prompts the child to reopen the net");
                    for (NiteniStep prompt : new NiteniStep[]{fold, open, done}) {
                        verify(prompt.instruction().startsWith("Ketuk") && prompt.instruction().contains(prompt.button)
                                && !prompt.purpose.isEmpty(), "named action and purpose for every fold");
                    }
                    session.observed(false);
                    verify(!session.passed(),"Unfolding alone cannot finish observation");
                    session.observed(true);
                    verify(!session.passed(),"Folding alone cannot finish observation");
                    session=EngklekSession.restore(stage,session.encode());
                    verify(session.observingClosed(), "Resume with Buka pola after folding");
                    session.observed(false);
                    verify(!session.observingClosed(), "Observation ends with the net open");
                } else if (item.editable()) {
                    if(session.isDecomposition()) {
                        verify(!session.canSelect(),"Decomposition starts with closed solid");
                        verify(session.suggestedCell() == -1, "No hint before opening the example");
                        session.openReference();
                        verify(session.canSelect(),"Open edges before selecting net");
                    }
                    long answer=item.kind==EngklekCatalog.OTHER_NET?EngklekCatalog.SECOND_CUBE:item.reference;
                    for(int cell=0;cell<30;cell++) if(EngklekNet.contains(answer & ~item.initial,cell)) {
                        if (stage == 1) verify(session.suggestedCell() == cell, "Suggest a missing example cell");
                        int left = session.remaining();
                        session.toggle(cell);
                        verify(session.remaining() == left - 1, "Count updates after each chosen face");
                    }
                    verify(session.remaining() == 0 && session.suggestedCell() == -1,
                            "Complete board needs no more suggestions");
                    if(item.initial!=0){
                        int fixed=Long.numberOfTrailingZeros(item.initial);
                        long previous=session.selected();session.toggle(fixed);
                        verify(session.selected()==previous,"Given faces cannot be removed");
                    }
                    session.check();
                } else {
                    session.choose(item.correctChoice);
                    session.giveReason((item.correctReason+1)%4);
                    session.check();
                    verify(!session.passed(),"Correct answer needs correct reasoning");
                    session.giveReason(item.correctReason);
                    session.check();
                }
                verify(session.passed(),"Task solved stage="+stage+" task="+task);
                EngklekSession restored=EngklekSession.restore(stage,session.encode());
                verify(restored.passed()&&restored.selected()==session.selected(),"Passing state restores");
                session=restored;
                verify(session.advance(),"Advance after answer");
                session=EngklekSession.restore(stage,session.encode());
            }
            verify(session.complete(),"All tasks in the mission complete");
            if (stage == 2) verify(!EngklekSession.restore(3, session.encode()).complete(),
                    "An old completed Nambahi does not skip the new mission");
        }
        EngklekSession alternative = new EngklekSession(1);
        alternative.toggle(EngklekNet.index(2, 3));
        verify(alternative.suggestedCell() == -1, "Do not impose the example on other solutions");
        alternative.check();
        verify(alternative.passed(), "A different valid lid position still works");
        EngklekSession novel=new EngklekSession(2);
        for(int cell=0;cell<30;cell++)if(EngklekNet.contains(EngklekCatalog.CUBE,cell))novel.toggle(cell);
        novel.check();verify(!novel.passed(),"Original sample cannot count as new");
        novel.resetTask();
        for(int cell=0;cell<30;cell++)if(EngklekNet.contains(EngklekCatalog.SECOND_CUBE,cell))novel.toggle(cell);
        novel.check();verify(novel.passed()&&novel.discoveredCount()==2,"Discover new cube");
        novel.resetTask();
        for(int cell=0;cell<30;cell++)if(EngklekNet.contains(EngklekCatalog.SECOND_CUBE,cell))novel.toggle(cell);
        novel.check();verify(!novel.passed()&&novel.discoveredCount()==2,"Duplicate cannot count again");
        String[] corrupt={"", "EN1|0|-1|0|0|0|0|-1|-1|", "EN1|2|0|-1|1|1|1|0|0|", "EN1|2|999|0|0|0|0|-1|-1|"};
        for(String value:corrupt)verify(!EngklekSession.restore(2,value).complete(),"Corrupt snapshot resets");
        java.util.Random random=new java.util.Random(17);
        for(int i=0;i<10000;i++){
            long mask=random.nextLong()&EngklekNet.BOARD_MASK;
            EngklekNet.Result result=EngklekNet.inspect(mask,i%2==0);
            if(result.valid)verify(Long.bitCount(mask)==6&&result.faces.size()==6,"Valid always has six connected faces");
            String value="EN1|2|0|"+mask+"|1|1|1|-1|-1|";
            verify(!EngklekSession.restore(2,value).complete(),"Random state cannot skip whole course");
        }
        foldCheck();
        System.out.println("PASS "+checks+" checks; 35 hexominoes, 11 cube nets, measured cuboids and full 3N sessions");
    }
    /** Pola yang salah selalu menunjukkan bagian yang keliru. */
    private static void foldCheck() {
        EngklekFoldCheck closed = fold(EngklekCatalog.CUBE, false);
        verify(closed.holes.isEmpty() && closed.doubled.isEmpty() && closed.extra.isEmpty(), "A closed cube has no hole");
        EngklekFoldCheck open = fold(EngklekCatalog.RECTANGLE, false);
        verify(area(open.holes) == 2 && area(open.doubled) == 1, "Three faces share one side, two sides stay open");
        verify(Math.abs(open.radius - Math.sqrt(3) / 2) < 1e-9, "Cube stays centered while turning");
        // Tutup 2 x 2 pada alas 3 x 2: tersisa celah 1 x 2.
        EngklekFoldCheck narrow = fold(EngklekCatalog.task(3, 0).reference, true);
        verify(narrow.doubled.isEmpty() && narrow.holes.size() == 1 && area(narrow.holes) == 2, "Narrow lid leaves a gap");
        java.util.Random random = new java.util.Random(5);
        int folded = 0;
        for (int i = 0; i < 3000; i++) {
            long mask = 0;
            int x = 2, y = 2;
            while (Long.bitCount(mask) < 6) {
                mask |= 1L << EngklekNet.index(x, y);
                if (random.nextBoolean()) x = Math.max(0, Math.min(4, x + random.nextInt(3) - 1));
                else y = Math.max(0, Math.min(5, y + random.nextInt(3) - 1));
            }
            for (boolean box : new boolean[]{false, true}) {
                EngklekNet.Result result = EngklekNet.inspect(mask, box);
                EngklekFoldCheck check = new EngklekFoldCheck(result, box);
                boolean marked = !check.holes.isEmpty() || !check.doubled.isEmpty() || !check.extra.isEmpty();
                verify(marked != result.valid, "Only wrong folds are marked, and every one of them is");
                if (!box) verify(area(check.holes) <= 5 && check.extra.isEmpty()
                        && check.holes.isEmpty() == check.doubled.isEmpty(), "Cube holes");
                folded++;
            }
        }
        verify(folded == 6000, "Random folds");
    }
    private static EngklekFoldCheck fold(long mask, boolean box) {
        return new EngklekFoldCheck(EngklekNet.inspect(mask, box), box);
    }
    private static int area(java.util.List<EngklekFoldCheck.Patch> patches) {
        int total = 0;
        for (EngklekFoldCheck.Patch patch : patches) total += patch.area();
        return total;
    }
}
