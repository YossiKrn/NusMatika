package id.nusmatika.feature.engklek;

import id.nusmatika.core.ui.ThemeColor;
import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.GameAudio;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;

/** Native choice and reason controls for the existing Nambahi tasks. */
final class EngklekAnswerPanel {
    private final Context context;
    private final EngklekSession session;
    private final Runnable changed;
    EngklekAnswerPanel(Context context, EngklekSession session, Runnable changed) {
        this.context = context; this.session = session; this.changed = changed;
    }
    void addTo(LinearLayout page) {
        EngklekCatalog.Task task = session.task();
        if (task.kind == EngklekCatalog.GIFT) {
            for (int option = 0; option < 2; option++) {
                EngklekUi.add(page, EngklekUi.text(context, "Pola " + (option == 0 ? "A" : "B"), 17, true), 14);
                EngklekBoardView sample = new EngklekBoardView(context, cell -> { });
                sample.configure(task.cuboid, task.options[option], 0, false);
                EngklekUi.add(page, sample, 0);
            }
        }
        RadioGroup answers = new RadioGroup(context);
        for (int option = 0; option < 2; option++) {
            RadioButton radio = radio(task.kind == EngklekCatalog.GIFT
                    ? "Pola " + (option == 0 ? "A" : "B")
                    : option == 0 ? "Tidak bisa" : "Bisa");
            radio.setId(7100 + option);
            answers.addView(radio);
        }
        if (session.choice() >= 0) answers.check(7100 + session.choice());
        answers.setOnCheckedChangeListener((group, id) -> {
            session.choose(id - 7100);
            changed.run();
        });
        EngklekUi.add(page, answers, 12);
        EngklekUi.add(page, EngklekUi.text(context, "Apa alasanmu?", 16, true), 8);
        RadioGroup reasons = new RadioGroup(context);
        for (int option = 0; option < EngklekCatalog.REASONS.length; option++) {
            RadioButton radio = radio(EngklekCatalog.REASONS[option]);
            radio.setId(7200 + option);
            reasons.addView(radio);
        }
        if (session.reason() >= 0) reasons.check(7200 + session.reason());
        reasons.setOnCheckedChangeListener((group, id) -> {
            session.giveReason(id - 7200);
            changed.run();
        });
        EngklekUi.add(page, reasons, 4);
    }

    private RadioButton radio(String label) {
        RadioButton radio = new RadioButton(context);
        radio.setText(label);
        radio.setSoundEffectsEnabled(false);
        radio.setOnClickListener(view -> GameAudio.tap());
        radio.setTextSize(15);
        radio.setTextColor(AppTheme.pick(EngklekUi.INK, AppTheme.text()));
        if (AppTheme.dark()) {
            radio.setButtonTintList(new android.content.res.ColorStateList(
                    new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                    new int[]{ThemeColor.current().light, AppTheme.muted()}));
        }
        radio.setTypeface(EngklekUi.font(context));
        radio.setMinHeight(EngklekUi.dp(context, 52));
        return radio;
    }

}
