package id.nusmatika.core.peta;

import id.nusmatika.core.ui.GameAudio;

import id.nusmatika.R;
import id.nusmatika.core.data.LearningPathStore;
import id.nusmatika.core.karakter.BaraClip;
import id.nusmatika.core.karakter.BimaMapView;
import id.nusmatika.core.karakter.NaraRenderer;
import id.nusmatika.core.karakter.RakaMapView;
import id.nusmatika.core.karakter.TariMapArtwork;
import id.nusmatika.core.karakter.WelcomeCharacterArtwork;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.MainButton;
import id.nusmatika.core.ui.ThemeColor;
import id.nusmatika.core.ui.WelcomeIcons;
import id.nusmatika.feature.balapkarung.SackRacerArtwork;
import id.nusmatika.feature.engklek.EngklekMapArtwork;
import id.nusmatika.feature.engklek.EngklekUi;
import id.nusmatika.feature.petakumpet.PetakUmpetArtwork;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Shared approved path drawing and navigation for native learning courses. */
public abstract class LearningPathMapActivity extends Activity {
    protected abstract LearningPathStore createLearningStore();
    protected abstract String courseTitle();
    protected abstract int levelCount();
    protected abstract String levelTitle(int level);
    protected abstract String levelSubtitle(int level);
    protected abstract Class<? extends Activity> lessonActivity();
    protected String levelDescription(int level) { return ""; }
    protected boolean preparationCourse() { return false; }
    protected boolean engklekCourse() { return false; }
    private boolean geometryMissions() { return hiddenShapeCourse() || engklekCourse(); }
    protected String lockedLevelMessage(int level) { return "Selesaikan level sebelumnya."; }
    protected Intent lessonIntent(int level) {
        return new Intent(this, lessonActivity()).putExtra("level", level);
    }
    protected boolean showNodeLabels() { return preparationCourse(); }
    protected String progressCaption(int node) {
        if (preparationCourse()) return node == 0 ? "TAHAP PERSIAPAN"
                : "LEVEL " + node + " DARI " + (levelCount() - 1);
        return "LEVEL " + (node + 1) + " DARI " + levelCount();
    }
    protected boolean sackRaceCourse() { return false; }
    protected boolean hiddenShapeCourse() { return false; }
    protected boolean marbleCourse() { return false; }
    protected boolean useTariOnMap() { return false; }
    protected float nodeStep() { return 114f; }
    private float contentHeight() {
        // Ruang untuk teks dua baris di bawah misi pertama.
        return geometryMissions() ? nodeY(0) + 88f : MAP_TOP + 100f + nodeStep() * levelCount();
    }
    private boolean playableLevel(int level) { return level >= 0 && level < levelCount(); }

    private static final float DESIGN_WIDTH = 402f;
    private static final float HEADER_HEIGHT = 196f;
    private static final float MAP_TOP = 0f;
    private static final long CUE_MILLIS = 2700L, CUE_LIFT_MILLIS = 1400L;
    private static final float NODE_WIDTH = 76f;
    private static final float NODE_HEIGHT = 64f;
    private static final float[] NODE_X = {.50f, .34f, .24f, .34f, .50f, .66f};
    private static final int PAPER = Color.WHITE;
    private static final int LINE = 0xFFE5E5E5;
    private static final int MUTED = 0xFF777777;
    private static final int NODE_FACE = 0xFFE5E5E5;
    private static final int NODE_EDGE = 0xFFCECECE;
    private static final int LOCK_INK = 0xFFB7B7B7;
    private static final String SCROLL_STATE = "learningPathScroll";

    private Typeface font;
    private NaraRenderer nara;
    private BaraClip happyBara;
    private TariMapArtwork tari;
    private ScrollView scroll;
    private MapLayout map;
    private HeaderLayout header;
    private FrameLayout safeArea;
    private LinearLayout column;
    private LevelPopover levelPopover;
    private int pathFocusability;
    private boolean launching;
    private boolean motionReduced;
    private long animationEpoch;
    private LearningPathStore learning;
    private String mapAction = "MULAI";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        learning = createLearningStore();
        try {
            font = Typeface.createFromAsset(getAssets(), "fonts/Nunito.ttf");
        } catch (RuntimeException error) {
            font = Typeface.create("sans-serif-rounded", Typeface.NORMAL);
        }
        animationEpoch = SystemClock.uptimeMillis();
        motionReduced = reducedMotion();

