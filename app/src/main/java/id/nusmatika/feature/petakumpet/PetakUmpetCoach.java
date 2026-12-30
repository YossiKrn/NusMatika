package id.nusmatika.feature.petakumpet;

import id.nusmatika.core.karakter.RakaMapView;
import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.ui.ThemeColor;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Ilustrasi dan teks punya ruang sendiri sehingga tidak menutupi sasaran di arena. */
final class PetakUmpetCoach extends LinearLayout {
    private final RakaMapView raka;
    private final TextView words;

    PetakUmpetCoach(Context context, GameUi ui) {
        super(context);
        setGravity(Gravity.CENTER_VERTICAL);
        raka = new RakaMapView(context);
        addView(raka, new LayoutParams(ui.dp(64), ui.dp(90)));
        ThemeColor theme = ThemeColor.current();
        LinearLayout bubble = new LinearLayout(context);
        bubble.setOrientation(VERTICAL);
        bubble.setPadding(ui.dp(13), ui.dp(9), ui.dp(13), ui.dp(11));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(theme.panel());
        shape.setStroke(ui.dp(1), theme.border);
        shape.setCornerRadius(ui.dp(18));
        bubble.setBackground(shape);
        TextView name = ui.text("Raka", 14, true);
        name.setTextColor(theme.detail());
        bubble.addView(name);
        words = ui.text("", 16, false);
        words.setTextColor(theme.heading());
        words.setLineSpacing(ui.dp(1), 1);
        words.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        bubble.addView(words);
        LayoutParams p = new LayoutParams(0, -2, 1);
        p.leftMargin = ui.dp(10);
        addView(bubble, p);
    }

    void show(String text) { words.setText(text); }
    void resume(boolean reduced) { raka.resume(reduced); }
    void pause() { raka.pause(); }
    void release() { raka.releaseArtwork(); }
}
