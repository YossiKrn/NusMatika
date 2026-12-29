package id.nusmatika.feature.balapkarung;

/** Aturan Tebak juaranya: dipandu mengambil angka, memilih hasil, balapan, dan simpan progres. */
public final class TebakJuaraTest {
    private static final BalapKarungSession.Quantity DISTANCE = BalapKarungSession.Quantity.DISTANCE,
            SPEED = BalapKarungSession.Quantity.SPEED, TIME = BalapKarungSession.Quantity.TIME;
    private static int assertions;

    public static void main(String[] args) {
        rounds();
        guiding();
        choices();
        losingPick();
        saving();
        path();
        watching();
        typedRounds();
        typedFeedback();
        typedSaving();
        typedPath();
        System.out.println("PASS: Tebak juaranya, " + assertions + " assertions");
    }

    private static void rounds() {
        String[] names = {"jarak", "kecepatan", "waktu"}, answers = {"12 m", "6 m/detik", "3 detik"};
        int[] winners = {3, 2, 0};
        int[][] seconds = {{6, 4, 12, 3}, {12, 8, 4, 6}, {3, 4, 6, 12}};
        TebakJuaraSession s = new TebakJuaraSession();
        for (int round = 0; round < 3; round++) {
            eq(round, s.getRound(), "round order");
            eq(names[round], s.quantityName(), "quantity of the round");
            eq(winners[round], s.winner(), "winner of the round");
            eq(12, s.longestSeconds(), "slowest racer");
            boolean[] ranks = new boolean[5];
            for (int racer = 0; racer < 4; racer++) {
                eq(seconds[round][racer], s.seconds(racer), "racer time");
                eq(s.distance(), s.speed(racer) * s.seconds(racer), "whole number data");
                check(!ranks[s.rank(racer)], "no tied finish");
                ranks[s.rank(racer)] = true;
            }
            eq(round == 0 ? TebakJuaraSession.Phase.COLLECT : TebakJuaraSession.Phase.PICK, s.getPhase(), "opening phase");
            if (round > 0) check(s.choose(winners[round]), "pick the winner");
            solve(s);
            eq(answers[round], s.value(s.unknown()), "answer");
            check(!s.advance() && s.start(), "right answer allows the race");
            check(!s.advance() && !s.won() && !s.canPick(), "race must finish first");
            s.finishRace();
            check(s.won(), "round won"); check(!s.resultMessage().isEmpty(), "result is spoken");
            check(s.advance(), "continue");
        }
        check(s.isComplete() && !s.advance(), "three rounds complete the level");
    }

    private static void guiding() {
        BalapKarungSession.Quantity[][] order = {{SPEED, TIME}, {DISTANCE, TIME}, {DISTANCE, SPEED}};
        for (int round = 0; round < 3; round++) {
            TebakJuaraSession s = atRound(round);
            if (round > 0) {
                check(s.target() == null && !s.collect(DISTANCE), "pick before collecting");
                check(!s.choose(-1) && !s.choose(4) && s.choose(1), "pick a known racer");
            }
            check(!s.choose(0), "one racer per attempt");
            for (int step = 0; step < 2; step++) {
                eq(step, s.getCollected(), "one number at a time");
                eq(order[round][step], s.target(), "numbers follow the formula");
                for (BalapKarungSession.Quantity other : BalapKarungSession.Quantity.values()) if (other != order[round][step])
                    check(!s.collect(other) && s.getCollected() == step && s.getWrong() == TebakJuaraSession.Wrong.NONE, "other taps do not count");
                check(!s.start() && !s.isSolved(), "no race before the answer");
                check(s.collect(order[round][step]), "glowing number is accepted");
            }
            eq(TebakJuaraSession.Phase.CHOOSE, s.getPhase(), "then choose the result"); check(s.target() == null, "nothing left to collect");
        }
    }

