package id.nusmatika.feature.awal;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.R;
import id.nusmatika.core.karakter.BaraTutor;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.View;

/** Masuk atau daftar dengan Google. Koneksi akun menunggu konfigurasi Google dan Supabase. */
public final class LoginActivity extends Activity {
    private AuthPageLayout page;
    private View guest;
    private boolean unavailable, launching;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        page = new AuthPageLayout(this, "Masuk. Simpan progres belajarmu.") {
            @Override void drawPage(Canvas canvas) {
                art.text(canvas, "Masuk", 180, 43, 20, 800, AppTheme.muted(), true);
                drawBara(canvas, 180, 220, 200, BaraTutor.PUZZLED);
                art.text(canvas, "Simpan progres belajarmu", 180, 378, 23, 850, AppTheme.text(), true);
                if (unavailable) {
                    art.text(canvas, "Masuk dan daftar belum tersedia.", 180, 414, 16, 650, AppTheme.muted(), true);
                    art.text(canvas, "Kamu tetap bisa bermain dulu.", 180, 436, 16, 650, AppTheme.muted(), true);
                }
            }
        };
        // Jalan sementara agar permainan tetap terbuka selama login belum tersambung.
        guest = page.addButton("MAIN TANPA AKUN", 500, true, null, this::play);
        guest.setVisibility(View.GONE);
        page.addButton("MASUK DENGAN GOOGLE", 600, false, getDrawable(R.drawable.ic_google), this::signIn);
        page.addLink("Belum punya akun?", "DAFTAR", 672, this::signIn);
        page.install(this);
    }
    /** Akun Google baru didaftarkan lewat proses yang sama dengan masuk. */
    private void signIn() {
        unavailable = true;
        guest.setVisibility(View.VISIBLE);
        page.showMessage("Masuk dan daftar belum tersedia. Kamu tetap bisa bermain dulu.");
    }
    private void play() {
        if (launching) return;
        launching = true;
        startActivity(new Intent(this, GameChooserActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
    }
    @Override protected void onResume() { super.onResume(); AppTheme.applyWindow(this); launching = false; page.setRunning(true); }
    @Override protected void onPause() { page.setRunning(false); super.onPause(); }
}
