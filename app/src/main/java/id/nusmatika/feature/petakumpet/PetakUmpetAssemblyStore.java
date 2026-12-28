package id.nusmatika.feature.petakumpet;

import android.content.Context;
import android.content.SharedPreferences;

/** Menyimpan posisi bangun. Nama dan format penyimpanan tetap kompatibel dengan versi sebelumnya. */
public final class PetakUmpetAssemblyStore {
    private final SharedPreferences preferences;

    PetakUmpetAssemblyStore(Context context) {
        preferences = context.getSharedPreferences(
                "nusmatika-petak-umpet-susun", Context.MODE_PRIVATE);
    }

    private String key(int level) { return level == 2 ? "board" : "board-" + level; }

    PetakUmpetAssemblyModel load(int level) {
        PetakUmpetAssemblyModel m = PetakUmpetAssemblyModel.restore(preferences.getString(key(level), null));
        return m != null && m.level == level ? m : null;
    }

    void save(PetakUmpetAssemblyModel model) {
        preferences.edit().putString(key(model.level), model.encode()).apply();
    }
}