    private static void choices() {
        boolean[] places = new boolean[3];
        for (int round = 0; round < 3; round++) for (int racer = 0; racer < 4; racer++) {
            TebakJuaraSession s = atRound(round);
            if (round == 0 && racer != TebakJuaraSession.GUIDE) continue;
            if (round > 0) s.choose(racer);
            collect(s);
            boolean[] kinds = new boolean[3];
            for (int i = 0; i < 3; i++) for (int j = 0; j < i; j++) check(!s.choice(i).equals(s.choice(j)), "different choices");
            check(s.answer(-1) == TebakJuaraSession.Wrong.NONE && s.answer(3) == TebakJuaraSession.Wrong.NONE && !s.isSolved(), "unknown choice");
            int right = -1;
            for (int i = 0; i < 3; i++) {
                if (s.choice(i).equals(s.value(s.unknown()))) { right = i; continue; }
                TebakJuaraSession.Wrong wrong = s.answer(i);
                kinds[wrong.ordinal()] = true;
                eq(i, s.getWrongChoice(), "marks the choice"); eq(TebakJuaraSession.Phase.CHOOSE, s.getPhase(), "try again");
                check(!s.wrongMessage().isEmpty() && !s.start(), "says what to check");
            }
            check(right >= 0 && kinds[1] && kinds[2], "one right, one wrong operation, one wrong unit");
            places[right] = true;
            eq(TebakJuaraSession.Wrong.NONE, s.answer(right), "right choice"); eq(-1, s.getWrongChoice(), "mark is cleared");
            eq(TebakJuaraSession.Phase.READY, s.getPhase(), "ready to race"); eq("", s.wrongMessage(), "no message left");
        }
        check(places[0] && places[1] && places[2], "the right answer moves around");
        TebakJuaraSession s = new TebakJuaraSession(); collect(s);
        eq("7 m", s.choice(2), "sum instead of product"); eq("12 m", s.choice(1), "product"); eq("12 detik", s.choice(0), "wrong unit");
    }

    private static void losingPick() {
        TebakJuaraSession s = atRound(1);
        s.choose(0); solve(s); s.start(); s.finishRace();
        check(!s.won(), "right sum, losing racer"); eq("Nara sampai duluan", s.resultMessage(), "names the winner");
        check(s.advance(), "choose again");
        eq(1, s.getRound(), "same round"); eq(TebakJuaraSession.Phase.PICK, s.getPhase(), "pick phase"); eq(0, s.getCollected(), "formula is empty again");
        s.choose(2); solve(s); s.start(); s.finishRace();
        check(s.won() && s.advance(), "winner continues");
        s = new TebakJuaraSession();
        check(!s.choose(1), "first round has no pick");
        s.finishRace(); eq(TebakJuaraSession.Phase.COLLECT, s.getPhase(), "no race to finish");
    }

    private static void saving() {
        TebakJuaraSession s = atRound(1);
        eq(s.encode(), TebakJuaraSession.restore(s.encode()).encode(), "pick phase");
        s.choose(2); same(s); s.collect(DISTANCE); same(s); s.collect(TIME); same(s);
        solve(s); same(s);
        String solved = s.encode();
        s.start(); eq(solved, s.encode(), "a race is saved just before its start");
        s.finishRace(); eq(solved, s.encode(), "so is its result");
        s.advance(); s.choose(0); solve(s); s.start(); s.finishRace(); s.advance();
        check(TebakJuaraSession.restore(s.encode()).isComplete(), "completion survives");
        // Simpanan lama, saat jawabannya masih diketik.
        s = TebakJuaraSession.restore("TJ1|1|3|0|6|3");
        eq(1, s.getRound(), "old round"); eq(2, s.getPick(), "old pick"); eq(TebakJuaraSession.Phase.COLLECT, s.getPhase(), "old answer is redone");
        eq(TebakJuaraSession.Phase.PICK, TebakJuaraSession.restore("TJ1|2|0|0||2").getPhase(), "old pick phase");
        check(TebakJuaraSession.restore("TJ1|2|1|1|3|2").isComplete(), "old completion survives");
        String blank = new TebakJuaraSession().encode();
        for (String bad : new String[]{null, "", "BK2|1|1|0||||||", "TJ1|3|0|0||0", "TJ1|0|0|0||0", "TJ1|1|5|0||0", "TJ1|1|3|1|6|3", "TJ1|2|2|1|4|2",
                "TJ2|3|0|0|0", "TJ2|0|0|0|0", "TJ2|1|5|0|0", "TJ2|1|0|0|1", "TJ2|1|3|0|4", "TJ2|1|3|0|", "TJ2|1|3|0|x", "TJ2|2|1|1|2", "TJ2|2|2|1|3", "TJ2|1|3|0|1|"})
            eq(blank, TebakJuaraSession.restore(bad).encode(), "reject " + bad);
    }
    private static void same(TebakJuaraSession s) {
        TebakJuaraSession r = TebakJuaraSession.restore(s.encode());
        eq(s.encode(), r.encode(), "every step is saved"); eq(s.getPhase(), r.getPhase(), "resume at the same step");
        eq(s.getCollected(), r.getCollected(), "numbers stay in the formula");
    }

