package id.nusmatika.core.template;

import id.nusmatika.R;
import id.nusmatika.core.ui.GameAudio;

import android.content.Context;
import android.content.res.TypedArray;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import android.widget.Button;
import android.widget.Toast;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Petunjuk di layar juga menjadi kunci rekaman. Teks baru memakai suara lokal Android. */
public final class LessonVoice {
    private static final AudioAttributes SPEECH = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build();
    private final Context context;
    private final Runnable onUnavailable;
    private final Handler main = new Handler(Looper.getMainLooper());
    private TextToSpeech engine;
    private MediaPlayer player;
    private int recording;
    private boolean enabled, active, ready, failed, released, narrating;
    private String line = "";
    private int serial;
    private SoundButton speaker;
    private static final Map<String, Integer> clips = new HashMap<>();

    public LessonVoice(Context context, Runnable onUnavailable) {
        this.context = context.getApplicationContext();
        enabled = GameAudio.Channel.GUIDE.enabled(context);
        this.onUnavailable = onUnavailable;
        if (clips.isEmpty()) {
            TypedArray pairs = context.getResources().obtainTypedArray(R.array.panduan);
            try {
                for (int i = 0; i < pairs.length(); i += 2)
                    clips.put(pairs.getString(i), pairs.getResourceId(i + 1, 0));
            } finally { pairs.recycle(); }
        }
    }

    public Button speaker(GameUi ui) {
        if (speaker == null) {
            speaker = new SoundButton(ui.context);
            GameAudio.onClick(speaker, this::toggle);
            updateButton();
        }
        return speaker;
    }

    private void updateButton() {
        if (speaker == null) return;
        speaker.on(enabled);
        String label = failed ? "Coba suara lagi" : enabled ? "Matikan panduan suara" : "Nyalakan panduan suara";
        speaker.setContentDescription(label);
        speaker.setTooltipText(label);
    }

    public boolean enabled() { return enabled; }

    public void toggle() {
        if (failed) {
            releaseEngine();
            failed = false;
        }
        enabled = !enabled;
        GameAudio.Channel.GUIDE.setEnabled(context, enabled);
        updateButton();
        if (enabled) play(); else stop();
    }

    public void guide(String text) {
        if (!line.equals(text)) say(text);
    }

    public void say(String text) {
        recording = clips.getOrDefault(text.replaceAll("\\s+", " ").trim(), 0);
        line = text;
        play();
    }

    public void say(int rawResource) {
        line = "";
        recording = rawResource;
        play();
    }

    /** Akhiri penjelasan tombol dan siapkan lagi panduan papan tanpa memutarnya. */
    public void restoreGuide(int rawResource) {
        if (recording == rawResource) return;
        stop();
        line = "";
        recording = rawResource;
    }

    public void resume() {
        if (!failed) {
            enabled = GameAudio.Channel.GUIDE.enabled(context);
            updateButton();
        }
        active = true;
        play();
    }

    public void pause() {
        active = false;
        stop();
    }

    public void release() {
        released = true;
        pause();
        releaseEngine();
        main.removeCallbacksAndMessages(null);
    }

    private void play() {
        if (!active || !enabled || failed || released) return;
        try {
            if (recording != 0) {
                stop();
                player = MediaPlayer.create(context, recording, SPEECH, AudioManager.AUDIO_SESSION_ID_GENERATE);
                if (player == null) { unavailableNow(); return; }
                player.setOnCompletionListener(done -> { if (player == done) stop(); });
                player.setOnErrorListener((source, what, extra) -> {
                    if (player == source) unavailableNow();
                    return true;
                });
                setNarrating(true);
                player.start();
            } else if (line.isEmpty()) return;
            else if (engine == null) {
                stop();
                engine = new TextToSpeech(context, status -> main.post(() -> initialize(status)));
            } else if (ready) {
                if (player != null) stop();
                String id = Integer.toString(++serial);
                if (engine.speak(line, TextToSpeech.QUEUE_FLUSH, null, id) == TextToSpeech.ERROR)
                    unavailableNow();
                else setNarrating(true);
            }
        } catch (RuntimeException unavailable) { unavailableNow(); }
    }

    private void initialize(int status) {
        if (released || engine == null) return;
        try {
            Voice chosen = status == TextToSpeech.SUCCESS ? localVoice(engine.getVoices()) : null;
            if (chosen == null || engine.setVoice(chosen) != TextToSpeech.SUCCESS) {
                unavailableNow();
                return;
            }
            engine.setSpeechRate(.83f);
            engine.setPitch(1.04f);
            engine.setAudioAttributes(SPEECH);
            engine.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) { }
                @Override public void onDone(String id) {
                    main.post(() -> {
                        if (Integer.toString(serial).equals(id)) setNarrating(false);
                    });
                }
                @Override public void onStop(String id, boolean interrupted) { onDone(id); }
                @Override public void onError(String id) {
                    main.post(() -> {
                        if (Integer.toString(serial).equals(id)) unavailableNow();
                    });
                }
            });
            ready = true;
            play();
        } catch (RuntimeException unavailable) { unavailableNow(); }
    }

    private static Voice localVoice(Set<Voice> voices) {
        Voice best = null;
        if (voices == null) return null;
        for (Voice voice : voices) {
            String language = voice.getLocale().getLanguage();
            if (!("id".equals(language) || "in".equals(language)) || voice.isNetworkConnectionRequired()
                    || voice.getFeatures() != null
                    && voice.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) continue;
            if (best == null || voice.getQuality() > best.getQuality()
                    || voice.getQuality() == best.getQuality()
                    && voice.getName().compareTo(best.getName()) < 0) best = voice;
        }
        return best;
    }

    private void setNarrating(boolean value) {
        if (narrating == value) return;
        narrating = value;
        GameAudio.narration(value);
    }

    private void stop() {
        serial++;
        if (player != null) {
            player.release();
            player = null;
        }
        if (engine != null && ready) {
            try { engine.stop(); } catch (RuntimeException ignored) { /* Layanan sudah ditutup. */ }
        }
        setNarrating(false);
    }

    private void releaseEngine() {
        if (engine != null) {
            try { engine.shutdown(); } catch (RuntimeException ignored) { /* Mesin sudah berhenti. */ }
            engine = null;
        }
        ready = false;
    }

    private void unavailableNow() {
        if (released || failed) return;
        failed = true;
        enabled = false;
        stop();
        updateButton();
        if (active) {
            if (onUnavailable != null) onUnavailable.run();
            else Toast.makeText(context, "Ikuti petunjuk di layar, ya.", Toast.LENGTH_SHORT).show();
        }
    }
}
