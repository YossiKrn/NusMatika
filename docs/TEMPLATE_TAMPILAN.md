# Template tampilan halaman soal

Semua template ada di `app/src/main/java/id/nusmatika/core/template/`.
Kamu cukup membuat papan permainan dan soalnya. Tombol keluar, bilah progres, huruf, warna tema,
area aman layar, dan papan ketik sudah diurus template.

| File | Isinya | Dipanggil langsung? |
|---|---|---|
| `LessonPage` | Kerangka halaman soal | Ya, `new LessonPage(...)` |
| `GameUi` | Tombol, pilihan, kotak isian | Ya, lewat `page.ui` |
| `Choices` | Hasil dari `ui.choices(...)` | Tidak |
| `AnswerField` | Hasil dari `ui.number(...)` dan `ui.reason(...)` | Tidak |
| `RaisedButton` | Gambar tombol timbul | Tidak |
| `core/ui/MainButton` | Tombol utama semua permainan | Tidak, sudah dipasang `LessonPage` dan peta level |
| `core/ui/GameStyle` | Huruf, warna, ukuran, dan sudut semua permainan | Hanya untuk halaman kanvas |

Template peta level tetap di `core/peta/`.

## Pendamping Engklek

`LessonCharacter.RANI` menampilkan Rani di samping soal, di tutorial, dan di petunjuk.
Rani menunduk dan memiringkan kepala serta bahu ke arah sudut kertas yang dilipat di lantai. Setelah topi selesai, ia duduk tegak, mengangkat topi setinggi dada, lalu tersenyum ke arah pemain.
Saat animasi Android dimatikan, Rani memegang topi yang sudah jadi. Peta dan papan Engklek tetap memakai pose melompat.

![Pratinjau Rani melipat topi kertas](screenshots/rani-origami.gif)

Pratinjau ini hanya untuk dokumentasi. Aplikasi menggambar Rani dan kertas langsung di kanvas Android.

## Contoh lengkap

```java
package id.nusmatika.feature.namapermainan;

import id.nusmatika.core.template.AnswerField;
import id.nusmatika.core.template.Choices;
import id.nusmatika.core.karakter.LessonCharacter;
import id.nusmatika.core.template.LessonPage;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;

public final class ContohActivity extends Activity {
    private LessonPage page;
    private int pilihan = -1;
    private String panjang = "";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        page = new LessonPage(this, "Kembali ke peta", this::finish, LessonCharacter.RANI);
        tampilkan();
    }
    private void tampilkan() {
        page.clear(true);
        page.progress(.4f);
        page.title("Nirokke · 2/5", "Kenali kubus");
        page.instruction("Amati bangunnya, lalu jawab.");
        page.board(new View(this), 220);        // ganti dengan papan permainanmu
        page.add(page.ui.row(page.ui.button("Putar", () -> { }), page.ui.button("Ulangi", () -> { })));

        page.add(page.ui.label("Bangun apa ini?"), 16);
        Choices bangun = page.ui.choices(1, nomor -> { pilihan = nomor; page.clearMessage(); },
                "Kubus, karena semua sisinya sama besar", "Balok, karena ada sisi yang lebih panjang dari sisi lainnya");
        bangun.select(pilihan);
        page.add(bangun, 8);

        AnswerField rusuk = page.ui.number("Panjang rusuk", "0", "cm").fill(panjang)
                .onChange(tulisan -> panjang = tulisan);
        page.add(rusuk, 16);
        page.primary("Periksa", this::periksa);
    }
    private void periksa() {
        page.hideKeyboard();
        if (pilihan != 0) page.wrong("Belum tepat. Coba lihat sisinya lagi.");
        else if (!panjang.equals("3")) page.wrong("Hitung lagi panjang rusuknya.");
        else {
            page.correct("Benar! Semua sisinya sama besar.");
            page.primary("Lanjut", () -> page.celebrate(this::finish));
        }
    }
}
```

Contoh nyata: `feature/kelereng/KelerengActivity.java`.

## Halaman: `LessonPage`

