package id.nusmatika.feature.awal;

import id.nusmatika.R;
import id.nusmatika.core.ui.GameStyle;
import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.GameAudio;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.feature.balapkarung.BalapKarungMapActivity;
import id.nusmatika.feature.dakon.DakonMapActivity;
import id.nusmatika.feature.engklek.EngklekMapActivity;
import id.nusmatika.feature.kelereng.KelerengMapActivity;
import id.nusmatika.feature.petakumpet.PetakUmpetMapActivity;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ScrollView;

/** Native game picker. Each game owns its own saved work. */
public final class GameChooserActivity extends Activity {
    private static final float DESIGN_WIDTH = 360f;
    private static final float DESIGN_HEIGHT = 1352f;
    private static final float CARD_LEFT = 16f;
    private static final float CARD_WIDTH = 328f;
    private static final float CARD_HEIGHT = 210f;
    private static final float[] CARD_TOP = {172f, 406f, 640f, 874f, 1108f};
    private static final int[] CARD_BASE = {0xFFE6B15E, 0xFFD4AA73, 0xFF96D6D2, 0xFFD4B9EE, 0xFF98B9E0};
    private static final int[] CARD_FACE = {0xFFFFF2D9, 0xFFF5D7B0, 0xFFDCF6F2, 0xFFF3EAFE, 0xFFEAF4FF};
    private static final int[] NIGHT_CARDS = {0xFF443526, 0xFF493133, 0xFF153D42, 0xFF393253, 0xFF213C59};
    private static final String[] GAME_NAMES = {"Dakon", "Balap Karung", "Kelereng", "Petak Umpet", "Engklek"};
    private static final Class<?>[] GAME_ACTIVITIES = {DakonMapActivity.class, BalapKarungMapActivity.class,
            KelerengMapActivity.class, PetakUmpetMapActivity.class, EngklekMapActivity.class};

    private static final float GEAR_X = 326f, GEAR_Y = 24f;
    /** Bara diturunkan agar gerigi mendapat tempat di pojok kanan atas. */
    private static final float BARA_DROP = 18f;

