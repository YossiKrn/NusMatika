package id.nusmatika.feature.engklek;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import id.nusmatika.core.peta.GeometryStageMenu;
import id.nusmatika.core.peta.LearningCourse;
import id.nusmatika.core.template.LessonPage;
import id.nusmatika.core.template.LessonVoice;
import id.nusmatika.core.template.NiteniPopup;
import id.nusmatika.core.ui.GameAudio;

/** Niteni dan Nirokke memakai satu tombol utama sesuai langkah yang sedang dicoba. */
public final class EngklekActivity extends Activity implements EngklekArenaView.Host {
    private GeometryStageMenu stageMenu;
    private EngklekStore store;
    private EngklekSession session;
    private EngklekArenaView arena;
    private LessonPage page;
    private NiteniPopup tutorial;
    private LessonVoice voice;
    private TextView instruction, counter;
    private LinearLayout tools;
    private Button repeat;
    private boolean showingHint, revise;
    private String message = "";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (getIntent().getBooleanExtra("showStages", false)) {
            stageMenu = new GeometryStageMenu(this, true);
            stageMenu.render();
            return;
        }
        store = new EngklekStore(this);
        int stage = getIntent().getIntExtra("level", 0);
        if (stage < 0 || stage > 1 || !store.isUnlocked(stage)) { finish(); return; }
        session = store.load(stage);
        boolean guide = state != null ? state.getBoolean("guide")
                : getIntent().getBooleanExtra("guide", LessonVoice.initialSound(this));
        voice = new LessonVoice(this, guide, null);
        page = new LessonPage(this, "Kembali ke peta misi", this::finish);
        if (stage == 0) tutorial = new NiteniPopup(this, page);
        render();
    }

    private void render() {
        if (arena != null) arena.stop();
        arena = null;
        message = "";
        showingHint = revise = false;
        page.clear(true);
        page.clearMessage();
        if (session.complete()) { renderCompletion(); return; }

        int count = EngklekCatalog.count(session.level());
        EngklekCatalog.Task task = session.task();
        page.addHeaderAction(voice.speaker(page.ui));
        page.title("Engklek · " + EngklekCatalog.STAGES[session.level()]
                + " · " + (session.taskIndex() + 1) + " dari " + count, task.title);
        instruction = page.ui.text("", 16, false);
        page.add(instruction, 5);
        counter = page.ui.text("", 14, true);
        counter.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        page.add(counter, 6);
        arena = new EngklekArenaView(this, this);
        page.add(arena, 10);
        Button hint = page.ui.button("Petunjuk", () -> {
            if (tutorial != null) {
                tutorial.open();
                return;
            }
            showingHint = true;
            message = "";
            voice.say(task.hint);
            refresh();
            page.scrollTo(instruction);
        });
        tools = task.editable() ? page.ui.row(hint, page.ui.button("Daftar kotak", this::showCellList),
                page.ui.button("Pilih ulang", () -> {
                    session.resetTask();
                    save();
                    render();
                })) : page.ui.row(hint);
        page.add(tools, 8);
        if (!task.editable()) {
            repeat = page.ui.button("Lipat lagi", this::foldAction);
            page.add(repeat, 8);
        }
        save();
        refresh();
    }

    private void showCellList() {
        String[] labels = new String[EngklekNet.COLUMNS * EngklekNet.ROWS];
        for (int cell = 0; cell < labels.length; cell++) {
            labels[cell] = "" + (char) ('A' + EngklekNet.row(cell)) + (EngklekNet.column(cell) + 1)
                    + (session.task().cuboid ? " · " + EngklekNet.width(true, cell) + " × "
                    + EngklekNet.height(true, cell) + " satuan" : "")
                    + (EngklekNet.contains(session.task().initial, cell) ? " · sudah tersedia"
                    : EngklekNet.contains(session.selected(), cell) ? " · terpilih" : "");
        }
        new AlertDialog.Builder(this).setTitle("Pilih kotak")
                .setItems(labels, (dialog, cell) -> onCellSelected(cell))
                .setNegativeButton("Tutup", null).show();
    }

    @Override public void onCellSelected(int cell) {
        if (arena.moving() || arena.showingFold() || session.passed()) return;
        long previous = session.selected();
        message = session.toggle(cell);
        if (previous != session.selected()) revise = false;
        showingHint = false;
        save();
        refresh();
        if (previous != session.selected()) arena.board.hopTo(cell);
    }

    @Override public void onArenaFoldFinished(boolean closed, boolean reference) {
        if (reference && !closed) session.openReference();
        else if (session.level() == 0) session.observed(closed);
        save();
        refresh();
    }

    private void foldAction() {
        if (arena.moving()) return;
        if (tutorial != null) tutorial.clear();
        showingHint = false;
        if (arena.showingReference() && session.referenceOpened()) arena.beginHopping();
        else arena.animate(!arena.closed());
        refresh();
    }

    private void check() {
        if (arena.moving() || session.remaining() != 0) return;
        showingHint = false;
        message = session.check();
        revise = !session.passed();
        GameAudio.answer(session.passed());
        save();
        if (EngklekNet.inspect(session.selected(), session.task().cuboid).faces.size() == 6)
            arena.animate(true);
        refresh();
    }

    private void advance() {
        if (!session.advance()) return;
        save();
        render();
    }

    private void refresh() {
        if (session.complete()) return;
        arena.configure(session);
        if (arena.moving()) {
            tools.setVisibility(View.GONE);
            if (repeat != null) repeat.setVisibility(View.GONE);
            page.clearMessage();
            page.primaryEnabled(false);
            return;
        }

        EngklekCatalog.Task task = session.task();
        boolean observation = task.kind == EngklekCatalog.OBSERVE;
        boolean choosing = !observation && !arena.showingFold() && !session.passed();
        int count = EngklekCatalog.count(session.level());
        int left = session.remaining();
        String step = task.instruction;
        page.progress((session.taskIndex() + (session.passed() ? 1f : 0f)) / count);
        page.primaryEnabled(!choosing || left == 0 && !revise);
        if (observation) {
            boolean closed = arena.closed();
            boolean done = session.passed() && !closed;
            if (closed) step = "Ketuk Buka pola untuk melihat kotak-kotaknya lagi.";
            else if (done) step = session.taskIndex() + 1 == count
                    ? "Bagus! Ketuk Selesai." : "Ketuk Lanjut untuk mencoba kegiatan berikutnya.";
            tutorial.offer(EngklekCatalog.observationPrompt(session.taskIndex(), closed, session.passed()),
                    done ? this::advance : this::foldAction, closed || done ? 900 : 180);
        } else if (arena.showingReference()) {
            if (session.referenceOpened()) step = "Ingat letak kotaknya. Ketuk Mulai menyusun.";
            page.primary(session.referenceOpened() ? "Mulai menyusun" : task.title, this::foldAction);
        } else if (session.passed()) {
            boolean last = session.taskIndex() + 1 == count;
            step = last ? "Bagus! Ketuk Selesai." : "Ketuk Lanjut untuk mencoba kegiatan berikutnya.";
            page.primary(last ? "Selesai" : "Lanjut", this::advance);
        } else if (arena.closed()) {
            step = "Ketuk Buka pola untuk memperbaiki pilihanmu.";
            page.primary("Buka pola", this::foldAction);
        } else {
            if (revise) step = task.hint;
            else if (left == 0) step = "Ketuk Periksa lipatan untuk mencoba polamu.";
            else if (session.isDecomposition()) step = task.cuboid
                    ? "Ketuk 6 kotak untuk membuat pola balok." : "Ketuk 6 kotak untuk membuat pola kubus.";
            page.primary("Periksa lipatan", this::check);
        }

        boolean help = choosing || observation;
        tools.setVisibility(help ? View.VISIBLE : View.GONE);
        if (repeat != null) repeat.setVisibility(session.passed() && !arena.closed() ? View.VISIBLE : View.GONE);
        counter.setVisibility(choosing ? View.VISIBLE : View.GONE);
        if (choosing) counter.setText(revise ? "Ketuk pilihanmu untuk melepasnya." : (6 - left) + " dari 6 kotak · "
                + (left == 0 ? "Ketuk lagi untuk batal." : "Tambah " + left + " kotak lagi."));
        arena.board.suggest(choosing && (showingHint || session.taskIndex() == 0)
                ? session.suggestedCell() : -1);
        if (showingHint) step = task.hint;
        instruction.setText(step);
        voice.guide(step);

        if (observation && (arena.closed() || session.passed())) {
            // Pola terakhir memang tidak bisa menutup. Anak hanya perlu mengamatinya.
            boolean valid = EngklekNet.inspect(session.selected(), task.cuboid).valid;
            page.correct(!valid ? "Dua sisi bertumpuk. Kubusnya tidak bisa tertutup."
                    : task.cuboid ? "Balok punya 3 pasang sisi yang sama besar."
                    : "Kubus punya 6 sisi berbentuk persegi.");
        } else if (session.passed()) page.correct(EngklekNet.inspect(session.selected(), task.cuboid).message);
        else if (!message.isEmpty()) page.wrong(message);
        else page.clearMessage();
    }

    private void renderCompletion() {
        if (tutorial != null) tutorial.clear();
        voice.pause();
        boolean first = session.level() == 0;
        page.progress(1);
        page.title("Engklek · " + EngklekCatalog.STAGES[session.level()], "Tahap selesai!");
        page.instruction(first ? "Sekarang, yuk susun sendiri pola kubus dan balok!"
                : "Nambahi sudah terbuka. Yuk, buat pola kotak kado!");
        page.primaryEnabled(true);
        int next = session.level() + 1;
        Runnable map = () -> LearningCourse.ENGKLEK.openMap(this);
        if (store.isSessionComplete(next)) {
            page.primary("Ke peta misi", map);
        } else {
            page.add(page.ui.button("Ke peta misi", map));
            page.primary("Lanjut ke " + EngklekCatalog.STAGES[next], () -> {
                startActivity(LearningCourse.ENGKLEK.lessonIntent(this, next).putExtra("guide", voice.enabled()));
                finish();
            });
        }
    }

    private void save() { if (store != null && session != null) store.save(session); }
    @Override protected void onResume() {
        super.onResume();
        if (tutorial != null) tutorial.resume();
        if (voice != null && !session.complete()) voice.resume();
        if (stageMenu != null) stageMenu.render();
        else if (session != null && arena != null) refresh();
    }
    @Override protected void onPause() {
        if (tutorial != null) tutorial.pause();
        if (voice != null) voice.pause();
        if (arena != null) {
            arena.folded.finishAnimation();
            arena.stop();
        }
        save();
        super.onPause();
    }
    @Override protected void onSaveInstanceState(Bundle out) {
        if (voice != null) out.putBoolean("guide", voice.enabled());
        super.onSaveInstanceState(out);
    }
    @Override protected void onDestroy() {
        if (tutorial != null) tutorial.clear();
        if (voice != null) voice.release();
        super.onDestroy();
    }
}
