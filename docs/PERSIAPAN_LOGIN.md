# Persiapan login Google dan database Supabase

Panduan ini berisi hal yang perlu disiapkan **sebelum** kode login ditulis. Aplikasi saat ini belum
tersambung ke Google atau Supabase, jadi mengikuti panduan ini tidak mengubah aplikasinya.

Diperiksa dengan panduan resmi pada 25 Desember 2026. Nama menu di situs Google dan Supabase bisa berubah.

## Daftar cek

- [ ] 1. Pekerjaan teman sudah digabungkan, dan aplikasi masih berjalan
- [ ] 2. Proyek Supabase dibuat
- [ ] 3. Tabel dibuat dari `supabase/schema.sql`
- [ ] 4. SHA-1 dari setiap kunci dikumpulkan
- [ ] 5. Client ID Google dibuat (satu Web, dan Android untuk tiap SHA-1)
- [ ] 6. Login Google dinyalakan di Supabase
- [ ] 7. Tiga nilai di bagian "Yang diserahkan" sudah terisi
- [ ] 8. Bagian "Yang perlu diputuskan" sudah dijawab

## Cara kerjanya

```text
Tombol MASUK DENGAN GOOGLE
   → Google memastikan akunnya, lalu memberi ID token ke aplikasi
   → aplikasi menukar ID token itu ke Supabase
   → Supabase mengenali pemain dengan UUID
   → progres disimpan di tabel milik pemain itu
```

Progres tetap disimpan di HP lebih dulu, lalu dikirim saat ada internet. Permainan tetap bisa dipakai
tanpa koneksi.

## Aturan kunci

| Nilai | Boleh di aplikasi dan GitHub? |
| --- | --- |
| Supabase Project URL | Boleh |
| Supabase publishable key (`sb_publishable_...`) | Boleh |
| Google Web Client ID | Boleh |
| Google Client Secret | **Jangan** |
| Supabase secret key (`sb_secret_...`) atau `service_role` | **Jangan**, kunci ini melewati RLS |
| Password database | **Jangan** |
| Keystore dan password-nya | **Jangan** |

Nilai yang bertanda "Jangan" tidak perlu dikirim ke siapa pun, termasuk ke Claude.
Kalau pernah terkirim atau ter-push, segera ganti dengan yang baru.

Publishable key aman dipasang di aplikasi **hanya jika RLS menyala** di semua tabel.
Supabase berencana menghentikan kunci lama (`anon` dan `service_role`) pada awal 2027, jadi pakai
publishable key sejak awal.

## Langkah 1: buat proyek Supabase

1. Masuk ke <https://supabase.com/dashboard>, lalu buat proyek baru.
2. Pilih region yang dekat, misalnya Singapura.
3. Simpan password database di tempat aman.

Batas paket gratis: 2 proyek aktif, database 500 MB, dan tanpa cadangan otomatis. Proyek **dijeda setelah
1 minggu tidak dipakai**. Kalau akan demo atau dinilai, buka dashboard beberapa hari sebelumnya dan pastikan
proyeknya aktif.

## Langkah 2: buat tabel

1. Di dashboard Supabase, buka **SQL Editor**.
2. Salin semua isi [`supabase/schema.sql`](../supabase/schema.sql), lalu jalankan **satu kali**.
3. Jalankan pemeriksaan ini. Kolom `rowsecurity` harus `true` untuk kedua tabel:

```sql
select tablename, rowsecurity from pg_tables where schemaname = 'public';
```

| Tabel | Isi |
| --- | --- |
| `profiles` | Satu baris per pemain: UUID dan nama panggilan |
| `progress` | Satu baris per pemain per permainan: isi progres dan waktu disimpan |

Isi kolom `data` di tabel `progress` diambil dari simpanan yang sudah ada di HP:

| `game` | Berkas simpanan di HP |
| --- | --- |
| `dakon` | `nusmatika-dakon-learning` |
| `balapkarung` | `nusmatika-balap-learning` |
| `kelereng` | `nusmatika-kelereng` |
| `petakumpet` | `nusmatika-petak-umpet-learning` dan `nusmatika-petak-umpet-susun` |
| `engklek` | `nusmatika-engklek-v1` |

Warna dan suara (`nusmatika-pengaturan`) tetap di HP masing-masing. Kalau pekerjaan teman mengubah nama atau
menambah simpanan Petak Umpet atau Engklek, tabel di atas perlu disesuaikan.

## Langkah 3: kumpulkan SHA-1

SHA-1 adalah sidik jari kunci yang menandatangani APK. Google memakainya untuk memastikan permintaan login
benar-benar datang dari NusMatika. SHA-1 bukan rahasia, sedangkan berkas keystore tetap rahasia.

Jalankan di folder proyek, di **setiap laptop** yang membangun aplikasi:

```powershell
.\gradlew.bat -q :app:signingReport | Select-String "Variant: |SHA1"
```

| Kunci | SHA-1 |
| --- | --- |
| Laptop pertama (`debug`) | |
| Laptop teman (`debug`) | |
| APK rilis yang diunduh dari GitHub | |

