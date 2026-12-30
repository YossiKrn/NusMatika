package id.nusmatika.core.template;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.GameAudio;
import id.nusmatika.core.ui.GameStyle;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.IntConsumer;

// elemen satuan
public final class GameUi {
    // huruf
    public final Typeface regular, bold;
    final Context context;

    public GameUi(Context context) {
        this.context = context;
        regular = GameStyle.font(context, GameStyle.REGULAR);
        bold = GameStyle.font(context, GameStyle.BOLD);
    }
    public int dp(float value) {
        return Math.round(context.getResources().getDisplayMetrics().density * value);
    }

    public TextView text(String value, float size, boolean heavy) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(AppTheme.text());
        view.setIncludeFontPadding(false);
        view.setTypeface(heavy ? bold : regular);
        return view;
    }
    // judul kecil
    public TextView label(String value) { return text(value, GameStyle.LABEL, true); }

    // tombol putih
    public Button button(String title, Runnable action) {
        Button button = setUp(new RaisedButton(context), title, action);
        button.setMinHeight(dp(50));
        button.setMinimumHeight(dp(50));
        button.setPadding(dp(5), dp(6), dp(5), dp(6 + RaisedButton.LIP));
        // tetap satu baris
        button.setMaxLines(1);
        button.setAutoSizeTextTypeUniformWithConfiguration(8, 14, 1, TypedValue.COMPLEX_UNIT_SP);
        return button;
    }
    // tombol sejajar
    public LinearLayout row(View... items) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        for (View item : items) {
            LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(0, -2, 1);
            if (row.getChildCount() > 0) place.leftMargin = dp(8);
            row.addView(item, place);
        }
        return row;
    }
    // tombol pilihan
    public Choices choices(int perRow, IntConsumer onChoose, String... labels) {
        return new Choices(this, perRow, onChoose, labels);
    }
    // kotak angka
    public AnswerField number(String label, String hint, String unit) {
        return new AnswerField(this, label, hint, unit, true);
    }
    // kotak alasan
    public AnswerField reason(String label, String hint) {
        return new AnswerField(this, label, hint, "", false);
    }

    // isian tanpa kotak, untuk halaman yang digambar di kanvas
    public EditText input(boolean numeric) {
        EditText input = new EditText(context);
        input.setTextSize(numeric ? GameStyle.NUMBER : GameStyle.WRITING);
        input.setTypeface(numeric ? bold : regular);
        input.setTextColor(AppTheme.text());
        input.setHintTextColor(AppTheme.hint());
        input.setBackgroundColor(Color.TRANSPARENT);
        input.setInputType(numeric ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setGravity((numeric ? Gravity.CENTER_VERTICAL : Gravity.TOP) | Gravity.START);
        if (numeric) input.setSingleLine(true);
        return input;
    }

    Button plainButton(String title, Runnable action) { return setUp(new Button(context), title, action); }
    private Button setUp(Button button, String title, Runnable action) {
        button.setText(title);
        button.setAllCaps(false);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(dp(44));
        button.setMinimumHeight(dp(44));
        button.setTextSize(14);
        button.setTypeface(bold);
        button.setIncludeFontPadding(false);
        button.setGravity(Gravity.CENTER);
        button.setTextColor(AppTheme.text());
        button.setPadding(dp(5), dp(6), dp(5), dp(6));
        button.setStateListAnimator(null);
        GameAudio.onClick(button, action);
        return button;
    }
    GradientDrawable shape(int color, int line, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        if (line != 0) shape.setStroke(dp(2), line);
        return shape;
    }
}
