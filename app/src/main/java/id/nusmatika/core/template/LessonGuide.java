package id.nusmatika.core.template;

import android.content.res.Configuration;
import android.graphics.Canvas;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import id.nusmatika.core.karakter.LessonCharacter;
import id.nusmatika.core.ui.GameStyle;

/** Satu baris yang mengikuti tinggi isi petunjuk, terpisah dari bidang sentuh papan. */
final class LessonGuide extends LinearLayout {
    final TextView words;
    final View portrait;
    private final GuideBubble bubble = new GuideBubble();
    private final float unit;

    LessonGuide(GameUi ui, LessonCharacter.Artwork character, String text) {
        super(ui.context);
        Configuration config = getResources().getConfiguration();
        unit = getResources().getDisplayMetrics().density;
        int height = LessonLayout.portraitHeight(config.screenWidthDp, config.screenHeightDp, config.fontScale);
        int width = LessonLayout.portraitWidth(height, character.who == LessonCharacter.BARA);
        setWillNotDraw(false);
        setGravity(Gravity.CENTER_VERTICAL);
        setPadding(0, ui.dp(1), ui.dp(1), ui.dp(1));
        portrait = character.portrait(ui.context);
        addView(portrait, new LayoutParams(ui.dp(width), ui.dp(height)));
        words = ui.text(text, GameStyle.WRITING, false);
        words.setGravity(Gravity.CENTER_VERTICAL);
        words.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        int inset = ui.dp(LessonLayout.INSET);
        words.setPadding(inset, ui.dp(8), inset, ui.dp(8));
        words.setMinHeight(ui.dp(48));
        LayoutParams beside = new LayoutParams(0, -2, 1);
        beside.leftMargin = ui.dp(LessonLayout.GAP);
        addView(words, beside);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        bubble.draw(canvas, words.getLeft(), words.getTop(), words.getRight(), words.getBottom(), unit);
    }
}
