# Pengujian V20 — 27 November 2026

## Build dan logika

Perintah `testLogic assembleDebug lintDebug` berhasil pada JDK 17, Gradle 8.11.1, Android Gradle Plugin 8.9.2 dan SDK 35.

- 13 program uji JVM menjalankan **80.610 pemeriksaan**.
- 10.092 pemeriksaan Engklek mencakup validasi lipatan, 11 pola kubus, ukuran sisi balok, sesi serta pembukaan rusuk sebelum pemilihan.
- 62 pemeriksaan GeometryCourseTest memeriksa struktur dua level, status Level 2, progres lama dan pengulangan, fragmen bangun di dalam batas objek, serta perpindahan posisi antar tahap.
- Pengujian lama Dakon, Balap Karung, LKPD, Petak Umpet dan papan susun tetap lulus.
- APK debug berhasil dibuat. Android Lint melaporkan **0 error**, dengan 44 warning nonfatal.

Model sesi lama tetap dibaca. Uji struktur level juga mencakup data lama yang sudah menyelesaikan Nambahi: keadaan itu tidak membuat Level 2 yang belum tersedia menjadi terbuka.

## UI Petak Umpet

Alur dijalankan pada emulator: peta menampilkan tepat dua level; Level 1 membuka pemilihan Niteni/Nirokke; Level 2 menampilkan pesan belum tersedia. Keenam objek pada Niteni dan Nirokke dapat dikumpulkan melalui target bagian bangun yang terlihat. Koordinat Nirokke berbeda dari Niteni, tanpa penanda nama bangun. Kedua tahap dapat diselesaikan, Level 1 ditandai selesai, dan Level 2 tetap terkunci. Nambahi tidak ditawarkan pada pemilihan tahap.

## UI Engklek dan pembaruan APK

Ketiga contoh Niteni dapat dilipat, dibentangkan dan dituntaskan: kubus, balok, dan pola gagal. Pada Nirokke, pilihan kotak keenam menggerakkan tokoh dan menghasilkan lipatan valid. Status benar bertahan setelah APK build terakhir dipasang dengan `install -r`, dan latihan dapat dilanjutkan ke kegiatan berikutnya.

Kegiatan menguraikan diawali bangun tertutup. Pemilihan kotak belum aktif sebelum contoh dibuka; Buka rusuk membentangkan keenam sisi dan menyimpan status pengamatan. Setelah Mulai melompat, bidang dapat dipilih pada papan kosong. Pemulihan sesi balok yang sudah berisi lima bidang diuji dengan menambahkan sisi terakhir, memeriksa lipatan berukuran sesuai, lalu menyelesaikan Nirokke.

Level 1 selesai tanpa menawarkan Nambahi. Level 2 tetap menampilkan pesan belum tersedia. Peta Dakon dan Balap Karung masih dapat dibuka. Tidak ditemukan FATAL EXCEPTION pada log AndroidRuntime dalam rangkaian UI ini. Latihan perantara Nirokke juga dicakup pengujian model; tidak semuanya dikerjakan ulang melalui UI.

## Animasi terputus dan kembali ke aplikasi

Pada APK build terakhir, skala durasi animator dinaikkan sementara untuk menghentikan pembukaan rusuk di tengah animasi melalui tombol Home. Setelah aplikasi dibuka kembali, tahap pengamatan belum ditandai selesai, Buka rusuk aktif kembali, animasi dapat dituntaskan, dan pemilihan bidang pada papan kosong tetap bekerja. Skala animator dikembalikan ke semula setelah uji. Tidak ditemukan crash AndroidRuntime.

## Batas pengujian

Pengujian dilakukan pada lingkungan pengembangan dan emulator AOSP Android 9/API 28. Bukan hasil pengujian pada HP fisik pengguna. Script PowerShell dan konfigurasi kunci tidak diubah pada V20; pengujiannya terdokumentasi pada laporan V19. Paket sumber tidak membawa APK atau kunci penandatanganan dari lingkungan pengujian.
