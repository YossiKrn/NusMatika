package id.nusmatika.core.ui;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import id.nusmatika.R;

/** Satu pemutar untuk seluruh aplikasi agar lagu tetap menyambung saat berganti halaman. */
public final class GameAudio implements Application.ActivityLifecycleCallbacks,
        SharedPreferences.OnSharedPreferenceChangeListener {
    public enum Channel {
        MUSIC("music"), BUTTONS("buttons"), EFFECTS("effects"), GUIDE("guide");

        private final String key;

        Channel(String key) { this.key = key; }

        public boolean enabled(Context context) {
            return AppTheme.preferences(context).getBoolean(key, true);
        }

        public void setEnabled(Context context, boolean enabled) {
            AppTheme.preferences(context).edit().putBoolean(key, enabled).apply();
        }
    }

    private static final AudioAttributes MUSIC = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
    private static GameAudio instance;
    private final Application app;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final AudioManager manager;
    private final AudioFocusRequest focus;
    private final Runnable suspend = this::close;
    private MediaPlayer music;
    private SoundPool pool;
    private int tapId, correctId, retryId, resumed, narrators;
    private final Runnable tap = () -> play(tapId, .22f);
    private boolean requested, focused;

    private GameAudio(Application app) {
        this.app = app;
        manager = app.getSystemService(AudioManager.class);
        focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(MUSIC).setWillPauseWhenDucked(true)
                .setOnAudioFocusChangeListener(this::focusChanged, main).build();
        SharedPreferences prefs = AppTheme.preferences(app);
        if (!prefs.contains(Channel.MUSIC.key)) {
            boolean legacy = app.getSharedPreferences("nusmatika-balap-karung", Context.MODE_PRIVATE)
                    .getBoolean("sound", true);
            boolean sound = app.getSharedPreferences("nusmatika-balap-learning", Context.MODE_PRIVATE)
                    .getBoolean("sound", legacy);
            SharedPreferences.Editor editor = prefs.edit();
            for (Channel channel : Channel.values()) editor.putBoolean(channel.key, sound);
            editor.apply();
        }
        prefs.registerOnSharedPreferenceChangeListener(this);
        app.registerActivityLifecycleCallbacks(this);
    }

    public static void install(Application app) { instance = new GameAudio(app); }

    public static void reset(Context context) {
        SharedPreferences.Editor editor = AppTheme.preferences(context).edit();
        for (Channel channel : Channel.values()) editor.putBoolean(channel.key, true);
        editor.apply();
    }

    public static void onClick(View button, Runnable action) {
        button.setSoundEffectsEnabled(false);
        button.setOnClickListener(v -> {
            tap();
            action.run();
        });
    }

    public static void tap() {
        GameAudio audio = instance;
        if (audio == null || !audio.focused || !Channel.BUTTONS.enabled(audio.app)) return;
        // Pemeriksaan jawaban bisa mengganti bunyi ketukan pada aksi yang sama.
        audio.main.removeCallbacks(audio.tap);
        audio.main.post(audio.tap);
    }

    public static void answer(boolean correct) {
        GameAudio audio = instance;
        if (audio == null || !Channel.EFFECTS.enabled(audio.app)) return;
        audio.main.removeCallbacks(audio.tap);
        audio.play(correct ? audio.correctId : audio.retryId, correct ? .33f : .19f);
    }

    private void play(int id, float volume) {
        if (pool == null || !focused || resumed == 0 || id == 0) return;
        if (narrators > 0) volume *= .45f;
        pool.play(id, volume, volume, 1, 0, 1f);
    }

    public static void narration(boolean started) {
        GameAudio audio = instance;
        if (audio == null) return;
        audio.narrators += started ? 1 : -1;
        audio.volume();
    }

    private void volume() {
        float level = narrators > 0 ? .024f : .13f;
        if (music != null) music.setVolume(level, level);
    }

    private void start() {
        if (resumed == 0 || manager == null) return;
        boolean playMusic = Channel.MUSIC.enabled(app);
        boolean playEffects = Channel.BUTTONS.enabled(app) || Channel.EFFECTS.enabled(app);
        if (!playMusic && !playEffects) {
            close();
            return;
        }
        try {
            if (!requested) {
                requested = manager.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
                focused = requested;
            }
            if (!focused) return;
            if (playEffects && pool == null) {
                pool = new SoundPool.Builder().setMaxStreams(3)
                        .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
                tapId = pool.load(app, R.raw.nus_tap, 1);
                correctId = pool.load(app, R.raw.nus_correct, 1);
                retryId = pool.load(app, R.raw.nus_retry, 1);
            }
            if (!playMusic) {
                if (music != null && music.isPlaying()) music.pause();
                return;
            }
            if (music == null) {
                music = MediaPlayer.create(app, R.raw.nus_theme, MUSIC, AudioManager.AUDIO_SESSION_ID_GENERATE);
                if (music == null) return;
                music.setLooping(true);
                music.setOnErrorListener((source, what, extra) -> {
                    if (source == music) close();
                    return true;
                });
            }
            volume();
            if (!music.isPlaying()) music.start();
        } catch (RuntimeException unavailable) {
            close();
        }
    }

    private void focusChanged(int change) {
        if (!requested) return;
        focused = change == AudioManager.AUDIOFOCUS_GAIN;
        if (focused) start();
        else if (change == AudioManager.AUDIOFOCUS_LOSS) close();
        else {
            if (music != null && music.isPlaying()) music.pause();
            if (pool != null) pool.autoPause();
        }
    }

    private void close() {
        main.removeCallbacks(tap);
        if (music != null) { music.release(); music = null; }
        if (pool != null) { pool.release(); pool = null; }
        focused = false;
        if (requested) {
            requested = false;
            manager.abandonAudioFocusRequest(focus);
        }
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences prefs, String key) {
        if (Channel.BUTTONS.key.equals(key) && !Channel.BUTTONS.enabled(app)) main.removeCallbacks(tap);
        if (Channel.MUSIC.key.equals(key) || Channel.BUTTONS.key.equals(key)
                || Channel.EFFECTS.key.equals(key)) start();
    }

    @Override public void onActivityResumed(Activity activity) {
        resumed++;
        main.removeCallbacks(suspend);
        start();
    }

    @Override public void onActivityPaused(Activity activity) {
        if (--resumed == 0) main.postDelayed(suspend, 250);
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) {}
    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
    @Override public void onActivityDestroyed(Activity activity) {}
}
