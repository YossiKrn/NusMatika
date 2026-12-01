# APK dan tautan unduhan otomatis

Setelah pengaturan satu kali, setiap push ke `main` menjalankan GitHub Actions: uji logika, Android Lint, build APK release bertanda tangan, lalu publikasi APK dan checksum pada GitHub Releases. Komputer pemilik tidak perlu tetap menyala setelah kode dipush.

Tautan unduhan tetap:

https://github.com/YossiKrn/NusMatika/releases/latest/download/NusMatika.apk

Nama aset selalu **NusMatika.apk**. Tautan tersebut mengikuti rilis terbaru, sehingga README tidak perlu diedit setiap kali ada build baru. Tautan mulai berfungsi setelah build otomatis pertama berhasil; sebelum itu buka tab Actions untuk memeriksa pengaturannya.

## Pengaturan satu kali di laptop pemilik

Buka terminal PowerShell VS Code pada folder yang berisi `gradlew.bat`. Pastikan berkas workflow dan script pada panduan ini sudah dipush ke repository.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\Enable-APK-Automation.ps1
```

Script menggunakan catatan kunci yang sudah ada pada `%USERPROFILE%\.nusmatika\signing\signing.json`. Keystore, password dan alias dibaca dari laptop lalu dikirim melalui stdin ke GitHub CLI sebagai Actions Secrets. GitHub CLI mengenkripsi secret sebelum mengirimkannya. Nilainya tidak dicetak atau dimasukkan ke source code.

Jika GitHub CLI belum tersedia, script memasangnya menggunakan WinGet. Selesaikan login GitHub melalui browser bila diminta. Akun tersebut harus dapat mengelola Actions Secrets repository `YossiKrn/NusMatika`. Folder kunci yang sudah dipakai harus tersedia; script tidak membuat kunci pengganti.

Script menyimpan empat secrets berikut, mengaktifkan variable `APK_RELEASE_ENABLED=true`, lalu menjalankan build pertama:

| Secret | Isi |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Keystore asli dalam format Base64 |
| `ANDROID_KEYSTORE_PASSWORD` | Password keystore |
| `ANDROID_KEY_ALIAS` | Alias kunci yang sama dengan build lokal |
| `ANDROID_KEY_PASSWORD` | Password kunci |

Sebelum diaktifkan, job build dilewati. Bila secret tidak lengkap atau keystore tidak cocok, build berhenti dan APK tidak diterbitkan. Runner tidak membuat debug key baru untuk distribusi.

## Penggunaan berikutnya

1. Ubah source code dan uji perubahan seperti biasa.
2. Bila ingin menaikkan nomor versi yang ditampilkan di aplikasi, jalankan perintah Bump sebelum commit:

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File .\nusmatika.ps1 -Action Bump -VersionName 0.15.1
   ```

3. Commit lalu push ke `main`, termasuk perubahan `version.properties` bila ada.
4. Tunggu workflow **APK Android otomatis** pada tab Actions berhasil. Uji yang gagal menghentikan penerbitan, sehingga unduhan terakhir yang sudah berhasil tetap tersedia.
5. Pengguna mengunduh melalui tautan tetap di README lalu memasang APK untuk memperbarui aplikasi.

Nomor versi aplikasi tetap berasal dari `version.properties`, sama dengan build lokal. Workflow tidak membuat commit versi tambahan. Setiap eksekusi mempunyai tag rilis berbeda, seperti `apk-12-1`, agar rilis sebelumnya tetap dapat ditemukan. Build ulang commit lama tidak menggantikan rilis terbaru jika `main` sudah mempunyai commit lebih baru.

APK release menggunakan ID `id.nusmatika.dakon` dan kunci yang sama dengan kunci lokal yang diunggah. Ini menjaga kompatibilitas pembaruan dengan APK yang ditandatangani kunci tersebut. Batasan kunci APK V17 kiriman lama tetap dijelaskan pada [UPDATE_APLIKASI.md](UPDATE_APLIKASI.md).

## Menjalankan ulang atau menonaktifkan

Build dapat dimulai lagi melalui **Actions → APK Android otomatis → Run workflow** pada branch `main`.

Untuk menghentikan publikasi otomatis, ubah variable `APK_RELEASE_ENABLED` menjadi `false` pada Settings → Secrets and variables → Actions → Variables, atau jalankan:

```powershell
gh variable set APK_RELEASE_ENABLED --body false --repo YossiKrn/NusMatika
```

## File yang digunakan

- `.github/workflows/apk-release.yml`: pemicu push, JDK/SDK, pengujian, build dan publikasi.
- `scripts/Prepare-CI-Signing.py`: menyiapkan keystore serta `signing.properties` pada runner.
- `scripts/Enable-APK-Automation.ps1`: konfigurasi Secrets dan pengaktifan pertama dari laptop.
- `README.md`: tautan unduhan dan panduan pengguna.

Referensi: [tautan rilis GitHub](https://docs.github.com/en/repositories/releasing-projects-on-github/linking-to-releases), [Actions Secrets](https://docs.github.com/en/actions/how-tos/write-workflows/choose-what-workflows-do/use-secrets), dan [gh secret set](https://cli.github.com/manual/gh_secret_set).

## Validasi perubahan

Workflow diperiksa dengan actionlint. Dua puluh empat pemeriksaan lokal mencakup keystore asli fixture, password salah/secret hilang, encoding Unicode java.util.Properties, pengiriman secret melalui stdin, kegagalan setup sebagian dan penolakan publikasi commit lama. Script pengaturan diuji dengan PowerShell 7.7 pada Linux serta GitHub CLI pengganti; login dan WinGet di laptop Windows dijalankan pemilik saat konfigurasi.

Build `testLogic lintRelease assembleRelease` berhasil dengan JDK 17, Gradle 8.11.1 dan SDK 35. Tiga belas program logika tetap lulus. APK release diverifikasi mempunyai ID aplikasi yang sama dan sertifikat yang identik dengan kunci fixture. Keystore fixture hanya dipakai untuk pengujian; rilis untuk pengguna menunggu kunci pemilik pada Actions Secrets.

Pemasang paket juga diuji dengan repository bare lokal pengganti GitHub: perubahan masuk sebagai satu commit pada main, catatan README dan pekerjaan lain yang sedang staged tetap tersimpan, cadangan file identik, konfigurasi credential Git tetap, dan pengaktifan workflow dilakukan setelah push berhasil.

## Perbaikan pemeriksaan login Windows PowerShell 5.1

Pemeriksaan status login dan kesiapan workflow sekarang memakai ProcessStartInfo dengan output ditangkap langsung melalui .NET. Pesan stderr dari GitHub CLI tidak lagi menghentikan script sebelum exit code diperiksa. Login yang belum ada memulai proses login browser; workflow yang belum terbaca dicoba ulang. Perintah interaktif juga berjalan melalui .NET agar pesan kemajuan pada stderr tetap dapat ditampilkan tanpa menjadi error PowerShell. Kegagalan perintah yang sebenarnya tetap menghentikan setup.

Regresi perbaikan login diperiksa dengan 20 kasus pada PowerShell 7.7 Linux dengan mode native-error ketat: status belum login, pesan stderr pada perintah sukses, login dibatalkan, workflow belum siap, secret gagal diunggah, argumen native, serta byte UTF-8 secret. Jalur executable yang mengandung spasi juga diperiksa. Pemeriksaan ini tidak dijalankan langsung pada Windows PowerShell 5.1.
