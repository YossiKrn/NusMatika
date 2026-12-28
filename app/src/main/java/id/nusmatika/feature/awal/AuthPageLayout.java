package id.nusmatika.feature.awal;

import id.nusmatika.core.ui.GameAudio;

import id.nusmatika.core.karakter.BaraTutor;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.ThemeColor;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.RadioButton;

/** Kanvas 360 × 740, tombol, dan area aman untuk halaman akun. */
abstract class AuthPageLayout extends FrameLayout {
    static final int MUTED = 0xFF777777, LINE = 0xFFE5E5E5;
    private static final float WIDTH = 360f, HEIGHT = 740f;
    private static final float BUTTON_LEFT = 16f, BUTTON_WIDTH = 328f, BUTTON_HEIGHT = 60f;

    final DakonArtwork art;
    private final BaraTutor bara;
    private final PageSurface surface;
    private final RectF baraBounds = new RectF();
    private float scale = 1f, left;
    private boolean running, reduced;

    AuthPageLayout(Activity activity, String description) {
        super(activity);
        Typeface font;
        try { font = Typeface.createFromAsset(activity.getAssets(), "fonts/Nunito.ttf"); }
        catch (RuntimeException error) { font = Typeface.create("sans-serif-rounded", Typeface.NORMAL); }
        setBackgroundColor(Color.WHITE);
        art = new DakonArtwork(activity, font);
        bara = new BaraTutor(activity);
        surface = new PageSurface(activity);
        surface.setContentDescription(description);
        surface.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        addView(surface);
        addView(new BackButton(activity));
    }

    /** Menggambar isi halaman dalam koordinat 360 × 740. */
    abstract void drawPage(Canvas canvas);

    final PageButton addButton(String label, float top, boolean primary, Drawable icon, Runnable action) {
        PageButton button = new PageButton(getContext(), label, top, primary, icon);
        GameAudio.onClick(button, action);
        addView(button);
        return button;
    }

    final void addLink(String question, String action, float top, Runnable run) {
        LinkButton link = new LinkButton(getContext(), question, action, top);
        GameAudio.onClick(link, run);
        addView(link);
    }

    interface SwitchListener { void changed(boolean on); }

    final void addSwitch(String label, float top, boolean on, SwitchListener listener) {
        SwitchRow row = new SwitchRow(getContext(), label, top);
        row.setChecked(on);
        row.setOnCheckedChangeListener((view, value) -> listener.changed(value));
        addView(row);
    }

    /** Tiga kartu warna sebaris; hanya satu yang terpilih. */
    final void addColorChoices(float top) {
        for (ThemeColor color : ThemeColor.values()) {
            ColorChoice choice = new ColorChoice(getContext(), color, top);
            choice.setChecked(color == ThemeColor.current());
            GameAudio.onClick(choice, () -> {
                ThemeColor.choose(getContext(), color);
                redraw();
            });
            addView(choice);
        }
    }

