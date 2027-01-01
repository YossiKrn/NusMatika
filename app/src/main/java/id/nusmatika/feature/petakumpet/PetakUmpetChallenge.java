package id.nusmatika.feature.petakumpet;

import id.nusmatika.R;
import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.template.HintButton;
import id.nusmatika.core.template.HintSheet;
import id.nusmatika.core.template.LessonPage;
import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.GameAudio;

import android.app.AlertDialog;
import android.widget.Button;
import android.widget.TextView;

/** Nambahi. Tidak ada penanda sasaran, jawaban otomatis, atau pemeriksaan saat menggeser. */
final class PetakUmpetChallenge implements PetakUmpetAssemblyView.Host {
    private final PetakUmpetActivity activity;
    private final LessonPage page;
    private final GameUi ui;
    private final PetakUmpetSession session;
    private final PetakUmpetAssemblyModel model;
    private PetakUmpetAssemblyView board;
    private final PetakUmpetControls controls;
    private final HintButton hint;
    private final HintSheet hints;
    private Button turn, takeBack, reset;
    private TextView counter;

    PetakUmpetChallenge(PetakUmpetActivity activity, LessonPage page, PetakUmpetSession session,
            PetakUmpetAssemblyModel model, PetakUmpetControls controls) {
        this.activity = activity;
        this.page = page;
        this.ui = page.ui;
        this.session = session;
        this.model = model;
        this.controls = controls;
        hint = new HintButton(activity, this::showHint);
        hints = new HintSheet(activity, page.character);
        if (session.isCounting() && !model.isSolved()) session.editLayout();
    }
    PetakUmpetAssemblyModel boardModel() { return model; }

    void render() {
        if (board != null) board.stop();
        page.clearMessage();
        page.clear(true);
        boolean counting = session.isCounting();
        int level = session.getLevel();
        controls.showHeader(false, () -> controls.voice.say(guide()), session.isAssembled() ? null : hint);
        page.title("Petak Umpet · " + PetakUmpetCatalog.levelTitle(level),
                counting ? "Hitung bangunnya" : "Susun " + PetakUmpetCatalog.title(level));
        page.instruction(counting ? "Berapa jumlah tiap jenis bangun yang kamu pakai?"
                : "Tiru contoh. Tarik bangun ke papan atau ketuk bangun lalu ketuk petaknya.");
        board = new PetakUmpetAssemblyView(activity, model, session, ui.regular, counting, this);
        page.lessonBoard(board, !counting);
        if (counting) question();
        else arrange();
    }

    private void showHint() {
        page.clearMessage();
        page.hideKeyboard();
        String text;
        if (session.isCounting()) text = PetakUmpetHint.count(session);
        else {
            board.cancelGesture();
            PetakUmpetHint help = PetakUmpetHint.arrange(model);
            board.hint(help.item);
            text = help.text;
        }
        controls.voice.say(text);
        hints.show(text, () -> {
            controls.voice.restoreGuide(guide());
            hint.requestFocus();
        });
    }

    private void arrange() {
        controls.voice.say(guide());
        counter = page.boardCounter();
        turn = ui.button("Putar", this::rotate);
        takeBack = ui.button("Ambil lagi", () -> {
            board.cancelGesture();
            int i = model.selected;
            if (i < 0 || !model.placed[i]) return;
            model.placed[i] = false;
            changed();
        });
        reset = ui.button("Susun ulang", () -> {
            board.cancelGesture();
            new AlertDialog.Builder(activity, AppTheme.dialog())
                    .setTitle("Kosongkan papan?")
                    .setMessage("Semua bangun akan kembali ke bawah papan.")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Susun ulang", (dialog, which) -> {
                        model.reset();
                        changed();
                    }).show();
        });
        page.boardTools(turn, takeBack, reset);
        page.primaryEnabled(true);
        page.primary("Periksa susunan", () -> {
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

    private static void available(Button button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : .45f);
    }

    private int guide() {
        if (session.isCounting()) {
            if (!session.isAssembled()) return R.raw.petak_hitung;
            return session.getLevel() == 2 ? R.raw.petak_benar : R.raw.petak_hebat;
        }
        switch (session.getLevel()) {
            case 3: return R.raw.susun_rumah;
            case 4: return R.raw.susun_menara;
            case 5: return R.raw.susun_istana;
            default: return R.raw.petak_susun;
        }
    }

    private void question() {
        board.setContentDescription("Susunan " + PetakUmpetCatalog.title(session.getLevel()) + " buatanmu.");
        page.progress(session.isAssembled() ? 1 : 13f / 14f);
        controls.voice.say(guide());
        PetakUmpetAnswerForm form = new PetakUmpetAnswerForm(activity, page, session);
        form.show(() -> {
            if (session.checkAnswers() == PetakUmpetSession.Feedback.CORRECT && session.assemble(model)) {
                GameAudio.answer(true);
                activity.save();
                render();
            } else form.showCountIssue();
        });
        if (session.isAssembled()) {
            page.correct("Jumlahnya tepat! Alasanmu sudah tersimpan.");
            page.primaryEnabled(true);
            page.primary("Selesai", () -> { if (session.finish()) activity.completed(); });
            return;
        }
        page.add(ui.button("Kembali ke papan", () -> {
            page.hideKeyboard();
            session.returnToBoard();
            activity.save();
            render();
        }));
    }

    @Override public void changed() {
        if (session.isCounting()) return;
        int i = model.selected;
        int placed = model.placedCount();
        available(turn, i >= 0 && model.isBalok(i));
        available(takeBack, i >= 0 && model.placed[i]);
        available(reset, placed > 0);
        String count = placed + " dari " + PetakUmpetGuide.COUNT + " bangun terpasang.";
        counter.setText(count);
        controls.voice.restoreGuide(guide());
        board.hint(-1);
        board.setContentDescription("Papan susun. " + count
                + (i < 0 ? "" : " Terpilih " + model.kind(i).label() + " nomor " + (i + 1) + "."));
        page.progress((session.foundCount() + placed) / 14f);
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
    void release() { hints.release(); }
    void pause() {
        if (board != null) board.pause();
    }
}
