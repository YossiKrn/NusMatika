package id.nusmatika.core.peta;

import id.nusmatika.core.data.LearningPathStore;
import id.nusmatika.feature.balapkarung.BalapKarungActivity;
import id.nusmatika.feature.balapkarung.BalapKarungMapActivity;
import id.nusmatika.feature.balapkarung.BalapLearningStore;
import id.nusmatika.feature.dakon.DakonLearningActivity;
import id.nusmatika.feature.dakon.DakonLearningStore;
import id.nusmatika.feature.dakon.DakonMapActivity;
import id.nusmatika.feature.engklek.EngklekActivity;
import id.nusmatika.feature.engklek.EngklekMapActivity;
import id.nusmatika.feature.engklek.EngklekNambahiActivity;
import id.nusmatika.feature.engklek.EngklekStore;
import id.nusmatika.feature.petakumpet.PetakUmpetActivity;
import id.nusmatika.feature.petakumpet.PetakUmpetMapActivity;
import id.nusmatika.feature.petakumpet.PetakUmpetStore;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

/** Shared map metadata; each game retains its own stored stages and questions. */
public enum LearningCourse {
    DAKON("Dakon", 2, DakonMapActivity.class, DakonLearningActivity.class),
    BALAP("Balap Karung", 1, BalapKarungMapActivity.class, BalapKarungActivity.class),
    PETAK("Petak Umpet", 2, PetakUmpetMapActivity.class, PetakUmpetActivity.class),
    ENGKLEK("Engklek", 2, EngklekMapActivity.class, EngklekActivity.class);
    final String title;
    final int challenges;
    final Class<? extends Activity> map, lesson;
    LearningCourse(String title, int challenges, Class<? extends Activity> map,
            Class<? extends Activity> lesson) {
        this.title = title; this.challenges = challenges; this.map = map; this.lesson = lesson;
    }
    LearningPathStore stages(Context context) {
        switch (this) {
            case DAKON: return new DakonLearningStore(context);
            case BALAP: return new BalapLearningStore(context);
            case PETAK: return new PetakUmpetStore(context);
            default: return new EngklekStore(context);
        }
    }
    boolean hasMissions() { return this == PETAK || this == ENGKLEK; }
    public Intent lessonIntent(Context context, int stage) {
        Class<? extends Activity> target = this == ENGKLEK && stage >= 2
                ? EngklekNambahiActivity.class : lesson;
        return new Intent(context, target).putExtra("level", stage);
    }
    public void openMap(Activity activity) {
        activity.startActivity(new Intent(activity, map)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
        activity.finish();
    }
    String phaseDescription(int phase) {
        switch (this) {
            case DAKON: return phase == 0 ? "Coba menaruh, menghapus, dan mengurungkan biji."
                    : "Ikuti contoh KPK dan FPB dua, lalu tiga bilangan.";
            case BALAP: return phase == 0 ? "Kenali segitiga JKW, lalu amati balapan."
                    : "Ikuti tiga contoh menghitung jarak, waktu dan kecepatan lewat balapan.";
            case PETAK: return phase == 0 ? "Amati Raka menemukan enam bangun dan menyusunnya menjadi gerbang."
                    : "Ikuti petunjuk Raka untuk mencari di tempat baru dan menyusun gerbang.";
            default: return phase == 0 ? "Lihat pola dilipat jadi kubus dan balok."
                    : "Ketuk kotak yang kurang. Lalu coba lipat polamu.";
        }
    }
    String challengeDescription(int node) {
        switch (this) {
            case DAKON: return node == 1 ? "Jawab empat soal dua bilangan. Bantuan tersedia."
                    : "Coba empat soal tiga bilangan dengan caramu.";
            case BALAP: return "Selesaikan tiga soal cerita dengan caramu.";
            case PETAK: return node == 1
                    ? "Cari 6 bangun untuk menyusun huruf L. Lalu cari lagi untuk membuat rumah."
                    : "Susun menara, lalu istana. Cari 6 bangun untuk setiap susunan. Sekarang ada tabung juga!";
            default: return node == 1
                    ? "Buat pola kubus baru. Lalu pilih pola yang pas untuk kotak kado."
                    : "Cocokkan ukuran sisi balok. Pilih pola yang pas, lalu lengkapi polamu sendiri.";
        }
    }
}
