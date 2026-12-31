package id.nusmatika.feature.awal;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import id.nusmatika.R;
import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.MainButton;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

/** Profil tim di atas menu, agar posisi gulir daftar permainan tetap terjaga. */
final class DeveloperProfileDialog extends Dialog {
    private final GameUi ui;

    DeveloperProfileDialog(Activity activity) {
        super(activity, AppTheme.pick(android.R.style.Theme_Material_Light_Dialog_NoActionBar,
                android.R.style.Theme_Material_Dialog_NoActionBar));
        ui = new GameUi(getContext());
        setTitle(R.string.developer_profile);
        setCanceledOnTouchOutside(true);
        setContentView(content());

        Window window = getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        window.setDimAmount(.48f);
        window.setWindowAnimations(android.R.style.Animation_InputMethod);
        int width = Math.min(activity.getResources().getDisplayMetrics().widthPixels, ui.dp(500));
        window.setLayout(width, WRAP_CONTENT);
    }

    // Potong sudut putih berkas JPG tepat di tepi lambang, termasuk di tombol menu.
    static void setLogo(ImageView logo) {
        logo.setImageResource(R.drawable.lambang_um);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setOval(view.getPaddingLeft(), view.getPaddingTop(),
                        view.getWidth() - view.getPaddingRight(), view.getHeight() - view.getPaddingBottom());
            }
        });
        logo.setClipToOutline(true);
    }

    private ScrollView content() {
        LinearLayout panel = new LinearLayout(getContext());
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(ui.dp(22), ui.dp(12), ui.dp(22), ui.dp(18));

        View handle = new View(getContext());
        GradientDrawable bar = new GradientDrawable();
        bar.setColor(AppTheme.line());
        bar.setCornerRadius(ui.dp(3));
        handle.setBackground(bar);
        panel.addView(handle, ui.dp(44), ui.dp(5));

        ImageView logo = new ImageView(getContext());
        setLogo(logo);
        logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams badge = new LinearLayout.LayoutParams(ui.dp(60), ui.dp(60));
        badge.topMargin = ui.dp(15);
        panel.addView(logo, badge);

        TextView title = ui.text(getContext().getString(R.string.profile_title), 22, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, ui.dp(8), 0, 0);
        if (Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        panel.addView(title);
        TextView university = detail(R.string.profile_university);
        university.setGravity(Gravity.CENTER);
        university.setPadding(0, ui.dp(2), 0, ui.dp(8));
        panel.addView(university);

        member(panel, R.string.developer_one_name, R.string.developer_one_details, 0xFF8DCE4E);
        divider(panel);
        member(panel, R.string.developer_two_name, R.string.developer_two_details, 0xFF66C0EB);
        divider(panel);
        member(panel, R.string.advisor_name, R.string.advisor_role, 0xFFBC91E5);

        MainButton close = new MainButton(getContext(), getContext().getString(R.string.profile_close), this::dismiss);
        LinearLayout.LayoutParams action = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        action.topMargin = ui.dp(12);
        panel.addView(close, action);

        ScrollView scroll = new ScrollView(getContext());
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.setVerticalScrollBarEnabled(false);
        GradientDrawable paper = new GradientDrawable();
        paper.setColor(AppTheme.surface());
        float radius = ui.dp(24);
        paper.setCornerRadii(new float[]{radius, radius, radius, radius, 0, 0, 0, 0});
        scroll.setBackground(paper);
        scroll.addView(panel, MATCH_PARENT, WRAP_CONTENT);
        return scroll;
    }

    private TextView detail(int text) {
        TextView label = ui.text(getContext().getString(text), 14, false);
        label.setTextColor(AppTheme.muted());
        return label;
    }

    private void member(LinearLayout panel, int name, int description, int color) {
        LinearLayout row = new LinearLayout(getContext());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, ui.dp(13), 0, ui.dp(13));
        if (Build.VERSION.SDK_INT >= 28) row.setScreenReaderFocusable(true);

        ImageView avatar = new ImageView(getContext());
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color);
        avatar.setBackground(circle);
        avatar.setImageResource(R.drawable.ic_profile_person);
        avatar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(avatar, ui.dp(48), ui.dp(48));

        LinearLayout labels = new LinearLayout(getContext());
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(ui.text(getContext().getString(name), 17, true));
        labels.addView(detail(description));
        LinearLayout.LayoutParams text = new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1);
        text.setMarginStart(ui.dp(14));
        row.addView(labels, text);
        panel.addView(row, MATCH_PARENT, WRAP_CONTENT);
    }

    private void divider(LinearLayout panel) {
        View line = new View(getContext());
        line.setBackgroundColor(AppTheme.line());
        panel.addView(line, MATCH_PARENT, ui.dp(1));
    }
}