    private static void path() {
        BalapKarungSession old = BalapKarungSession.forLevel(1);
        old.setAnswer("12"); old.submitAnswer(); old.advance();
        BalapLearningProgress path = new BalapLearningProgress(new String[]{null, old.encode(), null}, 1);
        check(!path.hasSession(1) && path.isUnlocked(1), "old exercise starts over without relocking");
        eq("Siap dimulai", path.progressTitle(1), "fresh title");
        TebakJuaraSession s = path.loadRace(); solve(s); s.start(); s.finishRace(); s.advance(); path.saveRace(s);
        eq("Ronde 2 dari 3", path.progressTitle(1), "round title");
        check(!path.isCompleted(1) && !path.isUnlocked(2), "unfinished level keeps the next one locked");
        s = path.loadRace();
        while (!s.isComplete()) win(s);
        path.saveRace(s);
        check(path.isCompleted(1) && path.isSessionComplete(1) && path.isUnlocked(2), "finishing unlocks Nambahi");
        path.restartSession(1);
        check(path.isCompleted(1) && !path.isSessionComplete(1), "replay keeps the completion");
        path = new BalapLearningProgress(new String[3], 0); path.saveRace(s);
        check(!path.isCompleted(1) && !path.hasSession(1), "locked level cannot be saved");
    }

    /** Balapan Niteni hanya diamati: tanpa jawaban, dan boleh diulang dengan jagoan lain. */
    private static void watching() {
        TebakJuaraSession s = TebakJuaraSession.watch();
        check(s.isWatching() && s.unknown() == null, "all data is shown");
        eq(TebakJuaraSession.Phase.PICK, s.getPhase(), "pick first"); check(!s.start(), "no race without a pick");
        boolean[] ranks = new boolean[5];
        for (int racer = 0; racer < 4; racer++) {
            eq(s.distance(), s.speed(racer) * s.seconds(racer), "whole number data");
            check(!ranks[s.rank(racer)], "no tied finish"); ranks[s.rank(racer)] = true;
        }
        for (int racer = 0; racer < 4; racer++) {
            check(s.choose((racer + 1) % 4) && s.choose(racer), "the pick can still change");
            check(s.target() == null && s.start(), "a pick is enough"); check(!s.canPick(), "pick locked while racing");
            s.finishRace();
            eq(racer == s.winner(), s.won(), "winner"); check(!s.resultMessage().isEmpty(), "result is spoken");
            check(!s.advance() && s.isWatching() && s.canPick(), "race again with another racer");
        }
    }

