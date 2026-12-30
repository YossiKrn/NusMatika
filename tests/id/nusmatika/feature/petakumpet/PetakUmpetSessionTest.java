package id.nusmatika.feature.petakumpet;

import id.nusmatika.core.template.NiteniStep;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import static id.nusmatika.feature.petakumpet.PetakUmpetCatalog.Kind.BALOK;
import static id.nusmatika.feature.petakumpet.PetakUmpetCatalog.Kind.KUBUS;

/** Executable checks for mathematical geometry, collection conservation and replay. */
public final class PetakUmpetSessionTest {
    private static int assertions;
    private PetakUmpetSessionTest(){}
    public static void main(String[] args){
        assemblyGeometry();searchLessons();countingAndAssembly();snapshots();progressAndReplay();
        fourChallenges();
        System.out.println("PASS: Petak Umpet, "+assertions+" assertions");
    }
    private static void assemblyGeometry(){
        Set<String> occupied=new HashSet<String>();
        int blocks=0,cubes=0;
        for(int i=0;i<PetakUmpetCatalog.ITEM_COUNT;i++){
            PetakUmpetCatalog.Piece p=PetakUmpetCatalog.piece(i);
            check(p.depth==1,"all sample pieces have one-unit depth");
            if(p.kind==PetakUmpetCatalog.Kind.BALOK){blocks++;check(p.volume()==2,"a rotated block retains its two-unit volume");}
            else{cubes++;check(p.width==p.height&&p.height==p.depth,"a cube has equal edge lengths");}
            for(int x=p.x;x<p.x+p.width;x++)for(int y=p.y;y<p.y+p.depth;y++)for(int z=p.z;z<p.z+p.height;z++){
                check(occupied.add(cell(x,y,z)),"sample pieces never overlap");
            }
        }
        check(blocks==4&&cubes==2,"numeric keys count solids, not visible faces or unit cubes");
        check(occupied.size()==10,"four blocks plus two cubes conserve ten unit volumes");
        for(int x=0;x<5;x++)check(occupied.contains(cell(x,0,0)),"continuous horizontal arm of L");
        for(int z=0;z<6;z++)check(occupied.contains(cell(0,0,z)),"continuous vertical arm of L");
        for(String position:occupied){
            String[] xyz=position.split(",");int x=Integer.parseInt(xyz[0]),y=Integer.parseInt(xyz[1]),z=Integer.parseInt(xyz[2]);
            check(z==0||occupied.contains(cell(x,y,z-1)),"every elevated unit is supported");
        }
        Set<String> visited=new HashSet<String>();ArrayDeque<String> pending=new ArrayDeque<String>();pending.add(cell(0,0,0));
        while(!pending.isEmpty()){
            String current=pending.removeFirst();if(!visited.add(current))continue;
            String[] xyz=current.split(",");int x=Integer.parseInt(xyz[0]),y=Integer.parseInt(xyz[1]),z=Integer.parseInt(xyz[2]);
            for(int[] delta:new int[][]{{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}}){
                String next=cell(x+delta[0],y+delta[1],z+delta[2]);if(occupied.contains(next)&&!visited.contains(next))pending.add(next);
            }
        }
        check(visited.equals(occupied),"L is one connected solid");
        for(int level=0;level<PetakUmpetProgress.LEVEL_COUNT;level++)for(int i=0;i<PetakUmpetCatalog.ITEM_COUNT;i++){
            PetakUmpetCatalog.Bounds b=PetakUmpetCatalog.sceneBounds(level,i);
            check(b.left>=0&&b.top>=0&&b.right<=360&&b.bottom<=310,"every piece fits the actual scene viewport");
            check(PetakUmpetCatalog.hitItem(level,b.centerX(),b.centerY())==i,"drawn piece and touch geometry agree");
            for(int j=i+1;j<PetakUmpetCatalog.ITEM_COUNT;j++){
                PetakUmpetCatalog.Bounds other=PetakUmpetCatalog.sceneBounds(level,j);
                check(b.right<other.left||other.right<b.left||b.bottom<other.top||other.bottom<b.top,"search pieces have distinct hit regions");
            }
        }
    }
    private static String cell(int x,int y,int z){return x+","+y+","+z;}
    private static void check(boolean condition,String message){assertions++;if(!condition)throw new AssertionError(message);}
    private static PetakUmpetSession roundTrip(PetakUmpetSession s) {
        String data = s.encode();
        PetakUmpetSession copy = PetakUmpetSession.restore(s.getLevel(), data);
        check(copy.encode().equals(data), "exact progress restored");
        return copy;
    }

