# Suara pemandu NusMatika

Pemandu adalah tokoh remaja perempuan fiktif berusia sekitar 16 tahun. Ia mengajak anak SD bermain dengan bahasa Indonesia sehari-hari. Suaranya cerah, sedikit jahil, dan ramah saat anak perlu mencoba lagi.

## Arah pembacaan

- Baca satu tindakan dahulu, lalu beri jeda pendek sebelum menyebut tindakan berikutnya. Ucapkan angka, nama bangun dan arah dengan jelas.
- Saat mengajak bermain, naikkan nada pada kata yang penting dan beri sedikit tekanan pada suku kata terakhir. Saat menjelaskan langkah, kembalikan nada ke rentang percakapan.
- Pada “Sekarang giliranmu!”, perdengarkan suku kata “se” secara utuh. Beri tekanan pada “mu”, lalu jeda sebelum memberi perintah.
- Untuk jawaban keliru, lembutkan nada dan beri satu petunjuk. Untuk jawaban benar, buat pujian singkat dan bersemangat.

## Acuan rekaman

| Contoh | Berkas di `app/src/main/res/raw` |
| --- | --- |
| Ajakan bermain | `guide_petak_33.ogg` |
| Perintah singkat | `guide_engklek_23.ogg` |
| Menghitung dan menulis alasan | `petak_hitung.ogg` |
| Pujian | `petak_hebat.ogg` |

Gunakan Ogg Vorbis mono 16 kHz untuk panduan. Sisakan sekitar 100 milidetik sebelum suku kata pertama dan 145 milidetik setelah ucapan. Dengarkan ulang bersama musik dan efek tombol di perangkat.

## Pemutaran dalam aplikasi

`LessonVoice` mencocokkan teks dengan rekaman di `app/src/main/res/values/panduan.xml`. Beberapa petunjuk Petak Umpet memakai ID rekaman langsung. Jika menambah kalimat baru, sertakan rekamannya supaya suara tetap seragam. Teks tanpa rekaman memakai suara bahasa Indonesia yang tersedia di Android.

`GameAudio` menurunkan volume musik dan efek selama pemandu berbicara. Pertahankan pengaturan suara pemain saat memperbarui aplikasi.