| Fungsi | Gunanya |
|---|---|
| `clear(true)` | Kosongkan isi dan mulai dari atas. Pakai `false` agar posisi gulir tetap. |
| `title("Nirokke · 1/3", "Judul")` | Baris kecil dan judul |
| `instruction("...")` | Pasang petunjuk. Simpan `TextView` yang dikembalikan jika petunjuk berubah selama latihan. |
| `lessonBoard(papan, true)` | Pasang papan yang menyesuaikan lebar dan sisakan ruang untuk penghitung serta tombol. Gunakan `false` bila tanpa alat. |
| `boardCounter()` | Tambahkan teks progres di bawah papan. Perbarui isinya dengan `setText()`. |
| `boardTools(tombol1, tombol2)` | Pasang tombol dari `ui.button(...)` dalam satu baris dengan lebar yang sama. |
| `board(papan, 220)`, `wideBoard(papan)`, `fullBoard(papan, 260)` | Pasang papan permainan. Lihat "Ukuran papan" di bawah. |
| `add(view)` atau `add(view, 8)` | Pasang elemen. Angka = jarak ke atas dalam dp. |
| `progress(0.4f)` | Bilah progres, dari 0 sampai 1 |
| `primary("Periksa", aksi)` | Tulisan dan aksi tombol besar |
| `primaryEnabled(false)` | Tombol besar jadi abu-abu karena syarat belum terpenuhi |
| `primaryBusy(true)` | Tahan tombol sebentar selama papan bergerak |
| `correct("...")`, `wrong("...")`, `clearMessage()` | Pesan benar, pesan salah, hapus pesan |
| `scrollTo(view)` | Gulir ke elemen yang belum benar |
| `hideKeyboard()` | Tutup papan ketik |
| `celebrate(aksi)` | Layar "Level selesai!" |

### Ukuran papan

| Fungsi | Lebar | Tinggi | Cocok untuk |
|---|---|---|---|
| `add(papan)` | Ada jarak kiri dan kanan | Dihitung papan di `onMeasure` | Papan yang sudah ada |
| `board(papan, 220)` | Ada jarak kiri dan kanan | Angka yang kamu tulis, dalam dp | Papan dengan tinggi tetap |
| `lessonBoard(papan, true)` | Di tengah, mengikuti ruang yang tersedia | Dihitung papan di `onMeasure` | Papan Petak Umpet dan Engklek. Pada layar pendek, halaman bisa digulir agar kotak tetap mudah diketuk. |
| `wideBoard(papan)` | Selebar layar | Dihitung papan di `onMeasure` | Papan yang perlu mencapai tepi layar |
| `fullBoard(papan, 260)` | Selebar layar | Semua ruang kosong, paling kecil 260 dp | Papan yang perlu seluas mungkin |

`fullBoard` hanya berguna kalau papannya mengikuti tinggi yang diberikan. Papan yang menghitung
tingginya dari lebar, seperti `EngklekBoardView` dan `PetakUmpetSceneView`, akan menyisakan ruang kosong.

## Elemen: `page.ui`

| Fungsi | Gunanya |
|---|---|
| `button("Putar", aksi)` | Tombol putih timbul |
| `row(tombol1, tombol2)` | Beberapa tombol sejajar |
| `label("Jawabanmu")` | Judul kecil |
| `text("...", 16, false)` | Tulisan biasa. `true` untuk huruf tebal. |
| `choices(3, aksi, "Nol", "Lancip")` | Pilihan jawaban, paling banyak 3 per baris. Pakai 1 untuk kalimat. |
| `number("Besar sudut", "0–180", "°")` | Kotak angka. Satuan boleh `""`. |
| `reason("Alasanmu", "...")` | Kotak tulisan panjang |

Pada pilihan: `select(nomor)`, `selected()`, `lock(true)`. Nomornya mulai dari 0; -1 berarti belum dipilih.
Pada kotak isian: `value()`, `fill("...")`, `onChange(...)`, `limit(4)`, `lock(true)`, `beside(tombol)`.

## Halaman yang digambar di kanvas: `GameStyle`

Dakon dan Balap Karung menggambar halamannya sendiri, jadi memanggil gaya yang sama lewat `GameStyle`.
Untuk mengubah gaya semua permainan, ubah angkanya di file itu.

| Fungsi | Gunanya |
|---|---|
| `small(...)`, `title(...)` | Baris kecil dan judul. Mengecil sendiri kalau terlalu panjang. |
| `label(...)` | Judul kotak isian |
| `field(...)` | Kotak isian. Isiannya sendiri dari `ui.input(true)` untuk angka, `ui.input(false)` untuk tulisan. |
| `message(...)` | Kotak pesan hijau atau merah |
| `raised(...)` | Tombol putih timbul |
| `font(context, GameStyle.BOLD)` | Huruf Nunito |

## Yang perlu diingat

- Jangan menulis warna tombol sendiri. Template sudah mengikuti warna di Pengaturan.
- Untuk papan tanpa `onMeasure`, pakai `board()` atau `fullBoard()`. Dengan `add()`, papan itu akan mendorong isi lain keluar layar.
- Simpan jawaban di data permainanmu, bukan di elemen, karena `clear()` membuang elemen lama.
- Kalau butuh elemen baru yang akan dipakai lebih dari satu permainan, tambahkan di `GameUi`.
- Mengubah file di `core/template/` mengubah semua permainan yang memakainya. Kabari dulu sebelum mengubahnya.