    /** Nambahi: soal yang sama bentuknya, angkanya baru, dan semuanya dikerjakan sendiri. */
    private static void typedRounds() {
        TebakJuaraSession s = TebakJuaraSession.typed(), guided = new TebakJuaraSession();
        String[] answers = {"30 m", "6 m/detik", "10 detik"};
        for (int round = 0; round < 3; round++) {
            eq(guided.unknown(), s.unknown(), "same kind of question"); check(guided.distance() != s.distance(), "new numbers");
            boolean[] ranks = new boolean[5];
            for (int racer = 0; racer < 4; racer++) {
                eq(s.distance(), s.speed(racer) * s.seconds(racer), "whole number data");
                check(!ranks[s.rank(racer)], "no tied finish"); ranks[s.rank(racer)] = true;
            }
            eq(round == 0 ? TebakJuaraSession.Phase.ANSWER : TebakJuaraSession.Phase.PICK, s.getPhase(), "opening phase");
            eq("", s.getAnswer(), "blank answer"); eq("", s.getUnit(), "blank unit"); check(s.canHint(), "triangle is available");
            check(s.target() == null && !s.collect(DISTANCE) && !s.start(), "nothing is guided");
            if (round > 0) check(s.choose(s.winner()), "pick the winner");
            eq(answers[round], s.value(s.unknown()), "answer");
            type(s);
            eq(TebakJuaraSession.Phase.RACE, s.getPhase(), "right answer starts the race"); check(!s.canHint(), "no hint while racing");
            s.finishRace(); check(s.won() && s.advance(), "round won");
            win(guided);
        }
        check(s.isComplete() && s.won() && !s.advance(), "three rounds, and the last result stays on screen");
    }

    private static void typedFeedback() {
        TebakJuaraSession s = TebakJuaraSession.typed();
        check(!s.canSubmit() && !s.choose(1), "empty answer, and no pick in the first round");
        for (String bad : new String[]{null, "-1", "1.5", "12345", " 1", "\u0661"}) { s.setAnswer(bad); check(!s.canSubmit(), "reject " + bad); }
        s.setAnswer("30");
        eq(TebakJuaraSession.Wrong.NO_UNIT, s.submit(), "unit missing"); check(s.unitWrong() && !s.numberWrong(), "mark unit only");
        s.selectUnit("km"); eq("", s.getUnit(), "unknown unit");
        s.selectUnit("detik"); eq("", s.wrongMessage(), "edit clears the message");
        eq(TebakJuaraSession.Wrong.UNIT, s.submit(), "wrong unit");
        s.setAnswer("8"); eq(TebakJuaraSession.Wrong.NONE, s.getWrong(), "typing clears the message");
        eq(TebakJuaraSession.Wrong.BOTH, s.submit(), "both wrong"); check(!s.wrongMessage().isEmpty(), "says what to check");
        s.selectUnit("m"); eq(TebakJuaraSession.Wrong.NUMBER, s.submit(), "wrong number"); check(s.numberWrong() && !s.unitWrong(), "mark number only");
        s.setAnswer("0030"); eq(TebakJuaraSession.Wrong.NONE, s.submit(), "leading zeros keep the value");
        s.setAnswer("1"); s.selectUnit("detik"); eq("0030", s.getAnswer(), "answer locked while racing"); eq("m", s.getUnit(), "unit locked while racing");
        s.finishRace(); s.advance();
        s.choose(1); s.setAnswer("4"); s.choose(1); eq("4", s.getAnswer(), "same pick keeps the answer");
        s.choose(3); eq("", s.getAnswer(), "new pick asks again");
        type(s); s.finishRace(); check(!s.won() && s.advance(), "losing racer");
        eq(TebakJuaraSession.Phase.PICK, s.getPhase(), "choose again"); eq("m/detik", s.getUnit(), "unit is kept");
    }

