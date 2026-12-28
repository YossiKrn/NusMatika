# NusMatika

Aplikasi Android native Java untuk pembelajaran matematika SD melalui permainan tradisional dan pendekatan Niteni, Nirokke, Nambahi. Versi V41 / 0.36.0 berisi seluruh progres sebelumnya, dengan lima permainan yang terhubung pada menu utama.

| Permainan | Isi yang tersedia |
| --- | --- |
| Dakon | Kelipatan, faktor, KPK dan FPB; kegiatan 3N dan penyimpanan progres |
| Balap Karung | Jarak, kecepatan rata-rata dan waktu; balapan serta latihan JKW |
| Kelereng | Permainan kelereng dengan peta level, bidikan, dan LKPD. |
| Petak Umpet | Amati Raka dan berlatih menyusun gerbang. Di Level 1, susun huruf L dan hitung bangun penyusunnya secara mandiri. Level 2 segera hadir. |
| Engklek | Tahap Belajar: amati lipatan, lengkapi dan uraikan kubus/balok. Level 1: Nambahi, temukan pola dan berikan alasan. Level 2: segera hadir. |

Tahap Belajar Engklek memiliki **9 kegiatan**: 3 pengamatan Niteni dan 6 latihan Nirokke. Pemeriksaan geometrinya memeriksa apakah enam bidang dapat menutup tanpa bertumpuk, termasuk ukuran pasangan bidang balok 3 × 2 × 1. Level 1 membuka kembali kegiatan Nambahi yang sudah ada: papan susun pada Petak Umpet serta lima kegiatan pola, penilaian dan kotak kado pada Engklek.

## Unduh aplikasi

