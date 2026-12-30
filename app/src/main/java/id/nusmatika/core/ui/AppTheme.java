package id.nusmatika.core.ui;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.View;
import android.view.Window;

/** Palet antarmuka NusMatika. Warna aksen dipilih terpisah dari terang dan gelap. */
public final class AppTheme {
    private static final String DARK = "dark";
    private static boolean dark;

    private AppTheme() { }

    static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("nusmatika-pengaturan", Context.MODE_PRIVATE);
    }

    public static void load(Context context) {
        dark = preferences(context).getBoolean(DARK, false);
        ThemeColor.load(context);
    }

    public static boolean dark() { return dark; }

    public static void setDark(Context context, boolean enabled) {
        dark = enabled;
        preferences(context).edit().putBoolean(DARK, enabled).apply();
    }

    public static int pick(int light, int night) { return dark ? night : light; }
    public static int background() { return pick(Color.WHITE, 0xFF12212F); }
    public static int surface() { return pick(Color.WHITE, 0xFF203447); }
    public static int field() { return pick(GameStyle.PAPER, 0xFF1C3041); }
    public static int line() { return pick(GameStyle.LINE, 0xFF3B5266); }
    public static int text() { return pick(GameStyle.INK, 0xFFF4F8FE); }
    public static int muted() { return pick(GameStyle.MUTED, 0xFFB3C6D7); }
    public static int hint() { return pick(GameStyle.HINT, 0xFFA5BBCE); }
    public static int icon() { return pick(GameStyle.CLOSE, 0xFFC0D3E2); }

    public static int dialog() {
        return pick(android.R.style.Theme_Material_Light_Dialog_Alert,
                android.R.style.Theme_Material_Dialog_Alert);
    }

    public static void applyWindow(Activity activity) {
        Window window = activity.getWindow();
        if (Build.VERSION.SDK_INT >= 30) window.setDecorFitsSystemWindows(false);
        window.setBackgroundDrawable(new ColorDrawable(background()));
        window.setStatusBarColor(background());
        window.setNavigationBarColor(background());
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        if (!dark) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        window.getDecorView().setSystemUiVisibility(flags);
    }
}
