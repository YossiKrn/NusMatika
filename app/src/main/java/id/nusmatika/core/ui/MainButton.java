package id.nusmatika.core.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;

// tombol utama semua permainan
public final class MainButton extends Button {
    // ukuran dasar
    public static final int HEIGHT = 55, LIP = GameStyle.LIP, TEXT = 17, WEIGHT = GameStyle.BOLD;
    private static final int RADIUS = 15;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float unit;
    private boolean ready = true;

    public MainButton(Context context, String title, Runnable action) {
        super(context);
        setText(title);
        setAllCaps(false);
        setTypeface(GameStyle.font(context, WEIGHT));
        setIncludeFontPadding(false);
        setGravity(Gravity.CENTER);
        setMinWidth(0);
        setMinimumWidth(0);
        setStateListAnimator(null);
        setBackgroundColor(Color.TRANSPARENT);
        setTextColor(ink(1));
        resize(getResources().getDisplayMetrics().density);
        setTextSize(TEXT);
        GameAudio.onClick(this, action);
    }
    // ikut skala halaman
    public void scale(float unit) {
        if (this.unit == unit) return;
        resize(unit);
        setTextSize(TypedValue.COMPLEX_UNIT_PX, TEXT * unit);
    }
    private void resize(float unit) {
        this.unit = unit;
        setMinHeight(Math.round(HEIGHT * unit));
        setMinimumHeight(Math.round(HEIGHT * unit));
        int side = Math.round(5 * unit);
        setPadding(side, side, side, Math.round((5 + LIP) * unit));
    }
    // abu-abu bila belum siap
    public void ready(boolean ready) {
        this.ready = ready;
        setEnabled(ready);
        setTextColor(ink(ready ? 1 : 0));
        invalidate();
    }

    @Override protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }
    @Override protected void onDraw(Canvas canvas) {
        float down = isPressed() ? LIP - 1 : 0;
        canvas.save();
        canvas.scale(unit, unit);
        float width = getWidth() / unit, height = getHeight() / unit;
        draw(canvas, paint, 0, 0, width, height, ready ? 1 : 0, down);
        if (isFocused()) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(DakonArtwork.BLUE);
            canvas.drawRoundRect(1, 1, width - 1, height - 1, RADIUS, RADIUS, paint);
        }
        canvas.restore();
        canvas.save();
        canvas.translate(0, down * unit);
        super.onDraw(canvas);
        canvas.restore();
    }

    // untuk halaman yang digambar di kanvas; ready 0 sampai 1
    public static void draw(Canvas canvas, Paint paint, float x, float y, float width, float height,
                            float ready, float down) {
        ThemeColor theme = ThemeColor.current();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(mix(AppTheme.pick(0xFFCFCFCF, 0xFF294155), theme.edge, ready));
        canvas.drawRoundRect(x, y + LIP, x + width, y + height, RADIUS, RADIUS, paint);
        paint.setColor(mix(AppTheme.line(), theme.face, ready));
        canvas.drawRoundRect(x, y + down, x + width, y + height - LIP + down, RADIUS, RADIUS, paint);
    }
    public static int ink(float ready) { return mix(AppTheme.hint(), GameStyle.INK, ready); }

    private static int mix(int from, int to, float amount) {
        float part = Math.max(0, Math.min(1, amount));
        return Color.rgb(part(Color.red(from), Color.red(to), part),
                part(Color.green(from), Color.green(to), part),
                part(Color.blue(from), Color.blue(to), part));
    }
    private static int part(int from, int to, float amount) { return Math.round(from + (to - from) * amount); }
}