    private static void searchLessons() {
        PetakUmpetSession example = new PetakUmpetSession(0);
        check(example.showsMarkers(), "only Raka demonstrates the first search");
        Set<String> explanations = new HashSet<>();
        for (int i = 0; i < 12; i++) {
            NiteniStep step = PetakUmpetGuide.demoPrompt(example, false);
            boolean cube = i < 6 ? (i == 1 || i == 4) : i < 8;
            check(step.instruction().startsWith(cube ? "Ketuk kubus" : "Ketuk balok")
                    && !step.instruction().contains("“"), "point to the piece for this example");
            check(!step.purpose.isEmpty() && explanations.add(step.purpose), "specific purpose for each example");
            NiteniStep next = PetakUmpetGuide.demoPrompt(example, true);
            check(!example.finish() && !example.finishPractice(2), "no skipped demonstration");
            check(!example.find(i % 6), "only the selected demonstration updates Niteni");
            check(example.nextExample(), "Next advances without a student answer");
            example = roundTrip(example);
            check(next == PetakUmpetGuide.demoPrompt(example, false), "prompt matches saved next action");
            check(example.foundCount() == Math.min(6, i + 1), "one example at a time");
            check(example.built() == Math.max(0, i - 5), "assembly follows collection");
        }
        NiteniStep filling = PetakUmpetGuide.demoPrompt(example, false);
        check(filling.instruction().equals("Ketuk kotak angka.") && filling.purpose.contains("ketik"),
                "tap the number field to see the count");
        check(PetakUmpetGuide.REASON.instruction().equals("Ketuk kotak alasan.")
                && PetakUmpetGuide.REASON.purpose.contains("menghitung"),
                "tap the reason field to see how to explain the count");
        check(PetakUmpetGuide.demoPrompt(example, true).button.equals("Selesai") && !example.isComplete(),
                "last prompt waits for the learner");
        check(!example.nextExample() && example.finish(), "explicit end after final example");
        check(roundTrip(example).isComplete(), "Niteni stays complete");

        for (int mask = 0; mask < 64; mask++) {
            for (int stage = 0; stage < 2; stage++) {
                PetakUmpetSession s = PetakUmpetSession.restore(stage, "PU1|" + stage + "|" + mask + "|||0|0");
                check(s.getFoundMask() == mask, "migrate every old collection");
                for (int i = 0; i < 6; i++) {
                    if (s.isFound(i)) continue;
                    check(s.nextItem() == i, "skip collected pieces from old saves");
                    int before = s.getFoundMask();
                    if (stage == 0) {
                        NiteniStep next = PetakUmpetGuide.demoPrompt(s, true);
                        check(s.nextExample(), "resume tutorial");
                        check(PetakUmpetGuide.demoPrompt(s, false) == next, "skip old saved finds in the popup");
                    }
                    else {
                        check(!s.nextExample() && !s.showsMarkers(), "practice needs input");
                        for (int wrong = -1; wrong <= 6; wrong++) if (wrong != i) {
                            check(!s.find(wrong) && s.getFoundMask() == before, "wrong tap never adds a piece");
                        }
                        check(s.find(i) && !s.find(i), "collect once");
                    }
                    s = roundTrip(s);
                }
                check(s.isBuilding() && !s.finish() && !s.finishPractice(2), "search alone cannot finish");
                check(s.foundCount(PetakUmpetCatalog.Kind.BALOK) == 4
                        && s.foundCount(PetakUmpetCatalog.Kind.KUBUS) == 2, "whole inventory");
            }
        }
        PetakUmpetSession practice = new PetakUmpetSession(1);
        for (int i = 0; i < 6; i++) practice.find(i);
        for (int i = 0; i < 6; i++) {
            PetakUmpetAssemblyModel board = PetakUmpetGuide.build(practice.built());
            PetakUmpetGuide.Step step = PetakUmpetGuide.step(i);
            String before = board.encode();
            check(!practice.placeGuided(board, (step.item + 1) % 6, step.x, step.y), "wrong shape");
            check(!practice.placeGuided(board, step.item, 0, 0), "wrong cell");
            check(before.equals(board.encode()) && practice.built() == i, "mistakes preserve board");
            if (step.height == 2) {
                check(!practice.placeGuided(board, step.item, step.x, step.y), "rotation required");
                check(board.rotate(step.item), "manual rotation");
            }
            check(practice.placeGuided(board, step.item, step.x, step.y), "correct drop advances");
            check(board.encode().equals(PetakUmpetGuide.build(i + 1).encode()), "exact replay of guided board");
            practice = roundTrip(practice);
        }
        check(!PetakUmpetGuide.build(6).isSolved(), "tutorial does not solve independent challenge");
        practice.setPracticeAnswer("2");
        check(!practice.finishPractice(2), "practice needs written support");
        practice.setPracticeAnswer("3");
        practice.setReason("Ada satu di kiri dan satu di kanan.");
        practice = roundTrip(practice);
        check(!practice.finish() && !practice.finishPractice(3), "wrong answer does not pass");
        practice.setPracticeAnswer("2");
        check(practice.finishPractice(2) && !practice.finishPractice(2), "pass once, after retry");
        check(roundTrip(practice).isComplete(), "typed practice answer persists");
    }

