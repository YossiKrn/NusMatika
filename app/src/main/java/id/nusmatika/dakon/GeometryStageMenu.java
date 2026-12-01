package id.nusmatika.dakon;

import android.app.Activity;
import android.content.Intent;
import android.widget.Button;
import android.widget.LinearLayout;

/** Pemilihan tahap di dalam Level 1. Nomor level dan tahap 3N disajikan terpisah. */
final class GeometryStageMenu {
    private static final String[] NAMES = {"Niteni", "Nirokke"};
    private final Activity activity;
    private final boolean engklek;

    GeometryStageMenu(Activity activity, boolean engklek) {
        this.activity = activity;
        this.engklek = engklek;
    }

    void render() {
        LearningPathStore stages = engklek ? new EngklekStore(activity) : new PetakUmpetStore(activity);
        String game = engklek ? "Engklek" : "Petak Umpet";
        LinearLayout page = EngklekUi.column(activity);
        EngklekUi.add(page, EngklekUi.button(activity, "‹ Peta " + game, activity::finish), 0);
        EngklekUi.add(page, EngklekUi.text(activity, game + " · Level 1", 27, true), 20);
        EngklekUi.add(page, EngklekUi.text(activity,
                "Amati pada Niteni, lalu coba sendiri pada Nirokke.", 17, false), 8);
        for (int stage = 0; stage < 2; stage++) {
            final int selected = stage;
            LinearLayout card = EngklekUi.column(activity);
            card.setBackground(EngklekUi.background(0xFFF3F8EC, 0xFFD8E7C7, activity));
            EngklekUi.add(card, EngklekUi.text(activity, NAMES[stage], 23, true), 0);
            String description = engklek
                    ? stage == 0 ? "Amati jaring-jaring, lipat dan bentangkan. Bandingkan pola yang berhasil dan gagal."
                        : "Melompat untuk melengkapi sisi, lalu menguraikan kubus dan balok menjadi jaring-jaring."
                    : stage == 0 ? "Kenali kubus dan balok yang mengintip dari balik semak serta objek di halaman."
                        : "Cari bangun tanpa penanda. Tempat persembunyiannya berbeda dari Niteni.";
            EngklekUi.add(card, EngklekUi.text(activity, description, 16, false), 8);
            boolean available = stages.isUnlocked(stage);
            EngklekUi.add(card, EngklekUi.text(activity,
                    available ? stages.progressTitle(stage).replace("Level selesai", "Tahap selesai") : "Selesaikan Niteni lebih dahulu.", 14, false), 8);
            String action = stages.isSessionComplete(stage) ? "Ulangi " + NAMES[stage]
                    : stages.hasSession(stage) ? "Lanjutkan " + NAMES[stage] : "Mulai " + NAMES[stage];
            Button button = EngklekUi.button(activity, available ? action : "Nirokke terkunci", () -> {
                if (stages.isSessionComplete(selected)) stages.restartSession(selected);
                Class<? extends Activity> target = engklek ? EngklekActivity.class : PetakUmpetActivity.class;
                activity.startActivity(new Intent(activity, target).putExtra("level", selected));
            });
            button.setEnabled(available);
            EngklekUi.add(card, button, 14);
            EngklekUi.add(page, card, 18);
        }
        if (stages.isCompleted(0) && stages.isCompleted(1)) {
            EngklekUi.add(page, EngklekUi.text(activity,
                    "Level 1 selesai! Kamu bisa mengulang kedua tahap. Level 2 sedang disiapkan.", 17, true), 20);
        }
        EngklekUi.install(activity, page);
    }
}