    private void redraw() {
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child instanceof ColorChoice)
                ((ColorChoice) child).setChecked(((ColorChoice) child).color == ThemeColor.current());
            child.invalidate();
        }
    }

    final void drawBara(Canvas canvas, float centerX, float centerY, float size, int mood) {
        float half = size * .5f;
        baraBounds.set(centerX - half, centerY - half, centerX + half, centerY + half);
        bara.draw(canvas, baraBounds, SystemClock.uptimeMillis(), reduced, mood);
    }

    final void showMessage(String message) {
        surface.setContentDescription(message);
        surface.announceForAccessibility(message);
        surface.invalidate();
    }

    final void setRunning(boolean value) {
        running = value;
        try {
            reduced = Settings.Global.getFloat(getContext().getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
        } catch (RuntimeException error) { reduced = false; }
        redraw();
    }

    final void install(Activity activity) {
        FrameLayout safe = new FrameLayout(activity);
        safe.setBackgroundColor(Color.WHITE);
        safe.addView(this, new LayoutParams(-1, -1));
        if (Build.VERSION.SDK_INT >= 30) activity.getWindow().setDecorFitsSystemWindows(false);
        activity.getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        safe.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        activity.setContentView(safe);
        safe.requestApplyInsets();
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec), height = MeasureSpec.getSize(heightSpec);
        setMeasuredDimension(width, height);
        scale = Math.min(width / WIDTH, height / HEIGHT);
        left = (width - WIDTH * scale) * .5f;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            int w = width, h = height;
            if (child instanceof PageButton || child instanceof SwitchRow) {
                w = Math.round(BUTTON_WIDTH * scale);
                h = Math.round(BUTTON_HEIGHT * scale);
            } else if (child instanceof ColorChoice) {
                w = Math.round(ColorChoice.WIDTH * scale);
                h = Math.round(BUTTON_HEIGHT * scale);
            } else if (child instanceof LinkButton) {
                w = Math.round(BUTTON_WIDTH * scale);
                h = (int) Math.ceil(48 * getResources().getDisplayMetrics().density);
            } else if (child instanceof BackButton) {
                w = h = (int) Math.ceil(48 * getResources().getDisplayMetrics().density);
            }
            child.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
        }
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            int x = 0, y = 0;
            if (child instanceof PageButton) {
                x = Math.round(left + BUTTON_LEFT * scale);
                y = Math.round(((PageButton) child).top * scale);
            } else if (child instanceof SwitchRow) {
                x = Math.round(left + BUTTON_LEFT * scale);
                y = Math.round(((SwitchRow) child).top * scale);
            } else if (child instanceof ColorChoice) {
                ColorChoice choice = (ColorChoice) child;
                x = Math.round(left + (BUTTON_LEFT + choice.color.ordinal() * 112) * scale);
                y = Math.round(choice.top * scale);
            } else if (child instanceof LinkButton) {
                x = Math.round(left + BUTTON_LEFT * scale);
                y = Math.round(((LinkButton) child).top * scale);
            } else if (child instanceof BackButton) {
                x = Math.round(left + 28 * scale - child.getMeasuredWidth() * .5f);
                y = Math.round(36 * scale - child.getMeasuredHeight() * .5f);
                x = Math.max(0, x);
                y = Math.max(0, y);
            }
            child.layout(x, y, x + child.getMeasuredWidth(), y + child.getMeasuredHeight());
        }
    }

    private final class PageSurface extends View {
        PageSurface(Context context) { super(context); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.save();
            canvas.translate(left, 0);
            canvas.scale(scale, scale);
            drawPage(canvas);
            canvas.restore();
            if (running && !reduced) postInvalidateOnAnimation();
        }
    }

    /** Teks asli dipakai pembaca layar; tampilannya digambar seperti tombol MULAI. */
    final class PageButton extends Button {
        final float top;
        private final boolean primary;
        private final Drawable icon;

        PageButton(Context context, String label, float top, boolean primary, Drawable icon) {
            super(context);
            this.top = top;
            this.primary = primary;
            this.icon = icon;
            setText(label);
            setBackgroundColor(Color.TRANSPARENT);
            setStateListAnimator(null);
            setElevation(0);
            setMinWidth(0);
            setMinHeight(0);
        }
        @Override protected void drawableStateChanged() {
            super.drawableStateChanged();
            invalidate();
        }
        @Override protected void onDraw(Canvas canvas) {
            float pressed = isPressed() ? 4 : 0;
            canvas.save();
            canvas.scale(scale, scale);
            if (primary) {
                art.round(canvas, 0, 6, 328, 54, 15, ThemeColor.current().edge);
                art.round(canvas, 0, pressed, 328, 54, 15, ThemeColor.current().face);
            } else {
                art.round(canvas, 0, 6, 328, 54, 15, LINE);
                art.round(canvas, 0, pressed, 328, 54, 15, LINE);
                art.round(canvas, 2, 2 + pressed, 324, 50, 13, Color.WHITE);
            }
            float center = icon == null ? 164 : 179;
            String label = getText().toString();
            art.text(canvas, label, center, 34 + pressed, 17, 850, DakonArtwork.INK, true);
            if (icon != null) {
                // art.paint masih memakai ukuran teks label di atas.
                int x = Math.round(center - art.paint.measureText(label) * .5f - 34);
                icon.setBounds(x, Math.round(16 + pressed), x + 22, Math.round(38 + pressed));
                icon.draw(canvas);
            }
            if (isFocused()) {
                art.stroke(DakonArtwork.BLUE, 2.5f);
                canvas.drawRoundRect(2, 2, 326, 58, 15, 15, art.paint);
            }
            canvas.restore();
        }
    }

    /** Pertanyaan abu-abu diikuti aksi berwarna tema dalam satu baris yang bisa disentuh. */
    private final class LinkButton extends Button {
        final float top;
        private final String question, action;

        LinkButton(Context context, String question, String action, float top) {
            super(context);
            this.question = question;
            this.action = action;
            this.top = top;
            setText(question + " " + action);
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
            float middle = getHeight() / scale * .5f;
            canvas.save();
            canvas.scale(scale, scale);
            // Teks di luar layar hanya untuk mengukur lebar dengan font yang sama.
            art.text(canvas, question, -1000, middle, 16, 650, MUTED, false);
            float first = art.paint.measureText(question);
            art.text(canvas, action, -1000, middle, 16, 850, MUTED, false);
            float start = 164 - (first + 6 + art.paint.measureText(action)) * .5f;
            art.text(canvas, question, start, middle + 6, 16, 650, MUTED, false);
            art.text(canvas, action, start + first + 6, middle + 6, 16, 850,
                    isPressed() ? DakonArtwork.INK : ThemeColor.current().ink, false);
            if (isFocused()) {
                art.stroke(DakonArtwork.BLUE, 2.5f);
                canvas.drawRoundRect(2, 2, 326, middle * 2 - 2, 15, 15, art.paint);
            }
            canvas.restore();
        }
    }

    /** Baris sakelar; CheckBox memberi status aktif kepada pembaca layar. */
    private final class SwitchRow extends CheckBox {
        final float top;

        SwitchRow(Context context, String label, float top) {
            super(context);
            this.top = top;
            setText(label);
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
            canvas.save();
            canvas.scale(scale, scale);
            art.round(canvas, 0, 6, 328, 54, 15, LINE);
            art.round(canvas, 0, 0, 328, 54, 15, LINE);
            art.round(canvas, 2, 2, 324, 50, 13, Color.WHITE);
            art.text(canvas, getText().toString(), 18, 33, 16, 750, DakonArtwork.INK, false);
            boolean on = isChecked();
            art.round(canvas, 262, 14, 50, 28, 14, on ? ThemeColor.current().edge : 0xFFCFCFCF);
            art.round(canvas, 262, 12, 50, 28, 14, on ? ThemeColor.current().face : LINE);
            art.circle(canvas, on ? 298 : 276, 26, 10, Color.WHITE);
            if (isFocused()) {
                art.stroke(DakonArtwork.BLUE, 2.5f);
                canvas.drawRoundRect(2, 2, 326, 58, 15, 15, art.paint);
            }
            canvas.restore();
        }
    }

    private final class ColorChoice extends RadioButton {
        static final float WIDTH = 104;
        final ThemeColor color;
        final float top;

        ColorChoice(Context context, ThemeColor color, float top) {
            super(context);
            this.color = color;
            this.top = top;
            setText(color.label);
            setContentDescription("Warna " + color.label);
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
            boolean on = isChecked();
            float pressed = isPressed() ? 4 : 0, line = on ? 3 : 2;
            canvas.save();
            canvas.scale(scale, scale);
            art.round(canvas, 0, 6, WIDTH, 54, 15, on ? color.edge : LINE);
            art.round(canvas, 0, pressed, WIDTH, 54, 15, on ? color.face : LINE);
            art.round(canvas, line, line + pressed, WIDTH - 2 * line, 54 - 2 * line, 15 - line, Color.WHITE);
            art.circle(canvas, 24, 28.5f + pressed, 11, color.edge);
            art.circle(canvas, 24, 26 + pressed, 11, color.face);
            if (on) {
                art.stroke(Color.WHITE, 3);
                canvas.drawLine(19, 26 + pressed, 23, 30 + pressed, art.paint);
                canvas.drawLine(23, 30 + pressed, 30, 22 + pressed, art.paint);
            }
            art.text(canvas, color.label, 43, 32 + pressed, 16, 750, DakonArtwork.INK, false);
            if (isFocused()) {
                art.stroke(DakonArtwork.BLUE, 2.5f);
                canvas.drawRoundRect(2, 2, WIDTH - 2, 58, 15, 15, art.paint);
            }
            canvas.restore();
        }
    }

    private final class BackButton extends Button {
        BackButton(Context context) {
            super(context);
            setContentDescription("Kembali");
            setBackgroundColor(Color.TRANSPARENT);
            setStateListAnimator(null);
            setMinWidth(0);
            setMinHeight(0);
            GameAudio.onClick(this, () -> ((Activity) getContext()).finish());
        }
        @Override protected void drawableStateChanged() {
            super.drawableStateChanged();
            invalidate();
        }
        @Override protected void onDraw(Canvas canvas) {
            canvas.save();
            canvas.translate(getWidth() * .5f, getHeight() * .5f);
            canvas.scale(scale, scale);
            art.stroke(isPressed() || isFocused() ? DakonArtwork.INK : 0xFF9A9A9A, 3);
            canvas.drawLine(-9, 0, 9, 0, art.paint);
            canvas.drawLine(-9, 0, -1, -8, art.paint);
            canvas.drawLine(-9, 0, -1, 8, art.paint);
            canvas.restore();
        }
    }
}
