package id.nusmatika.feature.petakumpet;

import id.nusmatika.R;
import id.nusmatika.core.template.AnswerField;
import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.template.HintButton;
import id.nusmatika.core.template.LessonPage;
import id.nusmatika.core.template.NiteniPopup;
import id.nusmatika.core.template.NiteniStep;
import id.nusmatika.core.ui.GameAudio;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Rect;
import android.view.Gravity;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.LinearLayout;
import android.widget.ScrollView;

/** Pada Niteni anak memulai setiap contoh. Pada Nirokke anak mengerjakan sendiri. */
final class PetakUmpetPractice implements PetakUmpetAssemblyView.Host {
    private final PetakUmpetActivity activity;
    private final PetakUmpetSession session;
    private final LessonPage page;
    private final GameUi ui;
    private final PetakUmpetCoach coach;
    private final PetakUmpetControls controls;
    private final boolean demo;
    private final NiteniPopup tutorial;
    private AnswerField sampleCount, sampleReason;
    private ValueAnimator typing;
    private boolean demonstrating;
    private boolean waitingForNext;
    private final Runnable showNext = this::advance;
    private PetakUmpetSceneView scene;
    private PetakUmpetAssemblyView board;
    private PetakUmpetAssemblyModel model;
    private String script;
    private boolean stopped;

    PetakUmpetPractice(PetakUmpetActivity activity, LessonPage page, PetakUmpetSession session,
            PetakUmpetControls controls) {
        this.activity = activity;
        this.page = page;
        this.session = session;
        ui = page.ui;
        demo = session.isDemo();
        tutorial = demo ? new NiteniPopup(activity, page) : null;
        coach = new PetakUmpetCoach(activity, ui);
        this.controls = controls;
    }

    void render() {
        stopArena();
        page.clearMessage();
        page.clear(true);
        boolean search = session.isSearch(), build = session.isBuilding();
        int current = search ? session.foundCount() : session.built();
        boolean challenge = session.allowsFreeSearch();
        page.progress((session.foundCount() + session.built()) / (challenge ? 14f : 13f));
        String task = search ? (demo ? "Amati cara mencari" : challenge
                ? "Cari bangun untuk " + PetakUmpetCatalog.title(session.getLevel()) : "Temukan bangunnya")
                : build ? (demo ? "Amati cara menyusun" : "Susun gerbang") : "Hitung balok tegak";
        String phase = "Petak Umpet · " + PetakUmpetCatalog.levelTitle(session.getLevel());
        if (search && challenge) phase += "  ·  " + current + " dari 6 ditemukan";
        else if (search || build) phase += "  ·  " + (current + 1) + " dari 6";
        page.title(phase, task);
        page.add(coach, 9);
        page.primaryEnabled(true);
        if (search) search();
        else if (build) build();
        else review();
        // Di Nambahi lampunya sudah mengulang petunjuk, jadi tombol ulangi tidak diperlukan.
        if (challenge) controls.showHeader(false, null, new HintButton(activity, this::searchHint));
        else controls.showHeader(demo, this::repeat, null);
        if (demo) {
            coach.show(script);
            NiteniStep step = PetakUmpetGuide.demoPrompt(session, false);
            if (search) tutorial.offerObject(scene, scene::tutorialBounds, step, this::playExample, 0);
            else if (build) tutorial.offerObject(board, board::tutorialBounds, step, this::playExample, 0);
            else tutorial.offerField(sampleCount, step, this::playExample, 0);
        }
    }

