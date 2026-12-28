package id.nusmatika.feature.awal;

import id.nusmatika.core.ui.GameAudio;

import id.nusmatika.core.karakter.BaraClip;
import id.nusmatika.core.karakter.CharacterMotion;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.feature.balapkarung.BalapKarungMapActivity;
import id.nusmatika.feature.dakon.DakonMapActivity;
import id.nusmatika.feature.engklek.EngklekMapActivity;
import id.nusmatika.feature.kelereng.KelerengMapActivity;
import id.nusmatika.feature.petakumpet.PetakUmpetMapActivity;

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
import android.provider.Settings;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.FrameLayout;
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
    private static final String[] GAME_NAMES = {"Dakon", "Balap Karung", "Kelereng", "Petak Umpet", "Engklek"};
    private static final Class<?>[] GAME_ACTIVITIES = {DakonMapActivity.class, BalapKarungMapActivity.class,
            KelerengMapActivity.class, PetakUmpetMapActivity.class, EngklekMapActivity.class};

    private static final float GEAR_X = 326f, GEAR_Y = 24f;
    /** Bara diturunkan agar gerigi mendapat tempat di pojok kanan atas. */
    private static final float BARA_DROP = 18f;

    private ChooserLayout chooser;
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
        safeArea.setBackgroundColor(Color.WHITE);
        ScrollView games = new ScrollView(this);
        games.setFillViewport(true);
        games.setVerticalScrollBarEnabled(false);
        games.addView(chooser, new ScrollView.LayoutParams(-1, -2));
        safeArea.addView(games, new FrameLayout.LayoutParams(-1, -1));
        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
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

    private boolean isReducedMotion() {
        try {
            return Settings.Global.getFloat(getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    /** Setiap kali menu muncul kembali, gerakan pembuka kartu diputar lagi. */
    @Override protected void onStart() {
        super.onStart();
        if (chooser != null) chooser.surface.restartIntro();
    }

    @Override protected void onResume() {
        super.onResume();
        launching = false;
        if (chooser != null) chooser.surface.setRunning(true);
    }

    @Override protected void onPause() {
        if (chooser != null) chooser.surface.setRunning(false);
        super.onPause();
    }

    private final class ChooserLayout extends FrameLayout {
        final ChooserSurface surface;
        final Button baraButton;
        final CardButtonBase settingsButton;
        final CardButton[] cards = new CardButton[GAME_NAMES.length];
        float contentScale = 1f;
        float contentLeft;

        ChooserLayout(Context context, Typeface font) {
            super(context);
            setBackgroundColor(Color.WHITE);
            surface = new ChooserSurface(context, font);
            addView(surface);
            baraButton = new Button(context);
            baraButton.setBackgroundColor(Color.TRANSPARENT);
            baraButton.setStateListAnimator(null);
            baraButton.setContentDescription("Bangunkan Bara");
            GameAudio.onClick(baraButton, () -> surface.wakeBara());
            addView(baraButton);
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
        private final long[] introStart = new long[GAME_NAMES.length];
        private final Rect visible = new Rect();
        private long introNext;
        private final GearArtwork gear = new GearArtwork();
        private final BaraClip sleepingBara;
        private final BaraClip angryBara;
        private final BaraClip.Pose sleepPose, reactionPose;
        private long wakeTime = -1;
        private final long animationEpoch = SystemClock.uptimeMillis();
        private boolean running;

        ChooserSurface(Context context, Typeface font) {
            super(context);
            art = new DakonArtwork(context, font);
            cardArt = new GameCardArtwork(context, font, art);
            sleepingBara = BaraClip.load(context, "bara_sleep.bin");
            angryBara = BaraClip.load(context, "bara_kesal.bin");
            sleepPose = sleepingBara.newPose();
            reactionPose = angryBara.newPose();
            setContentDescription("NusMatika. Pilih permainan.");
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
            if (Build.VERSION.SDK_INT >= 28) setAccessibilityHeading(true);
        }

        void restartIntro() {
            java.util.Arrays.fill(introStart, 0);
            introNext = 0;
        }

        void setRunning(boolean value) {
            running = value;
            if (value && introNext == 0) introNext = SystemClock.uptimeMillis() + 350;
            if (!value) wakeTime = -1;
            if (value) invalidate();
        }

        void wakeBara() {
            if (!running || wakeTime >= 0) return;
            wakeTime = SystemClock.uptimeMillis();
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (chooser == null || chooser.contentScale <= 0f) return;
            canvas.save();
            canvas.translate(chooser.contentLeft, 0f);
            canvas.scale(chooser.contentScale, chooser.contentScale);
            art.text(canvas, "NusMatika", 16, 76, 31, 900, DakonArtwork.INK, false);
            art.text(canvas, "Pilih permainan", 16, 130, 19, 750, 0xFF777777, false);
            boolean reduced = isReducedMotion();
            long now = SystemClock.uptimeMillis();
            int time = reduced ? 0 : (int)((now - animationEpoch) % sleepingBara.duration);
            long age = wakeTime < 0 ? 0 : now - wakeTime;
            if (age >= angryBara.duration) wakeTime = -1;
            float anger = wakeTime < 0 ? 0f : reduced ? 1f : CharacterMotion.ease(
                    Math.min(1f, Math.min(age / 240f, (angryBara.duration - age) / 520f)));
            canvas.save();
            canvas.translate(234, 9 + BARA_DROP);
            canvas.scale(.84f,.84f);
            if (anger > 0f) {
                sleepingBara.samplePose(time, sleepPose, null, 1f);
                angryBara.samplePose(reduced ? 0 : (int)age, reactionPose, sleepPose, anger);
                angryBara.drawPose(canvas, reactionPose);
            } else sleepingBara.draw(canvas,time,1f);
            canvas.restore();
            if (wakeTime >= 0) {
                canvas.save();
                canvas.translate(331, 55 + BARA_DROP);
                float pulse = reduced ? 1f : 1f + .09f*(float)Math.sin(age*.012);
                canvas.scale(pulse,pulse);
                art.stroke(0xffd94638,2.8f);
                for (int corner=0; corner<4; corner++) {
                    canvas.drawArc(-10,-10,0,0,0,90,false,art.paint);
                    canvas.rotate(90);
                }
                canvas.restore();
            } else for (int i=0; i<2; i++) {
                float phase = (time/(float)sleepingBara.duration + .28f + i*.5f) % 1f;
                int alpha = Math.round(200f*(1f-anger)*(float)Math.sin(Math.PI*phase));
                float x = 317 + 17*phase, y = 68 + BARA_DROP - 38*phase;
                canvas.save();
                canvas.rotate(-9+14*phase,x,y);
                art.text(canvas,"z",x,y,9+7*phase,850,(alpha<<24)|0x536EA2,true);
                canvas.restore();
            }
            gear.draw(canvas, art, GEAR_X, GEAR_Y, chooser.settingsButton.isPressed());
            if (chooser.settingsButton.isFocused()) {
                art.stroke(DakonArtwork.BLUE, 2.5f);
                canvas.drawCircle(GEAR_X, GEAR_Y + 1, 19, art.paint);
            }
            for (int index = 0; index < GAME_NAMES.length; index++) drawCard(canvas, index, now, reduced);
            canvas.restore();
            if (running && isShown() && !reduced) postInvalidateOnAnimation();
            else if (running && reduced && wakeTime >= 0) postInvalidateDelayed(angryBara.duration - age);
        }

        /** Detik sejak gerakan pembuka kartu dimulai; kartu menunggu sampai cukup terlihat di layar. */
        private float introTime(int index, long now, boolean reduced) {
            if (reduced) return GameCardArtwork.DURATION;
            if (introStart[index] == 0) {
                View card = chooser.cards[index];
                if (!running || !card.getLocalVisibleRect(visible) || visible.height() < card.getHeight() / 2)
                    return 0;
                // Jeda pertama memberi waktu peralihan halaman; kartu berikutnya menyusul berurutan.
                introStart[index] = Math.max(now + 80, introNext);
                introNext = introStart[index] + 160;
            }
            return Math.min(GameCardArtwork.DURATION, Math.max(0, now - introStart[index]) / 1000f);
        }

        private void drawCard(Canvas canvas, int index, long now, boolean reduced) {
            float top = CARD_TOP[index];
            float pressed = chooser.cards[index].isPressed() ? 3f : 0f;
            int base = CARD_BASE[index], face = CARD_FACE[index];
            art.round(canvas, CARD_LEFT, top + 5, CARD_WIDTH, CARD_HEIGHT - 5, 24, base);
            art.round(canvas, CARD_LEFT, top + pressed, CARD_WIDTH, CARD_HEIGHT - 5, 24, face);
            canvas.save();
            canvas.translate(0, pressed);
            cardArt.draw(canvas, index, top, introTime(index, now, reduced));
            art.text(canvas, GAME_NAMES[index], 40, top + 178,
                    26, 900, DakonArtwork.INK, false);
            float arrowY = top + 169;
            art.stroke(DakonArtwork.INK, 3f);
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
