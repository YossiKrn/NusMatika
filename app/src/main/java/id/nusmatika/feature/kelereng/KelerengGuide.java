package id.nusmatika.feature.kelereng;

import id.nusmatika.core.karakter.BaraTutor;
import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.ui.GameStyle;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Bara dan satu langkah berikutnya, untuk Nirokke yang dipandu. */
final class KelerengGuide extends LinearLayout {
    private final BaraTutor bara;
    private final TextView words;
    private final View face;
    private int mood = BaraTutor.LISTEN;

    KelerengGuide(Context context, GameUi ui) {
        super(context);
        setGravity(Gravity.CENTER_VERTICAL);
        bara = new BaraTutor(context);
        face = new View(context) {
            private final RectF bounds = new RectF();
            @Override protected void onDraw(Canvas canvas) {
                boolean reduced = !ValueAnimator.areAnimatorsEnabled();
                bounds.set(0, 0, getWidth(), getHeight());
                bara.draw(canvas, bounds, SystemClock.uptimeMillis(), reduced, mood);
                if (!reduced) postInvalidateOnAnimation();
            }
        };
        face.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        addView(face, new LayoutParams(ui.dp(72), ui.dp(72)));
        words = ui.text("", GameStyle.WRITING, true);
        words.setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
        LayoutParams beside = new LayoutParams(0, -2, 1);
        beside.leftMargin = ui.dp(10);
        addView(words, beside);
    }

    void say(String text, int expression) {
        mood = expression;
        words.setText(text);
        face.invalidate();
    }
}
