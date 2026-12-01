# Perubahan V21 / 0.16.0

Peta keempat permainan sekarang sama: Tahap Belajar di paling bawah berisi Niteni dan Nirokke; setelah keduanya selesai, Level 1 membuka Nambahi. Simpul abu-abu menggunakan gambar gembok yang sudah dipakai Dakon/Balap Karung. Satu karakter pendamping memiliki area sendiri di samping simpul bawah, sehingga dua karakter tidak lagi digambar bertumpuk.

Dakon tetap memiliki dua paket Nambahi: Level 1 untuk dua bilangan, Level 2 untuk tiga bilangan. Tiga permainan lain baru memiliki Level 1; Level 2 ditampilkan sebagai Segera hadir. Isi materi, perhitungan, dan format progres yang sudah ada dipertahankan. Nambahi Petak Umpet dan Engklek dari katalog lama dibuka kembali melalui Level 1.

## Berkas dan tanggung jawab

Semua Java berikut berada di `app/src/main/java/id/nusmatika/dakon/`.

| Berkas | Tanggung jawab |
| --- | --- |
| LearningPathProgress.java | Menghubungkan simpul peta dengan progres 3N yang sudah tersimpan; tidak mengubah kunci sesi lama. |
| LearningCourse.java | Metadata, deskripsi singkat dan tujuan halaman empat permainan. |
| LearningCourseMapActivity.java | Susunan peta dan persyaratan gembok yang sama untuk empat game. |
| LearningPathMapActivity.java | Gambar jalur, simpul, gembok, label dan posisi satu karakter pendamping. |
| DakonMapActivity.java, BalapKarungMapActivity.java, PetakUmpetMapActivity.java, EngklekMapActivity.java | Memilih metadata masing-masing permainan; kelas tetap kecil. |
| LearningStageMenuActivity.java | Pilihan Niteni dan Nirokke di dalam Tahap Belajar. |
| GeometryLevelStore.java, GeometryStageMenu.java | Penghubung kompatibilitas untuk pemanggilan menu geometri lama. |
| PetakUmpetActivity.java | Membuka kembali papan susun Nambahi yang sudah ada; menyesuaikan judul dan tombol kembali. |
| EngklekActivity.java | Judul dan tombol kembali Tahap Belajar, dengan arena pengamatan/latihan yang sama. |
| EngklekNambahiActivity.java | Halaman terpisah untuk lima kegiatan Nambahi lama. |
| EngklekAnswerPanel.java | Pilihan jawaban, alasan, serta pola karton Nambahi. |
| BalapKarungActivity.java, BalapKarungView.java | Menyesuaikan teks selesai agar tahap belajar tidak disebut Level 1/2. |

Berkas pendukung: `app/src/main/AndroidManifest.xml` mendaftarkan dua halaman baru; `build.gradle` memasukkan model peta ke pengujian JVM; `tests/id/nusmatika/dakon/GeometryCourseTest.java` menguji pemetaan, gembok dan progres lama; `version.properties` menaikkan versi menjadi 21/0.16.0; README memperbarui panduan peta.

ID aplikasi tetap `id.nusmatika.dakon`. Konfigurasi penandatanganan lokal dan workflow penerbitan APK tidak diganti oleh paket pembaruan ini. APK dapat memperbarui instalasi lama bila dibangun dengan kunci yang sama.
