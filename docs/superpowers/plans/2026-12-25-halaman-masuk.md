# Halaman Akun dan Masuk: rancangan dan rencana

**Tujuan:** pengguna bisa memilih masuk dengan Google atau bermain tanpa akun.
Disetujui 25 Desember 2026. Dikerjakan langsung di folder lokal, tanpa branch, commit, atau push.

## Keputusan
- Alur (direvisi): Pembuka → **Masuk** (MASUK DENGAN GOOGLE / DAFTAR). Halaman Akun dihapus.
- Daftar memakai proses Google yang sama dengan masuk.
- Selama login belum tersambung, MAIN TANPA AKUN muncul setelah pesan belum tersedia.
- Gaya memakai Nunito, hijau `#58CC02`, dan Bara yang sudah ada.
- Bukan cakupan: email dan kata sandi, Facebook, pemindahan folder Java.

## Pilihan pembuatan
| Cara | Pertimbangan |
| --- | --- |
| Halaman native Java (dipilih) | Menyatu dengan aplikasi; pemanggilan Supabase ditulis sendiri |
| Login lewat browser | Kode lebih sedikit, tetapi pengguna keluar dari aplikasi |
| Pustaka Supabase | Lengkap, tetapi perlu menambah Kotlin |

## Tahap 1: tampilan
- [x] `AuthPageLayout`: kanvas 360 × 740, tombol, panah kembali, Bara, dan area aman.
- [x] `LoginActivity`, terdaftar di manifest dengan `exported="false"`.
- [x] `WelcomeActivity`: MULAI membuka `LoginActivity`.
- [x] Tombol Google dan Daftar menampilkan "Masuk dan daftar belum tersedia".
- [x] Periksa: `testLogic`, `lintDebug`, `assembleDebug`, lalu alur di emulator.

## Tahap 2: login sungguhan (menunggu konfigurasi)
Perlu Client ID Google (Web dan Android), Project URL, dan publishable key Supabase.
Setelah ada: Credential Manager, sesi Supabase, sinkronisasi progres, dan MULAI
langsung ke Pilih permainan bagi pengguna yang sudah masuk.