        column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setBackgroundColor(PAPER);
        header = new HeaderLayout(this);
        column.addView(header, new LinearLayout.LayoutParams(-1, -2));
        scroll = new ScrollView(this);
        scroll.setId(R.id.learning_path_scroll);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        map = new MapLayout(this);
        scroll.addView(map, new ScrollView.LayoutParams(-1, -2));
        column.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        safeArea = new FrameLayout(this);
        safeArea.setBackgroundColor(PAPER);
        safeArea.addView(column, new FrameLayout.LayoutParams(-1, -1));
        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        getWindow().setStatusBarColor(PAPER);
        getWindow().setNavigationBarColor(PAPER);
        safeArea.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        setContentView(safeArea);
        safeArea.requestApplyInsets();
        positionInitialMap(state);
    }

    private void positionInitialMap(Bundle state) {
        final int savedScroll = state == null ? -1 : state.getInt(SCROLL_STATE, -1);
        scroll.getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override public void onGlobalLayout() {
                        if (map.getWidth() == 0 || scroll.getHeight() == 0) return;
                        scroll.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        if (savedScroll >= 0) {
                            scroll.scrollTo(0, savedScroll);
                            return;
                        }
                        // Keep the current node and earlier route visible on short screens.
                        float activeBottom = (nodeY(learning.currentLevel()) + 58f)
                                * map.scale;
                        if (geometryMissions() || activeBottom > scroll.getHeight()) {
                            float position = hiddenShapeCourse() ? .5f : .73f;
                            int offset = Math.round(nodeY(learning.currentLevel())
                                    * map.scale - scroll.getHeight() * position);
                            scroll.scrollTo(0, Math.max(0, offset));
                        }
                    }
                });
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        if (scroll != null) state.putInt(SCROLL_STATE, scroll.getScrollY());
        super.onSaveInstanceState(state);
    }

    @Override protected void onResume() {
        super.onResume();
        launching = false;
        learning = createLearningStore();
        int active = learning.currentLevel();
        mapAction = !learning.hasSession(active) ? "MULAI"
                : learning.isSessionComplete(active) ? "ULANGI" : "LANJUT";
        motionReduced = reducedMotion();
        if (map.bima != null) map.bima.resume(motionReduced);
        if (map.raka != null) map.raka.resume(motionReduced);
        if (useTariOnMap()) {
            if (tari == null) tari = TariMapArtwork.load(getAssets());
        } else if (marbleCourse()) {
            if (happyBara == null) happyBara = BaraClip.load(this, "bara_senang.bin");
        } else if (nara == null && !sackRaceCourse() && !hiddenShapeCourse() && !engklekCourse()) {
            nara = new NaraRenderer();
        }
        if (map != null) map.surface.setRunning(true);
        if (map != null) map.refreshDescriptions();
        if (header != null) header.surface.invalidate();
    }

    @Override protected void onPause() {
        if (map.bima != null) map.bima.pause();
        if (map.raka != null) map.raka.pause();
        if (map != null) map.surface.setRunning(false);
        if (levelPopover != null && levelPopover.isDismissing()) {
            removeLevelPopover(levelPopover, false);
        }
        super.onPause();
    }

    @Override protected void onStop() {
        releaseMapArtwork();
        super.onStop();
    }

    @Override protected void onDestroy() {
        if (map != null) map.surface.setRunning(false);
        removeLevelPopover(levelPopover, false);
        releaseMapArtwork();
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        if (levelPopover != null) {
            closeLevelPopover(true, null);
        } else {
            super.onBackPressed();
        }
    }

    private void releaseMapArtwork() {
        happyBara = null;
        if (map != null && map.bima != null) map.bima.releaseArtwork();
        if (map != null && map.raka != null) map.raka.releaseArtwork();
        if (tari != null) {
            tari.close();
            tari = null;
        }
        if (nara != null) {
            nara.release();
            nara = null;
        }
    }

    private boolean reducedMotion() {
        try {
            return Settings.Global.getFloat(getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private float nodeX(int index) {
        float lane = hiddenShapeCourse() ? 1f - NODE_X[index] : NODE_X[index];
        return 16f + (DESIGN_WIDTH - 32f) * lane;
    }

    private float nodeY(int index) {
        // Sisakan tempat untuk gelembung aksi di atas misi terakhir.
        return MAP_TOP + (geometryMissions() ? 86f : 110f) + nodeStep() * (levelCount() - 1 - index);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void launchLesson(int level) {
        if (launching || isFinishing() || !learning.isUnlocked(level)
                || levelPopover == null || levelPopover.isDismissing()) return;
        launching = true;
        closeLevelPopover(false, () -> {
            if (isFinishing() || isDestroyed()) return;
            if (!(preparationCourse() && level == 0) && learning.isCompleted(level)
                    && (!learning.hasSession(level) || learning.isSessionComplete(level))) {
                learning.restartSession(level);
            }
            startActivity(lessonIntent(level));
        });
    }

    private String spokenStage(int index) {
        String caption = geometryMissions() ? progressCaption(index) : "Level " + (index + 1);
        return caption + ". " + levelTitle(index);
    }

    private void showLevel(int index) {
        if (launching || isFinishing() || levelPopover != null) return;
        boolean unlocked = learning.isUnlocked(index);
        MapButton trigger = map.nodes[index];
        String stage = levelTitle(index);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        TextView title = label(stage, 22, unlocked ? ThemeColor.current().title : DakonArtwork.INK, true);
        if (Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        card.addView(title, new LinearLayout.LayoutParams(-1, -2));
        TextView number = label(showNodeLabels() ? progressCaption(index)
                        : "Pelajaran " + (index + 1) + " dari " + levelCount(),
                15, unlocked ? ThemeColor.current().note : 0xFF61675E, false);
        LinearLayout.LayoutParams numberParams = new LinearLayout.LayoutParams(-1, -2);
        numberParams.topMargin = dp(5);
        card.addView(number, numberParams);
        String description = levelDescription(index);
        if (unlocked && description != null && !description.isEmpty()) {
            TextView desc = label(description, 15, 0xFF61675E, false);
            LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(-1, -2);
            descParams.topMargin = dp(10);
            card.addView(desc, descParams);
        }

        String action = "Mulai";
        if (geometryMissions() && unlocked) {
            if (learning.hasSession(index) && !learning.isSessionComplete(index)) action = "Lanjut";
            else if (learning.isCompleted(index)) action = "Ulangi";
        }
        MainButton start = unlocked ? new MainButton(this, action, () -> launchLesson(index)) : null;
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(-1, -2);
        actionParams.topMargin = dp(14);
        if (start != null) {
            card.addView(start, actionParams);
        } else {
            TextView hint = label(lockedLevelMessage(index), 14, 0xFF61675E, false);
            card.addView(hint, actionParams);
        }

        boolean current = index == learning.currentLevel();
        int halfTouchHeight = trigger.getHeight() / 2;
        int nodeTop = Math.max(halfTouchHeight, Math.round((current ? 44f : 32f) * map.scale));
        int nodeBottom = Math.max(halfTouchHeight, Math.round((current ? 50f : 40f) * map.scale));
        int nodeMargin = dp(6);
        trigger.requestRectangleOnScreen(new Rect(0, halfTouchHeight - nodeTop - nodeMargin,
                trigger.getWidth(), halfTouchHeight + nodeBottom + nodeMargin), true);
        LevelPopover popover = new LevelPopover(this, trigger, card, unlocked, nodeTop, nodeBottom,
                motionReduced);
        if (Build.VERSION.SDK_INT >= 28) popover.setAccessibilityPaneTitle(stage);
        popover.setOnClickListener(view -> closeLevelPopover(true, null));
        popover.setFocusable(true);
        pathFocusability = column.getDescendantFocusability();
        column.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        column.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        levelPopover = popover;
        safeArea.addView(popover, new FrameLayout.LayoutParams(-1, -1));
        map.surface.setActionCueVisible(false, true);
        if (!popover.isInTouchMode()) {
            if (start != null) start.requestFocus();
            else popover.requestFocus();
        }
    }

    private void closeLevelPopover(boolean restoreFocus, Runnable next) {
        LevelPopover popover = levelPopover;
        if (popover == null) return;
        popover.dismiss(motionReduced, () -> {
            if (levelPopover != popover) return;
            removeLevelPopover(popover, restoreFocus);
            if (next != null) next.run();
        });
    }

    private void removeLevelPopover(LevelPopover popover, boolean restoreFocus) {
        if (popover == null || popover != levelPopover) return;
        levelPopover = null;
        safeArea.removeView(popover);
        column.setDescendantFocusability(pathFocusability);
        column.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        map.surface.setActionCueVisible(!launching, restoreFocus);
        if (restoreFocus && !popover.anchor().isInTouchMode()) popover.anchor().requestFocus();
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setTypeface(font);
        text.setFontVariationSettings("'wght' " + (bold ? 850 : 650));
        text.setIncludeFontPadding(false);
        text.setLineSpacing(dp(2), 1f);
        return text;
    }

    /** Real Buttons provide touch, keyboard, and screen-reader semantics over the Canvas. */
    private final class MapButton extends Button {
        private final View drawing;

        MapButton(Context context, View drawing, String text, String description) {
            super(context);
            this.drawing = drawing;
            setText(text);
            setContentDescription(description);
            setTextColor(Color.TRANSPARENT);
            setBackgroundColor(Color.TRANSPARENT);
            setStateListAnimator(null);
            setElevation(0f);
            setAllCaps(false);
            setMinWidth(0);
            setMinHeight(0);
            setMinimumWidth(0);
            setMinimumHeight(0);
            setPadding(0, 0, 0, 0);
        }

        @Override protected void drawableStateChanged() {
            super.drawableStateChanged();
            if (drawing != null) drawing.invalidate();
        }
    }

    private final class HeaderLayout extends FrameLayout {
        final HeaderSurface surface;
        final MapButton back;
        float scale;

        HeaderLayout(Context context) {
            super(context);
            surface = new HeaderSurface(context);
            addView(surface);
            back = new MapButton(context, surface, "Kembali", "Kembali ke pilihan permainan");
            back.setId(R.id.learning_path_back);
            GameAudio.onClick(back, () -> {
                if (!launching) {
                    launching = true;
                    finish();
                }
            });
            addView(back);
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            scale = width / DESIGN_WIDTH;
            int height = Math.max(dp(56), Math.round(HEADER_HEIGHT * scale));
            setMeasuredDimension(width, height);
            surface.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
            int touch = Math.max(dp(48), Math.round(48f * scale));
            back.measure(MeasureSpec.makeMeasureSpec(touch, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(touch, MeasureSpec.EXACTLY));
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            surface.layout(0, 0, getMeasuredWidth(), getMeasuredHeight());
            int x = Math.round(38f * scale - back.getMeasuredWidth() * .5f);
            int y = Math.round(39f * scale - back.getMeasuredHeight() * .5f);
            back.layout(x, y, x + back.getMeasuredWidth(), y + back.getMeasuredHeight());
        }
    }

    private final class HeaderSurface extends View {
        private final DakonArtwork art;
        private final WelcomeIcons icons;
        private final PetakUmpetArtwork hiddenShapes;

        HeaderSurface(Context context) {
            super(context);
            art = new DakonArtwork(context, font);
            icons = new WelcomeIcons(art);
            hiddenShapes = new PetakUmpetArtwork(context, font);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (header == null || header.scale <= 0f) return;
            canvas.save();
            canvas.translate(0, (getHeight() - HEADER_HEIGHT * header.scale) * .5f);
            canvas.scale(header.scale, header.scale);
            if (header.back.isPressed()) art.round(canvas, 14, 15, 48, 48, 13, 0xFFF1F1F1);
            art.stroke(DakonArtwork.INK, 3f);
            canvas.drawLine(42, 31, 34, 39, art.paint);
            canvas.drawLine(34, 39, 42, 47, art.paint);
            art.text(canvas, courseTitle(), 76, 48, 23, 900, DakonArtwork.INK, false);
            drawMiniBoard(canvas);
            drawBanner(canvas);
            if (header.back.isFocused()) {
                art.stroke(DakonArtwork.BLUE, 2.5f);
                canvas.drawRoundRect(14, 15, 62, 63, 13, 13, art.paint);
            }
            canvas.restore();
            art.stroke(LINE, Math.max(1f, header.scale * 1.5f));
            float divider = 78f * header.scale;
            canvas.drawLine(0, divider, getWidth(), divider, art.paint);
        }

        private void drawBanner(Canvas canvas) {
            int active = learning.currentLevel();
            art.round(canvas, 16, 98, 370, 98, 15, ThemeColor.current().edge);
            art.round(canvas, 16, 94, 370, 98, 15, ThemeColor.current().face);
            art.text(canvas, progressCaption(active),
                    34, 121, 12, 900, ThemeColor.current().caption, false);
            art.text(canvas, levelTitle(active), 34, 150, 22, 900, Color.WHITE, false);
            art.text(canvas, levelSubtitle(active), 34, 174, 15, 800, Color.WHITE, false);
        }

        private void drawMiniBoard(Canvas canvas) {
            if (engklekCourse()) {
                EngklekUi.drawNetIcon(canvas, 350, 48);
                return;
            }
            if (marbleCourse()) {
                canvas.save();
                canvas.translate(359f, 39f);
                canvas.scale(.65f, .65f);
                icons.marbleAngle(canvas);
                canvas.restore();
                return;
            }
            if (hiddenShapeCourse()) {
                hiddenShapes.icon(canvas, 357f, 61f, .48f);
                return;
            }
            if (sackRaceCourse()) {
                SackRacerArtwork.drawEmptySack(canvas, 359f, 55f, .84f);
                return;
            }
            canvas.save();
            canvas.translate(359f, 39f);
            canvas.rotate(-9f);
            canvas.scale(.48f, .48f);
            icons.dakon(canvas);
            canvas.restore();
        }
    }

    private final class MapLayout extends FrameLayout {
        final MapSurface surface;
        final MovingPart[] moving;
        final BimaMapView bima;
        final RakaMapView raka;
        final MapButton[] nodes = new MapButton[levelCount()];
        float scale;

        MapLayout(Context context) {
            super(context);
            setBackgroundColor(PAPER);
            surface = new MapSurface(context);
            addView(surface);
            boolean ownCharacter = !sackRaceCourse() && !hiddenShapeCourse();
            moving = new MovingPart[ownCharacter ? 2 : 1];
            for (int index = 0; index < moving.length; index++) {
                moving[index] = new MovingPart(context, index == 1);
                addView(moving[index]);
            }
            bima = sackRaceCourse() ? new BimaMapView(context) : null;
            if (bima != null) addView(bima);
            raka = hiddenShapeCourse() ? new RakaMapView(context) : null;
            if (raka != null) addView(raka);
            for (int index = 0; index < nodes.length; index++) {
                final int material = index;
                MapButton node = new MapButton(context, surface,
                        levelTitle(index), nodeDescription(index));
                node.setId(4110 + index);
                GameAudio.onClick(node, () -> showLevel(material));
                nodes[index] = node;
                addView(node);
            }
            for (int index = 0; index < nodes.length; index++) {
                if (index > 0) nodes[index].setNextFocusDownId(nodes[index - 1].getId());
                if (index + 1 < nodes.length) {
                    nodes[index].setNextFocusUpId(nodes[index + 1].getId());
                    nodes[index].setNextFocusForwardId(nodes[index + 1].getId());
                }
            }
            nodes[nodes.length - 1].setNextFocusUpId(R.id.learning_path_back);
            header.back.setNextFocusDownId(nodes[nodes.length - 1].getId());
            header.back.setNextFocusForwardId(nodes[0].getId());
        }

        private String nodeDescription(int index) {
            String unit = geometryMissions() ? "misi" : "level";
            String status = !playableLevel(index) ? "Belum tersedia."
                    : learning.isCompleted(index) ? "Selesai. Ulangi " + unit + "."
                    : learning.isUnlocked(index) ? "Buka " + unit + "." : "Terkunci.";
            return spokenStage(index)
                    + ". " + levelSubtitle(index) + ". " + status;
        }

        void refreshDescriptions() {
            for (int index = 0; index < nodes.length; index++) {
                nodes[index].setContentDescription(nodeDescription(index));
            }
            surface.setContentDescription("Jalur " + courseTitle() + ". " + spokenStage(learning.currentLevel()));
            requestLayout(); // gelembung ikut pindah saat level bertambah
            surface.invalidate();
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            scale = width / DESIGN_WIDTH;
            int height = Math.round(contentHeight() * scale);
            setMeasuredDimension(width, height);
            surface.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
            for (MovingPart part : moving) {
                part.place(scale);
                part.measure(MeasureSpec.makeMeasureSpec(part.spot.width(), MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(part.spot.height(), MeasureSpec.EXACTLY));
            }
            if (bima != null) {
                int imageWidth = Math.round(BimaMapView.WIDTH * scale);
                int imageHeight = Math.round(imageWidth / BimaMapView.ASPECT);
                bima.measure(MeasureSpec.makeMeasureSpec(imageWidth, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(imageHeight, MeasureSpec.EXACTLY));
            }
            if (raka != null) {
                raka.measure(MeasureSpec.makeMeasureSpec(Math.round(RakaMapView.WIDTH * scale), MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(Math.round(RakaMapView.HEIGHT * scale), MeasureSpec.EXACTLY));
            }
            int touchWidth = Math.max(dp(48), Math.round(NODE_WIDTH * scale));
            int touchHeight = Math.max(dp(48), Math.round(NODE_HEIGHT * scale));
            for (MapButton node : nodes) {
                node.measure(MeasureSpec.makeMeasureSpec(touchWidth, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(touchHeight, MeasureSpec.EXACTLY));
            }
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            surface.layout(0, 0, getMeasuredWidth(), getMeasuredHeight());
            for (MovingPart part : moving) {
                part.layout(part.spot.left, part.spot.top, part.spot.right, part.spot.bottom);
            }
            if (bima != null) {
                int rightEdge = Math.round((DESIGN_WIDTH - 16f) * scale);
                int y = Math.round(159f * scale);
                bima.layout(rightEdge - bima.getMeasuredWidth(), y, rightEdge, y + bima.getMeasuredHeight());
            }
            if (raka != null) {
                float midX = (nodeX(1) + nodeX(2)) * .5f;
                float midY = learning.currentLevel() >= 3 ? nodeY(3) : (nodeY(1) + nodeY(2)) * .5f;
                float labelGap = showNodeLabels() ? 24f : 0f;
                int rightEdge = Math.round((midX - RakaMapView.RIGHT_GAP - labelGap) * scale);
                int y = Math.round(midY * scale - raka.getMeasuredHeight() * .5f);
                raka.layout(rightEdge - raka.getMeasuredWidth(), y, rightEdge, y + raka.getMeasuredHeight());
            }
            for (int index = 0; index < nodes.length; index++) {
                MapButton node = nodes[index];
                int x = Math.round(nodeX(index) * scale - node.getMeasuredWidth() * .5f);
                int y = Math.round(nodeY(index) * scale - node.getMeasuredHeight() * .5f);
                node.layout(x, y, x + node.getMeasuredWidth(), y + node.getMeasuredHeight());
            }
        }

    }

    /** Jendela kecil di atas peta: hanya bagian ini yang digambar ulang saat bergerak. */
    private final class MovingPart extends View {
        final Rect spot = new Rect();
        private final boolean character;

        MovingPart(Context context, boolean character) {
            super(context);
            this.character = character;
            if (!hiddenShapeCourse()) setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void place(float scale) {
            RectF area = new RectF();
            float x = nodeX(learning.currentLevel());
            float y = nodeY(learning.currentLevel());
            if (!character) area.set(x - 40f, y - 82f, x + 40f, y - 40f);
            else if (engklekCourse()) area.set(surface().engklekBounds);
            else if (useTariOnMap()) area.set(surface().tariBounds);
            else if (marbleCourse()) area.set(213f, MAP_TOP + 169f, 374f, MAP_TOP + 329f);
            else area.set(225f, MAP_TOP + 185f, 355f, nodeY(0) + 25f);
            spot.set((int) Math.floor(area.left * scale), (int) Math.floor(area.top * scale),
                    (int) Math.ceil(area.right * scale), (int) Math.ceil(area.bottom * scale));
        }

        private MapSurface surface() { return ((MapLayout) getParent()).surface; }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            long elapsed = SystemClock.uptimeMillis() - animationEpoch;
            canvas.drawColor(PAPER);
            canvas.translate(-getLeft(), -getTop());
            surface().drawScene(canvas, elapsed, true);
            if (!surface().running || !isShown() || motionReduced) return;
            if (character) postInvalidateOnAnimation();
            else if (surface().cueScale > .005f) {
                long beat = elapsed % CUE_MILLIS;
                if (beat < CUE_LIFT_MILLIS) postInvalidateOnAnimation();
                else postInvalidateDelayed(CUE_MILLIS - beat);
            }
        }
    }

    private final class MapSurface extends View {
        private final DakonArtwork art;
        private final Path route = new Path();
        private final Path star = new Path();
        private final Path bubble = new Path();
        private final RectF naraBounds = new RectF(243.5f, MAP_TOP + 193f,
                343.5f, MAP_TOP + 305f);
        private final RectF tariBounds = new RectF(225.2f, MAP_TOP + 157f,
                316.8f, MAP_TOP + 325f);
        private final EngklekMapArtwork hopper = engklekCourse() ? new EngklekMapArtwork() : null;
        private final RectF engklekBounds = new RectF(201f, nodeY(0) - 373f, 385f, nodeY(0) - 137f);
        private boolean running;
        private float cueScale = 1f;
        private ValueAnimator cueAnimator;

        MapSurface(Context context) {
            super(context);
            art = new DakonArtwork(context, font);
            if (!hiddenShapeCourse()) setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            setContentDescription((geometryMissions() ? "Peta misi " : "Peta level ")
                    + courseTitle() + ". " + spokenStage(learning.currentLevel()) + ".");
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
            if (Build.VERSION.SDK_INT >= 28) setAccessibilityHeading(true);
            route.moveTo(nodeX(0), nodeY(0));
            for (int index = 1; index < levelCount(); index++) {
                float middle = (nodeY(index - 1) + nodeY(index)) * .5f;
                route.cubicTo(nodeX(index - 1), middle, nodeX(index), middle,
                        nodeX(index), nodeY(index));
            }
            for (int point = 0; point < 10; point++) {
                double angle = -Math.PI * .5 + point * Math.PI / 5;
                float radius = point % 2 == 0 ? 15.5f : 6.8f;
                float x = (float) Math.cos(angle) * radius;
                float y = (float) Math.sin(angle) * radius;
                if (point == 0) star.moveTo(x, y);
                else star.lineTo(x, y);
            }
            star.close();
            bubble.addRoundRect(-32, 0, 32, 24, 8, 8, Path.Direction.CW);
            Path tip = new Path();
            tip.moveTo(-6, 23);
            tip.lineTo(0, 29);
            tip.lineTo(6, 23);
            tip.close();
            bubble.op(tip, Path.Op.UNION);
        }

        @Override public void invalidate() {
            super.invalidate();
            if (map == null) return;
            for (MovingPart part : map.moving) part.invalidate();
        }

        void setRunning(boolean value) {
            running = value;
            setActionCueVisible(levelPopover == null && !launching, false);
        }

        void setActionCueVisible(boolean visible, boolean animate) {
            if (cueAnimator != null) {
                cueAnimator.cancel();
                cueAnimator = null;
            }
            float target = visible ? 1f : 0f;
            if (!animate || motionReduced || !running || !isShown() || cueScale == target) {
                cueScale = target;
                invalidate();
                return;
            }
            cueAnimator = ValueAnimator.ofFloat(cueScale, target);
            cueAnimator.setDuration(visible ? 210L : 160L);
            cueAnimator.setInterpolator(visible
                    ? new OvershootInterpolator(1.2f) : new DecelerateInterpolator());
            cueAnimator.addUpdateListener(animation -> {
                cueScale = (float) animation.getAnimatedValue();
                map.moving[0].invalidate();
            });
            cueAnimator.start();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (map == null || map.scale <= 0f) return;
            drawScene(canvas, 0L, false);
        }

        /** moving = false: hanya bagian yang diam. */
        void drawScene(Canvas canvas, long elapsed, boolean moving) {
            canvas.save();
            canvas.scale(map.scale, map.scale);
            canvas.save();
            canvas.translate(0, 2f);
            art.stroke(0xFFB8D3DF, 13f);
            canvas.drawPath(route, art.paint);
            canvas.restore();
            art.stroke(0xFFD4EAF4, 11f);
            canvas.drawPath(route, art.paint);
            for (int index = 0; index < levelCount(); index++) drawNode(canvas, index, elapsed, moving);
            if (moving) drawCharacter(canvas, elapsed);
            canvas.restore();
        }

        private void drawCharacter(Canvas canvas, long elapsed) {
            if (hopper != null) {
                hopper.draw(canvas, engklekBounds, elapsed, motionReduced);
            } else if (useTariOnMap()) {
                if (tari != null) tari.draw(canvas, tariBounds, elapsed, motionReduced);
            } else if (marbleCourse() && happyBara != null) {
                canvas.save();
                canvas.translate(naraBounds.centerX(), naraBounds.centerY());
                canvas.translate(-80f, -80f);
                happyBara.draw(canvas, motionReduced ? 0 : (int)(elapsed % happyBara.duration), 1f);
                canvas.restore();
            } else if (!sackRaceCourse() && !hiddenShapeCourse()) {
                if (nara != null) nara.draw(canvas, naraBounds, elapsed, motionReduced);
                if (!marbleCourse()) {
                    canvas.save();
                    canvas.translate(303f, nodeY(0) - 59f);
                    canvas.scale(-1f, 1f);
                    WelcomeCharacterArtwork.drawMapTari(canvas, .73f, elapsed / 1000f, motionReduced);
                    canvas.restore();
                }
            }
        }

        private void drawNode(Canvas canvas, int index, long elapsed, boolean moving) {
            float x = nodeX(index);
            float y = nodeY(index);
            boolean current = index == learning.currentLevel();
            boolean completed = learning.isCompleted(index);
            boolean unlocked = learning.isUnlocked(index);
            float pressed = map.nodes[index].isPressed() ? 6f : 0f;
            if (current) {
                art.stroke(LINE, 6f);
                canvas.drawOval(x - 47, y - 41, x + 47, y + 47, art.paint);
                if (moving) drawStartBubble(canvas, x, y - 73f, elapsed);
            }
            art.fill(unlocked ? ThemeColor.current().edge : NODE_EDGE);
            canvas.drawOval(x - NODE_WIDTH / 2, y - NODE_HEIGHT / 2 + 8,
                    x + NODE_WIDTH / 2, y + NODE_HEIGHT / 2 + 8, art.paint);
            art.fill(unlocked ? ThemeColor.current().face : NODE_FACE);
            canvas.drawOval(x - NODE_WIDTH / 2, y - NODE_HEIGHT / 2 + pressed,
                    x + NODE_WIDTH / 2, y + NODE_HEIGHT / 2 + pressed, art.paint);
            canvas.save();
            canvas.translate(x, y + pressed);
            if (completed) {
                art.stroke(Color.WHITE, 4f);
                canvas.drawLine(-10, 0, -3, 7, art.paint);
                canvas.drawLine(-3, 7, 12, -8, art.paint);
            } else if (unlocked) {
                if (preparationCourse() && index == 0) {
                    art.stroke(Color.WHITE, 3f);
                    canvas.drawRoundRect(-15, -10, 15, 11, 3, 3, art.paint);
                    canvas.drawLine(0, -10, 0, 11, art.paint);
                } else {
                    art.fill(Color.WHITE);
                    canvas.drawPath(star, art.paint);
                }
            } else MapPadlockArtwork.draw(canvas, 0, 0, 32f, LOCK_INK, NODE_FACE);
            canvas.restore();
            if (showNodeLabels()) {
                art.text(canvas, levelTitle(index), x, y + 58f, index == 0 ? 14 : 15,
                        850, DakonArtwork.INK, true);
                art.text(canvas, levelSubtitle(index), x, y + 76f, 11, 700, MUTED, true);
            }
            if (map.nodes[index].isFocused()) {
                art.stroke(DakonArtwork.BLUE, 3f);
                canvas.drawOval(x - 43, y - 37, x + 43, y + 45, art.paint);
            }
        }

        private void drawStartBubble(Canvas canvas, float x, float top, long elapsed) {
            if (cueScale <= .005f) return;
            float phase = elapsed % CUE_MILLIS / (float) CUE_LIFT_MILLIS;
            float lift = motionReduced || phase >= 1f ? 0f
                    : 1.7f * (1f - (float) Math.cos(phase * Math.PI * 2))
                            * Math.min(cueScale, 1f);
            int frame = canvas.save();
            canvas.translate(x, top - lift);
            canvas.scale(cueScale, cueScale, 0, 29);
            art.fill(PAPER);
            canvas.drawPath(bubble, art.paint);
            art.stroke(LINE, 2f);
            canvas.drawPath(bubble, art.paint);
            art.text(canvas, mapAction, 0, 17, 12, 900, ThemeColor.current().ink, true);
            canvas.restoreToCount(frame);
        }
    }
}
