package id.nusmatika.feature.petakumpet;

import id.nusmatika.core.template.Choices;
import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.template.LessonPage;
import id.nusmatika.core.ui.GameAudio;

import android.animation.ValueAnimator;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

/** Niteni hanya memerlukan Lanjut. Pada Nirokke setiap temuan dan peletakan milik siswa. */
final class PetakUmpetPractice implements PetakUmpetAssemblyView.Host {
    private final PetakUmpetActivity activity;
    private final PetakUmpetSession session;
    private final LessonPage page;
    private final GameUi ui;
    private final PetakUmpetCoach coach;
    private final PetakUmpetControls controls;
    private final boolean demo;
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
        coach = new PetakUmpetCoach(activity, ui);
        this.controls = controls;
    }

    void render() {
        stopArena();
        page.clearMessage();
        page.clear(true);
        boolean search = session.isSearch(), build = session.isBuilding();
        int current = search ? session.foundCount() : session.built();
        boolean challenge = session.getLevel() == 2;
        page.progress((session.foundCount() + session.built()) / (challenge ? 14f : 13f));
        String task = search ? (demo ? "Amati cara mencari" : "Temukan bangunnya")
                : build ? (demo ? "Amati cara menyusun" : "Susun gerbang") : "Hitung balok tegak";
        String phase = "Petak Umpet · " + (challenge ? "Level 1 · " : "") + PetakUmpetCatalog.levelTitle(session.getLevel());
        page.title(phase + (search || build ? "  ·  " + (current + 1) + " dari 6" : ""), task);
        page.add(coach, 9);
        page.primaryEnabled(true);
        if (search) search();
        else if (build) build();
        else review();
        controls.showHeader(demo && (search || build), this::repeat);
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
        line(PetakUmpetGuide.searchLine(session.nextItem(), demo));
        if (demo) {
            page.primary(session.foundCount() == 5 ? "Lihat cara menyusun" : "Berikutnya", this::advance);
            animateExample();
        } else {
            page.primary("Petunjuk", () -> {
                if (scene == null || scene.busy()) return;
                scene.hint();
                controls.voice.say(script);
            });
        }
    }

    private void find(int item) {
        if (demo || scene == null || scene.busy() || !session.isSearch()) return;
        if (!session.find(item)) {
            scene.hint();
            issue("Lihat lingkarannya. Ketuk bagian bangun yang mengintip.");
            return;
        }
        activity.save();
        page.primaryEnabled(false);
        page.correct(PetakUmpetCatalog.piece(item).label() + " ditemukan!");
        GameAudio.answer(true);
        scene.collect(item, activity::showStage);
    }

    private void build() {
        model = PetakUmpetGuide.build(session.built());
        board = new PetakUmpetAssemblyView(activity, model, session, ui.regular, false, this);
        addArena(board);
        PetakUmpetGuide.Step step = PetakUmpetGuide.step(session.built());
        if (demo) {
            line(step.example);
            board.setContentDescription(step.example);
            page.primary(session.built() == 5 ? "Lihat hasilnya" : "Berikutnya", this::advance);
            animateExample();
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

    private void animateExample() {
        page.primaryEnabled(false);
        Runnable end = () -> { if (!stopped) page.primaryEnabled(true); };
        if (scene != null) scene.demonstrate(end);
        else if (board != null) board.demonstrate(end);
    }

    private void repeat() {
        if (demo && (session.isSearch() || session.isBuilding())) animateExample();
        controls.voice.say(script);
    }

    private void advance() {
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
        line(demo ? "Ada satu balok tegak di kiri dan satu di kanan. Aku pilih dua balok."
                : "Berapa balok yang berdiri tegak? Perhatikan kedua tiang gerbang.");
        Choices options = ui.choices(3, i -> { page.clearMessage(); page.primaryEnabled(true); },
                "1 balok", "2 balok", "3 balok");
        page.add(options, 10);
        if (demo) {
            options.select(PetakUmpetGuide.uprightCount() - 1);
            options.lock(true);
            page.primary("Selesaikan tahap", () -> { if (session.finish()) activity.completed(); });
        } else {
            page.primaryEnabled(false);
            page.primary("Periksa jawaban", () -> {
                if (session.finishPractice(options.selected() + 1)) {
                    GameAudio.answer(true);
                    activity.completed();
                }
                else issue("Hitung satu tiang di kiri dan satu di kanan. Balok atap mendatar.");
            });
        }
    }

    void resume() {
        if (stopped) return;
        coach.resume(!ValueAnimator.areAnimatorsEnabled());
        if (scene != null) scene.resume();
        if (board != null) board.resume();
    }
    void pause() {
        if (stopped) return;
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
        stopArena();
        coach.release();
    }
}
