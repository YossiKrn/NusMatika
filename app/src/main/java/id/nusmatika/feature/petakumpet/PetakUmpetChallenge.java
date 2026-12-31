package id.nusmatika.feature.petakumpet;

import id.nusmatika.R;
import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.template.HintButton;
import id.nusmatika.core.template.HintSheet;
import id.nusmatika.core.template.LessonPage;
import id.nusmatika.core.ui.GameAudio;

import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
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
        hint = new HintButton(activity, this::showHint);
        hints = new HintSheet(activity);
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
        page.add(board, 10);
        if (counting) question();
        else arrange();
    }

    private void showHint() {
        page.clearMessage();
        page.hideKeyboard();
        String text;
        if (session.isCounting()) text = PetakUmpetHint.count(session);
        else {
            clearTool();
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
        Button button = controls.button(icon, name + " untuk " + help, () -> { });
        button.setCompoundDrawableTintList(null);
        LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) button.getLayoutParams();
        if (row.getChildCount() > 0) p.leftMargin = ui.dp(14);
        row.addView(button, p);
        GameAudio.onClick(button, () -> {
            boolean confirmed = pending == button;
            clearTool();
            page.clearMessage();
            int i = model.selected;
            String message;
            if (icon == R.drawable.petak_rotate && (i < 0 || !model.isBalok(i))) {
                message = "Pilih balok kuning dulu agar bisa diputar.";
            } else if (icon == R.drawable.petak_take_back && (i < 0 || !model.placed[i])) {
                message = "Ketuk dulu bangun di papan yang mau kamu ambil.";
            } else if (confirmed) {
                action.run();
                return;
            } else {
                pending = button;
                button.setSelected(true);
                message = "Ketuk lagi untuk " + help + ".";
            }
            SpannableString hint = new SpannableString(name + " · " + message);
            hint.setSpan(new StyleSpan(Typeface.BOLD), 0, name.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            tip.setText(hint);
            tip.post(() -> tip.requestRectangleOnScreen(new Rect(0, 0, tip.getWidth(), tip.getHeight())));
            controls.voice.say(message);
        });
    }

    private void clearTool() {
        controls.voice.restoreGuide(guide());
        if (pending != null) pending.setSelected(false);
        pending = null;
        tip.setText("Ketuk gambar untuk tahu fungsinya.");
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
        clearTool();
        board.hint(-1);
        board.setContentDescription("Papan susun. " + model.placedCount() + " dari enam bangun terpasang."
                + (i < 0 ? "" : " Terpilih bangun " + (i + 1) + "."));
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
    void release() { hints.release(); }
    void pause() {
        if (board != null) board.pause();
        if (pending != null) clearTool();
    }
}
