# Perubahan V20 — 0.15.0

## Struktur level

Petak Umpet dan Engklek mempunyai tepat dua simpul level pada peta. Level 1 membuka pemilihan Niteni dan Nirokke; Nirokke tersedia setelah Niteni selesai. Level 2 ditandai Segera hadir dan tetap tidak dapat dibuka. Nambahi tidak ditampilkan pada versi sementara ini. Data serta class lama dipertahankan untuk pengembangan berikutnya.

Progres versi sebelumnya tetap dibaca. Penyelesaian kedua tahap dihitung sebagai penyelesaian Level 1; data Nambahi lama tidak membuka Level 2. Mengulang satu tahap tidak mengunci kembali tahap yang sudah pernah diperoleh.

## Petak Umpet

- Bangun digambar lebih dahulu, kemudian ditutup sebagian oleh semak, rumput, pot atau pagar. Fragmen bangun tetap tampak dan mempunyai target sentuh minimal 48 dp.
- Niteni menyediakan penanda dan nama bangun. Nirokke tidak menyediakan penanda; semua posisi per benda berbeda dari Niteni.
- Selesai mencari keenam bangun menyelesaikan tahap tersebut. Papan susun Nambahi belum ditampilkan pada dua tahap aktif.

## Engklek sesuai pemetaan CP

| Tahap | Kegiatan aktif |
| --- | --- |
| Niteni | Melipat dan membentangkan contoh kubus, balok, dan satu pola gagal. |
| Nirokke | Lima bidang + satu tambahan untuk kubus dan balok; empat + dua untuk kubus; tiga + tiga untuk balok; menguraikan kubus dan balok menjadi enam bidang. |

Papan dan animasi lipatan bergantian di arena yang sama. Pada kegiatan menguraikan, bangun tertutup ditampilkan terlebih dahulu; Buka rusuk membentangkannya sebelum siswa memilih Mulai melompat. Tokoh bergerak dengan animasi lompatan ke kotak pilihan. Pilihan yang salah disertai umpan balik dan petunjuk. Tombol lipatan diperbarui kembali saat aplikasi dibuka setelah sempat ditinggalkan di tengah animasi; pemilihan bidang menunggu pembukaan rusuk benar-benar selesai.

## Pembagian class utama

| Class | Tanggung jawab |
| --- | --- |
| GeometryLevelStore | Menerjemahkan progres tahap lama menjadi status dua level. |
| GeometryStageMenu | Pemilihan Niteni dan Nirokke di dalam Level 1. |
| PetakUmpetHiding | Jenis penutup dan letak fragmen bangun yang terlihat. |
| PetakUmpetCoverArtwork | Menggambar semak, rumput, pot, dan pagar di depan bangun. |
| EngklekArenaView | Pergantian papan, contoh bangun dan animasi lipatan pada satu arena. |
| EngklekHopperArtwork | Menggambar tokoh yang melompat. |

Activity, model sesi, katalog, penyimpanan dan renderer tetap dipisah. Daftar file Java lengkap yang diubah tersedia di akhir dokumen ini.

## Instalasi dan pembaruan

`versionCode=20`, `versionName=0.15.0`. ID aplikasi tetap `id.nusmatika.dakon`. Script memakai kembali kunci pribadi laptop dari `%USERPROFILE%\.nusmatika\signing`; paket tidak berisi keystore, password, konfigurasi SDK atau hasil build. Pembaruan ke instalasi yang ada memerlukan kunci penandatanganan yang cocok, seperti dijelaskan dalam UPDATE_APLIKASI.md.

Untuk build APK, jalankan dari folder yang berisi gradlew.bat:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\nusmatika.ps1 -Action Apk
```

APK berada di `app\build\outputs\apk\debug\app-debug.apk`. Untuk memasang dan membuka pada HP/emulator yang terdeteksi, ganti `Apk` dengan `Run`.

## File Java yang berubah

Semua class berikut berada di `app/src/main/java/id/nusmatika/dakon/`. Salin paket utuh agar dependensi antarkelas ikut tersedia.

| File | Status |
| --- | --- |
| `EngklekActivity.java` | diubah |
| `EngklekArenaView.java` | baru |
| `EngklekBoardView.java` | diubah |
| `EngklekCatalog.java` | diubah |
| `EngklekFoldView.java` | diubah |
| `EngklekHopperArtwork.java` | baru |
| `EngklekMapActivity.java` | diubah |
| `EngklekSession.java` | diubah |
| `EngklekUi.java` | diubah |
| `GeometryLevelStore.java` | baru |
| `GeometryStageMenu.java` | baru |
| `LearningPathMapActivity.java` | diubah |
| `PetakUmpetActivity.java` | diubah |
| `PetakUmpetArtwork.java` | diubah |
| `PetakUmpetCatalog.java` | diubah |
| `PetakUmpetCoverArtwork.java` | baru |
| `PetakUmpetHiding.java` | baru |
| `PetakUmpetMapActivity.java` | diubah |
| `PetakUmpetSceneView.java` | diubah |

Pengujian tambahan: `tests/id/nusmatika/dakon/GeometryCourseTest.java`; `EngklekTest.java` diperbarui. Daftar model/task uji pada `build.gradle` serta nomor versi pada `version.properties` juga diperbarui.

Cuplikan tampilan hasil pengujian berada di `docs/screenshots-v20/`: peta level, persembunyian Niteni/Nirokke, lipatan pada satu arena, tokoh melompat, penguraian bangun dan penyelesaian Level 1.
