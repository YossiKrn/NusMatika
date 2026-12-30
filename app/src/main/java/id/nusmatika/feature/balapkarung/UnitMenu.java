package id.nusmatika.feature.balapkarung;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.GameAudio;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.ThemeColor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.RadioButton;

/** Kartu pilihan satuan di atas tombolnya; satuan terpilih diberi centang warna tema. */
final class UnitMenu extends ViewGroup {
    interface Listener { void selected(String unit); }

    private final int LINE = AppTheme.line();
    private static final float WIDTH = 150, ROW = 48, EDGE = 2, LIP = 4, GAP = 8;
    /** Jarak tepi kanan tombol ke tepi kanan kotak jawaban. */
    private static final float BOX_INSET = 5;
    private final DakonArtwork art;
    private final float scale;

    private UnitMenu(Context context, DakonArtwork art, float scale) {
        super(context);
        this.art = art;
        this.scale = scale;
        setWillNotDraw(false);
    }

    static void show(UnitButton anchor, DakonArtwork art, String[] units, String chosen, Listener listener) {
        float scale = anchor.getWidth() / UnitButton.WIDTH;
        UnitMenu card = new UnitMenu(anchor.getContext(), art, scale);
        int width = Math.round(WIDTH * scale);
        int height = Math.round((units.length * ROW + 2 * EDGE + LIP) * scale);
        PopupWindow popup = new PopupWindow(card, width, height, true);
        for (String unit : units) {
            Row row = card.new Row(anchor.getContext(), unit);
            row.setChecked(unit.equals(chosen));
            GameAudio.onClick(row, () -> {
                popup.dismiss();
                listener.selected(unit);
            });
            card.addView(row);
        }
        popup.showAsDropDown(anchor, anchor.getWidth() + Math.round(BOX_INSET * scale) - width,
                -anchor.getHeight() - height - Math.round(GAP * scale));
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthSpec), MeasureSpec.getSize(heightSpec));
        for (int i = 0; i < getChildCount(); i++)
            getChildAt(i).measure(MeasureSpec.makeMeasureSpec(getMeasuredWidth(), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.round(ROW * scale), MeasureSpec.EXACTLY));
    }
    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        for (int i = 0; i < getChildCount(); i++) {
            View row = getChildAt(i);
            int top = Math.round((EDGE + i * ROW) * scale);
            row.layout(0, top, r - l, top + row.getMeasuredHeight());
        }
    }
    @Override protected void onDraw(Canvas canvas) {
        float face = getChildCount() * ROW + 2 * EDGE;
        canvas.save();
        canvas.scale(scale, scale);
        art.round(canvas, 0, LIP, WIDTH, face, 15, LINE);
        art.round(canvas, 0, 0, WIDTH, face, 15, LINE);
        art.round(canvas, EDGE, EDGE, WIDTH - 2 * EDGE, face - 2 * EDGE, 13, AppTheme.surface());
        canvas.restore();
    }

    private final class Row extends RadioButton {
        Row(Context context, String unit) {
            super(context);
            setText(unit);
            setButtonDrawable(null);
            setBackgroundColor(Color.TRANSPARENT);
            setStateListAnimator(null);
            setMinWidth(0);
            setMinHeight(0);
        }
        @Override protected void drawableStateChanged() {
            super.drawableStateChanged();
            invalidate();
        }
        @Override protected void onDraw(Canvas canvas) {
            ThemeColor theme = ThemeColor.current();
            canvas.save();
            canvas.scale(scale, scale);
            if (isChecked() || isPressed())
                art.round(canvas, 6, 4, WIDTH - 12, ROW - 8, 10, isPressed() ? AppTheme.field() : theme.panel());
            art.text(canvas, getText().toString(), 18, 30, 17, 800,
                    isChecked() ? theme.link() : AppTheme.text(), false);
            if (isChecked()) {
                art.stroke(theme.link(), 3);
                canvas.drawLine(118, 24.5f, 122.5f, 29, art.paint);
                canvas.drawLine(122.5f, 29, 131, 19.5f, art.paint);
            }
            if (isFocused()) {
                art.stroke(DakonArtwork.BLUE, 2);
                canvas.drawRoundRect(6, 4, WIDTH - 6, ROW - 4, 10, 10, art.paint);
            }
            canvas.restore();
        }
    }
}