    private static PetakUmpetAssemblyModel solved() {
        PetakUmpetAssemblyModel m = new PetakUmpetAssemblyModel();
        m.rotate(3); m.rotate(5);
        for (int i = 0; i < 6; i++) {
            PetakUmpetCatalog.Piece p = PetakUmpetCatalog.piece(i);
            check(m.place(i, p.x, 6 - p.z - p.height), "L template fits");
        }
        return m;
    }

    private static void countingAndAssembly() {
        PetakUmpetSession s = new PetakUmpetSession(2);
        PetakUmpetAssemblyModel m = PetakUmpetGuide.build(6);
        check(s.isSearch() && s.foundCount() == 0 && !s.nextExample() && !s.finish(), "Nambahi starts empty");
        int[] picks = {4, 1, 5, 2, 0, 3};
        for (int i = 0; i < picks.length; i++) {
            check(s.isSearch() && !s.beginCounting(solved()), "find every piece before assembly");
            check(!s.find(-1) && !s.find(6) && !s.find(32) && s.foundCount() == i, "ignore invalid targets");
            check(s.find(picks[i]) && !s.find(picks[i]), "collect each piece exactly once in any order");
            s = roundTrip(s);
            check(s.foundCount() == i + 1, "Nambahi saves every find");
        }
        check(!s.isSearch() && !s.isBuilding() && !s.isCounting(), "go directly to the L board, not the practice gate");
        check(s.foundCount(PetakUmpetCatalog.Kind.BALOK) == 4
                && s.foundCount(PetakUmpetCatalog.Kind.KUBUS) == 2, "complete inventory");
        check(!s.beginCounting(m), "six pieces in another shape rejected");
        s.setAnswer(BALOK, "4");
        s.setAnswer(KUBUS, "2");
        check(!s.hasAnswer() && !s.assemble(m), "cannot bypass assembly");
        m = solved();
        String before = m.encode();
        check(s.beginCounting(m) && !s.hasAnswer(), "no automatic counts");
        check(s.checkAnswers() == PetakUmpetSession.Feedback.INVALID, "blank is not an answer");
        s.setAnswer(BALOK, "3");
        s.setAnswer(KUBUS, "3");
        s.setReason("Aku menghitung satu per satu.");
        check(s.checkAnswers() == PetakUmpetSession.Feedback.INCORRECT && !s.finish(), "wrong allowed");
        s = roundTrip(s);
        check(s.getAnswer(BALOK).equals("3") && s.getAnswer(KUBUS).equals("3"), "incorrect counts preserved");
        check(before.equals(m.encode()) && !s.assemble(m), "retry preserves drag positions");
        s.setAnswer(BALOK, "4");
        s.setAnswer(KUBUS, "2");
        check(!s.assemble(m) && !s.finish(), "explicit check still required");
        check(s.checkAnswers() == PetakUmpetSession.Feedback.CORRECT, "correct counts");
        check(!s.assemble(PetakUmpetGuide.build(6)), "wrong shape still rejected");
        check(s.assemble(m) && !s.isComplete(), "finish is separate");
        s.setAnswer(BALOK, "2");
        s.setAnswer(KUBUS, "4");
        check(s.getAnswer(BALOK).equals("4"), "lock only after correct check");
        check(roundTrip(s).finish(), "correct pass survives reload");
        check(s.finish() && roundTrip(s).isComplete(), "level complete");
    }

