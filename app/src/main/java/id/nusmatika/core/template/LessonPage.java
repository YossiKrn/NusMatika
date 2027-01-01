package id.nusmatika.core.template;

import id.nusmatika.core.karakter.LessonCharacter;
import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.GameStyle;
import id.nusmatika.core.ui.LessonProgressFill;
import id.nusmatika.core.ui.LevelCelebration;
import id.nusmatika.core.ui.MainButton;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.Build;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

// kerangka halaman soal
public final class LessonPage {
    public final GameUi ui;
    public final LessonCharacter.Artwork character;
    private LessonGuide guide;
    private final Activity activity;
    private final FrameLayout safe;
    private final LinearLayout bar;
    private final LinearLayout body;
    private final ScrollView scroll;
    private final TextView message;
    private final MainButton main;
    private final Track track;
    private AnswerField writing;
    private Runnable action = () -> { };
    // agar papan tidak menyusut saat pesan muncul
    private boolean keepMessageSpace;

    /** Margin luar untuk layar lebar. Tiap papan menyisakan 16 dp lagi di dalam kolom. */
    public static FrameLayout.LayoutParams columnParams(Context context) {
        int width = context.getResources().getConfiguration().screenWidthDp;
        float density = context.getResources().getDisplayMetrics().density;
        int extra = Math.round((LessonLayout.sideMargin(width) - 16) * density);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -1);
        params.leftMargin = params.rightMargin = extra;
        return params;
    }

    public LessonPage(Activity activity, String closeDescription, Runnable onClose, LessonCharacter who) {
        character = who.load(activity);
        this.activity = activity;
        ui = new GameUi(activity);
        safe = new FrameLayout(activity);
        safe.setBackgroundColor(AppTheme.background());
        LinearLayout column = vertical();
        safe.addView(column, columnParams(activity));
        fitSystemBars();

        int margin = ui.dp(16);
        bar = ui.row();
        bar.setPadding(margin - ui.dp(12), 0, margin, 0);
        column.addView(bar, new LinearLayout.LayoutParams(-1, ui.dp(54)));
        Button close = ui.plainButton("×", onClose);
        close.setContentDescription(closeDescription);
        close.setTextSize(32);
        close.setTextColor(AppTheme.icon());
        close.setBackgroundColor(Color.TRANSPARENT);
        bar.addView(close, new LinearLayout.LayoutParams(ui.dp(52), -1));
        track = new Track(activity);
        bar.addView(track, new LinearLayout.LayoutParams(0, ui.dp(24), 1));

        scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(ui.dp(8));
        scroll.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (bottom - top != oldBottom - oldTop) revealWriting();
        });
        column.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        body = vertical();
        body.setPadding(margin, ui.dp(5), margin, ui.dp(16));
        body.setFocusableInTouchMode(true);
        body.setClipToPadding(false);
        scroll.addView(body, new ScrollView.LayoutParams(-1, -2));

        LinearLayout footer = vertical();
        footer.setPadding(margin, ui.dp(5), margin, ui.dp(12));
        column.addView(footer, new LinearLayout.LayoutParams(-1, -2));
        message = ui.text("", GameStyle.MESSAGE, true);
        message.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        message.setPadding(ui.dp(13), ui.dp(10), ui.dp(13), ui.dp(10));
        message.setVisibility(View.GONE);
        LinearLayout.LayoutParams above = new LinearLayout.LayoutParams(-1, -2);
        above.bottomMargin = ui.dp(8);
        footer.addView(message, above);
        main = new MainButton(activity, "", () -> action.run());
        footer.addView(main, new LinearLayout.LayoutParams(-1, -2));
        primaryEnabled(true);
        activity.setContentView(safe);
        safe.requestApplyInsets();
    }

    // Aksi opsional sesudah bilah progres. Tidak mengambil ruang pada halaman lain.
    public void addHeaderAction(View button) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ui.dp(48), ui.dp(48));
        params.leftMargin = ui.dp(6);
        bar.addView(button, params);
    }

    // kosongkan halaman
    public void clear(boolean toTop) {
        int position = toTop ? 0 : scroll.getScrollY();
        // Naik dulu selagi isinya masih ada, agar halaman yang lebih pendek tidak memantul ke bawah.
        if (toTop) scroll.scrollTo(0, 0);
        writing = null;
        guide = null;
        keepMessageSpace = false;
        showMessage();
        int firstAction = bar.indexOfChild(track) + 1;
        if (bar.getChildCount() > firstAction)
            bar.removeViews(firstAction, bar.getChildCount() - firstAction);
        body.removeAllViews();
        body.requestFocus();
        scroll.post(() -> scroll.scrollTo(0, position));
    }
    // judul
    public void title(String small, String title) {
        TextView above = ui.text(small, GameStyle.SMALL, true);
        above.setTextColor(AppTheme.muted());
        add(above, 0);
        add(ui.text(title, GameStyle.TITLE, true), 4);
    }
    public TextView instruction(String text) {
        guide = new LessonGuide(ui, character, text);
        add(guide, 7);
        return guide.words;
    }

    /** Papan dengan rasio sendiri. Ukur sekali agar tidak bergeser saat siswa mendapat umpan balik. */
    public void lessonBoard(View board, boolean withTools) {
        add(board, 8);
        board.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View v, int l, int t, int r, int b,
                    int oldL, int oldT, int oldR, int oldB) {
                if (b <= t || r <= l || scroll.getHeight() <= 0) return;
                v.removeOnLayoutChangeListener(this);
                int room = scroll.getHeight() - t - ui.dp(withTools ? 92 : 12);
                int width = LessonLayout.boardWidth(r - l, b - t, room, v.getResources().getDisplayMetrics().density);
                if (width >= r - l) return;
                v.post(() -> {
                    if (v.getParent() != body) return;
                    LinearLayout.LayoutParams place = (LinearLayout.LayoutParams) v.getLayoutParams();
                    place.width = width;
                    place.gravity = Gravity.CENTER_HORIZONTAL;
                    v.setLayoutParams(place);
                });
            }
        });
    }

    public TextView boardCounter() {
        TextView counter = ui.text("", GameStyle.SMALL, true);
        counter.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        add(counter, 4);
        return counter;
    }

    public LinearLayout boardTools(View... buttons) {
        LinearLayout tools = ui.row(buttons);
        add(tools, 8);
        return tools;
    }

    // papan, tinggi dalam dp
    public void board(View board, int height) {
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(-1, ui.dp(height));
        place.topMargin = ui.dp(12);
        body.addView(board, place);
    }
    // papan selebar layar
    public void wideBoard(View board) { edgeToEdge(board, new LinearLayout.LayoutParams(-1, -2)); }
    // papan mengisi ruang kosong
    public void fullBoard(View board, int minHeight) {
        keepMessageSpace = true;
        showMessage();
        board.setMinimumHeight(ui.dp(minHeight));
        edgeToEdge(board, new LinearLayout.LayoutParams(-1, 0, 1));
    }
    private void edgeToEdge(View board, LinearLayout.LayoutParams place) {
        place.setMargins(-body.getPaddingLeft(), ui.dp(12), -body.getPaddingRight(), 0);
        body.addView(board, place);
    }
    // pasang elemen
    public void add(View view) { add(view, 12); }
    public void add(View view, int gap) {
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(-1, -2);
        place.topMargin = ui.dp(gap);
        body.addView(view, place);
        if (view instanceof AnswerField && !((AnswerField) view).numeric) followWriting((AnswerField) view);
    }

    // bilah progres, 0 sampai 1
    public void progress(float part) { track.update(part); }

    // tombol besar
    public void primary(String text, Runnable action) {
        this.action = action;
        main.setVisibility(View.VISIBLE);
        main.setText(text);
    }
    /** Untuk halaman yang jawabannya langsung diketuk. Tombolnya kembali saat primary dipanggil. */
    public void hidePrimary() { main.setVisibility(View.GONE); }
    View primaryButton() { return main; }

    // Pertahankan ruang umpan balik tanpa menyisakan potongan teks di belakang ekor balon.
    void showTutorial(boolean show) {
        if (show && message.getVisibility() == View.VISIBLE) message.setVisibility(View.INVISIBLE);
        else if (!show) showMessage();
    }
    // tombol abu-abu
    public void primaryEnabled(boolean enabled) {
        main.setAlpha(1);
        main.ready(enabled);
    }
    // tahan tombol sebentar
    public void primaryBusy(boolean busy) {
        main.setEnabled(!busy);
        main.setAlpha(busy ? .65f : 1);
    }

    public void correct(String text) { say(text, GameStyle.RIGHT_PAPER, GameStyle.RIGHT_INK); }
    public void wrong(String text) { say(text, GameStyle.WRONG_PAPER, GameStyle.WRONG_INK); }
    public void clearMessage() { say("", 0, 0); }
    private void say(String text, int paper, int ink) {
        character.feedback(paper == GameStyle.RIGHT_PAPER, paper == GameStyle.WRONG_PAPER);
        if (guide != null) guide.portrait.invalidate();
        message.setText(text);
        message.setTextColor(ink);
        message.setBackground(ui.shape(paper, 0, GameStyle.MESSAGE_RADIUS));
        showMessage();
    }
    private void showMessage() {
        message.setVisibility(message.length() > 0 ? View.VISIBLE
                : keepMessageSpace ? View.INVISIBLE : View.GONE);
    }

    // gulir ke elemen
    public void scrollTo(View view) {
        View row = guide != null && view == guide.words ? guide : view;
        scroll.smoothScrollTo(0, row.getTop());
    }
    public void hideKeyboard() {
        View focused = activity.getCurrentFocus();
        if (focused != null) ((InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(focused.getWindowToken(), 0);
    }
    // layar level selesai
    public void celebrate(Runnable onBack) { LevelCelebration.show(safe, onBack); }
    public void celebrateMission(String title, Runnable onBack, String nextLabel, Runnable next) {
        hideKeyboard();
        LevelCelebration.showMission(safe, title, onBack, nextLabel, next);
    }

    private LinearLayout vertical() {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }
    private void fitSystemBars() {
        AppTheme.applyWindow(activity);
        safe.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
    }
    // kotak alasan tetap terlihat saat mengetik
    private void followWriting(AnswerField field) {
        field.input.setOnFocusChangeListener((view, focused) -> {
            if (!focused) return;
            writing = field;
            revealWriting();
        });
        field.input.addOnLayoutChangeListener((view, left, top, right, bottom,
                oldLeft, oldTop, oldRight, oldBottom) -> {
            if (bottom - top != oldBottom - oldTop) revealWriting();
        });
        field.input.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) { revealWriting(); }
            @Override public void afterTextChanged(android.text.Editable text) { }
        });
    }
    private void revealWriting() {
        AnswerField field = writing;
        if (field == null || !field.input.hasFocus()) return;
        scroll.post(() -> {
            EditText input = field.input;
            if (field != writing || !input.hasFocus() || input.getHeight() + ui.dp(12) > scroll.getHeight()) return;
            int needed = field.getBottom() + ui.dp(12) - scroll.getHeight();
            if (needed > scroll.getScrollY()) scroll.scrollTo(0, needed);
        });
    }

    private final class Track extends View {
        private final LessonProgressFill fill = new LessonProgressFill();
        private final DakonArtwork art = new DakonArtwork(activity);
        private float target;
        private long until;

        Track(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        void update(float value) {
            if (value != target) {
                target = value;
                until = SystemClock.uptimeMillis() + 490;
            }
            invalidate();
        }
        /** Bar memendek saat lampu petunjuk muncul, jadi isinya ikut menyesuaikan. */
        @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
            until = SystemClock.uptimeMillis() + 490;
        }
        @Override protected void onDraw(Canvas canvas) {
            float unit = getResources().getDisplayMetrics().density, width = getWidth() / unit;
            canvas.save();
            canvas.translate(0, (getHeight() - 14 * unit) / 2);
            canvas.scale(unit, unit);
            canvas.translate(-56, -20);
            long time = SystemClock.uptimeMillis();
            boolean reduced = !ValueAnimator.areAnimatorsEnabled();
            fill.draw(canvas, art, width, width * target, time, reduced);
            canvas.restore();
            if (!reduced && time < until) postInvalidateOnAnimation();
        }
    }
}
