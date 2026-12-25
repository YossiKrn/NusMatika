package id.nusmatika.feature.engklek;

import id.nusmatika.core.peta.LearningCourse;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/** Existing Nambahi questions, opened from Level 1. Answer rules remain in EngklekSession. */
public final class EngklekNambahiActivity extends Activity
        implements EngklekBoardView.Host, EngklekFoldView.Host {
    private EngklekStore store;
    private EngklekSession session;
    private EngklekBoardView board;
    private EngklekFoldView preview;
    private TextView counter, feedback, previewTitle;
    private Button primary, fold;
    private String message = "";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        store = new EngklekStore(this);
        int level = 2;
        if (!store.isUnlocked(level)) { finish(); return; }
        session = store.load(level);
        render();
    }

    private void render() {
        if (preview != null) preview.stop();
        LinearLayout page = EngklekUi.column(this);
        EngklekUi.add(page, EngklekUi.button(this, "‹ Peta Engklek", this::finish), 0);
        EngklekUi.add(page, EngklekUi.text(this,
                "Engklek · Level 1 · Nambahi", 14, true), 16);
        if (session.complete()) { renderCompletion(page); return; }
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
            EngklekUi.add(page, EngklekUi.button(this, "Lihat contoh awal", () ->
                    new AlertDialog.Builder(this).setTitle("Contoh jaring-jaring kubus")
                            .setMessage("Pada papan yang sama, pilih B2, C1, C2, C3, C4, D2."
                                    + " Pola barumu harus berbeda, termasuk setelah diputar dan dicerminkan.")
                            .setPositiveButton("Mengerti", null).show()), 8);
        }
        feedback = EngklekUi.text(this, "", 15, false);
        feedback.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        EngklekUi.add(page, feedback, 14);
        EngklekUi.add(page, EngklekUi.button(this, "Petunjuk", () -> {
            message = task.hint;
            refresh();
        }), 8);
        primary = EngklekUi.button(this, "Periksa", this::primaryAction);
        EngklekUi.add(page, primary, 12);
        EngklekUi.install(this, page);
        refresh();
        save();
    }

    private void addBoardTools(LinearLayout page) {
        EngklekUi.add(page, EngklekUi.text(this,
                "Biru = sisi yang sudah tersedia. Tokoh melompat ke pilihanmu."
                        + (session.task().cuboid ? " Angka pada bidang menunjukkan ukuran dalam satuan." : ""),
                13, false), 4);
        EngklekUi.add(page, EngklekUi.button(this, "Pilih kotak dengan daftar", this::showCellList), 8);
        Button reset = EngklekUi.button(this, session.task().kind == EngklekCatalog.OTHER_NET
                ? "Bersihkan / cari pola lagi" : "Ulangi pilihan", () -> {
            session.resetTask();
            preview.stop();
            message = session.task().kind == EngklekCatalog.OTHER_NET
                    ? "Pilihan dikembalikan ke awal. Pola yang sudah ditemukan tetap disimpan."
                    : "Pilihan dikembalikan ke bidang-bidang awal.";
            save();
            refresh();
        });
        EngklekUi.add(page, reset, 8);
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
        new AlertDialog.Builder(this).setTitle("Pilih baris dan kolom")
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
        boolean reference = task.editable() && Long.bitCount(mask) < 6 && task.initial == 0;
        boolean judgement = task.kind == EngklekCatalog.JUDGE || task.kind == EngklekCatalog.GIFT;
        long previewMask = reference ? task.reference : mask;
        board.configure(task.cuboid, task.kind == EngklekCatalog.GIFT ? 0 : mask,
                task.initial, task.editable());
        board.setVisibility(task.kind == EngklekCatalog.GIFT ? View.GONE : View.VISIBLE);
        counter.setText(task.kind == EngklekCatalog.OTHER_NET
                ? "Pola kubus dikenal: " + session.discoveredCount() + " / 11 (termasuk contoh). "
                    + Long.bitCount(mask) + " / 6 sisi dipilih."
                : task.editable() ? Long.bitCount(mask) + " / 6 sisi dipilih"
                : task.cuboid ? "Ukuran bidang ditampilkan dalam satuan." : "Enam bidang persegi sama besar.");
        previewTitle.setText(reference ? "Contoh " + task.solidName() + " yang diuraikan"
                : judgement ? "Periksa lipatan setelah menjawab" : "Pratinjau lipatan");
        preview.setPattern(previewMask, task.cuboid, false);
        preview.setVisibility(judgement && !session.passed() ? View.GONE : View.VISIBLE);
        fold.setVisibility(judgement && !session.passed() ? View.GONE : View.VISIBLE);
        fold.setText(preview.closed() ? "Bentangkan" : "Lipat");
        fold.setEnabled(!preview.moving() && EngklekNet.inspect(previewMask, task.cuboid).faces.size() == 6);
        primary.setEnabled(!preview.moving());
        primary.setText(session.passed() ? session.taskIndex() == EngklekCatalog.count(session.level()) - 1
                ? "Selesaikan Level 1" : "Kegiatan berikutnya" : "Periksa jawaban");
        feedback.setText(message.isEmpty() ? "Pilih jawabanmu. Gunakan Petunjuk bila diperlukan." : message);
    }

    private void renderCompletion(LinearLayout page) {
        EngklekUi.add(page, EngklekUi.text(this, "Level 1 selesai!", 28, true), 28);
        EngklekUi.add(page, EngklekUi.text(this,
                "Kamu telah menyelesaikan Nambahi Engklek. Level 2 sedang disiapkan.", 18, false), 12);
        EngklekUi.add(page, EngklekUi.button(this, "Kembali ke peta Engklek",
                () -> LearningCourse.ENGKLEK.openMap(this)), 12);
        EngklekUi.install(this, page);
    }
    private void save() { if (store != null && session != null) store.save(session); }
    @Override protected void onResume() {
        super.onResume();
        if (session != null && preview != null) refresh();
    }
    @Override protected void onPause() {
        if (preview != null) preview.stop();
        if (board != null) board.stopHop();
        save();
        super.onPause();
    }
}