    private static void snapshots() {
        for (int i = 0; i < PetakUmpetProgress.LEVEL_COUNT; i++) {
            for (String invalid : new String[]{"", "PU2|0|0|||0|0", "PU1|0|64|||0|0",
                    "PU1|0|0|||1|1", "PU1|0|0|||0|1", "PU1|2|63|0033|0032|1|1",
                    "PU1|2|0|0034|0032|1|1", "PU1|2|63|zzzz|0032|0|0", "PU1|2|63|0034|0032|0|1",
                    "PU2|1|3|||0|1|6|0", "PU2|1|63|||0|1|7|0", "PU2|0|63|||0|1|2|0", "PU1|9|0|||0|0"}) {
                PetakUmpetSession s = PetakUmpetSession.restore(i, invalid);
                check(!s.isComplete() && !s.isAssembled() && s.built() == 0, "malformed save rejected");
            }
        }
        check(PetakUmpetSession.restore(1, "PU1|1|63|||0|1").isComplete(), "preserve historical stage");
        check(PetakUmpetSession.restore(2, "PU1|2|63|0034|0032|1|1").isComplete(), "preserve historical L");
        PetakUmpetSession old = PetakUmpetSession.restore(2, "PU1|2|63|0034|0032|1|0");
        check(old.isCounting() && !old.hasAnswer() && !old.finish(), "clear old automatic answer only");
        check(PetakUmpetSession.restore(2, "PU2|2|63|||0|0|0|0").isSearch(), "old automatic inventory needs search");
        check(PetakUmpetSession.restore(2, "PU2|2|63|||0|0|0|1").isCounting(), "keep an existing counting task");
        check(PetakUmpetSession.restore(2, "PU3|2|31|||0|0|0|1").isSearch(), "partial inventory cannot reach counting");
        check(roundTrip(PetakUmpetSession.restore(2, "PU3|2|63|0034|0032|1|1|0|1")).isComplete(),
                "finished multiple-choice work is credited without inventing a reason");
        PetakUmpetSession pending = PetakUmpetSession.restore(2, "PU3|2|63|0034|0032|1|0|0|1");
        check(pending.isCounting() && !pending.isAssembled() && pending.hasAnswer() && !pending.hasReason(),
                "unfinished older work can be completed by adding a reason");
        check(!pending.finish() && !pending.assemble(solved()), "new rationale required on unfinished work");
        pending.editLayout();
        check(!pending.hasAnswer() && !pending.isCounting() && !pending.isSearch(), "editing layout clears old counts");
        for (String bad : new String[]{
                "PU4|2|63|0|1|1|1|||4|2|||", "PU4|2|63|0|1|0|0|||4|2|1||",
                "PU4|2|31|0|0|0|0|||4|2|||", "PU4|2|31|0|0|0|0||006100200062|||||",
                "PU4|2|31|0|1|0|0|||4|2|||", "PU4|2|63|0|1|0|0||gggg|4|2|||",
                "PU4|2|63|0|1|0|0|||44|123|||", "PU4|2|63|0|1|1|1||003100200032|4|2|||"}) {
            check(PetakUmpetSession.restore(2, bad).isSearch(), "reject corrupted answers and stages");
        }
    }

