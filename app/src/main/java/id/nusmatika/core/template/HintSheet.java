package id.nusmatika.core.template;

import id.nusmatika.core.karakter.LessonCharacter;
import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.karakter.BaraClip;
import id.nusmatika.core.ui.ThemeColor;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Petunjuk muncul dari bawah, jadi papan dan soalnya tetap terlihat. */
public final class HintSheet {
    private final Activity activity;
    private final GameUi ui;
    private final boolean dimBackground;
    private final LessonCharacter.Artwork character;
    private BaraClip bara;
    private Dialog dialog;
    private View sheet;
    private boolean closing;

    public HintSheet(Activity activity, LessonCharacter.Artwork character) {
        this(activity, false, character);
    }

    public HintSheet(Activity activity, boolean dimBackground) {
        this(activity, dimBackground, null);
    }

    private HintSheet(Activity activity, boolean dimBackground, LessonCharacter.Artwork character) {
        this.character = character;
        this.dimBackground = dimBackground;
        this.activity = activity;
        ui = new GameUi(activity);
    }

    /** Satu langkah per baris, misalnya "1. Lihat papan.". */
    public void show(String steps, Runnable onClosed) {
        show("Petunjuk", steps, onClosed);
    }

    public void show(String heading, String steps, Runnable onClosed) {
        if (!steps.isEmpty()) show(heading, steps(steps), onClosed);
    }
    /** Petunjuk berupa gambar, di tengah lembarnya. */
    public void show(View hint, Runnable onClosed) {
        show("Petunjuk", hint, onClosed);
    }

    public void show(String heading, View hint, Runnable onClosed) {
        if (dialog != null || activity.isFinishing() || activity.isDestroyed()) return;
        if ((character == null || character.who == LessonCharacter.BARA) && bara == null)
            bara = BaraClip.load(activity, "bara_petunjuk.bin");
        Dialog opened = new Dialog(activity, AppTheme.pick(android.R.style.Theme_Material_Light_Dialog_NoActionBar,
                android.R.style.Theme_Material_Dialog_NoActionBar)) {
            @Override public void cancel() { slideOut(); }
        };
        dialog = opened;
        closing = false;
        opened.setOnDismissListener(ignored -> {
            if (dialog != opened) return;
            dialog = null;
            sheet = null;
            onClosed.run();
        });
        opened.setCanceledOnTouchOutside(true);
        sheet = content(heading, hint);
        opened.setContentView(sheet);
        Window window = opened.getWindow();
        window.setTitle(heading);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        if (dimBackground) {
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(.44f);
        } else window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        window.setWindowAnimations(0);
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        if (ValueAnimator.areAnimatorsEnabled()) {
            sheet.setTranslationY(ui.dp(280));
            sheet.animate().translationY(0).setDuration(240).setInterpolator(new DecelerateInterpolator(1.8f)).start();
        }
        opened.show();
    }

    public void slideOut() {
        if (closing || dialog == null) return;
        closing = true;
        if (!ValueAnimator.areAnimatorsEnabled()) {
            dialog.dismiss();
            return;
        }
        Dialog leaving = dialog;
        sheet.animate().translationY(sheet.getHeight()).setDuration(150)
                .setInterpolator(new AccelerateInterpolator()).withEndAction(leaving::dismiss).start();
    }

    /** Tutup tanpa animasi saat halamannya selesai. */
    public void release() {
        Dialog leaving = dialog;
        dialog = null;
        if (leaving == null) return;
        sheet.animate().cancel();
        leaving.dismiss();
    }

    private View content(String heading, View hint) {
        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(ui.dp(16), ui.dp(10), ui.dp(16), ui.dp(18));

        TextView title = ui.text(heading, 20, true);
        if (Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        TextView close = ui.plainButton("×", this::slideOut);
        close.setTextSize(30);
        close.setTextColor(AppTheme.icon());
        close.setBackgroundColor(Color.TRANSPARENT);
        close.setPadding(0, 0, 0, 0);
        close.setContentDescription("Tutup " + heading.toLowerCase(java.util.Locale.ROOT));
        LinearLayout head = new LinearLayout(activity);
        head.setGravity(Gravity.CENTER_VERTICAL);
        View portrait = character == null || character.who == LessonCharacter.BARA
                ? new Bara(activity) : character.portrait(activity);
        head.addView(portrait, new LinearLayout.LayoutParams(
                ui.dp(character == null ? 72 : 58), ui.dp(character == null ? 72 : 68)));
        LinearLayout.LayoutParams middle = new LinearLayout.LayoutParams(0, -2, 1);
        middle.leftMargin = ui.dp(10);
        head.addView(title, middle);
        head.addView(close, new LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)));
        panel.addView(head);

        LinearLayout.LayoutParams body = new LinearLayout.LayoutParams(hint instanceof LinearLayout ? -1 : -2, -2);
        body.gravity = Gravity.CENTER_HORIZONTAL;
        panel.addView(hint, body);

        ScrollView scroll = new ScrollView(activity);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.setVerticalScrollBarEnabled(false);
        // garis tepi hanya di atas
        LayerDrawable paper = new LayerDrawable(new Drawable[]{top(AppTheme.line()), top(AppTheme.surface())});
        paper.setLayerInset(1, 0, ui.dp(2), 0, 0);
        scroll.setBackground(paper);
        scroll.addView(panel, new ScrollView.LayoutParams(-1, -2));
        return scroll;
    }
    private View steps(String steps) {
        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        int number = 0;
        for (String step : steps.split("\n")) {
            TextView badge = ui.text(Integer.toString(++number), 14, true);
            badge.setGravity(Gravity.CENTER);
            badge.setTextColor(ThemeColor.current().link());
            badge.setBackground(ui.shape(ThemeColor.current().panel(), 0, 13));
            TextView text = ui.text(step.replaceFirst("^\\d+\\. ", ""), 16, false);
            text.setLineSpacing(ui.dp(3), 1);
            LinearLayout row = new LinearLayout(activity);
            row.setPadding(ui.dp(4), 0, ui.dp(4), 0);
            row.addView(badge, new LinearLayout.LayoutParams(ui.dp(26), ui.dp(26)));
            LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(0, -2, 1);
            wide.leftMargin = ui.dp(12);
            wide.topMargin = ui.dp(3);
            row.addView(text, wide);
            LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(-1, -2);
            place.topMargin = ui.dp(number == 1 ? 6 : 12);
            panel.addView(row, place);
        }
        return panel;
    }
    private GradientDrawable top(int color) {
        float round = ui.dp(24);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadii(new float[]{round, round, round, round, 0, 0, 0, 0});
        return shape;
    }

    /** Bara melirik lampunya, lalu mengedip. */
    private final class Bara extends View {
        private final long start = SystemClock.uptimeMillis();
        Bara(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        @Override protected void onDraw(Canvas canvas) {
            boolean moving = ValueAnimator.areAnimatorsEnabled();
            // gambar aslinya 160 x 160, dengan sedikit ruang untuk sinar lampu
            float scale = Math.min(getWidth(), getHeight()) / 154f;
            canvas.translate(0, (getHeight() - 154f * scale) / 2);
            canvas.scale(scale, scale);
            canvas.translate(-3, 9);
            bara.draw(canvas, moving ? (int) ((SystemClock.uptimeMillis() - start) % bara.duration) : 0, 1);
            if (moving) postInvalidateOnAnimation();
        }
    }
}
