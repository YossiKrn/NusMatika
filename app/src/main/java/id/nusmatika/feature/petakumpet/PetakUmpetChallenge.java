package id.nusmatika.feature.petakumpet;

import id.nusmatika.R;
import id.nusmatika.core.template.Choices;
import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.template.LessonPage;
import id.nusmatika.core.ui.GameAudio;

import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Nambahi. Tidak ada penanda sasaran, jawaban otomatis, atau pemeriksaan saat menggeser. */
final class PetakUmpetChallenge implements PetakUmpetAssemblyView.Host {
    private static final int[][] ANSWERS = {{3, 3}, {2, 4}, {4, 2}, {5, 1}};
    private final PetakUmpetActivity activity;
    private final LessonPage page;
    private final GameUi ui;
    private final PetakUmpetSession session;
    private final PetakUmpetAssemblyModel model;
    private PetakUmpetAssemblyView board;
    private final PetakUmpetControls controls;
    private Button pending;
    private TextView tip;

    PetakUmpetChallenge(PetakUmpetActivity activity, LessonPage page, PetakUmpetSession session,
            PetakUmpetAssemblyModel model, PetakUmpetControls controls) {
        this.activity = activity;
        this.page = page;
        this.ui = page.ui;
        this.session = session;
        this.model = model;
        this.controls = controls;
        if (session.isCounting() && !model.isSolved()) session.editLayout();
    }
    PetakUmpetAssemblyModel boardModel() { return model; }

    void render() {
        if (board != null) board.stop();
        page.clearMessage();
        page.clear(true);
        boolean counting = session.isCounting();
        controls.showHeader(false, null);
        page.title("Petak Umpet · Level 1 · Nambahi", counting ? "Hitung bangunnya" : "Susun huruf L");
        page.instruction(counting ? "Berapa balok dan kubus pada huruf L buatanmu?"
                : "Tarik 6 bangun ke papan. Buat huruf L seperti contoh.");
        board = new PetakUmpetAssemblyView(activity, model, session, ui.regular, counting, this);
        page.add(board, 10);
        if (counting) question();
        else arrange();
    }

    private void arrange() {
        controls.voice.say(R.raw.petak_susun);
        LinearLayout tools = ui.row();
        tools.setGravity(Gravity.CENTER);
        tip = ui.text("", 15, false);
        tip.setGravity(Gravity.CENTER);
        tip.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        addTool(tools, R.drawable.petak_rotate, "Putar", "memutar balok", this::rotate);
        addTool(tools, R.drawable.petak_take_back, "Ambil lagi", "mengambil satu bangun dari papan", () -> {
            board.cancelGesture();
            model.placed[model.selected] = false;
            changed();
        });
        addTool(tools, R.drawable.petak_reset, "Ulangi", "mengosongkan papan", () -> {
            board.cancelGesture();
            model.reset();
            changed();
        });
        page.add(tools, 6);
        page.add(tip, 6);
        page.primaryEnabled(true);
        page.primary("Periksa susunan", () -> {
            clearTool();
            board.cancelGesture();
            if (session.beginCounting(model)) {
                GameAudio.answer(true);
                activity.save();
                render();
            } else if (model.placedCount() < PetakUmpetGuide.COUNT)
                issue("Pasang " + (PetakUmpetGuide.COUNT - model.placedCount()) + " bangun lagi, ya.");
            else issue("Susunanmu belum sama dengan contoh. Coba lagi.");
        });
        changed();
    }

    private void addTool(LinearLayout row, int icon, String name, String help, Runnable action) {
        Button button = ui.button(name, () -> { });
        button.setCompoundDrawablesWithIntrinsicBounds(0, icon, 0, 0);
        button.setContentDescription(name + " untuk " + help);
        button.setTooltipText(help);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ui.dp(82), ui.dp(64));
        if (row.getChildCount() > 0) p.leftMargin = ui.dp(8);
        row.addView(button, p);
        GameAudio.onClick(button, () -> {
            boolean confirmed = pending == button;
            clearTool();
            page.clearMessage();
            int i = model.selected;
            if (icon == R.drawable.petak_rotate && (i < 0 || !model.isBalok(i))) {
                tip.setText("Pilih balok kuning dulu agar bisa diputar.");
            } else if (icon == R.drawable.petak_take_back && (i < 0 || !model.placed[i])) {
                tip.setText("Ketuk dulu bangun di papan yang mau kamu ambil.");
            } else if (confirmed) {
                action.run();
                return;
            } else {
                pending = button;
                button.setSelected(true);
                tip.setText("Ketuk lagi untuk " + help + ".");
            }
            controls.voice.say(tip.getText().toString());
        });
    }

    private void clearTool() {
        controls.voice.restoreGuide(R.raw.petak_susun);
        if (pending != null) pending.setSelected(false);
        pending = null;
        tip.setText("Ketuk gambar untuk tahu fungsinya.");
    }

    private void question() {
        board.setContentDescription("Huruf L hasil susunanmu dengan enam bangun.");
        String[] labels = new String[ANSWERS.length];
        int selected = -1;
        for (int i = 0; i < labels.length; i++) {
            labels[i] = ANSWERS[i][0] + " balok, " + ANSWERS[i][1] + " kubus";
            if (Integer.toString(ANSWERS[i][0]).equals(session.getBalokAnswer())
                    && Integer.toString(ANSWERS[i][1]).equals(session.getKubusAnswer())) selected = i;
        }
        Choices options = ui.choices(2, i -> {
            session.selectAnswer(ANSWERS[i][0], ANSWERS[i][1]);
            page.clearMessage();
            page.primaryEnabled(true);
            activity.save();
        }, labels);
        options.select(selected);
        page.add(options);
        page.progress(session.isAssembled() ? 1 : 13f / 14f);
        if (session.isAssembled()) {
            options.lock(true);
            page.correct("Benar! Huruf L tersusun dari empat balok dan dua kubus.");
            controls.voice.say(R.raw.petak_benar);
            page.primaryEnabled(true);
            page.primary("Selesai", () -> { if (session.finish()) activity.completed(); });
            return;
        }
        controls.voice.say(R.raw.petak_hitung);
        page.add(ui.button("Kembali ke papan", () -> {
            session.editLayout();
            activity.save();
            render();
        }));
        page.primaryEnabled(selected >= 0);
        page.primary("Periksa jawaban", () -> {
            if (session.checkAnswers() == PetakUmpetSession.Feedback.CORRECT && session.assemble(model)) {
                GameAudio.answer(true);
                activity.save();
                render();
            } else issue("Jumlahnya belum tepat. Coba hitung lagi.");
        });
    }

    @Override public void changed() {
        if (session.isCounting()) return;
        int i = model.selected;
        clearTool();
        board.setContentDescription("Papan susun. " + model.placedCount() + " dari enam bangun terpasang."
                + (i < 0 ? "" : " Terpilih bangun " + (i + 1) + "."));
        board.invalidate();
        page.progress((session.foundCount() + model.placedCount()) / 14f);
        page.clearMessage();
        activity.save();
    }
    @Override public void rotate() {
        int i = model.selected;
        if (i < 0 || !model.isBalok(i) || session.isCounting()) return;
        board.cancelGesture();
        if (model.rotate(i)) changed(); else issue("Tidak cukup ruang untuk memutar balok.");
    }
    @Override public void issue(String message) { GameAudio.answer(false); page.wrong(message); }
    @Override public void guidedPlacement(int item, int x, int y) { /* Papan mandiri bebas diisi. */ }
    void pause() {
        if (board != null) board.pause();
        if (pending != null) clearTool();
    }
}