    private static void progressAndReplay() {
        PetakUmpetProgress p = new PetakUmpetProgress(null, 0);
        check(p.isUnlocked(0) && !p.isUnlocked(1) && !p.isUnlocked(2) && p.inventoryMask() == 0, "start");
        PetakUmpetSession done = PetakUmpetSession.restore(2, "PU1|2|63|0034|0032|1|1");
        p.saveSession(done);
        check(!p.hasSession(2) && p.getCompletedMask() == 0, "locked work cannot create unlocks");
        PetakUmpetSession example = p.loadSession(0);
        for (int i = 0; i < 12; i++) example.nextExample();
        example.finish(); p.saveSession(example);
        check(p.isUnlocked(1) && !p.isUnlocked(2) && p.inventoryMask() == 0, "only practice opens");
        PetakUmpetSession practice = PetakUmpetSession.restore(1, "PU2|1|63|||0|0|6|0");
        practice.setPracticeAnswer("1");
        practice.setReason("Aku menghitung tiang gerbang.");
        practice.finishPractice(1); p.saveSession(practice);
        check(!p.isUnlocked(2), "wrong answer keeps lock");
        practice.setPracticeAnswer("2");
        practice.finishPractice(2); p.saveSession(practice);
        check(p.isUnlocked(2) && p.inventoryMask() == 63, "earned inventory");
        p.saveSession(done); p.restartSession(1);
        PetakUmpetSession replay = p.loadSession(1);
        replay.find(0); p.saveSession(replay);
        String[] saved = {p.encodedSession(0), p.encodedSession(1), p.encodedSession(2)};
        PetakUmpetProgress reopened = new PetakUmpetProgress(saved, p.getCompletedMask());
        check(reopened.loadSession(1).isFound(0) && reopened.loadSession(1).foundCount() == 1, "resume replay");
        check(reopened.isCompleted(2) && reopened.isUnlocked(2) && reopened.inventoryMask() == 63,
                "earlier replay never erases later completion");
        reopened.restartSession(2);
        PetakUmpetSession challenge = reopened.loadSession(2);
        check(challenge.foundCount() == 0 && challenge.find(0), "replaying Nambahi requires a new search");
        reopened.saveSession(challenge);
        check(reopened.loadSession(2).nextItem() == 1 && reopened.progressTitle(2).startsWith("1 dari 6"),
                "resume Nambahi at the next piece");
        check(new PetakUmpetProgress(null, 4).getCompletedMask() == 0, "invalid flag ignored");
    }

    private static PetakUmpetAssemblyModel placePattern(int stage, int left, int top) {
        PetakUmpetAssemblyModel m = new PetakUmpetAssemblyModel(stage);
        for (int i = 0; i < PetakUmpetCatalog.ITEM_COUNT; i++) {
            if (m.targetHeight(i) == 2) check(m.rotate(i), "rotate template block");
            check(m.w[i] == m.targetWidth(i) && m.h[i] == m.targetHeight(i), "correct piece dimensions");
            check(m.place(i, m.targetX(i) + left, m.targetY(i) + top), "nonoverlapping design");
        }
        return m;
    }