    private static void typedSaving() {
        TebakJuaraSession s = TebakJuaraSession.typed();
        s.setAnswer("7"); s.selectUnit("detik");
        TebakJuaraSession r = TebakJuaraSession.restoreTyped(s.encode());
        eq("7", r.getAnswer(), "answer survives"); eq("detik", r.getUnit(), "unit survives"); check(r.isTyped(), "still unguided");
        while (!s.isComplete()) {
            eq(s.encode(), TebakJuaraSession.restoreTyped(s.encode()).encode(), "opening of a round");
            if (s.getRound() > 0) s.choose(s.winner());
            type(s); eq(TebakJuaraSession.Phase.ANSWER, TebakJuaraSession.restoreTyped(s.encode()).getPhase(), "a race is saved as its answer");
            s.finishRace(); s.advance();
        }
        check(TebakJuaraSession.restoreTyped(s.encode()).isComplete(), "completion survives");
        String blank = TebakJuaraSession.typed().encode();
        for (String bad : new String[]{null, "", "TJ2|1|3|0|1", "TJ1|1|3|0|6|3", "TM1|3|0|0||0", "TM1|0|0|0||0", "TM1|1|5|0||0", "TM1|1|0|0|6|0",
                "TM1|1|1|1|6|3", "TM1|2|1|1|4|2", "TM1|1|3|0|x|3", "TM1|1|3|0|6|4", "TM1|1|3|0|6|3|"})
            eq(blank, TebakJuaraSession.restoreTyped(bad).encode(), "reject " + bad);
        eq(new TebakJuaraSession().encode(), TebakJuaraSession.restore(blank).encode(), "Nirokke never opens a Nambahi save");
    }

    private static void typedPath() {
        BalapLearningProgress path = new BalapLearningProgress(new String[3], 3);
        check(path.needsTypedRace() && !path.hasSession(2), "races come first"); eq("Siap dimulai", path.progressTitle(2), "fresh title");
        TebakJuaraSession s = path.loadTypedRace(); type(s); s.finishRace(); s.advance(); path.saveRace(s);
        check(path.hasSession(2) && path.needsTypedRace() && !path.hasSession(1), "saved apart from Nirokke"); eq("Soal 2 dari 6", path.progressTitle(2), "race title");
        path = new BalapLearningProgress(new String[]{path.encodedSession(0), path.encodedSession(1), path.encodedSession(2)}, 3, path.encodedTypedRace());
        s = path.loadTypedRace(); eq(1, s.getRound(), "races survive app restart");
        while (!s.isComplete()) { s.choose(s.winner()); type(s); s.finishRace(); s.advance(); }
        path.saveRace(s);
        check(!path.needsTypedRace() && !path.isCompleted(2) && !path.isSessionComplete(2), "stories still follow"); eq("Soal 4 dari 6", path.progressTitle(2), "story title");
        BalapKarungSession story = path.loadSession(2); story.setAnswer("16"); path.saveSession(story);
        check(!path.needsTypedRace(), "stories stay open");
        path.restartSession(2);
        check(path.needsTypedRace() && path.loadTypedRace().getRound() == 0, "replay starts from the first race");
        path = new BalapLearningProgress(new String[]{null, null, story.encode()}, 3);
        check(!path.needsTypedRace(), "work saved before the races existed is not interrupted");
        path = new BalapLearningProgress(new String[3], 1); path.saveRace(s);
        check(path.needsTypedRace() && path.encodedTypedRace() == null, "locked level cannot be saved");
    }
    private static void type(TebakJuaraSession s) {
        s.setAnswer(Integer.toString(s.question().expectedAnswer())); s.selectUnit(s.question().unit());
        eq(TebakJuaraSession.Wrong.NONE, s.submit(), "right answer");
    }

    private static TebakJuaraSession atRound(int round) {
        TebakJuaraSession s = new TebakJuaraSession();
        while (s.getRound() < round) win(s);
        return s;
    }
    static void win(TebakJuaraSession s) {
        s.choose(s.winner());
        if (s.isTyped()) type(s);
        else { solve(s); s.start(); }
        s.finishRace(); s.advance();
    }
    private static void collect(TebakJuaraSession s) { while (s.target() != null) s.collect(s.target()); }
    private static void solve(TebakJuaraSession s) {
        collect(s);
        for (int i = 0; i < 3 && !s.isSolved(); i++) if (s.choice(i).equals(s.value(s.unknown()))) s.answer(i);
        eq(TebakJuaraSession.Phase.READY, s.getPhase(), "right answer");
    }
    private static void eq(Object expected, Object actual, String message) {
        check(expected.equals(actual), message + "; expected=" + expected + " actual=" + actual);
    }
    private static void check(boolean value, String message) { assertions++; if (!value) throw new AssertionError(message); }
}