    private ChooserLayout chooser;
    private DeveloperProfileDialog profile;
    private boolean launching;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Typeface font;
        try {
            font = Typeface.createFromAsset(getAssets(), "fonts/Nunito.ttf");
        } catch (RuntimeException error) {
            font = Typeface.create("sans-serif-rounded", Typeface.NORMAL);
        }
        chooser = new ChooserLayout(this, font);
        FrameLayout safeArea = new FrameLayout(this);
        ScrollView games = new ScrollView(this);
        games.setFillViewport(true);
        games.setVerticalScrollBarEnabled(false);
        games.addView(chooser, new ScrollView.LayoutParams(-1, -2));
        safeArea.addView(games, new FrameLayout.LayoutParams(-1, -1));
        safeArea.setOnApplyWindowInsetsListener((view, insets) -> {
            int left, top, right, bottom;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                left = bars.left;
                top = bars.top;
                right = bars.right;
                bottom = bars.bottom;
            } else {
                left = insets.getSystemWindowInsetLeft();
                top = insets.getSystemWindowInsetTop();
                right = insets.getSystemWindowInsetRight();
                bottom = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(left, top, right, bottom);
            return insets;
        });
        setContentView(safeArea);
        safeArea.requestApplyInsets();
    }

    private void openGame(int index) {
        if (launching || index < 0 || index >= GAME_ACTIVITIES.length) return;
        launching = true;
        startActivity(new Intent(this, GAME_ACTIVITIES[index]));
    }

    private void openSettings() {
        if (launching) return;
        launching = true;
        startActivity(new Intent(this, SettingsActivity.class));
    }

    private void openProfile() {
        if (launching || profile != null) return;
        profile = new DeveloperProfileDialog(this);
        profile.setOnDismissListener(dialog -> profile = null);
        profile.show();
    }

    @Override protected void onDestroy() {
        if (profile != null) profile.dismiss();
        super.onDestroy();
    }

    @Override protected void onResume() {
        super.onResume();
        AppTheme.applyWindow(this);
        launching = false;
        if (chooser != null) {
            chooser.baraButton.syncTheme();
            chooser.surface.setRunning(true);
        }
    }

    @Override protected void onPause() {
        if (chooser != null) chooser.surface.setRunning(false);
        super.onPause();
    }

    private final class ChooserLayout extends FrameLayout {
        final ChooserSurface surface;
        final MenuBara baraButton;
        final ImageButton profileButton;
        final CardButtonBase settingsButton;
        final CardButton[] cards = new CardButton[GAME_NAMES.length];
        float contentScale = 1f;
        float contentLeft;

        ChooserLayout(Context context, Typeface font) {
            super(context);
            surface = new ChooserSurface(context, font);
            addView(surface);
            baraButton = new MenuBara(context);
            addView(baraButton);
            profileButton = new ImageButton(context);
            DeveloperProfileDialog.setLogo(profileButton);
            profileButton.setBackgroundResource(android.R.drawable.list_selector_background);
            profileButton.setContentDescription(getString(R.string.developer_profile));
            profileButton.setTooltipText(getString(R.string.developer_profile));
            GameAudio.onClick(profileButton, GameChooserActivity.this::openProfile);
            addView(profileButton);
            settingsButton = new CardButtonBase(context);
            settingsButton.setBackgroundColor(Color.TRANSPARENT);
            settingsButton.setStateListAnimator(null);
            settingsButton.setMinWidth(0);
            settingsButton.setMinHeight(0);
            settingsButton.setContentDescription("Pengaturan");
            GameAudio.onClick(settingsButton, () -> openSettings());
            addView(settingsButton);
            for (int index = 0; index < cards.length; index++) {
                final int game = index;
                CardButton button = new CardButton(context);
                cards[index] = button;
                button.setId(2001 + index);
                button.setText(GAME_NAMES[index]);
                button.setContentDescription(GAME_NAMES[index]);
                button.setTextColor(Color.TRANSPARENT);
                button.setBackgroundColor(Color.TRANSPARENT);
                button.setStateListAnimator(null);
                button.setElevation(0f);
                button.setAllCaps(false);
                button.setMinWidth(0);
                button.setMinHeight(0);
                button.setMinimumWidth(0);
                button.setMinimumHeight(0);
                button.setPadding(0, 0, 0, 0);
                GameAudio.onClick(button, () -> openGame(game));
                addView(button);
            }
            for (int index = 0; index < cards.length; index++) {
                if (index + 1 < cards.length) {
                    cards[index].setNextFocusDownId(cards[index + 1].getId());
                    cards[index].setNextFocusForwardId(cards[index + 1].getId());
                }
                if (index > 0) cards[index].setNextFocusUpId(cards[index - 1].getId());
            }
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            contentScale = width / DESIGN_WIDTH;
            int height = Math.max(MeasureSpec.getSize(heightSpec), Math.round(DESIGN_HEIGHT * contentScale));
            setMeasuredDimension(width, height);
            contentLeft = (width - DESIGN_WIDTH * contentScale) * .5f;
            surface.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
            baraButton.measure(MeasureSpec.makeMeasureSpec(Math.round(118 * contentScale), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.round(108 * contentScale), MeasureSpec.EXACTLY));
            int touch = MeasureSpec.makeMeasureSpec(Math.round(48 * contentScale), MeasureSpec.EXACTLY);
            int inset = Math.round(9 * contentScale);
            profileButton.setPadding(inset, inset, inset, inset);
            profileButton.measure(touch, touch);
            settingsButton.measure(touch, touch);
            for (CardButton card : cards) {
                card.measure(MeasureSpec.makeMeasureSpec(Math.round(CARD_WIDTH * contentScale),
                                MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(Math.round(CARD_HEIGHT * contentScale),
                                MeasureSpec.EXACTLY));
            }
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            surface.layout(0, 0, right - left, bottom - top);
            int baraX = Math.round(contentLeft + 238 * contentScale);
            int baraY = Math.round((29 + BARA_DROP) * contentScale);
            baraButton.layout(baraX, baraY, baraX + baraButton.getMeasuredWidth(), baraY + baraButton.getMeasuredHeight());
            int settingsX = Math.round(contentLeft + (GEAR_X - 24) * contentScale);
            profileButton.layout(settingsX - profileButton.getMeasuredWidth(), 0, settingsX,
                    profileButton.getMeasuredHeight());
            settingsButton.layout(settingsX, 0, settingsX + settingsButton.getMeasuredWidth(),
                    settingsButton.getMeasuredHeight());
            for (int index = 0; index < cards.length; index++) {
                int x = Math.round(contentLeft + CARD_LEFT * contentScale);
                int y = Math.round(CARD_TOP[index] * contentScale);
                cards[index].layout(x, y, x + cards[index].getMeasuredWidth(),
                        y + cards[index].getMeasuredHeight());
            }
        }

        private final class CardButton extends CardButtonBase {
            CardButton(Context context) { super(context); }
        }

        /** Tombol transparan yang gambarnya ada pada surface. */
        private class CardButtonBase extends Button {
            CardButtonBase(Context context) { super(context); }

            @Override protected void drawableStateChanged() {
                super.drawableStateChanged();
                if (surface != null) surface.invalidate();
            }
        }
    }

    private final class ChooserSurface extends View {
        private final DakonArtwork art;
        private final GameCardArtwork cardArt;
        private final long[] firstShown = new long[GAME_NAMES.length];
        private final Rect visible = new Rect();
        private final GearArtwork gear = new GearArtwork();
        private boolean running;

        ChooserSurface(Context context, Typeface font) {
            super(context);
            art = new DakonArtwork(context, font);
            cardArt = new GameCardArtwork(context, font, art);
            setContentDescription("NusMatika. Pilih permainan.");
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
            if (Build.VERSION.SDK_INT >= 28) setAccessibilityHeading(true);
        }

        void setRunning(boolean value) {
            running = value;
            if (value) invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (chooser == null || chooser.contentScale <= 0f) return;
            canvas.save();
            canvas.translate(chooser.contentLeft, 0f);
            canvas.scale(chooser.contentScale, chooser.contentScale);
            art.text(canvas, "NusMatika", 16, 76, 31, 900, AppTheme.text(), false);
            art.text(canvas, "Pilih permainan", 16, 130, 19, 750, AppTheme.pick(0xFF777777, AppTheme.muted()), false);
            boolean reduced = !ValueAnimator.areAnimatorsEnabled();
            long now = SystemClock.uptimeMillis();
            gear.draw(canvas, art, GEAR_X, GEAR_Y, chooser.settingsButton.isPressed());
            if (chooser.settingsButton.isFocused()) {
                art.stroke(DakonArtwork.BLUE, 2.5f);
                canvas.drawCircle(GEAR_X, GEAR_Y + 1, 19, art.paint);
            }
            // Cukup gambar kartu yang terlihat. Saat animasi dimatikan, siapkan seluruh
            // daftar sekali agar kartu di luar layar juga tersedia ketika digulir.
            boolean cull = running && !reduced && getLocalVisibleRect(visible);
            for (int index = 0; index < GAME_NAMES.length; index++) {
                float top = CARD_TOP[index];
                if (cull && (top * chooser.contentScale >= visible.bottom
                        || (top + CARD_HEIGHT) * chooser.contentScale <= visible.top)) continue;
                if (firstShown[index] == 0) firstShown[index] = now;
                // Semua kartu bergerak pada 50% kecepatan asli, tetap digambar setiap frame.
                long animationMillis = (now - firstShown[index]) / 2;
                drawCard(canvas, index, animationMillis, reduced);
            }
            canvas.restore();
            if (running && isShown() && !reduced) postInvalidateOnAnimation();
        }

        private void drawCard(Canvas canvas, int index, long elapsed, boolean reduced) {
            float top = CARD_TOP[index];
            float pressed = chooser.cards[index].isPressed() ? 3f : 0f;
            int face = AppTheme.pick(CARD_FACE[index], NIGHT_CARDS[index]);
            int base = AppTheme.pick(CARD_BASE[index], GameStyle.darker(face));
            art.round(canvas, CARD_LEFT, top + 5, CARD_WIDTH, CARD_HEIGHT - 5, 24, base);
            art.round(canvas, CARD_LEFT, top + pressed, CARD_WIDTH, CARD_HEIGHT - 5, 24, face);
            canvas.save();
            canvas.translate(0, pressed);
            cardArt.draw(canvas, index, top, elapsed, reduced, face);
            art.text(canvas, GAME_NAMES[index], 40, top + 178,
                    26, 900, AppTheme.text(), false);
            float arrowY = top + 169;
            art.stroke(AppTheme.text(), 3f);
            canvas.drawLine(300, arrowY - 6, 307, arrowY, art.paint);
            canvas.drawLine(307, arrowY, 300, arrowY + 6, art.paint);
            canvas.restore();
            if (chooser.cards[index].isFocused()) {
                art.stroke(DakonArtwork.BLUE, 3f);
                canvas.drawRoundRect(CARD_LEFT + 2, top + 2,
                        CARD_LEFT + CARD_WIDTH - 2, top + CARD_HEIGHT - 2,
                        23, 23, art.paint);
            }
        }
    }
}
