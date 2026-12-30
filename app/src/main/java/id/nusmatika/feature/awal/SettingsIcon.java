package id.nusmatika.feature.awal;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.ThemeColor;

final class SettingsIcon extends Drawable {
    enum Kind {
        MUSIC(0xFF8954E9), TAP(0xFF159FEC), STAR(0xFFFF9D12), SPEAKER(0xFF10AE91),
        HELP(0xFF159FEC), INFO(0xFF8954E9), RESET(0xFFE16D46),
        SUN(0xFFFFAA19), MOON(0xFF9065E9), BACK(0), NEXT(0), COLOR(0), CHECK(0);

        final int color;
        Kind(int color) { this.color = color; }
    }

    private final Kind kind;
    private final int size;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final ThemeColor accent;
    private final boolean selected;

    SettingsIcon(Kind kind, int size) {
        this(kind, size, ThemeColor.current(), false);
    }

    SettingsIcon(Kind kind, int size, ThemeColor accent, boolean selected) {
        this.kind = kind;
        this.size = size;
        this.accent = accent;
        this.selected = selected;
        setBounds(0, 0, size, size);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override public int getIntrinsicWidth() { return size; }
    @Override public int getIntrinsicHeight() { return size; }

    @Override public void draw(Canvas c) {
        int save = c.save();
        c.translate(getBounds().exactCenterX(), getBounds().exactCenterY());
        c.scale(getBounds().width() / 32f, getBounds().height() / 32f);
        path.rewind();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(kind.color);
        switch (kind) {
            case BACK:
            case NEXT:
                if (kind == Kind.NEXT) c.scale(-1, 1);
                path.moveTo(4, -9);
                path.lineTo(-5, 0);
                path.lineTo(4, 9);
                c.drawPath(path, stroke(kind == Kind.BACK ? AppTheme.text() : AppTheme.icon(), 3.5f));
                break;
            case COLOR:
                c.drawCircle(0, 2, 13, fill(accent.edge));
                c.drawCircle(0, 0, 13, fill(accent.face));
                if (selected) check(c);
                break;
            case CHECK:
                c.drawCircle(0, 0, 15, fill(accent.face));
                check(c);
                break;
            case SUN:
                c.drawCircle(0, 0, 8, paint);
                for (int i = 0; i < 8; i++) {
                    c.drawLine(0, -12, 0, -14, stroke(kind.color, 3));
                    c.rotate(45);
                }
                break;
            case MOON:
                path.moveTo(-2, -13);
                path.cubicTo(-19, -10, -15, 13, 0, 13);
                path.quadTo(10, 13, 13, 3);
                path.cubicTo(2, 8, -6, -3, -2, -13);
                c.drawPath(path, paint);
                c.drawCircle(7, -7, 2.6f, paint);
                break;
            default:
                c.drawRoundRect(-16, -16, 16, 16, 10, 10, paint);
                symbol(c);
        }
        c.restoreToCount(save);
    }

    private void symbol(Canvas c) {
        stroke(Color.WHITE, 2.6f);
        switch (kind) {
            case MUSIC:
                path.moveTo(-4, 5);
                path.lineTo(-4, -6);
                path.lineTo(7, -8);
                path.lineTo(7, 3);
                c.drawPath(path, paint);
                c.drawOval(-10, 2, -3, 9, fill(Color.WHITE));
                c.drawOval(1, 0, 8, 7, paint);
                break;
            case TAP:
                c.drawArc(-9, -10, 3, 2, 150, 240, false, paint);
                path.moveTo(-5, 6);
                path.lineTo(-5, -4);
                path.quadTo(-3, -8, -1, -4);
                path.lineTo(-1, 0);
                path.quadTo(10, -1, 8, 5);
                path.lineTo(6, 11);
                path.lineTo(-3, 11);
                path.lineTo(-10, 4);
                path.quadTo(-11, 0, -5, 6);
                c.drawPath(path, fill(Color.WHITE));
                break;
            case STAR:
                for (int i = 0; i < 10; i++) {
                    double angle = i * Math.PI / 5;
                    float radius = i % 2 == 0 ? 10 : 5.5f;
                    if (i == 0) path.moveTo(0, -radius);
                    else path.lineTo((float) Math.sin(angle) * radius, -(float) Math.cos(angle) * radius);
                }
                path.close();
                c.drawPath(path, stroke(Color.WHITE, 1.7f));
                c.drawPath(path, fill(Color.WHITE));
                break;
            case SPEAKER:
                c.drawArc(-8, -8, 9, 8, -52, 104, false, paint);
                c.drawArc(-4, -4, 5, 4, -48, 96, false, paint);
                path.moveTo(-10, -4);
                path.lineTo(-6, -4);
                path.lineTo(0, -9);
                path.lineTo(0, 9);
                path.lineTo(-6, 4);
                path.lineTo(-10, 4);
                path.close();
                c.drawPath(path, fill(Color.WHITE));
                break;
            case HELP:
                path.moveTo(-5, -5);
                path.cubicTo(-4, -11, 5, -10, 5, -5);
                path.cubicTo(5, 0, 0, -1, 0, 3);
                c.drawPath(path, paint);
                c.drawCircle(0, 8, 1.9f, fill(Color.WHITE));
                break;
            case INFO:
                c.drawLine(0, -2, 0, 8, stroke(Color.WHITE, 3.4f));
                c.drawCircle(0, -8, 2.1f, fill(Color.WHITE));
                break;
            case RESET:
                c.drawArc(-8, -8, 8, 8, -148, 292, false, paint);
                c.drawLine(-8, -9, -8, -3, paint);
                c.drawLine(-8, -3, -2, -3, paint);
                break;
        }
    }

    private void check(Canvas c) {
        path.moveTo(-6, 0);
        path.lineTo(-2, 4);
        path.lineTo(6, -5);
        c.drawPath(path, stroke(Color.WHITE, 3.4f));
    }

    private Paint fill(int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        return paint;
    }

    private Paint stroke(int color, float width) {
        fill(color).setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        return paint;
    }

    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
    @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
