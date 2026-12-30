package id.nusmatika.feature.kelereng;

import id.nusmatika.core.data.LearningPathStore;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class KelerengStore implements LearningPathStore {
    private final SharedPreferences prefs;
    KelerengStore(Context context) {
        prefs = context.getSharedPreferences("nusmatika-kelereng", Context.MODE_PRIVATE);
    }
    private String key(int level) { return "level-" + level; }
    @Override public boolean isCompleted(int level) { return (prefs.getInt("completed", 0) & (1 << level)) != 0; }
    @Override public boolean isUnlocked(int level) {
        return level >= 0 && level < KelerengLesson.STAGES.length && (level == 0 || isCompleted(level - 1));
    }
    @Override public int currentLevel() {
        int last = KelerengLesson.STAGES.length - 1;
        for (int i = 0; i < last; i++) if (!isCompleted(i)) return i;
        return last;
    }
    @Override public boolean hasSession(int level) { return prefs.contains(key(level)); }
    @Override public boolean isSessionComplete(int level) { return load(level).finished; }
    @Override public String progressTitle(int level) { return KelerengLesson.STAGES[level]; }
    @Override public void restartSession(int level) { prefs.edit().remove(key(level)).apply(); }

    KelerengLesson load(int level) {
        KelerengLesson lesson = new KelerengLesson(level);
        String raw = prefs.getString(key(level), null);
        if (raw == null) return lesson;
        try {
            JSONObject data = new JSONObject(raw);
            lesson.page = Math.max(0, Math.min(lesson.steps.length-1, data.getInt("page")));
            lesson.finished = data.optBoolean("finished");
            JSONArray steps = data.getJSONArray("steps");
            for (int i = 0; i < Math.min(steps.length(),lesson.steps.length); i++) {
                JSONObject item = steps.getJSONObject(i);
                KelerengLesson.Step s = lesson.steps[i];
                int station = item.optInt("station", s.station);
                if (lesson.measuring() && station != s.station) {
                    // Simpanan dari susunan soal lama: mulai dari soal pertama, tanda tamatnya tetap.
                    KelerengLesson fresh = new KelerengLesson(level);
                    fresh.finished = lesson.finished;
                    return fresh;
                }
                s.station = station;
                s.aim = item.optDouble("aim", s.aim);
                s.hit = item.optBoolean("hit", s.hit);
                s.ruler = item.optInt("ruler", s.ruler);
                s.kind = item.optInt("kind", -1);
                s.sector = item.optInt("sector", -1);
                s.answer = item.optString("answer");
                s.reason = item.optString("reason");
                s.correct = item.optBoolean("correct");
            }
            if (lesson.guided()) lesson.prepareGuide();
            return lesson;
        } catch (JSONException e) { return new KelerengLesson(level); }
    }

    void save(KelerengLesson lesson) {
        try {
            JSONArray steps = new JSONArray();
            for (KelerengLesson.Step s : lesson.steps) {
                steps.put(new JSONObject().put("station", s.station).put("aim", s.aim)
                        .put("hit", s.hit).put("ruler", s.ruler).put("kind", s.kind)
                        .put("sector", s.sector).put("answer", s.answer).put("reason", s.reason)
                        .put("correct", s.correct));
            }
            JSONObject data = new JSONObject().put("page", lesson.page)
                    .put("finished", lesson.finished).put("steps", steps);
            SharedPreferences.Editor editor = prefs.edit().putString(key(lesson.level), data.toString());
            if (lesson.finished) editor.putInt("completed", prefs.getInt("completed", 0) | (1 << lesson.level));
            editor.apply();
        } catch (JSONException e) { throw new IllegalStateException("Data Kelereng", e); }
    }
}
