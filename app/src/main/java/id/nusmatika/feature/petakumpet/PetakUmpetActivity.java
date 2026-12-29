package id.nusmatika.feature.petakumpet;

import id.nusmatika.core.peta.GeometryStageMenu;
import id.nusmatika.core.peta.LearningCourse;
import id.nusmatika.core.template.LessonPage;
import id.nusmatika.core.template.LessonVoice;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** Rute, siklus hidup dan penyimpanan. Halaman latihan dan soal mandiri terpisah. */
public final class PetakUmpetActivity extends Activity {
    private GeometryStageMenu stageMenu;
    private PetakUmpetStore store;
    private PetakUmpetSession session;
    private LessonPage page;
    private PetakUmpetControls controls;
    private PetakUmpetPractice practice;
    private PetakUmpetChallenge challenge;
    private boolean celebrating, leaving;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (getIntent().getBooleanExtra("showStages", false)) {
            stageMenu = new GeometryStageMenu(this, false);
            return;
        }
        store = new PetakUmpetStore(this);
        int level = getIntent().getIntExtra("level", -1);
        if (!store.isUnlocked(level)) { finish(); return; }
        session = store.loadSession(level);
        page = new LessonPage(this, "Kembali ke peta misi", this::exit);
        if (session.isComplete()) {
            completed();
            return;
        }
        boolean sound = getIntent().getBooleanExtra("rakaSound", LessonVoice.initialSound(this));
        if (state != null) sound = state.getBoolean("sound", sound);
        controls = new PetakUmpetControls(this, page, sound);
        showStage();
        save();
    }

    void showStage() {
        if (session.getLevel() < 2 || session.isSearch()) {
            if (practice == null) practice = new PetakUmpetPractice(this, page, session, controls);
            practice.render();
        } else {
            if (practice != null) {
                practice.stop();
                practice = null;
            }
            challenge = new PetakUmpetChallenge(this, page, session, store.loadBoard(session.getLevel()), controls);
            challenge.render();
        }
    }

    void save() {
        if (session == null) return;
        if (challenge != null) store.saveBoard(challenge.boardModel());
        store.saveSession(session);
    }

    void completed() {
        if (!session.isComplete() || celebrating) return;
        celebrating = true;
        save();
        if (practice != null) practice.stop();
        if (challenge != null) challenge.pause();
        if (controls != null) controls.voice.pause();
        int level = session.getLevel();
        int next = level + 1;
        boolean canContinue = next < PetakUmpetProgress.LEVEL_COUNT && (!store.isCompleted(next)
                || store.hasSession(next) && !store.isSessionComplete(next));
        String label = !canContinue ? null : next < 2 ? "Lanjut ke Nirokke"
                : "Lanjut susun " + PetakUmpetCatalog.title(next);
        page.celebrateMission(level < 2 ? "Tahap selesai!" : "Susunan selesai!",
                this::map, label, canContinue ? () -> nextStage(next) : null);
    }

    private void nextStage(int stage) {
        if (leaving || !store.isUnlocked(stage)) return;
        leaving = true;
        Intent next = new Intent(this, PetakUmpetActivity.class).putExtra("level", stage);
        if (controls != null) next.putExtra("rakaSound", controls.voice.enabled());
        startActivity(next);
        finish();
    }

    private void map() {
        if (leaving) return;
        leaving = true;
        LearningCourse.PETAK.openMap(this);
    }
    private void exit() { page.hideKeyboard(); save(); finish(); }

    @Override protected void onResume() {
        super.onResume();
        if (stageMenu != null) stageMenu.render();
        if (!celebrating && controls != null) {
            controls.voice.resume();
            controls.updateSound();
            if (practice != null) practice.resume();
        }
    }
    @Override protected void onPause() {
        if (controls != null) controls.voice.pause();
        if (practice != null) practice.pause();
        if (challenge != null) challenge.pause();
        save();
        super.onPause();
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        save();
        if (controls != null) state.putBoolean("sound", controls.voice.enabled());
        super.onSaveInstanceState(state);
    }
    @Override protected void onDestroy() {
        if (controls != null) controls.voice.release();
        if (practice != null) practice.stop();
        super.onDestroy();
    }
}
