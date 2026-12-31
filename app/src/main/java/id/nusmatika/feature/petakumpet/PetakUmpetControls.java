package id.nusmatika.feature.petakumpet;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.R;
import id.nusmatika.core.template.HintButton;
import id.nusmatika.core.template.LessonPage;
import id.nusmatika.core.template.LessonVoice;
import id.nusmatika.core.ui.GameStyle;
import id.nusmatika.core.ui.GameAudio;

import android.content.res.ColorStateList;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

/** Tombol panduan di bilah atas dan alat untuk menyusun bangun. */
final class PetakUmpetControls {
    private final LessonPage page;
    final LessonVoice voice;
    private final Button speaker;
    private Button replay;
    private boolean replayExample;

    PetakUmpetControls(PetakUmpetActivity activity, LessonPage page) {
        this.page = page;
        voice = new LessonVoice(activity, () -> {
            updateSound();
            Toast.makeText(activity, "Panduan suara belum tersedia. Ikuti petunjuk di layar.",
                    Toast.LENGTH_LONG).show();
        });
        speaker = voice.speaker(page.ui);
        GameAudio.onClick(speaker, () -> { voice.toggle(); updateSound(); });
    }

    /** Lampu petunjuk hanya ada di Nambahi; null berarti tidak ditampilkan. */
    void showHeader(boolean example, Runnable repeat, HintButton hint) {
        replayExample = example;
        replay = null;
        if (repeat != null) {
            replay = button(R.drawable.petak_replay, example ? "Ulangi contoh" : "Ulangi narasi", repeat);
            page.addHeaderAction(replay);
        }
        if (hint != null) page.addHeaderAction(hint);
        page.addHeaderAction(speaker);
        updateSound();
    }

    void updateSound() {
        if (replay != null) replay.setVisibility(replayExample || voice.enabled() ? Button.VISIBLE : Button.GONE);
    }

    Button button(int icon, String label, Runnable click) {
        Button button = page.ui.button("", click);
        int size = page.ui.dp(48);
        button.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        button.setCompoundDrawablesWithIntrinsicBounds(icon, 0, 0, 0);
        button.setCompoundDrawableTintList(ColorStateList.valueOf(AppTheme.text()));
        int padding = (size - button.getCompoundDrawables()[0].getIntrinsicWidth()) / 2;
        button.setPadding(padding, 0, 0, page.ui.dp(GameStyle.LIP));
        describe(button, label);
        return button;
    }

    private static void describe(Button button, String label) {
        button.setContentDescription(label);
        button.setTooltipText(label);
    }
}