    private static int searchOrders(PetakUmpetSession session) {
        if (!session.isSearch()) {
            check(session.foundCount() == 6 && session.nextItem() == -1, "leave search with all six pieces");
            return 1;
        }
        int hint = session.nextItem();
        check(PetakUmpetCatalog.validItem(hint) && !session.isFound(hint), "hint points to an available piece");
        int orders = 0;
        for (int item = 0; item < PetakUmpetCatalog.ITEM_COUNT; item++) {
            if (session.isFound(item)) continue;
            PetakUmpetSession copy = roundTrip(session);
            check(copy.find(item), "any remaining piece works, even when the hint points elsewhere");
            check(!copy.find(item) && copy.getFoundMask() == (session.getFoundMask() | (1 << item)),
                    "collection changes exactly one slot and never duplicates it");
            orders += searchOrders(copy);
        }
        return orders;
    }

    private static void fourChallenges() {
        check(PetakUmpetProgress.LEVEL_COUNT == 6, "two introductory stages and four challenges");
        PetakUmpetProgress progress = new PetakUmpetProgress(null, 3);
        int[][] totals = {{4, 2, 0, 0, 0}, {2, 2, 0, 2, 0}, {2, 1, 1, 0, 2}, {1, 1, 2, 1, 1}};
        Set<String> patterns = new HashSet<>();
        for (int stage = 2; stage < 6; stage++) {
            check(progress.currentLevel() == stage && progress.isUnlocked(stage), "next level opens in sequence");
            check(!progress.isUnlocked(stage + 1), "cannot skip any new challenge");
            PetakUmpetSession s = progress.loadSession(stage);
            check(searchOrders(s) == 720, "all permutations of six pieces work in each challenge");
            PetakUmpetAssemblyModel board = placePattern(stage, 0, 0);
            check(board.isSolved() && placePattern(stage, 1, 1).isSolved(), "translation independent");
            check(!s.beginCounting(board), "search required even with a finished board");
            Set<Integer> locations = new HashSet<>();
            Set<String> cells = new HashSet<>();
            for (int i = 0; i < 6; i++) {
                PetakUmpetCatalog.Piece p = PetakUmpetCatalog.piece(stage, i);
                check(locations.add(PetakUmpetCatalog.spot(stage, i)), "distinct hiding spots");
                check(p.volume() > 0, "every piece has volume");
                PetakUmpetCatalog.Bounds peek = PetakUmpetHiding.visible(stage, i);
                check(PetakUmpetCatalog.hitItem(stage, peek.centerX(), peek.centerY()) == i, "exposed part is tappable");
                if (stage > 2) {
                    String clue = PetakUmpetGuide.searchLine(stage, i);
                    check(clue.contains(p.label().toLowerCase(java.util.Locale.ROOT))
                            && clue.contains(PetakUmpetCatalog.location(stage, i)), "clue names actual item and location");
                }
                check(s.nextItem() == i && s.find(i) && !s.find(i), "one search per piece");
                s = roundTrip(s);
                for (int x = p.x; x < p.x + p.width; x++) {
                    for (int z = p.z; z < p.z + p.height; z++)
                        check(cells.add(cell(x, 0, z)), "no overlap in the template");
                }
            }
            check(patterns.add(new java.util.TreeSet<>(cells).toString()), "different silhouettes");
            for (int i = 0; i < 6; i++) {
                PetakUmpetCatalog.Piece p = PetakUmpetCatalog.piece(stage, i);
                if (p.z > 0) check(cells.contains(cell(p.x, 0, p.z - 1)), "supported piece");
                if (p.kind == PetakUmpetCatalog.Kind.LIMAS || p.kind == PetakUmpetCatalog.Kind.PRISMA)
                    check(!cells.contains(cell(p.x, 0, p.z + 1)), "roof never supports a piece");
            }
            PetakUmpetAssemblyModel restored = PetakUmpetAssemblyModel.restore(board.encode());
            check(restored != null && restored.level == stage && restored.isSolved(), "restore the correct board");
            check(!s.beginCounting(placePattern(stage == 2 ? 3 : 2, 0, 0)), "reject board from another level");
            if (stage >= 3) {
                int a = 1, b = 2;
                int x = restored.x[a], y = restored.y[a];
                restored.x[a] = restored.x[b]; restored.y[a] = restored.y[b];
                restored.x[b] = x; restored.y[b] = y;
                check(!restored.isSolved(), "matching silhouette with swapped shape types fails");
            }
            check(s.beginCounting(board) && !s.hasAnswer(), "no pre-filled answer on any challenge");
            s.setReason("Satu per satu");
            s.setAnswer(BALOK, "01");
            s = roundTrip(s);
            check(s.hasReason() && !s.hasAnswer() && "01".equals(s.getAnswer(BALOK)),
                    "a partially filled form survives reopening");
            check(s.countToReview() == KUBUS, "ask for the missing count before correcting other answers");
            s.returnToBoard();
            s = roundTrip(s);
            check(!s.isCounting() && !s.canEdit() && !s.finish(), "draft cannot complete the board");
            check(!s.beginCounting(new PetakUmpetAssemblyModel(stage)), "check the layout again before counting");
            check(s.beginCounting(board) && s.getReason().equals("Satu per satu") && s.getAnswer(BALOK).equals("01"),
                    "going back to inspect a board preserves typed answers and reason");
            s.setReason("");
            s.setAnswer(BALOK, "");
            s.setAnswer(BALOK, "-1");
            s.setAnswer(BALOK, "123");
            check(s.getAnswer(BALOK).isEmpty(), "reject signs and numbers longer than two digits");
            check(PetakUmpetCatalog.kinds(stage).length == stage, "one additional shape type per challenge");
            for (PetakUmpetCatalog.Kind kind : PetakUmpetCatalog.Kind.values()) {
                int count = totals[stage - 2][kind.ordinal()];
                check(s.foundCount(kind) == count, "numeric key derived from the actual inventory");
                if (count == 0) continue;
                s.setAnswer(kind, Integer.toString(count));
                s = roundTrip(s);
            }
            s.setAnswer(KUBUS, "0");
            check(s.countToReview() == KUBUS, "identify the shape that needs recounting");
            s.setAnswer(KUBUS, Integer.toString(totals[stage - 2][KUBUS.ordinal()]));
            check(s.countToReview() == null, "all counts match");
            check(s.hasAnswer() && !s.hasReason() && s.checkAnswers() == PetakUmpetSession.Feedback.INVALID,
                    "all right counts still require an explanation");
            s.setReason("123 !! ");
            check(!s.hasReason() && !s.assemble(board), "digits alone are not an explanation");
            s.setReason("Aku hitung satu-satu | dari kiri\nke kanan.");
            s = roundTrip(s);
            check(s.getReason().contains("|") && s.getReason().contains("\n"), "reason saved verbatim");
            check(s.checkAnswers() == PetakUmpetSession.Feedback.CORRECT, "typed counts correct");
            s.setReason("Aku menghitung dari atas.");
            check(!s.assemble(board), "editing invalidates checked answer");
            check(s.checkAnswers() == PetakUmpetSession.Feedback.CORRECT && s.assemble(board)
                    && s.finish(), "every stage completes");
            progress.saveSession(roundTrip(s));
            check(progress.isCompleted(stage), "completion credited");
        }
        int all = progress.getCompletedMask();
        progress.restartSession(2);
        check(all == 63 && progress.getCompletedMask() == all && progress.isCompleted(5),
                "old levels can be replayed without losing new ones");
        PetakUmpetProgress older = new PetakUmpetProgress(null, 7);
        check(older.currentLevel() == 3 && older.isUnlocked(3) && !older.isUnlocked(4),
                "returning players continue with the first new challenge");
    }
}
