package id.nusmatika.feature.engklek;

import id.nusmatika.core.peta.GeometryStageMenu;
import id.nusmatika.core.peta.LearningCourse;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/** Tahap Belajar: amati pada Niteni, lalu melompat dan memeriksa lipatan pada Nirokke. */
public final class EngklekActivity extends Activity implements EngklekArenaView.Host {
    private GeometryStageMenu stageMenu;
    private EngklekStore store;
    private EngklekSession session;
    private EngklekArenaView arena;
    private TextView counter, feedback;
    private Button primary, fold, choose;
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
        render();
    }

    private void render() {
        if (arena != null) arena.stop();
        LinearLayout page = EngklekUi.column(this);
        EngklekUi.add(page, EngklekUi.button(this, "‹ Tahap Belajar Engklek", this::finish), 0);
        EngklekUi.add(page, EngklekUi.text(this, "Engklek · Tahap Belajar · "
                + EngklekCatalog.STAGES[session.level()], 14, true), 14);
        if (session.complete()) { renderCompletion(page); return; }
        EngklekCatalog.Task task = session.task();
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(EngklekCatalog.count(session.level()));
        progress.setProgress(session.taskIndex());
        EngklekUi.add(page, progress, 10);
        EngklekUi.add(page, EngklekUi.text(this, "Kegiatan " + (session.taskIndex() + 1)
                + " dari " + EngklekCatalog.count(session.level()), 13, false), 4);
        EngklekUi.add(page, EngklekUi.text(this, task.title, 24, true), 12);
        EngklekUi.add(page, EngklekUi.text(this, task.instruction, 16, false), 8);
        arena = new EngklekArenaView(this, this);
        arena.configure(session);
        EngklekUi.add(page, arena, 12);
        counter = EngklekUi.text(this, "", 15, true);
        EngklekUi.add(page, counter, 6);
        fold = EngklekUi.button(this, "Lipat pola", this::foldAction);
        EngklekUi.add(page, fold, 10);
        if (task.editable()) {
            EngklekUi.add(page, EngklekUi.text(this,
                    "Biru = bidang yang sudah ada. Ketuk kotak tujuan agar tokoh melompat. "
                    + "Ketuk kembali pilihan tambahan untuk membatalkannya."
                    + (task.cuboid ? " Angka pada bidang menunjukkan ukuran dalam satuan." : ""), 14, false), 8);
            choose = EngklekUi.button(this, "Pilih kotak dengan daftar", this::showCellList);
            EngklekUi.add(page, choose, 8);
            EngklekUi.add(page, EngklekUi.button(this, "Ulangi pilihan", () -> {
                arena.stop();
                session.resetTask();
                arena.reset(session);
                message = "Pilihan dikembalikan ke awal.";
                save(); refresh();
            }), 8);
        }
        feedback = EngklekUi.text(this, "", 15, false);
        feedback.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        EngklekUi.add(page, feedback, 14);
        EngklekUi.add(page, EngklekUi.button(this, "Petunjuk", () -> {
            message = task.hint;
            refresh();
        }), 8);
        primary = EngklekUi.button(this, "Periksa lipatan", this::primaryAction);
        EngklekUi.add(page, primary, 12);
        EngklekUi.install(this, page);
        save(); refresh();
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
        new AlertDialog.Builder(this).setTitle("Melompat ke baris dan kolom")
                .setItems(labels, (dialog, cell) -> onCellSelected(cell))
                .setNegativeButton("Tutup", null).show();
    }

    @Override public void onCellSelected(int cell) {
        if (arena.moving() || arena.showingReference()) return;
        arena.stop();
        long previous = session.selected();
        message = session.toggle(cell);
        save(); refresh();
        if (previous != session.selected()) arena.board.hopTo(cell);
    }

    @Override public void onArenaFoldFinished(boolean closed, boolean reference) {
        if (reference && !closed) {
            session.openReference();
            message = "Rusuk sudah dibuka. Amati jaring-jaringnya, lalu tekan Mulai melompat untuk menyusun enam bidang pada papan kosong.";
        } else if (session.level() == 0) {
            session.observed(closed);
            message = session.passed() ? "Pengamatan selesai. "
                    + EngklekNet.inspect(session.selected(), session.task().cuboid).message
                    : "Amati hasil lipatan, lalu tekan Bentangkan untuk kembali ke papan.";
        }
        save(); refresh();
    }

    private void foldAction() {
        if (arena.moving()) return;
        if (arena.showingReference()) {
            if (session.referenceOpened()) {
                arena.beginHopping();
                message = "Sekarang pilih enam bidang pada papan kosong. Tokoh akan melompat mengikuti pilihanmu.";
            } else arena.animate(false);
        } else arena.animate(!arena.closed());
        refresh();
    }

    private void primaryAction() {
        if (arena.moving()) return;
        if (session.passed()) {
            session.advance();
            message = "";
            save(); render();
            return;
        }
        message = session.check();
        save(); refresh();
        if (EngklekNet.inspect(session.selected(), session.task().cuboid).faces.size() == 6) {
            arena.animate(true);
            refresh();
        }
    }

    private void refresh() {
        if (session.complete()) return;
        arena.configure(session);
        boolean observation = session.level() == 0;
        counter.setText(observation ? session.task().cuboid
                ? "Enam sisi: tiga pasang bidang berukuran sama."
                : "Enam persegi sama besar yang saling bersisian."
                : Long.bitCount(session.selected()) + " / 6 bidang pada papan engklek");
        fold.setVisibility(observation || arena.showingFold() ? View.VISIBLE : View.GONE);
        fold.setText(arena.showingReference() ? session.referenceOpened() ? "Mulai melompat" : "Buka rusuk"
                : arena.closed() ? "Bentangkan" : "Lipat pola");
        fold.setEnabled(!arena.moving());
        if (choose != null) choose.setEnabled(!arena.moving() && !arena.showingReference());
        primary.setText(session.passed() ? session.taskIndex() == EngklekCatalog.count(session.level()) - 1
                ? "Selesaikan tahap" : "Kegiatan berikutnya" : "Periksa lipatan");
        primary.setEnabled(!arena.moving() && !arena.showingReference() && (!observation || session.passed()));
        feedback.setText(message.isEmpty() ? observation ? "Amati pola pada papan. Lipat dan bentangkan kembali."
                : session.isDecomposition() && !session.referenceOpened()
                ? "Tekan Buka rusuk untuk melihat bangun ruang menjadi jaring-jaring."
                : "Melompatlah ke kotak yang membentuk jaring-jaring, lalu periksa lipatannya." : message);
    }

    private void renderCompletion(LinearLayout page) {
        EngklekUi.add(page, EngklekUi.text(this, "Tahap selesai!", 28, true), 28);
        EngklekUi.add(page, EngklekUi.text(this, "Kamu telah menyelesaikan "
                + EngklekCatalog.STAGES[session.level()] + " pada Tahap Belajar.", 18, false), 12);
        if (session.level() == 0) EngklekUi.add(page, EngklekUi.button(this, "Lanjut ke Nirokke", () -> {
            startActivity(new Intent(this, EngklekActivity.class).putExtra("level", 1));
            finish();
        }), 24);
        else EngklekUi.add(page, EngklekUi.text(this, "Tahap Belajar selesai. Level 1 · Nambahi sudah terbuka.", 17, true), 16);
        EngklekUi.add(page, EngklekUi.button(this, session.level() == 0 ? "Kembali ke tahap belajar" : "Ke peta level",
                () -> { if (session.level() == 0) finish(); else LearningCourse.ENGKLEK.openMap(this); }), 12);
        EngklekUi.install(this, page);
    }
    private void save() { if (store != null && session != null) store.save(session); }
    @Override protected void onResume() {
        super.onResume();
        if (stageMenu != null) stageMenu.render();
        else if (session != null && arena != null) refresh();
    }
    @Override protected void onPause() {
        if (arena != null) arena.stop();
        save();
        super.onPause();
    }
}
