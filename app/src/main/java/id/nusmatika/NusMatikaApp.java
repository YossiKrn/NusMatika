package id.nusmatika;

import id.nusmatika.core.ui.GameAudio;
import id.nusmatika.core.ui.AppTheme;

import android.app.Application;

/** Memuat warna pilihan sebelum halaman mana pun digambar. */
public final class NusMatikaApp extends Application {
    @Override public void onCreate() {
        super.onCreate();
        AppTheme.load(this);
        GameAudio.install(this);
    }
}
