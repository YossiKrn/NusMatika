package id.nusmatika.feature.awal;

import id.nusmatika.R;
import id.nusmatika.core.karakter.BaraTutor;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.feature.balapkarung.BalapLearningStore;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.os.Bundle;

/** Pengaturan yang sudah berfungsi: masuk akun, efek suara, warna, dan versi aplikasi. */
public final class SettingsActivity extends Activity {
    private AuthPageLayout page;
    private boolean launching;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        String version = "NusMatika " + versionName();
        page = new AuthPageLayout(this, "Pengaturan. " + version) {
            @Override void drawPage(Canvas canvas) {
                art.text(canvas, "Pengaturan", 180, 43, 20, 800, MUTED, true);
                art.text(canvas, "Akun", 18, 104, 19, 850, DakonArtwork.INK, false);
                art.text(canvas, "Warna", 18, 312, 19, 850, DakonArtwork.INK, false);
                drawBara(canvas, 180, 508, 140, BaraTutor.LISTEN);
                art.text(canvas, version, 180, 616, 15, 650, MUTED, true);
            }
        };
        page.addButton("MASUK DENGAN GOOGLE", 118, false, getDrawable(R.drawable.ic_google), this::openLogin);
        BalapLearningStore balap = new BalapLearningStore(this);
        page.addSwitch("Suara", 206, balap.isSoundEnabled(), balap::setSoundEnabled);
        page.addColorChoices(326);
        page.install(this);
    }
    private String versionName() {
        try { return getPackageManager().getPackageInfo(getPackageName(), 0).versionName; }
        catch (PackageManager.NameNotFoundException error) { return ""; }
    }
    private void openLogin() {
        if (launching) return;
        launching = true;
        startActivity(new Intent(this, LoginActivity.class));
    }
    @Override protected void onResume() { super.onResume(); launching = false; page.setRunning(true); }
    @Override protected void onPause() { page.setRunning(false); super.onPause(); }
}