    /** Sisakan ruang untuk baki temuan di layar pendek, termasuk saat peragaan otomatis. */
    private void addArena(View arena) {
        page.add(arena, 10);
        arena.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View v, int l, int t, int r, int b,
                    int oldL, int oldT, int oldR, int oldB) {
                if (b <= t || r <= l || !(v.getParent() instanceof View)) return;
                View body = (View) v.getParent();
                if (!(body.getParent() instanceof ScrollView)) return;
                ScrollView scroll = (ScrollView) body.getParent();
                if (scroll.getHeight() <= 0) return;
                v.removeOnLayoutChangeListener(this);
                int room = Math.max(ui.dp(224), scroll.getHeight() - t - ui.dp(10));
                if (b - t <= room) return;
                LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) v.getLayoutParams();
                p.width = Math.round((r - l) * (float) room / (b - t));
                p.gravity = Gravity.CENTER_HORIZONTAL;
                v.post(() -> { if (v.getParent() == body) v.setLayoutParams(p); });
            }
        });
    }

    private void line(String text) {
        script = text;
        coach.show(text);
        controls.voice.say(text);
    }

    private void search() {
        scene = new PetakUmpetSceneView(activity, session, ui.regular, this::find);
        addArena(scene);
        if (demo) {
            script = PetakUmpetGuide.searchLine(session.getLevel(), session.nextItem());
            scene.setContentDescription(script);
            return;
        }
        if (session.allowsFreeSearch()) {
            // Petunjuk lokasi hanya muncul bila diminta, dan berakhir setelah satu temuan.
            coach.show("Ketuk bangun yang kamu lihat. Urutannya bebas!");
            controls.voice.restoreGuide(0);
            page.hidePrimary();
        } else {
            line(PetakUmpetGuide.searchLine(session.getLevel(), session.nextItem()));
            page.primary("Petunjuk", this::searchHint);
        }
    }

    private void searchHint() {
        if (scene == null || scene.busy() || !session.isSearch()) return;
        page.clearMessage();
        scene.hint();
        if (session.allowsFreeSearch()) line(PetakUmpetGuide.searchLine(session.getLevel(), session.nextItem()));
        else controls.voice.say(script);
    }

    private void find(int item) {
        if (demo || scene == null || scene.busy() || !session.isSearch()) return;
        if (!session.find(item)) {
            if (session.allowsFreeSearch()) {
                GameAudio.answer(false);
                page.wrong("Coba ketuk bagian bangun yang mengintip.");
            } else {
                scene.hint();
                issue("Lihat lingkarannya. Ketuk bagian bangun yang mengintip.");
            }
            return;
        }
        activity.save();
        page.primaryEnabled(false);
        page.correct(PetakUmpetCatalog.piece(session.getLevel(), item).label() + " ditemukan!");
        GameAudio.answer(true);
        scene.collect(item, activity::showStage);
    }

    private void build() {
        model = PetakUmpetGuide.build(session.built());
        board = new PetakUmpetAssemblyView(activity, model, session, ui.regular, false, this);
        addArena(board);
        PetakUmpetGuide.Step step = PetakUmpetGuide.step(session.built());
        if (demo) {
            script = step.example;
            board.setContentDescription(step.example);
        } else guidePiece();
    }

    private void guidePiece() {
        PetakUmpetGuide.Step step = PetakUmpetGuide.step(session.built());
        boolean turn = step.needsTurn(model);
        line(turn ? "Tekan Putar balok agar balok yang ditandai berdiri tegak." : step.instruction);
        board.setContentDescription(turn ? script : script + " Ketuk dua kali untuk meletakkannya.");
        if (turn) page.primary("Putar balok", this::rotate);
        else if (!ValueAnimator.areAnimatorsEnabled()) {
            page.primary("Petunjuk", () -> {
                String tip = "Ketuk petak bergaris hijau untuk menaruh bangun yang ditandai.";
                coach.show(tip);
                controls.voice.say(tip);
            });
        } else page.primary("Lihat gerakan", () -> {
            board.cancelGesture();
            page.clearMessage();
            animateExample();
        });
        board.invalidate();
    }

    private void playExample() {
        if (stopped || demonstrating) return;
        waitingForNext = false;
        coach.removeCallbacks(showNext);
        tutorial.clear();
        demonstrating = true;
        controls.voice.say(script);
        animateExample();
    }

    private void animateExample() {
        page.primaryEnabled(false);
        Runnable end = () -> {
            if (stopped) return;
            if (!demo) { page.primaryEnabled(true); return; }
            demonstrating = false;
            if (session.isSearch() || session.isBuilding()) {
                // Papan berikutnya harus tampil sebelum posisi keping barunya disorot.
                waitingForNext = true;
                coach.postDelayed(showNext, 900);
            } else {
                tutorial.offerField(sampleReason, PetakUmpetGuide.REASON, this::showReason, 1000);
            }
        };
        if (scene != null) scene.demonstrate(end);
        else if (demo && !session.isBuilding()) showFilling(end);
        else if (board != null) board.demonstrate(end);
    }

    private void repeat() {
        if (demo) playExample();
        else if (!session.isSearch() && !session.isBuilding()) controls.voice.say(R.raw.petak_tegak);
        else controls.voice.say(script);
    }

    private void advance() {
        if (stopped || !waitingForNext) return;
        waitingForNext = false;
        if (session.nextExample()) {
            activity.save();
            render();
        }
    }

    @Override public void guidedPlacement(int item, int x, int y) {
        if (!session.isBuilding() || demo) return;
        PetakUmpetGuide.Step step = PetakUmpetGuide.step(session.built());
        if (!session.placeGuided(model, item, x, y)) {
            issue(step.needsTurn(model) ? "Putar balok dahulu supaya tegak."
                    : "Belum pas. Coba letakkan di petak bergaris hijau.");
            return;
        }
        GameAudio.tap();
        activity.save();
        render();
    }

    @Override public void changed() { page.clearMessage(); board.invalidate(); }
    @Override public void issue(String message) { GameAudio.answer(false); page.wrong(message); controls.voice.say(message); }
    @Override public void rotate() {
        if (demo || !session.isBuilding()) return;
        PetakUmpetGuide.Step step = PetakUmpetGuide.step(session.built());
        if (step.needsTurn(model) && model.rotate(step.item)) {
            page.clearMessage();
            guidePiece();
        }
    }

    private void review() {
        model = PetakUmpetGuide.build(PetakUmpetGuide.COUNT);
        board = new PetakUmpetAssemblyView(activity, model, session, ui.regular, true, this);
        board.setContentDescription("Gerbang dari kubus dan balok. Tiang berada di atas kaki gerbang.");
        page.add(board, 10);
        if (demo) {
            script = "Ada satu balok tegak di kiri dan satu di kanan. Aku pilih dua balok.";
            sampleCount = ui.number("Jumlah balok tegak", "", "").lock(true);
            sampleReason = ui.reason("Alasan Raka", "").lock(true);
            sampleReason.setVisibility(View.INVISIBLE);
            page.add(sampleCount);
            page.add(sampleReason);
        } else {
            script = "Berapa balok yang berdiri tegak? Ketik jumlahnya dan ceritakan caramu menghitung.";
            coach.show(script);
            controls.voice.say(R.raw.petak_tegak);
            new PetakUmpetAnswerForm(activity, page, session).show(() -> {
                if (session.finishPractice(Integer.parseInt(session.getPracticeAnswer()))) {
                    GameAudio.answer(true);
                    activity.completed();
                }
                else issue("Hitung satu tiang di kiri dan satu di kanan. Balok atap mendatar.");
            });
        }
    }

    // Isian peragaan tidak pernah ditulis ke jawaban anak.
    private void showFilling(Runnable end) {
        sampleReason.setVisibility(View.VISIBLE);
        sampleReason.fill("");
        sampleCount.fill(Integer.toString(PetakUmpetGuide.uprightCount()));
        end.run();
    }

    private void showReason() {
        if (stopped || demonstrating) return;
        demonstrating = true;
        Runnable end = () -> {
            if (stopped) return;
            demonstrating = false;
            tutorial.offer(PetakUmpetGuide.demoPrompt(session, true), () -> {
                if (session.finish()) activity.completed();
            }, 2600);
        };
        String reason = "Aku menghitung 1 tiang di kiri dan 1 di kanan.";
        sampleReason.post(() -> sampleReason.requestRectangleOnScreen(
                new Rect(0, 0, sampleReason.getWidth(), sampleReason.getHeight())));
        if (!ValueAnimator.areAnimatorsEnabled()) {
            sampleReason.fill(reason);
            end.run();
            return;
        }
        sampleReason.fill("");
        typing = ValueAnimator.ofInt(0, reason.length());
        typing.setDuration(2300);
        typing.setInterpolator(new LinearInterpolator());
        typing.addUpdateListener(frame -> {
            int length = (int) frame.getAnimatedValue();
            if (length > sampleReason.value().length()) sampleReason.fill(reason.substring(0, length));
        });
        typing.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                if (typing != animation) return;
                typing = null;
                end.run();
            }
        });
        typing.start();
    }

    void resume() {
        if (stopped) return;
        if (waitingForNext) coach.postDelayed(showNext, 900);
        if (tutorial != null) tutorial.resume();
        if (typing != null) typing.resume();
        coach.resume(!ValueAnimator.areAnimatorsEnabled());
        if (scene != null) scene.resume();
        if (board != null) board.resume();
    }
    void pause() {
        if (stopped) return;
        coach.removeCallbacks(showNext);
        if (tutorial != null) tutorial.pause();
        if (typing != null) typing.pause();
        coach.pause();
        if (scene != null) scene.pause();
        if (board != null) board.pause();
    }
    private void stopArena() {
        if (scene != null) scene.stop();
        if (board != null) board.stop();
        scene = null;
        board = null;
    }
    void stop() {
        if (stopped) return;
        stopped = true;
        coach.removeCallbacks(showNext);
        if (tutorial != null) tutorial.clear();
        if (typing != null) {
            ValueAnimator previous = typing;
            typing = null;
            previous.cancel();
        }
        stopArena();
        coach.release();
    }
}
