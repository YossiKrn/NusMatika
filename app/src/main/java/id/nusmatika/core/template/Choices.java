package id.nusmatika.core.template;

import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.IntConsumer;

// pilihan jawaban
public final class Choices extends LinearLayout {
    private final Button[] buttons;
    private int selected = -1;

    Choices(GameUi ui, int perRow, IntConsumer onChoose, String... labels) {
        super(ui.context);
        setOrientation(VERTICAL);
        buttons = new Button[labels.length];
        for (int first = 0; first < labels.length; first += perRow) {
            Button[] line = new Button[Math.min(perRow, labels.length - first)];
            for (int i = 0; i < line.length; i++) {
                int index = first + i;
                line[i] = buttons[index] = ui.button(labels[index], () -> {
                    select(index);
                    onChoose.accept(index);
                });
                if (perRow == 1) {
                    // pilihan berupa kalimat
                    line[i].setAutoSizeTextTypeWithDefaults(TextView.AUTO_SIZE_TEXT_TYPE_NONE);
                    line[i].setTextSize(14);
                    line[i].setMaxLines(6);
                    line[i].setPadding(ui.dp(12), ui.dp(9), ui.dp(12), ui.dp(9 + RaisedButton.LIP));
                }
            }
            LayoutParams place = new LayoutParams(-1, -2);
            if (first > 0) place.topMargin = ui.dp(8);
            addView(ui.row(line), place);
        }
    }

    // -1 = belum dipilih
    public int selected() { return selected; }
    public void select(int index) {
        selected = index;
        for (int i = 0; i < buttons.length; i++) buttons[i].setSelected(i == index);
    }
    // kunci pilihan
    public void lock(boolean locked) {
        for (Button button : buttons) button.setEnabled(!locked);
    }
    // untuk pembaca layar
    public void describe(int index, String description) { buttons[index].setContentDescription(description); }
}
