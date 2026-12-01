# Pengujian V21 / 0.16.0

Pembaruan disiapkan dari main `cdbbd45cfc50c63cef024311e7480a8a8adee27c`.

## Build dan logika

Lingkungan: Microsoft JDK 17, Gradle 8.11.1, Android Gradle Plugin 8.9.2 dan Android SDK 35.

```powershell
.\gradlew.bat testLogic assembleDebug lintDebug
```

Hasil akhir: **BUILD SUCCESSFUL**. Sebanyak **13 program uji JVM** menyelesaikan **80.625 pemeriksaan/asersi**. Android Lint: **0 error, 48 warning**; warning tetap tercatat dalam laporan Lint, tidak disembunyikan dengan baseline baru.

Pengujian mencakup model Dakon/KPK/FPB, JKW Balap Karung, papan/lembar kerja, sesi Petak Umpet, drag/snap/rotasi susunan, semua jaring-jaring kubus, pasangan ukuran balok, serta penyimpanan sesi Engklek.

Kontrak peta yang diperbarui memeriksa:

- Niteni saja belum membuka Level 1; Niteni dan Nirokke bersama menyelesaikan Tahap Belajar.
- Level 1 tetap merujuk sesi Nambahi lama dengan indeks 2.
- Level 2 Dakon merujuk sesi tiga bilangan lama dengan indeks 3.
- Level 2 yang belum diterbitkan tetap terkunci, termasuk bila progres Nambahi lama sudah selesai.
- Mengulang tahap belajar tidak menghapus progres Nambahi; mengulang salah satu tantangan Dakon tidak menghapus tantangan lainnya.
- Progres yang pernah diperoleh tetap membuka simpul yang sama setelah latihan diulang.

## Pemeriksaan Android

Emulator Android 9 / API 28, layar 720 × 1600 dengan density 320; tambahan ukuran layar logis 640 × 1280 untuk lebar 320 dp.

Empat peta diperiksa satu per satu. Semua menampilkan Tahap Belajar, Level 1 dan Level 2; simpul terkunci memakai gembok, dan pesan Level 1 meminta kedua tahap belajar selesai. Menu Tahap Belajar memuat Niteni serta Nirokke yang terkunci pada progres baru, dan tombol Niteni membuka kegiatan permainan yang sesuai. Posisi karakter diamati pada tangkapan layar keempat peta: satu pendamping berada di samping simpul bawah, terpisah dari simpul dan labelnya.

Dengan progres penyelesaian lama pada perangkat uji, Level 1 terbuka pada empat permainan dan mengarah ke kegiatan Nambahi yang benar. Setelah keluar dari kegiatan, sesi disimpan pada kunci lama `level-2` dan status penyelesaian yang sudah diperoleh tetap ada. Level 2 Dakon membuka serta menyimpan paket tiga bilangan pada `level-3`. Pada ukuran layar kecil, simpul Tahap Belajar tetap terlihat saat peta dibuka.

Nambahi Engklek diperiksa pada tiga jenis kontrol kegiatan: menemukan pola lain, menilai susunan dengan alasan, serta memilih karton balok. Pola baru yang benar tersimpan setelah aplikasi ditutup dan dibuka kembali. Jawaban salah dan jawaban benar dengan alasan salah tidak meloloskan kegiatan. Pilihan beserta alasan yang benar meloloskan kegiatan; penyelesaian terakhir disimpan pada `level-2`, menandai Level 1 selesai di peta, dan tetap membiarkan Level 2 yang belum diterbitkan bergembok.

Pemeriksaan Android menyelesaikan **78 verifikasi**: 40 untuk peta/menu baru, 26 untuk progres dan tujuan kegiatan lama serta layar kecil, dan 12 untuk kontrol Nambahi serta penyimpanan hasil. Tidak ada `FATAL EXCEPTION` pada log AndroidRuntime selama pemeriksaan ini.

Pengujian perangkat dilakukan pada emulator API 28; build menargetkan SDK 35. Pengujian ini tidak menggantikan pemeriksaan pada HP pengguna dengan keystore lokalnya sendiri. Script merge tidak mengganti konfigurasi penandatanganan; APK debug pengujian tidak disertakan dalam paket sumber.
