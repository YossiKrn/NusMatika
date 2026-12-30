package id.nusmatika.feature.engklek;

import id.nusmatika.core.ui.AppTheme;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import id.nusmatika.core.karakter.RaniArtwork;

/** Papan engklek: bidang berskala, ketukan pilihan, serta tokoh yang melompat antarkotak. */
public final class EngklekBoardView extends View {
    public interface Host { void onCellSelected(int cell); }
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF[] bounds = new RectF[EngklekNet.COLUMNS * EngklekNet.ROWS];
    private final Host host;
    private final Typeface font;
    private long selected, fixed;
    private boolean cuboid, editable;
    private final RaniArtwork rani = new RaniArtwork();
    private int currentCell = -1;
    private int suggestion = -1;
    private float fromX, fromY, toX, toY;
    private float jump, touchX, touchY;
    private ValueAnimator animation;

    public EngklekBoardView(Context context) { this(context, cell -> { }); }

    public EngklekBoardView(Context context, Host host) {
        super(context);
        this.host = host;
        font = EngklekUi.font(context);
        for (int cell = 0; cell < bounds.length; cell++) bounds[cell] = new RectF();
        setClickable(true);
        setFocusable(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }

    public void configure(boolean box, long mask, long locked, boolean canEdit) {
        boolean geometryChanged = cuboid != box;
        cuboid = box;
        selected = mask;
        fixed = locked;
        editable = canEdit;
        // Saat pilihan dibatalkan, bebaskan kotaknya agar tanda petunjuk terlihat lagi.
        if (currentCell >= 0 && !canLand(currentCell)) clearHop();
        setContentDescription("Papan engklek, " + Long.bitCount(mask) + " dari 6 sisi dipilih. "
                + (box ? "Ukuran bidang dalam satuan. " : "Setiap kotak adalah persegi satu satuan. ")
                + (canEdit ? "Ketuk kotak, atau buka Daftar kotak." : "Amati polanya."));
        if (geometryChanged) requestLayout();
        invalidate();
    }

    void suggest(int cell) {
        suggestion = cell;
        invalidate();
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        float unit = (width - EngklekUi.dp(getContext(), 44)) / (cuboid ? 12f : 5f);
        int height = Math.round(unit * (cuboid ? 9f : 6f)) + EngklekUi.dp(getContext(), 48);
        setMeasuredDimension(width, height);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float left = EngklekUi.dp(getContext(), 30), top = EngklekUi.dp(getContext(), 28);
        float unit = (getWidth() - EngklekUi.dp(getContext(), 44)) / (cuboid ? 12f : 5f);
        float y = top;
        int colorIndex = 0;
        for (int row = 0; row < EngklekNet.ROWS; row++) {
            float x = left;
            int first = EngklekNet.index(0, row);
            float height = unit * EngklekNet.height(cuboid, first);
            text(canvas, String.valueOf((char) ('A' + row)), left / 2f, y + height / 2f, 12, AppTheme.pick(EngklekUi.MUTED, AppTheme.muted()));
            for (int column = 0; column < EngklekNet.COLUMNS; column++) {
                int cell = EngklekNet.index(column, row);
                float width = unit * EngklekNet.width(cuboid, cell);
                bounds[cell].set(x, y, x + width, y + height);
                if (row == 0) text(canvas, String.valueOf(column + 1), x + width / 2, top / 2, 12, AppTheme.pick(EngklekUi.MUTED, AppTheme.muted()));
                boolean chosen = EngklekNet.contains(selected, cell);
                boolean locked = EngklekNet.contains(fixed, cell) && editable;
                boolean highlight = editable && !chosen && suggestion == cell;
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(highlight ? 0xFFE2F8E8 : locked ? 0xFFCCE6FF : chosen
                        ? EngklekUi.FACE_COLORS[colorIndex++ % 6] : AppTheme.pick(0xFFF5F7FA, AppTheme.surface()));
                canvas.drawRect(bounds[cell], paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(EngklekUi.dp(getContext(), locked ? 2 : 1));
                paint.setColor(locked ? EngklekUi.BLUE : AppTheme.pick(0xFFB7C6D7, 0xFF567189));
                canvas.drawRect(bounds[cell], paint);
                if (highlight) {
                    float d = EngklekUi.dp(getContext(), 2);
                    paint.setStrokeWidth(d);
                    paint.setColor(0xFF008578);
                    canvas.drawRoundRect(x + d, y + d, x + width - d, y + height - d, d, d, paint);
                }
                String label = cuboid ? EngklekNet.width(true, cell) + "×" + EngklekNet.height(true, cell)
                        : chosen ? "✓" : highlight ? "+" : "";
                // Di petak balok, ukuran tetap terbaca di samping Rani setelah mendarat.
                float labelX = x + width / 2;
                if (cuboid && currentCell == cell) labelX -= unit * .4f;
                text(canvas, label, labelX, y + height / 2, highlight && !cuboid ? 22 : 12,
                        highlight ? 0xFF006E64 : chosen || locked ? EngklekUi.INK : AppTheme.pick(EngklekUi.INK, AppTheme.text()));
                x += width;
            }
            y += height;
        }
        if (editable && currentCell >= 0) {
            float height = Math.min(unit * .86f, EngklekUi.dp(getContext(), 45));
            float size = height / RaniArtwork.HEIGHT;
            float x = fromX + (toX - fromX) * jump + (cuboid ? unit * .53f : 0);
            float ground = fromY + (toY - fromY) * jump + height / 2;
            float air = (float) Math.sin(jump * Math.PI);
            float shadow = (30 - 12 * air) * size;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0x30356D7D);
            canvas.drawOval(x - shadow, ground - size * 5, x + shadow, ground + size * 5, paint);
            canvas.save();
            canvas.translate(x, ground - air * unit * .55f);
            canvas.scale(size, size);
            rani.draw(canvas, 0, air);
            canvas.restore();
        }
    }

    private void text(Canvas canvas, String text, float x, float y, int size, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        paint.setTypeface(font);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(EngklekUi.dp(getContext(), size));
        canvas.drawText(text, x, y - (paint.ascent() + paint.descent()) / 2, paint);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (!editable) return super.onTouchEvent(event);
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            touchX = event.getX();
            touchY = event.getY();
            return true;
        }
        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            float slop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
            if (Math.hypot(event.getX() - touchX, event.getY() - touchY) > slop) return true;
            for (int cell = 0; cell < bounds.length; cell++) {
                if (!bounds[cell].contains(event.getX(), event.getY())) continue;
                performClick();
                host.onCellSelected(cell);

                break;
            }
            return true;
        }
        return true;
    }

    @Override public boolean performClick() { super.performClick(); return true; }

    private boolean canLand(int cell) {
        return editable && EngklekNet.contains(selected & ~fixed, cell);
    }

    public void hopTo(int cell) {
        if (!canLand(cell)) return;
        stopHop();
        RectF destination = bounds[cell];
        fromX = currentCell < 0 ? destination.centerX() : toX;
        fromY = currentCell < 0 ? destination.centerY() : toY;
        toX = destination.centerX();
        toY = destination.centerY();
        currentCell = cell;
        if (animation != null) animation.cancel();
        animation = ValueAnimator.ofFloat(0, 1);
        animation.setDuration(440);
        animation.addUpdateListener(value -> { jump = (float) value.getAnimatedValue(); invalidate(); });
        animation.start();
    }
    public void clearHop() { stopHop(); currentCell = -1; }
    public void stopHop() { if (animation != null) animation.cancel(); }
    @Override protected void onDetachedFromWindow() {
        stopHop();
        super.onDetachedFromWindow();
    }
}
