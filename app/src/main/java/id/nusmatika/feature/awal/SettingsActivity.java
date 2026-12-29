package id.nusmatika.feature.awal;

import id.nusmatika.core.karakter.BaraTutor;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.feature.balapkarung.BalapLearningStore;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.os.Bundle;

/** Pengaturan yang sudah berfungsi: efek suara, warna, dan versi aplikasi. */
public final class SettingsActivity extends Activity {
    private AuthPageLayout page;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        String version = "NusMatika " + versionName();
        page = new AuthPageLayout(this, "Pengaturan. " + version) {
            @Override void drawPage(Canvas canvas) {
                art.text(canvas, "Pengaturan", 180, 43, 20, 800, MUTED, true);
                art.text(canvas, "Warna", 18, 202, 19, 850, DakonArtwork.INK, false);
                drawBara(canvas, 180, 448, 140, BaraTutor.LISTEN);
                art.text(canvas, version, 180, 556, 15, 650, MUTED, true);
            }
        };
        BalapLearningStore balap = new BalapLearningStore(this);
        page.addSwitch("Suara", 96, balap.isSoundEnabled(), balap::setSoundEnabled);
        page.addColorChoices(216);
        page.install(this);
    }
    private String versionName() {
        try { return getPackageManager().getPackageInfo(getPackageName(), 0).versionName; }
        catch (PackageManager.NameNotFoundException error) { return ""; }
    }
    @Override protected void onResume() { super.onResume(); page.setRunning(true); }
    @Override protected void onPause() { page.setRunning(false); super.onPause(); }
}
