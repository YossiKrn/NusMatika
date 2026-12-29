package id.nusmatika.feature.engklek;

import id.nusmatika.core.ui.GameAudio;

import id.nusmatika.core.peta.LearningCourse;
import id.nusmatika.core.template.LessonVoice;
import id.nusmatika.core.template.GameUi;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/** Kedua misi Nambahi memakai papan yang sama dengan soal dan progres terpisah. */
public final class EngklekNambahiActivity extends Activity
        implements EngklekBoardView.Host, EngklekFoldView.Host {
    private EngklekStore store;
    private LessonVoice voice;
    private EngklekSession session;
    private EngklekBoardView board;
    private EngklekFoldView preview;
    private TextView counter, feedback, previewTitle;
    private Button primary, fold;
    private String message = "";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        store = new EngklekStore(this);
        int level = getIntent().getIntExtra("level", 2);
        if (level < 2 || !store.isUnlocked(level)) { finish(); return; }
        session = store.load(level);
        voice = new LessonVoice(this, state != null && state.getBoolean("guide"), null);
        render();
    }

    private void render() {
        if (preview != null) preview.stop();
        LinearLayout page = EngklekUi.column(this);
        if (!session.complete()) EngklekUi.navigation(this, page, "‹ Peta Engklek", voice);
        EngklekUi.add(page, EngklekUi.text(this,
                "Engklek · Nambahi · " + EngklekCatalog.SUBTITLES[session.level()], 14, true), 16);
        if (session.complete()) { voice.pause(); renderCompletion(page); return; }
        EngklekCatalog.Task task = session.task();
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(EngklekCatalog.count(session.level()));
        progress.setProgress(session.taskIndex());
        EngklekUi.add(page, progress, 10);
        EngklekUi.add(page, EngklekUi.text(this, "Kegiatan " + (session.taskIndex() + 1) + " dari "
                + EngklekCatalog.count(session.level()), 13, false), 6);
        EngklekUi.add(page, EngklekUi.text(this, task.title, 24, true), 12);
        EngklekUi.add(page, EngklekUi.text(this, task.instruction, 16, false), 8);
        board = new EngklekBoardView(this, this);
        EngklekUi.add(page, board, 10);
        counter = EngklekUi.text(this, "", 14, true);
        EngklekUi.add(page, counter, 4);
        if (task.editable()) addBoardTools(page);
        if (task.kind == EngklekCatalog.JUDGE || task.kind == EngklekCatalog.GIFT)
            new EngklekAnswerPanel(this, session, () -> { message = ""; save(); refresh(); }).addTo(page);
        previewTitle = EngklekUi.text(this, "", 16, true);
        EngklekUi.add(page, previewTitle, 16);
        preview = new EngklekFoldView(this, this);
        EngklekUi.add(page, preview, 8);
        fold = EngklekUi.button(this, "Lipat", this::foldAction);
        EngklekUi.add(page, fold, 10);
        if (task.kind == EngklekCatalog.OTHER_NET) {
            EngklekUi.add(page, EngklekUi.button(this, "Lihat contoh", () -> {
                EngklekBoardView sample = new EngklekBoardView(this);
                sample.configure(false, task.reference, 0, false);
                new AlertDialog.Builder(this).setTitle("Contoh pola kubus")
                        .setView(sample).setPositiveButton("Kembali", null).show();
            }), 8);
        }
        feedback = EngklekUi.text(this, "", 15, false);
        feedback.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        EngklekUi.add(page, feedback, 14);
        Button hint = EngklekUi.button(this, "Petunjuk", () -> {
            message = task.hint;
            voice.say(message);
            refresh();
        });
        primary = EngklekUi.button(this, "Periksa", this::primaryAction);
        EngklekUi.add(page, new GameUi(this).row(hint, primary), 8);
        EngklekUi.install(this, page);
        refresh();
        save();
    }

    private void addBoardTools(LinearLayout page) {
        Button choose = EngklekUi.button(this, "Daftar kotak", this::showCellList);
        Button reset = EngklekUi.button(this, "Pilih ulang", () -> {
            session.resetTask();
            preview.stop();
            board.clearHop();
            message = session.task().initial == 0 ? "Papan kosong lagi. Pola yang kamu temukan tetap tersimpan."
                    : "Pilihanmu dihapus. Kotak biru tetap di tempatnya.";
            save();
            refresh();
        });
        EngklekUi.add(page, new GameUi(this).row(choose, reset), 8);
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
        if (preview.moving()) return;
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
        if ((session.task().kind == EngklekCatalog.OTHER_NET || session.passed())
                && EngklekNet.inspect(session.previewMask(), session.task().cuboid).faces.size() == 6) {
            preview.animateFold(true);
            refresh();
        }
    }

    private void refresh() {
        if (session.complete() || preview == null) return;
        EngklekCatalog.Task task = session.task();
        long mask = session.previewMask();
        voice.guide(message.equals(task.hint) ? message : session.passed()
                ? session.taskIndex() == EngklekCatalog.count(session.level()) - 1
                    ? "Bagus! Ketuk Selesai." : "Ketuk Lanjut untuk mencoba kegiatan berikutnya."
                : task.instruction);
        boolean judgement = task.kind == EngklekCatalog.JUDGE || task.kind == EngklekCatalog.GIFT;
        board.configure(task.cuboid, task.kind == EngklekCatalog.GIFT ? 0 : mask,
                task.initial, task.editable());
        board.setVisibility(task.kind == EngklekCatalog.GIFT ? View.GONE : View.VISIBLE);
        counter.setVisibility(task.editable() ? View.VISIBLE : View.GONE);
        counter.setText(Long.bitCount(mask) + " dari 6 kotak. Ketuk lagi untuk batal.");
        previewTitle.setText("Hasil lipatan");
        preview.setPattern(mask, task.cuboid, false);
        int show = (judgement ? session.passed() : EngklekNet.inspect(mask, task.cuboid).faces.size() == 6)
                ? View.VISIBLE : View.GONE;
        previewTitle.setVisibility(show);
        preview.setVisibility(show);
        fold.setVisibility(show);
        fold.setText(preview.closed() ? "Buka pola" : "Lipat pola");
        fold.setEnabled(!preview.moving());
        primary.setEnabled(!preview.moving());
        primary.setText(session.passed() ? session.taskIndex() == EngklekCatalog.count(session.level()) - 1
                ? "Selesai" : "Lanjut" : "Periksa jawaban");
        feedback.setVisibility(message.isEmpty() ? View.GONE : View.VISIBLE);
        feedback.setText(message);
    }

    private void renderCompletion(LinearLayout page) {
        int next = session.level() + 1;
        boolean last = next == EngklekCatalog.STAGES.length;
        EngklekUi.add(page, EngklekUi.text(this, "Misi selesai!", 28, true), 28);
        EngklekUi.add(page, EngklekUi.text(this,
                last ? "Kamu berhasil mencocokkan ukuran sisi balok. Keempat misi Engklek selesai!"
                        : "Kotak kadomu siap! Berikutnya, yuk cocokkan ukuran sisi balok.", 18, false), 12);
        if (!last && !store.isSessionComplete(next)) {
            EngklekUi.add(page, EngklekUi.button(this, "Lanjut ke ukuran sisi balok", () -> {
                startActivity(LearningCourse.ENGKLEK.lessonIntent(this, next));
                finish();
            }), 12);
        }
        EngklekUi.add(page, EngklekUi.button(this, "Kembali ke peta Engklek",
                () -> LearningCourse.ENGKLEK.openMap(this)), 12);
        EngklekUi.install(this, page);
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
    @Override protected void onSaveInstanceState(Bundle out) {
        if (voice != null) out.putBoolean("guide", voice.enabled());
        super.onSaveInstanceState(out);
    }
    @Override protected void onDestroy() {
        if (voice != null) voice.release();
        super.onDestroy();
    }
}