**[Unduh APK NusMatika terbaru](https://github.com/YossiKrn/NusMatika/releases/latest/download/NusMatika.apk)**

| Berkas | Tautan | Ketersediaan |
| --- | --- | --- |
| APK Android untuk dipasang di HP | [Unduh NusMatika.apk](https://github.com/YossiKrn/NusMatika/releases/latest/download/NusMatika.apk) | Mengikuti rilis terbaru setelah build otomatis pertama berhasil. |
| Riwayat versi aplikasi | [GitHub Releases](https://github.com/YossiKrn/NusMatika/releases) | APK dan checksum dari build yang sudah diterbitkan. |
| Source code proyek lengkap | [Unduh source code ZIP](https://github.com/YossiKrn/NusMatika/archive/refs/heads/main.zip) | Berisi source code yang sudah dipush ke branch main. |

Setelah [pengaturan satu kali](docs/APK_OTOMATIS.md), setiap push ke `main` menguji, membangun dan menerbitkan APK menggunakan GitHub Actions. Tautan unduhan di atas tetap sama untuk build berikutnya. Sebelum rilis pertama berhasil, tautan APK belum tersedia; pemilik dapat melihat prosesnya pada [tab Actions](https://github.com/YossiKrn/NusMatika/actions/workflows/apk-release.yml).

Untuk menggunakan aplikasi di HP, unduh **NusMatika.apk**. Source ZIP adalah proyek untuk pengembangan dan perlu dibangun terlebih dahulu agar menghasilkan APK.

## Cara memasang di HP

1. Gunakan HP Android **8.0 atau lebih baru**.
2. Unduh APK dari halaman Releases menggunakan HP, atau kirim APK yang sudah dibangun dari laptop ke HP.
3. Buka berkas APK. Jika Android meminta izin pemasangan dari aplikasi yang membuka file tersebut, berikan izin lalu lanjutkan pemasangan.
4. Setelah pemasangan selesai, buka **NusMatika** dari daftar aplikasi.

Setelah APK terpasang, permainan dapat digunakan tanpa koneksi internet. Android Studio, JDK, Gradle, dan USB debugging hanya diperlukan untuk pengembangan/pemasangan melalui laptop; pengguna yang memasang berkas APK langsung tidak perlu menyiapkannya.

### Memperbarui versi aplikasi

Gunakan APK versi lebih baru dengan ID aplikasi dan kunci penandatanganan yang sama. Android akan menawarkan pembaruan pada aplikasi yang sudah terpasang, dan progres tetap tersimpan. Keadaan khusus APK V17 kiriman lama dijelaskan pada [panduan pembaruan](docs/UPDATE_APLIKASI.md): keystore aslinya belum tersedia sehingga APK dengan kunci berbeda akan ditolak sebagai update. Mengganti nama berkas APK tidak mengatasi perbedaan kunci.

## Panduan penggunaan aplikasi

### Mulai belajar

1. Buka NusMatika dan ikuti layar pembuka hingga menu **Pilih permainan**.
2. Pilih **Dakon**, **Balap Karung**, **Petak Umpet**, atau **Engklek**. Gulir menu bila kartu permainan belum terlihat.
3. Pada keempat permainan, buka simpul paling bawah **Tahap Belajar**, lalu pilih **Niteni**. Setelah Niteni selesai, **Nirokke** terbuka.
4. Selesaikan kedua tahap untuk membuka gembok **Level 1 · Nambahi**. Level 2 Dakon memuat latihan Nambahi tiga bilangan; pada tiga game lain masih **Segera hadir**.
5. Baca instruksi di layar, lakukan aktivitasnya, lalu gunakan tombol pemeriksaan atau lanjut yang tersedia.

Kegiatan mengikuti pendekatan **3N**:

| Tahap | Kegiatan belajar |
| --- | --- |
| **Niteni** | Mengamati contoh, mengenali unsur permainan dan memahami konsep matematika yang digunakan. |
| **Nirokke** | Mencoba mengikuti contoh melalui latihan terbimbing. |
| **Nambahi** | Mengembangkan penyelesaian, mencoba tantangan lain dan memeriksa jawaban sendiri. |

### Dakon

Gunakan papan dan biji sesuai instruksi untuk mempelajari kelipatan, faktor, KPK, dan FPB. Amati contoh terlebih dahulu, lalu kerjakan latihan pada tahap yang terbuka. Perhatikan lubang yang menjadi persekutuan sebelum menentukan KPK atau FPB. Periksa jawaban untuk memperoleh umpan balik dan lanjutkan setelah kegiatan selesai.

### Balap Karung

Amati balapan dan hubungan antara **jarak, waktu, dan kecepatan rata-rata**. Pada latihan, satu besaran disembunyikan dan perlu dihitung dari informasi yang tersedia. Masukkan jawaban sesuai satuan pada soal, kemudian periksa. Gunakan hubungan `jarak = kecepatan × waktu`, `kecepatan = jarak ÷ waktu`, atau `waktu = jarak ÷ kecepatan` sesuai yang ditanyakan.

### Peta level keempat permainan

Tampilan jalur, simpul hijau, dan gembok abu-abu mengikuti peta Dakon/Balap Karung. Karakter pendamping ditempatkan di samping Tahap Belajar, satu karakter pada area jalur.

| Simpul dari bawah | Isi dan pembukaan |
| --- | --- |
| **Tahap Belajar** | Niteni lalu Nirokke. Tidak diberi nomor level. Nirokke terbuka setelah Niteni selesai. |
| **Level 1** | Nambahi. Gembok terbuka setelah kedua tahap belajar selesai. |
| **Level 2** | Dakon: Nambahi tiga bilangan, terbuka setelah Level 1. Balap Karung, Petak Umpet dan Engklek: **Segera hadir**. |

Ketuk simpul untuk membaca isinya. Simpul yang bergembok menampilkan syarat pembukaannya. Progres lama tetap tersimpan; pengelompokan peta tidak mengubah nomor sesi dalam penyimpanan.

### Panduan suara

Ketuk speaker di kanan atas untuk mendengarkan petunjuk. Ketuk lagi untuk mematikannya. Petunjuk mengikuti langkah di layar. Di Balap Karung, speaker juga mengatur efek suara. Kelima permainan memakai rekaman bahasa Indonesia yang disertakan dalam aplikasi. Jika teks baru belum punya rekaman, aplikasi mencoba suara Indonesia lokal dari Android.

### Petak Umpet

1. **Niteni**. Amati Raka mengetuk bagian bangun yang mengintip dari persembunyiannya. Tekan **Berikutnya** setelah setiap gerakan. Raka mengumpulkan enam bangun, memutar balok, menyusun gerbang, lalu menunjukkan cara menghitung balok yang berdiri tegak. Tekan **Ulangi contoh** untuk melihat gerakannya lagi.
2. **Nirokke**. Cari bangun di tempat baru sesuai petunjuk Raka. Gunakan **Petunjuk** untuk melihat penanda. Tarik bangun yang disorot ke petak bergaris atau ketuk petaknya. Jika perlu, tekan **Putar balok** lebih dulu. **Lihat gerakan** memperagakan satu langkah. Kamu tetap perlu memasangnya sendiri. Hitung balok yang berdiri tegak, pilih jawaban, lalu tekan **Periksa jawaban**.
3. **Level 1 · Nambahi**. Gunakan keenam temuan untuk menyusun huruf L pada papan kosong. Dekatkan sisi bangun agar menempel atau tarik kembali untuk melepaskannya. Pilih bangun untuk memutar atau mengambilnya lagi. Tekan **Periksa susunan**, pilih jumlah balok dan kubus, lalu tekan **Periksa jawaban**. Jika keliru, perbaiki jawaban tanpa mengulang dari awal.

Di bawah papan Nambahi, ketuk **Putar**, **Ambil lagi**, atau **Ulangi** untuk melihat fungsinya. Ketuk tombol yang sama sekali lagi untuk menjalankannya. Ketuk bangun lain untuk mengganti pilihan. **Ulangi** mengosongkan seluruh papan.

Pada Niteni dan Nirokke, suara Raka mengikuti pengaturan suara saat tahap belajar dibuka. Ketuk ikon putar ulang di samping speaker untuk mengulangi contoh atau narasi. Jika animasi Android dimatikan, peragaan langsung menampilkan hasil langkahnya.

### Engklek

**Niteni**. Ketuk **Lipat pola**, lalu **Buka pola**. Lihat apakah semua sisi menutup atau ada yang bertumpuk. Ketuk **Lanjut** atau **Selesai**.

**Nirokke**. Ketuk kotak kosong agar tokoh melompat. Kotak biru sudah terpasang. Ketuk lagi kotak pilihanmu untuk membatalkannya. Kamu juga bisa memilih lewat **Daftar kotak**.

1. Lengkapi **satu bidang** dari lima bidang yang tersedia, masing-masing untuk kubus dan balok.
2. Lengkapi **dua bidang kubus** dari empat bidang yang tersedia, lalu **tiga bidang balok** dari tiga bidang yang tersedia.
3. Ketuk **Buka kubus** atau **Buka balok**. Ingat letak kotaknya, lalu ketuk **Mulai menyusun**. Pilih enam kotak pada papan kosong.
4. Tekan **Periksa lipatan**. Gunakan **Petunjuk** atau **Pilih ulang** jika perlu.

Pada papan balok, angka menunjukkan ukuran bidang dalam satuan. Enam bidang harus tersambung, memiliki pasangan ukuran yang cocok, dan dapat menutup tanpa bertumpuk. Tahap Nirokke selesai setelah keenam latihan tuntas.

**Level 1 · Nambahi:** temukan minimal satu jaring-jaring kubus lain, nilai dua susunan beserta alasannya, lalu pilih pola karton untuk kotak kado kubus dan balok. Pilihan jawaban dan alasan diperiksa bersama. Materi dan aturan pemeriksaan menggunakan katalog kegiatan yang sudah ada.

### Progres dan melanjutkan permainan

Progres disimpan otomatis pada perangkat yang digunakan. Buka kembali permainan untuk melanjutkan kegiatan yang tersimpan. Tahap yang telah terbuka tetap terbuka ketika latihan sebelumnya diulangi. Progres lokal dapat hilang jika data aplikasi dihapus atau aplikasi dicopot; pembaruan dengan kunci yang cocok mempertahankan data aplikasi.

## Mulai dari terminal VS Code Windows

Buka folder yang langsung berisi `gradlew.bat`, `app`, `scripts`, dan `nusmatika.ps1`.

```powershell
# Menyiapkan JDK17, lokasi SDK, konfigurasi workspace dan kunci lokal; lalu membuat APK.
powershell -NoProfile -ExecutionPolicy Bypass -File .\nusmatika.ps1 -Action Apk

# Pemeriksaan lengkap: 13 program uji JVM, APK, dan Android Lint.
powershell -NoProfile -ExecutionPolicy Bypass -File .\nusmatika.ps1 -Action Check

# Dengan satu emulator/HP siap, periksa kompatibilitas, pasang, lalu buka aplikasi.
powershell -NoProfile -ExecutionPolicy Bypass -File .\nusmatika.ps1 -Action Run
```

JDK 17 dan Android SDK yang sudah terpasang digunakan kembali. Script mencari Microsoft JDK17 pada Program Files, SDK dari ANDROID_HOME / ANDROID_SDK_ROOT atau `%LOCALAPPDATA%\Android\Sdk`. Jika lokasinya berbeda:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\nusmatika.ps1 -Action Apk -JdkHome "C:\Program Files\Microsoft\jdk-17.0.21.102-hotspot" -SdkRoot "C:\Users\YOSSI\AppData\Local\Android\Sdk"
```

Pengaturan JDK berlaku untuk proses script dan workspace NusMatika. Konfigurasi Java global dan konfigurasi Flutter tidak diubah. Pada build pertama Gradle dapat mengunduh dependensi dan komponen SDK yang diperlukan.

APK berada di `app\build\outputs\apk\debug\app-debug.apk`. Emulator tidak diperlukan untuk membuat APK.

## Publikasi source code ke GitHub

Jika repository lokal sudah berisi kode V19, salin isi `nusmatika-android` V21 ke folder proyek tersebut. Pertahankan `.git`, `local.properties`, `signing.properties`, dan kunci pribadi lokal; paket sumber ini tidak membawa file tersebut. Periksa perubahan pada Source Control VS Code. Jangan gunakan `git init` lagi pada repository lama.

Jalankan dari folder proyek yang baru diekstrak atau folder repository yang sudah diperbarui:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\nusmatika.ps1 -Action Publish
```

Tempel URL repository GitHub saat diminta, misalnya `https://github.com/NAMA_AKUN/NusMatika.git`. Login melalui alur Git jika diminta. Script mengambil commit README awal, menjadikannya dasar riwayat lokal tanpa mengganti file proyek, menambahkan seluruh progres sebagai commit berikutnya, lalu melakukan push ke branch default repository. Tidak memakai force push atau menghapus riwayat. Isi README terbaru menggantikan README awal pada versi kerja; README awal tetap dapat dilihat pada commit sebelumnya.

Nama/email commit diminta hanya bila Git belum dikonfigurasi; konfigurasi penulis disimpan lokal pada repository ini. Git untuk Windows harus sudah tersedia. Repository yang telah berisi kode selain README/license/gitignore dihentikan agar tidak tertimpa. Baca [panduan GitHub](docs/GITHUB.md) untuk keadaan itu.

Cache, build output, APK, konfigurasi SDK dan kunci privat dikecualikan dari Git. File `gradlew`, `gradlew.bat`, dan `gradle/wrapper` tetap disertakan.

## Pembaruan aplikasi dan batasan APK V17

ID tetap **id.nusmatika.dakon**, sama seperti V17. Nomor versi sekarang **21 / 0.16.0** dan tidak memakai suffix ID untuk debug/release. Kunci penandatanganan yang sama dipakai kembali pada build berikutnya.

**APK V17 kiriman lama mempunyai sertifikat berbeda, sedangkan keystore aslinya tidak ditemukan dalam arsip yang tersedia. Tanpa keystore itu, APK baru tidak bisa memperbarui instalasi V17 kiriman secara langsung. Mengganti nama APK atau menaikkan versi tidak menyelesaikan perbedaan kunci.** Script Run memeriksa sertifikat sebelum memasang dan berhenti jika tidak cocok, dengan instalasi/data lama tetap utuh. Script tidak menjalankan uninstall.

Jika keystore V17 asli tersedia, impor lokal melalui Setup; kuncinya tetap di komputer pemilik:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\nusmatika.ps1 -Action Setup -KeystorePath "D:\Cadangan\V17\debug.keystore" -KeyAlias androiddebugkey -StorePassword android -KeyPassword android
powershell -NoProfile -ExecutionPolicy Bypass -File .\nusmatika.ps1 -Action Run
```

Contoh password/alias di atas mengikuti script build pengembangan V17. Untuk kunci lain, gunakan password/alias kunci tersebut. Keystore pengganti yang baru dibuat tidak dapat menyamai sertifikat V17. Untuk mencoba seluruh progres sekarang, gunakan emulator/perangkat uji yang belum terpasang APK V17 kiriman.

Script Setup mempertahankan kunci Gradle laptop bila tersedia. Jika belum ada, dibuat kunci pengembangan baru sekali. Kunci dan catatannya disimpan di `%USERPROFILE%\.nusmatika\signing`, di luar proyek. **Cadangkan seluruh folder tersebut secara privat** agar build di komputer baru memakai kunci yang sama. Kunci privat dan password tidak disertakan dalam ZIP sumber/GitHub. Baca [panduan pembaruan](docs/UPDATE_APLIKASI.md).

## Membuat versi berikutnya

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\nusmatika.ps1 -Action Bump -VersionName 0.16.1
powershell -NoProfile -ExecutionPolicy Bypass -File .\nusmatika.ps1 -Action Apk
```

Perintah Bump menaikkan `versionCode` satu angka pada `version.properties`. Nomor versi hanya diatur di file tersebut; ID dan kunci tidak berubah. Pasang APK baru menggunakan Run atau kirim APK yang dibangun dengan kunci yang sama kepada pengguna. Ini pembaruan melalui APK, bukan layanan unduhan otomatis di aplikasi.

## Struktur kode

- `app/src/main/java/id/nusmatika/feature`: satu folder per permainan (`dakon`, `balapkarung`, `kelereng`, `petakumpet`, `engklek`) dan `awal` untuk halaman pembuka, masuk, menu, dan pengaturan.
- `app/src/main/java/id/nusmatika/core`: kode yang dipakai bersama, yaitu `karakter`, `peta`, `ui`, dan `data`.
- `app/src/main/java/id/nusmatika/legacy`: halaman Dakon versi lama.
- `app/src/main/assets`: font Nunito beserta lisensi OFL dan atlas karakter Nara.
- `tests/id/nusmatika`: susunan folder sama seperti kode; pengujian logika tanpa dependensi JUnit Android.
- `scripts`: pengaturan lingkungan, pemeriksaan pemasangan, publikasi GitHub dan peningkatan versi.
- `docs`: panduan, catatan perubahan dan hasil pengujian. Laporan V18 dan V19 adalah catatan historis. Lihat [perubahan V21](docs/PERUBAHAN_V21.md) dan [pengujian V21](docs/PENGUJIAN_V21.md).

Toolchain: JDK17, Gradle Wrapper 8.11.1, Android Gradle Plugin 8.9.2, compileSdk/targetSdk35, minSdk26 (Android8). Android Studio bisa memakai wrapper yang sama; untuk importer VS Code gunakan konfigurasi workspace yang dihasilkan Setup.

## Penerbitan APK otomatis

Pemilik repository cukup melakukan pengaturan satu kali dari terminal laptop yang biasa dipakai membangun APK:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\Enable-APK-Automation.ps1
```

Script memakai kunci lokal NusMatika yang sudah ada, menyiapkan GitHub Actions Secrets, lalu menjalankan build pertama. Selesaikan login GitHub melalui browser bila diminta. Jika belum tersedia, GitHub CLI dipasang melalui WinGet.

Setelah itu setiap push ke `main` akan menjalankan uji logika, Lint dan build APK release. Build yang berhasil menerbitkan **NusMatika.apk** pada GitHub Releases. Pengguna cukup membuka tautan unduhan tetap pada bagian Unduh aplikasi. Nomor versi aplikasi mengikuti `version.properties`; gunakan Bump seperti biasa saat menerbitkan nomor versi baru.

Panduan konfigurasi, menjalankan ulang, dan menonaktifkan publikasi tersedia pada [APK_OTOMATIS.md](docs/APK_OTOMATIS.md).
