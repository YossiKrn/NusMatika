package id.nusmatika.core.template;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.IntConsumer;

// elemen satuan
public final class GameUi {
    public static final int INK = 0xFF383D3C, MUTED = 0xFF606967;
    static final int LINE = 0xFFE5E5E5;
    // huruf
    public final Typeface regular, bold;
    final Context context;

    public GameUi(Context context) {
        this.context = context;
        regular = font(700, Typeface.NORMAL);
        bold = font(850, Typeface.BOLD);
    }
    private Typeface font(int weight, int fallback) {
        try {
            return new Typeface.Builder(context.getAssets(), "fonts/Nunito.ttf")
                    .setFontVariationSettings("'wght' " + weight).build();
        } catch (RuntimeException error) {
            return Typeface.create("sans-serif", fallback);
        }
    }
    public int dp(float value) {
        return Math.round(context.getResources().getDisplayMetrics().density * value);
    }

    public TextView text(String value, float size, boolean heavy) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(INK);
        view.setIncludeFontPadding(false);
        view.setTypeface(heavy ? bold : regular);
        return view;
    }
    // judul kecil
    public TextView label(String value) { return text(value, 17, true); }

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
        button.setTextColor(INK);
        button.setPadding(dp(5), dp(6), dp(5), dp(6));
        button.setStateListAnimator(null);
        button.setOnClickListener(view -> action.run());
        return button;
    }
    GradientDrawable shape(int color, int line, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        if (line != 0) shape.setStroke(dp(2), line);
        return shape;
    }
    // bentuk tombol besar
    Drawable raised(int face, int edge) {
        LayerDrawable raised = new LayerDrawable(new Drawable[]{shape(edge, 0, 15), shape(face, 0, 15)});
        raised.setLayerInset(1, 0, 0, 0, dp(4));
        return new RippleDrawable(ColorStateList.valueOf(0x24000000), raised, null);
    }
}
