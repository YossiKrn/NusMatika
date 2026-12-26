package id.nusmatika.core.template;

import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.Consumer;

// kotak isian
public final class AnswerField extends LinearLayout {
    final EditText input;
    final boolean numeric;
    private final GameUi ui;
    private final LinearLayout line;
    private Consumer<String> listener = value -> { };

    AnswerField(GameUi ui, String label, String hint, String unit, boolean numeric) {
        super(ui.context);
        this.ui = ui;
        this.numeric = numeric;
        setOrientation(VERTICAL);
        input = new EditText(ui.context);
        input.setId(View.generateViewId());
        TextView title = ui.label(label);
        title.setLabelFor(input.getId());
        addView(title, new LayoutParams(-1, -2));

        boolean withUnit = !unit.isEmpty();
        input.setTextSize(numeric ? 19 : 16);
        input.setTypeface(numeric ? ui.bold : ui.regular);
        input.setTextColor(GameUi.INK);
        input.setHintTextColor(0xFF6F6F6F);
        input.setBackground(ui.shape(0xFFF7F7F7, GameUi.LINE, 15));
        int vertical = ui.dp(numeric ? 8 : 13);
        input.setPadding(ui.dp(16), vertical, ui.dp(withUnit ? 24 + 16 * unit.length() : 16), vertical);
        input.setMinHeight(ui.dp(numeric ? 54 : 76));
        limit(numeric ? 3 : 600);
        input.setInputType(numeric ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        if (numeric) {
            input.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            input.setSingleLine(true);
            input.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        } else {
            input.setGravity(Gravity.TOP | Gravity.START);
            input.setMaxLines(6);
        }
        input.setHint(hint);
        input.setContentDescription(label);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                listener.accept(text.toString());
            }
            @Override public void afterTextChanged(Editable text) { }
        });

        FrameLayout box = new FrameLayout(ui.context);
        box.addView(input, new FrameLayout.LayoutParams(-1, -2));
        if (withUnit) {
            // satuan, misalnya cm
            TextView mark = ui.text(unit, 22, true);
            mark.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams corner = new FrameLayout.LayoutParams(-2, -2,
                    Gravity.END | Gravity.CENTER_VERTICAL);
            corner.setMarginEnd(ui.dp(18));
            box.addView(mark, corner);
        }
        line = ui.row(box);
        LayoutParams place = new LayoutParams(-1, -2);
        place.topMargin = ui.dp(8);
        addView(line, place);
    }
    public String value() { return input.getText().toString(); }
    // isi kotak
    public AnswerField fill(String value) {
        Consumer<String> kept = listener;
        listener = ignored -> { };
        input.setText(value);
        listener = kept;
        return this;
    }
    // saat anak mengetik
    public AnswerField onChange(Consumer<String> action) {
        listener = action;
        return this;
    }
    // panjang isian
    public AnswerField limit(int length) {
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(length)});
        return this;
    }
    // untuk pembaca layar
    public AnswerField describe(String description) {
        input.setContentDescription(description);
        return this;
    }
    // kunci kotak
    public AnswerField lock(boolean locked) {
        input.setEnabled(!locked);
        return this;
    }
    // tombol di samping kotak
    public AnswerField beside(View item) {
        LayoutParams place = new LayoutParams(ui.dp(104), -1);
        place.leftMargin = ui.dp(8);
        line.addView(item, place);
        return this;
    }
}