`release` tanpa SHA-1 berarti laptop itu belum memiliki `signing.properties`. SHA-1 rilis diambil dari laptop
yang menyimpan kunci rilis. Jika satu SHA-1 terlewat, login gagal hanya pada APK yang memakai kunci itu.

## Langkah 4: buat Client ID Google

1. Masuk ke <https://console.cloud.google.com>, lalu buat proyek, misalnya `NusMatika`.
2. Buka **Google Auth Platform** dan isi nama aplikasi serta email dukungan.
3. Pakai scope dasar saja: `openid`, email, dan profil.
4. Di menu **Clients**, buat satu client bertipe **Web application**. Client ID inilah yang dipakai di kode aplikasi.
5. Buat client bertipe **Android** untuk setiap SHA-1:
   - Package name: `id.nusmatika.dakon`
   - SHA-1: dari Langkah 3

Package name harus tetap `id.nusmatika.dakon` walaupun folder kodenya sekarang `id/nusmatika`.

Selama status proyek Google masih **Testing**, coba dulu dengan akun kalian sendiri. Sebelum dibagikan ke umum,
ubah menjadi **In production**. Pemeriksaan nama dan logo oleh Google bisa memakan beberapa hari kerja.

## Langkah 5: nyalakan Google di Supabase

1. Buka **Authentication → Providers → Google**, lalu nyalakan.
2. Di **Client IDs**, masukkan semua Client ID dipisahkan koma. **Client ID Web harus yang pertama.**
3. Biarkan **Skip nonce check** mati. Nonce mencegah token lama dipakai ulang.
4. Jika halaman itu meminta Client Secret, isi hanya di dashboard Supabase.

## Yang diserahkan

Setelah semuanya siap, isi tiga nilai ini, lalu kode login bisa mulai dikerjakan:

| Nilai | Isi |
| --- | --- |
| Google Web Client ID | `....apps.googleusercontent.com` |
| Supabase Project URL | `https://....supabase.co` |
| Supabase publishable key | `sb_publishable_...` |

## Yang perlu diputuskan

| Pertanyaan | Saran |
| --- | --- |
| Apakah MAIN TANPA AKUN tetap ada? | Tetap ada, karena tidak semua anak punya akun Google |
| Progres sebelum login dibawa ke akun? | Ya, saat pertama kali masuk |
| Progres di HP dan di akun berbeda? | Pakai yang levelnya lebih jauh, jangan menghapus otomatis |
| Satu HP dipakai beberapa anak? | Versi pertama: satu akun satu progres, dan sediakan tombol Keluar |
| Data apa yang disimpan? | Nama panggilan dan progres saja |

Pemainnya anak-anak. Sebelum dibagikan luas, siapkan kebijakan privasi, persetujuan orang tua, dan cara menghapus
akun. Akun Google anak yang diawasi orang tua mungkin memerlukan izin orang tua untuk masuk.

## Yang dikerjakan di kode nanti

| Bagian | Perubahan |
| --- | --- |
| `AndroidManifest.xml` | Menambah izin internet |
| `gradle.properties` | `android.useAndroidX=true`, karena diperlukan pustaka login Google |
| `app/build.gradle` | Menambah Credential Manager dan Google ID, memakai versi stabil saat itu |
| `core/akun/` (folder baru) | Login Google, sesi Supabase, dan pengiriman progres |
| `feature/awal/LoginActivity` | Tombol Google menjalankan login sungguhan |
| `feature/awal/SettingsActivity` | Menampilkan akun yang masuk dan tombol Keluar |

Catatan teknis: ID token ditukar melalui `POST /auth/v1/token?grant_type=id_token` dengan header `apikey`.
Nonce yang sudah di-hash SHA-256 dikirim ke Google, sedangkan nonce aslinya dikirim ke Supabase. Spesifikasi
Supabase masih memberi tanda *experimental* pada cara ini, jadi periksa lagi saat pengerjaan dimulai.

## Pemeriksaan sebelum dibagikan

- [ ] Akun A tidak bisa melihat atau mengubah progres akun B
- [ ] Tanpa login, tabel tidak bisa dibaca. Perintah ini harus **ditolak**:

```powershell
Invoke-RestMethod "https://PROYEKMU.supabase.co/rest/v1/progress" -Headers @{ apikey = "sb_publishable_..." }
```

- [ ] Login berhasil dari APK laptop dan APK rilis
- [ ] Tanpa internet, semua permainan tetap bisa dibuka dan progresnya tersimpan
- [ ] Keluar lalu masuk lagi mengembalikan progres yang benar
- [ ] Tidak ada secret key, password, atau keystore di GitHub

## Sumber resmi

- [Login Google di Supabase](https://supabase.com/docs/guides/auth/social-login/auth-google)
- [Kunci API Supabase](https://supabase.com/docs/guides/api/api-keys)
- [Row Level Security](https://supabase.com/docs/guides/database/postgres/row-level-security)
- [Batas paket Supabase](https://supabase.com/pricing)
- [Login Google di Android](https://developer.android.com/identity/sign-in/credential-manager-siwg)
- [Status Testing dan In production](https://support.google.com/cloud/answer/15549945)
