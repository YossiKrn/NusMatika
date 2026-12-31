package id.nusmatika.feature.awal;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.PaintDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.template.HintSheet;
import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.GameAudio;
import id.nusmatika.core.ui.MainButton;
import id.nusmatika.core.ui.ThemeColor;
import id.nusmatika.feature.awal.SettingsIcon.Kind;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

/** Pengaturan berlaku langsung dan tersimpan di perangkat. */
public final class SettingsActivity extends Activity {
    private GameUi ui;
    private HintSheet sheet;
    private LinearLayout body;
    private TextView title;
    private ImageButton back;
    private MenuBara bara;
    private SettingsPage page;
    private ScrollView scroll;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        ui = new GameUi(this);
        sheet = new HintSheet(this, true);
        FrameLayout root = new FrameLayout(this);
        page = new SettingsPage(this);
        root.addView(page, MATCH_PARENT, MATCH_PARENT);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                applyInsets(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                applyInsets(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        page.addView(header(), MATCH_PARENT, ui.dp(66));
        scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        body = column();
        int side = Math.max(ui.dp(16), (getResources().getDisplayMetrics().widthPixels - ui.dp(500)) / 2);
        body.setPadding(side, 0, side, ui.dp(24));
        scroll.addView(body, new ScrollView.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
        page.addView(scroll, new LinearLayout.LayoutParams(MATCH_PARENT, 0, 1));

        // Bara tetap hidup di depan lapisan warna yang sedang berganti.
        FrameLayout.LayoutParams mascot = new FrameLayout.LayoutParams(ui.dp(54), ui.dp(50),
                Gravity.END | Gravity.TOP);
        mascot.topMargin = ui.dp(8);
        mascot.setMarginEnd(ui.dp(10));
        bara = new MenuBara(this);
        root.addView(bara, mascot);
        setContentView(root);
        render();
        root.requestApplyInsets();
    }

    private void applyInsets(int left, int top, int right, int bottom) {
        page.setPadding(left, top, right, bottom);
        bara.setTranslationY(top);
        bara.setTranslationX(page.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? left : -right);
    }

    private FrameLayout header() {
        FrameLayout header = new FrameLayout(this);
        title = ui.text("Pengaturan", 23, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(ui.dp(62), 0, ui.dp(62), 0);
        title.setAutoSizeTextTypeUniformWithConfiguration(16, 23, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
        header.addView(title, MATCH_PARENT, MATCH_PARENT);
        back = new ImageButton(this);
        back.setImageDrawable(new SettingsIcon(Kind.BACK, ui.dp(30)));
        back.setContentDescription("Kembali");
        back.setBackgroundResource(android.R.drawable.list_selector_background);
        GameAudio.onClick(back, this::finish);
        header.addView(back, new FrameLayout.LayoutParams(ui.dp(60), ui.dp(54),
                Gravity.START | Gravity.CENTER_VERTICAL));
        return header;
    }

    private void render() {
        int position = scroll.getScrollY();
        AppTheme.applyWindow(this);
        // Biarkan warna halaman ikut menyapu area di belakang ikon sistem.
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        page.setBackgroundColor(AppTheme.background());
        title.setTextColor(AppTheme.text());
        bara.syncTheme();
        back.invalidate();
        body.removeAllViews();

        section("Suara");
        LinearLayout sounds = card();
        sound(sounds, Kind.MUSIC, "Musik latar", "", GameAudio.Channel.MUSIC);
        sound(sounds, Kind.TAP, "Suara tombol", "", GameAudio.Channel.BUTTONS);
        sound(sounds, Kind.STAR, "Efek suara", "Saat jawaban benar atau salah", GameAudio.Channel.EFFECTS);
        sound(sounds, Kind.SPEAKER, "Panduan suara", "Bacakan petunjuk permainan", GameAudio.Channel.GUIDE);

        section("Tema");
        body.addView(ui.row(
                choice("Terang", Kind.SUN, ThemeColor.current(), !AppTheme.dark(), v -> setDark(false, v)),
                choice("Gelap", Kind.MOON, ThemeColor.current(), AppTheme.dark(), v -> setDark(true, v))));

        section("Warna aksen");
        ThemeColor[] colors = ThemeColor.values();
        RadioButton[] buttons = new RadioButton[colors.length];
        for (ThemeColor color : colors) {
            buttons[color.ordinal()] = choice(color.label, Kind.COLOR, color, color == ThemeColor.current(), v -> {
                ThemeColor.choose(this, color);
                render();
            });
        }
        body.addView(ui.row(buttons));

        section("Lainnya");
        LinearLayout more = card();
        action(more, Kind.HELP, "Cara bermain", this::help);
        action(more, Kind.INFO, "Tentang NusMatika", this::about);
        action(more, Kind.RESET, "Atur ulang pengaturan", this::confirmReset);
        scroll.post(() -> scroll.scrollTo(0, position));
    }

    private void setDark(boolean dark, View source) {
        if (dark == AppTheme.dark()) {
            render();
            return;
        }
        page.changeTheme(source, bara, () -> {
            AppTheme.setDark(this, dark);
            render();
        });
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private void section(String label) {
        TextView heading = ui.text(label, 19, true);
        if (Build.VERSION.SDK_INT >= 28) heading.setAccessibilityHeading(true);
        heading.setPadding(ui.dp(2), ui.dp(body.getChildCount() == 0 ? 4 : 19), 0, ui.dp(9));
        body.addView(heading);
    }

    private GradientDrawable box(int color, int radius) {
        GradientDrawable box = new GradientDrawable();
        box.setColor(color);
        box.setCornerRadius(ui.dp(radius));
        return box;
    }

    private LinearLayout card() {
        LinearLayout card = column();
        GradientDrawable background = box(AppTheme.surface(), 18);
        background.setStroke(ui.dp(2), AppTheme.line());
        card.setBackground(background);
        card.setPadding(ui.dp(3), ui.dp(3), ui.dp(3), ui.dp(3));
        body.addView(card, MATCH_PARENT, WRAP_CONTENT);
        return card;
    }

    private void addRow(LinearLayout group, TextView row, Kind icon, String label, String description) {
        if (group.getChildCount() > 0) {
            View line = new View(this);
            line.setBackgroundColor(AppTheme.line());
            LinearLayout.LayoutParams divider = new LinearLayout.LayoutParams(MATCH_PARENT, ui.dp(1));
            divider.setMarginStart(ui.dp(57));
            divider.setMarginEnd(ui.dp(14));
            group.addView(line, divider);
        }
        if (description.isEmpty()) row.setText(label);
        else {
            SpannableString text = new SpannableString(label + "\n" + description);
            text.setSpan(new RelativeSizeSpan(.8f), label.length() + 1, text.length(), 0);
            text.setSpan(new ForegroundColorSpan(AppTheme.muted()), label.length() + 1, text.length(), 0);
            row.setText(text);
        }
        row.setTypeface(ui.bold);
        row.setSingleLine(false);
        row.setTextSize(16);
        row.setTextColor(AppTheme.text());
        row.setAllCaps(false);
        row.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        row.setMinHeight(ui.dp(56));
        row.setStateListAnimator(null);
        row.setBackgroundResource(android.R.drawable.list_selector_background);
        row.setPadding(ui.dp(13), ui.dp(9), ui.dp(13), ui.dp(9));
        row.setCompoundDrawablePadding(ui.dp(12));
        row.setCompoundDrawablesRelative(new SettingsIcon(icon, ui.dp(32)), null,
                row instanceof Switch ? null : new SettingsIcon(Kind.NEXT, ui.dp(20)), null);
        group.addView(row, MATCH_PARENT, WRAP_CONTENT);
    }


    private PaintDrawable switchTrack(int color) {
        PaintDrawable shape = new PaintDrawable(color);
        shape.setCornerRadius(ui.dp(14));
        shape.setIntrinsicHeight(ui.dp(28));
        int inset = ui.dp(3);
        shape.setPadding(inset, inset, inset, inset);
        return shape;
    }

    private void sound(LinearLayout group, Kind icon, String label, String description, GameAudio.Channel channel) {
        Switch toggle = new Switch(this);
        toggle.setShowText(false);
        toggle.setSplitTrack(false);
        toggle.setSwitchMinWidth(ui.dp(50));
        toggle.setSwitchPadding(ui.dp(8));
        GradientDrawable dot = box(Color.WHITE, 11);
        dot.setSize(ui.dp(22), ui.dp(22));
        toggle.setThumbDrawable(new InsetDrawable(dot, 0, ui.dp(3), 0, ui.dp(3)));
        StateListDrawable track = new StateListDrawable();
        track.addState(new int[]{android.R.attr.state_checked}, switchTrack(ThemeColor.current().face));
        track.addState(new int[0], switchTrack(AppTheme.pick(0xFFADBBC5, 0xFF52687C)));
        toggle.setTrackDrawable(track);
        toggle.setChecked(channel.enabled(this));
        toggle.setSoundEffectsEnabled(false);
        toggle.setOnCheckedChangeListener((view, on) -> {
            channel.setEnabled(this, on);
            if (on && channel == GameAudio.Channel.EFFECTS) GameAudio.answer(true);
            else GameAudio.tap();
        });
        addRow(group, toggle, icon, label, description);
    }

    private RadioButton choice(String label, Kind icon, ThemeColor color, boolean selected, View.OnClickListener action) {
        boolean swatch = icon == Kind.COLOR;
        RadioButton button = new RadioButton(this);
        button.setButtonDrawable(null);
        button.setStateListAnimator(null);
        button.setChecked(selected);
        button.setText(label);
        button.setTextColor(selected ? color.heading() : AppTheme.text());
        button.setTypeface(ui.bold);
        button.setSingleLine();
        button.setAutoSizeTextTypeUniformWithConfiguration(10, 16, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(ui.dp(54));
        int side = ui.dp(swatch ? 9 : 13);
        button.setPaddingRelative(side, 0, side + (!swatch && !selected ? ui.dp(23) : 0), ui.dp(3));
        button.setCompoundDrawablesRelative(new SettingsIcon(icon, ui.dp(swatch ? 26 : 30), color, selected),
                null, swatch || !selected ? null : new SettingsIcon(Kind.CHECK, ui.dp(19)), null);
        button.setCompoundDrawablePadding(ui.dp(4));
        GradientDrawable top = box(selected ? color.panel() : AppTheme.surface(), 15);
        top.setStroke(ui.dp(2), selected ? color.face : AppTheme.line());
        LayerDrawable background = new LayerDrawable(new Drawable[]{box(selected ? color.edge : AppTheme.line(), 15), top});
        background.setLayerInset(1, 0, 0, 0, ui.dp(3));
        button.setBackground(background);
        GameAudio.onClick(button, () -> {
            if (!selected) action.onClick(button);
        });
        return button;
    }

    private void action(LinearLayout group, Kind icon, String label, Runnable action) {
        Button button = new Button(this);
        addRow(group, button, icon, label, "");
        GameAudio.onClick(button, action);
    }

    private void help() {
        sheet.show("Cara bermain", "Pilih permainan, lalu ketuk misi yang terbuka.\n"
                + "Di Niteni, ikuti petunjuk si kucing untuk belajar cara bermain.\n"
                + "Di Nirokke, coba ikuti contoh yang kamu lihat.\n"
                + "Di Nambahi, selesaikan tantangan baru dengan caramu sendiri.\n"
                + "Ketuk ikon speaker untuk menyalakan atau mematikan panduan suara.", () -> {});
    }

    private LinearLayout message(String text) {
        LinearLayout content = column();
        TextView description = ui.text(text, 16, false);
        description.setLineSpacing(ui.dp(3), 1);
        description.setPadding(ui.dp(4), ui.dp(8), ui.dp(4), ui.dp(15));
        content.addView(description);
        return content;
    }

    private void about() {
        LinearLayout content = message("Di NusMatika, kamu bisa belajar matematika lewat permainan tradisional Indonesia.");
        try {
            String version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            TextView info = ui.text("Versi " + version, 15, true);
            info.setTextColor(AppTheme.muted());
            content.addView(info);
        } catch (PackageManager.NameNotFoundException ignored) {
            // Informasi aplikasi tetap bisa dibaca tanpa nomor versi.
        }
        sheet.show("Tentang NusMatika", content, () -> {});
    }

    private void confirmReset() {
        LinearLayout content = message("Semua suara akan aktif kembali. Tema akan menjadi terang dengan warna hijau. "
                + "Progres permainanmu tetap tersimpan.");
        content.addView(ui.row(ui.button("Batal", sheet::slideOut), new MainButton(this, "Atur ulang", () -> {
            GameAudio.reset(this);
            ThemeColor.choose(this, ThemeColor.HIJAU);
            setDark(false, null);
            sheet.slideOut();
        })));
        sheet.show("Atur ulang pengaturan?", content, () -> {});
    }

    @Override protected void onDestroy() {
        sheet.release();
        super.onDestroy();
    }
}
