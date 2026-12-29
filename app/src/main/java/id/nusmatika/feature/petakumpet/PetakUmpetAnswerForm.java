package id.nusmatika.feature.petakumpet;

import id.nusmatika.core.template.AnswerField;
import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.template.LessonPage;
import id.nusmatika.core.ui.GameAudio;

import android.view.View;

import java.util.EnumMap;
import java.util.Locale;
import java.util.function.Consumer;

/** Isian Nirokke dan Nambahi. Jumlah dicocokkan dengan bangun, alasan disimpan untuk dibahas. */
final class PetakUmpetAnswerForm {
    private final PetakUmpetActivity activity;
    private final PetakUmpetSession session;
    private final LessonPage page;
    private final GameUi ui;
    private final EnumMap<PetakUmpetCatalog.Kind, AnswerField> counts =
            new EnumMap<>(PetakUmpetCatalog.Kind.class);

    PetakUmpetAnswerForm(PetakUmpetActivity activity, LessonPage page, PetakUmpetSession session) {
        this.activity = activity;
        this.page = page;
        this.session = session;
        ui = page.ui;
    }

    void show(Runnable check) {
        boolean locked = session.isAssembled();
        if (session.getLevel() == 1) {
            page.add(number("Jumlah balok tegak", session.getPracticeAnswer(), session::setPracticeAnswer));
        } else {
            PetakUmpetCatalog.Kind[] kinds = PetakUmpetCatalog.kinds(session.getLevel());
            // Dua atau tiga kotak per baris agar label tetap terbaca pada layar kecil.
            int columns = kinds.length == 4 || activity.getResources().getConfiguration().screenWidthDp < 340 ? 2 : 3;
            for (int start = 0; start < kinds.length; start += columns) {
                View[] fields = new View[Math.min(columns, kinds.length - start)];
                for (int j = 0; j < fields.length; j++) {
                    PetakUmpetCatalog.Kind kind = kinds[start + j];
                    AnswerField field = number(kind.label(), session.getAnswer(kind), value -> session.setAnswer(kind, value));
                    counts.put(kind, field);
                    fields[j] = field;
                }
                page.add(ui.row(fields), 10);
            }
        }
        AnswerField reason = ui.reason("Bagaimana kamu menghitungnya?", "Aku menghitung …")
                .limit(PetakUmpetSession.REASON_LIMIT).fill(session.getReason()).lock(locked)
                .onChange(value -> {
                    session.setReason(value);
                    changed();
                });
        page.add(reason, 14);
        if (locked) return;
        page.add(ui.text("Tulis alasanmu dengan dua kata atau lebih.", 14, false), 5);
        page.primaryEnabled(true);
        page.primary("Periksa jawaban", () -> {
            page.hideKeyboard();
            if (!session.hasAnswer()) {
                showCountIssue();
            } else if (!session.hasReason()) {
                GameAudio.answer(false);
                page.wrong("Ceritakan caramu menghitung dengan dua kata atau lebih.");
                page.scrollTo(reason);
            } else {
                check.run();
            }
        });
    }

    void showCountIssue() {
        GameAudio.answer(false);
        if (session.getLevel() == 1) {
            page.wrong("Isi jumlah balok tegak dulu, ya.");
            return;
        }
        PetakUmpetCatalog.Kind kind = session.countToReview();
        if (kind == null) {
            page.wrong("Coba periksa susunanmu lagi, ya.");
            return;
        }
        String label = kind.label().toLowerCase(Locale.ROOT);
        page.wrong(session.getAnswer(kind).isEmpty()
                ? "Isi jumlah " + label + " dulu, ya."
                : "Coba hitung lagi jumlah " + label + ".");
        page.scrollTo((View) counts.get(kind).getParent());
    }

    private AnswerField number(String label, String saved, Consumer<String> write) {
        return ui.number(label, "?", "").limit(2).fill(saved).lock(session.isAssembled())
                .onChange(value -> {
                    write.accept(value);
                    changed();
                });
    }

    private void changed() {
        page.clearMessage();
        activity.save();
    }
}
