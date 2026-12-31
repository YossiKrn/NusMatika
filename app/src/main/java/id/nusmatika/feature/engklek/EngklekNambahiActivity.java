package id.nusmatika.feature.engklek;

import id.nusmatika.core.peta.LearningCourse;
import id.nusmatika.core.template.Choices;
import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.template.HintButton;
import id.nusmatika.core.template.HintSheet;
import id.nusmatika.core.template.LessonPage;
import id.nusmatika.core.template.LessonVoice;
import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.GameAudio;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

/** Kedua misi Nambahi memakai papan yang sama dengan soal dan progres terpisah. */
public final class EngklekNambahiActivity extends Activity
        implements EngklekBoardView.Host, EngklekFoldView.Host {
    private EngklekStore store;
    private LessonPage page;
    private GameUi ui;
    private LessonVoice voice;
    private HintButton hint;
    private HintSheet hints;
    private EngklekSession session;
    private EngklekBoardView board;
    private EngklekFoldView preview;
    private TextView counter, previewTitle;
    private Button fold, cellList;
    private Choices answers, reasons;
    private String message = "";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        store = new EngklekStore(this);
        int level = getIntent().getIntExtra("level", 2);
        if (level < 2 || !store.isUnlocked(level)) { finish(); return; }
        session = store.load(level);
        voice = new LessonVoice(this, null);
        page = new LessonPage(this, "Kembali ke peta misi", this::finish);
        ui = page.ui;
        hint = new HintButton(this, this::showHint);
        hints = new HintSheet(this);
        render();
    }

    private void render() {
        if (preview != null) preview.stop();
        page.clear(true);
        page.clearMessage();
        if (session.complete()) { renderCompletion(); return; }
        EngklekCatalog.Task task = session.task();
        // Soal yang sudah benar menampilkan lagi pesannya saat dibuka kembali.
        message = session.passed() ? session.check() : "";
        page.addHeaderAction(hint);
        page.addHeaderAction(voice.speaker(ui));
        page.title("Engklek · " + EngklekCatalog.STAGES[session.level()] + " · " + (session.taskIndex() + 1)
                + " dari " + EngklekCatalog.count(session.level()), task.title);
        page.instruction(task.instruction);
        board = new EngklekBoardView(this, this);
        page.add(board, 10);
        counter = ui.text("", 14, true);
        page.add(counter, 4);
        if (task.editable()) addBoardTools();
        answers = reasons = null;
        if (task.kind == EngklekCatalog.JUDGE || task.kind == EngklekCatalog.GIFT) addAnswers();
        previewTitle = ui.label("Hasil lipatan");
        page.add(previewTitle, 18);
        preview = new EngklekFoldView(this, this);
        preview.turnable = true;
        page.add(preview, 8);
        fold = ui.button("Lipat pola", this::foldAction);
        page.add(fold, 10);
        refresh();
        save();
    }

    private void addBoardTools() {
        cellList = ui.button("Daftar kotak", this::showCellList);
        Button reset = ui.button("Pilih ulang", () -> {
            session.resetTask();
            preview.stop();
            board.clearHop();
            message = "";
            save();
            refresh();
        });
        page.add(session.task().kind == EngklekCatalog.OTHER_NET
                ? ui.row(cellList, reset, ui.button("Lihat contoh", this::showSample))
                : ui.row(cellList, reset), 8);
    }

    private void addAnswers() {
        EngklekCatalog.Task task = session.task();
        boolean gift = task.kind == EngklekCatalog.GIFT;
        for (int option = 0; gift && option < 2; option++) {
            page.add(ui.label(option == 0 ? "Pola A" : "Pola B"), 14);
            EngklekBoardView pattern = new EngklekBoardView(this);
            pattern.configure(task.cuboid, task.options[option], 0, false);
            page.add(pattern, 0);
        }
        answers = ui.choices(2, index -> { session.choose(index); answered(); },
                gift ? "Pola A" : "Tidak bisa", gift ? "Pola B" : "Bisa");
        answers.select(session.choice());
        page.add(answers, 12);
        page.add(ui.label("Apa alasanmu?"), 16);
        reasons = ui.choices(1, index -> { session.giveReason(index); answered(); }, EngklekCatalog.REASONS);
        reasons.select(session.reason());
        page.add(reasons, 8);
    }
    private void answered() {
        message = "";
        save();
        refresh();
    }

    private void showHint() {
        if (preview.moving()) return;
        String text = session.task().hint;
        voice.say(text);
        // Satu kalimat menjadi satu langkah.
        hints.show(text.replaceAll("(?<=[.?]) ", "\n"), () -> {
            if (!session.complete()) refresh();
            hint.requestFocus();
        });
    }
    private void showSample() {
        EngklekBoardView sample = new EngklekBoardView(this);
        sample.configure(false, session.task().reference, 0, false);
        hints.show("Contoh pola kubus", sample, () -> { });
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
        new AlertDialog.Builder(this, AppTheme.dialog()).setTitle("Pilih kotak")
                .setItems(labels, (dialog, cell) -> onCellSelected(cell))
                .setNegativeButton("Tutup", null).show();
    }

    @Override public void onCellSelected(int cell) {
        if (preview.moving() || session.passed()) return;
        preview.stop();
        message = session.toggle(cell);
        save();
        refresh();
        board.hopTo(cell);
    }

    @Override public void onFoldFinished(boolean closed) { refresh(); }

    private void foldAction() {
        if (preview.moving()) return;
        preview.animateFold(!preview.closed());
        refresh();
    }

    private void primaryAction() {
        if (preview.moving()) return;
        if (session.passed()) {
            session.advance();
            message = "";
            save();
            render();
            return;
        }
        message = session.check();
        GameAudio.answer(session.passed());
        save();
        refresh();
        if (answers != null && !session.passed()) {
            if (session.choice() < 0) page.scrollTo(answers);
            else if (session.reason() < 0) page.scrollTo(reasons);
            return;
        }
        // Pola yang salah juga dilipat, agar bagian yang bolong bisa dicari.
        if (EngklekNet.inspect(session.previewMask(), session.task().cuboid).faces.size() != 6) return;
        if (!preview.closed()) preview.animateFold(true);
        refresh();
        previewTitle.post(() -> page.scrollTo(previewTitle));
    }

    private void refresh() {
        if (session.complete() || preview == null) return;
        EngklekCatalog.Task task = session.task();
        long mask = session.previewMask();
        boolean passed = session.passed(), last = session.taskIndex() == EngklekCatalog.count(session.level()) - 1;
        voice.guide(!passed ? task.instruction : last ? "Bagus! Ketuk Selesai."
                : "Ketuk Lanjut untuk mencoba kegiatan berikutnya.");
        hint.setVisibility(passed ? View.GONE : View.VISIBLE);
        board.configure(task.cuboid, task.kind == EngklekCatalog.GIFT ? 0 : mask,
                task.initial, task.editable() && !passed);
        board.setVisibility(task.kind == EngklekCatalog.GIFT ? View.GONE : View.VISIBLE);
        counter.setVisibility(task.editable() && !passed ? View.VISIBLE : View.GONE);
        counter.setText(Long.bitCount(mask) + " dari 6 kotak. Ketuk lagi untuk batal.");
        if (task.editable()) {
            cellList.setEnabled(!passed);
            cellList.setAlpha(passed ? .38f : 1);
        }
        if (answers != null) {
            answers.lock(passed);
            reasons.lock(passed);
        }
        preview.setPattern(mask, task.cuboid, false);
        int show = (answers != null ? passed : EngklekNet.inspect(mask, task.cuboid).faces.size() == 6)
                ? View.VISIBLE : View.GONE;
        previewTitle.setVisibility(show);
        preview.setVisibility(show);
        fold.setVisibility(show);
        fold.setText(preview.closed() ? "Buka pola" : "Lipat pola");
        fold.setEnabled(!preview.moving());
        page.progress((session.taskIndex() + (passed ? 1f : 0f)) / EngklekCatalog.count(session.level()));
        page.primary(!passed ? "Periksa" : last ? "Selesai" : "Lanjut", this::primaryAction);
        page.primaryEnabled(!preview.moving());
        if (message.isEmpty()) page.clearMessage();
        else if (passed) page.correct(message);
        else page.wrong(message);
    }

    private void renderCompletion() {
        voice.pause();
        if (board != null) board.stopHop();
        int next = session.level() + 1;
        boolean canContinue = next < EngklekCatalog.STAGES.length && !store.isSessionComplete(next);
        page.celebrateMission("Misi selesai!", () -> LearningCourse.ENGKLEK.openMap(this),
                "Lanjut ke ukuran sisi balok", canContinue ? () -> {
                    startActivity(LearningCourse.ENGKLEK.lessonIntent(this, next));
                    finish();
                } : null);
    }
    private void save() { if (store != null && session != null) store.save(session); }
    @Override protected void onResume() {
        super.onResume();
        if (voice != null && !session.complete()) voice.resume();
        if (session != null && preview != null) refresh();
    }
    @Override protected void onPause() {
        if (voice != null) voice.pause();
        if (preview != null) preview.stop();
        if (board != null) board.stopHop();
        save();
        super.onPause();
    }
    @Override protected void onDestroy() {
        if (voice != null) voice.release();
        if (hints != null) hints.release();
        super.onDestroy();
    }
}
