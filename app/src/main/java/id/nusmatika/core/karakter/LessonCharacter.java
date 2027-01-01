package id.nusmatika.core.karakter;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import java.io.IOException;

/** Satu set gambar per aktivitas, dipakai bersama oleh soal, tutorial dan petunjuk. */
public enum LessonCharacter {
    TARI, BIMA, RANI, RAKA, BARA;

    public Artwork load(Context context) { return new Artwork(context, this); }

    public static final class Artwork {
        public final LessonCharacter who;
        private final long start = SystemClock.uptimeMillis();
        private final RectF destination = new RectF();
        private RaniArtwork rani;
        private RakaDetectiveArtwork raka;
        private BaraTutor bara;
        private TariMapArtwork tari;
        private int mood = BaraTutor.LISTEN;

        private Artwork(Context context, LessonCharacter who) {
            this.who = who;
            switch (who) {
                case TARI:
                    tari = TariMapArtwork.loadForLesson(context.getAssets());
                    break;
                case RANI:
                    rani = new RaniArtwork();
                    break;
                case RAKA:
                    try {
                        raka = new RakaDetectiveArtwork(context.getAssets());
                    } catch (IOException e) {
                        Log.w("LessonCharacter", "Memakai gambar pembuka Raka", e);
                    }
                    break;
                case BARA:
                    bara = new BaraTutor(context);
                    break;
                default:
                    // Di papan balapan Bima memakai BimaMapView, di balon ia memakai karung.
                    break;
            }
        }

        public void feedback(boolean correct, boolean retry) {
            mood = correct ? BaraTutor.CHEER : retry ? BaraTutor.PUZZLED : BaraTutor.LISTEN;
        }

        /** Waktu relatif yang sama menjaga gerakan tetap mulus ketika teks soal berganti. */
        public void draw(Canvas c, RectF box, boolean reduced) {
            long time = reduced ? 0 : SystemClock.uptimeMillis() - start;
            float seconds = time % 12000L / 1000f;
            float x = box.centerX(), y = box.centerY();
            int saved = c.save();
            switch (who) {
                case TARI:
                    if (tari != null) {
                        float h = Math.min(box.height(), box.width() * 440f / 240f);
                        float w = h * 240f / 440f;
                        destination.set(x - w / 2, y - h / 2, x + w / 2, y + h / 2);
                        tari.draw(c, destination, time, reduced);
                    } else {
                        c.translate(x, y);
                        WelcomeCharacterArtwork.drawMapTari(c, box.height() / 185f, seconds, reduced);
                    }
                    break;
                case RANI:
                    // Rani menghadap teks. Sisakan ruang untuk tangan dan sepatu.
                    float size = Math.min(box.width() / 118f, box.height() / (RaniArtwork.HEIGHT + 20));
                    c.translate(x, y + size * 80);
                    c.scale(-size, size);
                    rani.draw(c, time % 8800L / 1000f, 0);
                    break;
                case RAKA:
                    if (raka != null) {
                        float scale = Math.min(box.width() / RakaMapView.WIDTH, box.height() / RakaMapView.HEIGHT);
                        c.translate(x - RakaMapView.WIDTH * scale / 2, y - RakaMapView.HEIGHT * scale / 2);
                        c.scale(scale, scale);
                        raka.draw(c, time % RakaDetectiveArtwork.DURATION);
                    } else {
                        WelcomeCharacterArtwork.draw(c, 1, WelcomeCharacterArtwork.WAVE, x, y,
                                box.height() / 185f, 0, seconds, reduced);
                    }
                    break;
                case BIMA:
                    WelcomeCharacterArtwork.draw(c, 0, WelcomeCharacterArtwork.SACK, x, y + box.height() * .08f,
                            box.height() / 155f, 0, seconds, reduced);
                    break;
                case BARA:
                    bara.draw(c, box, time, reduced, mood);
                    break;
            }
            c.restoreToCount(saved);
        }

        public View portrait(Context context) {
            return new View(context) {
                private final RectF bounds = new RectF();
                { setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO); }

                @Override public void onWindowFocusChanged(boolean focused) {
                    super.onWindowFocusChanged(focused);
                    if (focused) invalidate();
                }
                @Override public void onVisibilityAggregated(boolean visible) {
                    super.onVisibilityAggregated(visible);
                    if (visible) invalidate();
                }
                @Override protected void onDraw(Canvas canvas) {
                    boolean reduced = !ValueAnimator.areAnimatorsEnabled();
                    bounds.set(0, 0, getWidth(), getHeight());
                    Artwork.this.draw(canvas, bounds, reduced);
                    if (!reduced && hasWindowFocus() && isShown()) postInvalidateDelayed(33);
                }
            };
        }

        public void release() {
            if (tari != null) {
                tari.close();
                tari = null;
            }
        }
    }
}
