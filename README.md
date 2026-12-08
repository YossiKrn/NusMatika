# NusMatika V41

Proyek Android native Java untuk Dakon, Balap Karung, Petak Umpet, dan Kelereng. Versi 0.36.0.

Ekstrak ZIP, buka folder yang berisi settings.gradle di Android Studio, lalu gunakan JDK 17 dan Android SDK 35. Jalankan gradlew.bat assembleDebug untuk membuat APK pengembangan. Android Studio dapat memasang dependensi Gradle pada sinkronisasi pertama.

Kode permainan ada di app/src/main/java/id/nusmatika/dakon. Aset yang digunakan aplikasi ada di app/src/main/assets dan app/src/main/res. Pengujian logika ada di tests. Di Kelereng, Nambahi memiliki lima aktivitas. Soal keempat adalah bidik dan ukur, dan soal kelima adalah LKPD sudut bertolak belakang.

## Catatan versi terdahulu

# NusMatika V23 - Animasi label level

Android native Java/Canvas, offline. Versi 0.18.0, versionCode 23.

Ketuk bulatan di jalur untuk melihat tahap 3N dan nomor pelajaran. Kartu membesar dari ujung penunjuk saat dibuka dan mengecil ke titik yang sama saat ditutup. Tombol **Mulai** membuka pelajaran, meneruskan sesi, atau memulai latihan ulang sesuai progres. Ketuk di luar kartu atau tekan Kembali untuk menutup pop-up.

Label aktif **Mulai**, **Lanjut**, atau **Ulangi** bergerak pelan di atas bulatan. Label mengecil saat kartu dibuka dan memantul ringan saat kembali.

Pembuka memakai kembali adegan buku, pose, dan tempo V18. `CharacterMotion.java` mengatur gerak Tari pada jalur. `NaraGuideArtwork.java` dan `SackRaceMotion.java` mengatur respons Nara di pelajaran dan lompatan pembalap.

Dakon (4 level), Balap Karung (3 level), dan kerangka Petak Umpet (3 level) dapat dibuka dari pemilih permainan. Pemilih kini dapat digulir agar ukuran kartu dan area sentuh tetap terbaca di layar kecil.

## Petak Umpet: alur yang bisa dimainkan

1. **Niteni:** temukan enam bangun di halaman sekolah dengan label dan panah di atasnya. Ketuk setiap bangun. Aplikasi menyebutkan apakah temuan itu kubus atau balok.
2. **Nirokke:** cari enam bangun tanpa label atau panah. Posisi bangun berbeda dari Niteni. Setiap benda hanya dapat dikumpulkan satu kali.
3. **Nambahi:** tarik keenam hasil pencarian ke papan. Geser bangun dan putar balok sampai susunannya membentuk huruf L. Tekan **Periksa susunan**, lalu **Selesai** setelah susunannya benar.

Contoh awal berisi empat balok berukuran 2 x 1 x 1 dan dua kubus berukuran 1 x 1 x 1. Dua balok diputar tegak dalam susunan L. Rotasi tidak mengubahnya menjadi kubus. Garis sambungan menggambarkan batas setiap benda, bukan pembagian menjadi kubus satuan.

Ini kerangka awal satu arena dan satu soal susunan L. Variasi arena/soal serta materi tampak depan, atas, samping belum diterapkan. Arahan terbaru pengguna tentang Niteni/Nirokke/Nambahi mengatur alur Petak Umpet, menggantikan rincian tahap pada dokumen rancangan awal.

## Buka di Android Studio dan VS Code

Buka folder **nusmatika-android**, yaitu folder yang langsung berisi settings.gradle dan gradlew.bat. Tidak ada subfolder android/ dalam arsip ini. Android Studio dan VS Code dapat membuka folder yang sama.

- JDK 17 untuk build; kompatibilitas sumber Java 8.
- Android SDK Platform 35, Build-Tools 35.0.0, Platform-Tools, dan emulator/perangkat API 26 ke atas.
- Gradle Wrapper 8.11.1 dan Android Gradle Plugin 8.9.2 sudah dikunci di proyek.

Di Android Studio, atur Gradle JDK 17, lakukan Sync, pilih konfigurasi app dan perangkat, lalu Run. Pada PowerShell yang sudah menemukan JDK 17 dan SDK, dari folder ini:

```powershell
.\gradlew.bat testLogic
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

APK Gradle: app/build/outputs/apk/debug/app-debug.apk. Tugas testLogic menjalankan seluruh 10 program uji JVM, termasuk pengujian lama V17. Pengujian bawaan tersimpan di tests/, bukan source set JUnit Android.

build.ps1 tetap merupakan jalur build portable lama dengan kebutuhan toolchain khusus; untuk komputer baru gunakan Gradle Wrapper di atas.

## Penyimpanan dan pengulangan

Petak Umpet memakai SharedPreferences nusmatika-petak-umpet-learning. Posisi pencarian, benda yang ditemukan, jawaban, dan status susunan disimpan. Jawaban salah tetap berada di kolom. Level berikutnya terbuka sesudah tombol Selesai pada level sebelumnya. Mengulang level tidak menghapus unlock atau inventaris yang pernah diperoleh. Tidak ada penilaian otomatis hanya karena siswa mengetik.

Jika aplikasi ditutup setelah susunan selesai dimulai, pembukaan berikutnya menampilkan susunan akhir dan tombol Selesai. Animasi berjalan hanya saat layar aktif; mode gerak berkurang langsung memperlihatkan susunan jadi.

## Peta kode Petak Umpet

| Berkas | Tanggung jawab |
| --- | --- |
| PetakUmpetCatalog.java | Jenis bangun, lokasi pencarian, enam benda dan geometri susunan L |
| PetakUmpetSession.java | Aturan 3N, isian, pemeriksaan eksplisit dan snapshot PU1 |
| PetakUmpetProgress.java | Unlock, inventaris yang sudah diperoleh, dan latihan ulang |
| PetakUmpetStore.java | Penyimpanan lokal terpisah |
| PetakUmpetMapActivity.java | Tiga node pada renderer jalur bersama |
| PetakUmpetActivity.java | Teks, input angka, tombol, keyboard, dan lifecycle |
| PetakUmpetSceneView.java | Area pencarian dan animasi dengan tombol Android aksesibel |
| PetakUmpetArtwork.java | Ilustrasi asli halaman sekolah serta proyeksi bangun |
| PetakUmpetSessionTest.java | Geometri matematis, hit region, aturan sesi dan progres |

Acuan tampilan tetap NusMatika: Nunito, warna cerah, tombol hijau, map dari bawah, dan halaman selesai tersendiri. Tidak ada gambar atau aset dari Criminal Case yang disalin. Gaya mencari objek mengikuti arahan pengguna.

Dokumentasi V17 dipertahankan di docs/README_V17.md sebagai catatan versi sebelumnya. Rincian perubahan baru ada di docs/PETAK_UMPET_V18.md.

## Penandatanganan APK

APK V23 dari workspace ini memakai kunci debug yang sama dengan APK V17 dan V19–V22 dari workspace ini. Kunci tersebut disimpan di luar arsip sumber. Android memerlukan tanda tangan yang sama untuk memasang pembaruan di atas instalasi yang sudah ada.

Catatan pengujian Petak Umpet versi sebelumnya ada di [docs/PENGUJIAN_V18.md](docs/PENGUJIAN_V18.md).
