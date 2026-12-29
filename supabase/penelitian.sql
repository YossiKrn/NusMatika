-- Database penelitian NusMatika. Jalankan satu kali di SQL Editor Supabase.
-- SISWA -> SESI -> PERCOBAAN, dan SISWA -> PROGRES.
begin;

-- 1. SISWA: siapa yang bermain. Pakai kode, jangan nama asli.
create table public.siswa (
    kode_siswa text primary key check (kode_siswa ~ '^[A-Z][0-9]{2,3}$'),
    kelas smallint not null check (kelas between 1 and 6),
    kode_sekolah text not null check (char_length(kode_sekolah) between 1 and 10),
    kelompok text check (kelompok in ('eksperimen', 'kontrol'))
);

-- 2. SESI: satu kali bermain. id_sesi dibuat di HP agar kiriman ulang tidak dobel.
create table public.sesi (
    id_sesi uuid primary key,
    kode_siswa text not null references public.siswa (kode_siswa),
    permainan text not null check (permainan in ('dakon', 'kelereng', 'balapkarung', 'petakumpet', 'engklek')),
    tahap text not null check (tahap in ('niteni', 'nirokke', 'nambahi')),
    waktu_mulai timestamptz not null,
    waktu_selesai timestamptz check (waktu_selesai >= waktu_mulai),
    tuntas boolean not null default false,
    versi_aplikasi text not null check (char_length(versi_aplikasi) between 1 and 20)
);
create index sesi_siswa on public.sesi (kode_siswa, permainan);

-- 3. PERCOBAAN: satu baris setiap kali siswa menjawab, termasuk jawaban salah.
create table public.percobaan (
    id_sesi uuid not null references public.sesi (id_sesi) on delete cascade,
    kode_soal text not null check (char_length(kode_soal) between 1 and 60),
    percobaan_ke smallint not null check (percobaan_ke >= 1),
    jawaban text not null check (char_length(jawaban) <= 500),
    benar boolean not null,
    jenis_kesalahan text check (char_length(jenis_kesalahan) <= 40),
    lama_detik numeric(7, 1) not null check (lama_detik >= 0),
    petunjuk_muncul boolean not null default false,
    -- Isinya berbeda di tiap permainan.
    rincian jsonb not null default '{}'::jsonb
        check (jsonb_typeof(rincian) = 'object' and octet_length(rincian::text) <= 4096),
    primary key (id_sesi, kode_soal, percobaan_ke),
    check (not benar or jenis_kesalahan is null)
);

-- 4. PROGRES: level terakhir, agar siswa bisa melanjutkan.
create table public.progres (
    kode_siswa text not null references public.siswa (kode_siswa),
    permainan text not null check (permainan in ('dakon', 'kelereng', 'balapkarung', 'petakumpet', 'engklek')),
    level_terakhir smallint not null check (level_terakhir between 0 and 20),
    diperbarui timestamptz not null default now(),
    primary key (kode_siswa, permainan)
);

-- Tampilan untuk Excel/SPSS: satu baris per jawaban.
create view public.data_penelitian with (security_invoker = true) as
select s.kode_siswa, s.kelas, s.kode_sekolah, s.kelompok,
       e.id_sesi, e.permainan, e.tahap, e.waktu_mulai, e.waktu_selesai, e.tuntas, e.versi_aplikasi,
       p.kode_soal, p.percobaan_ke, p.jawaban, p.benar, p.jenis_kesalahan,
       p.lama_detik, p.petunjuk_muncul, p.rincian
from public.siswa s
join public.sesi e using (kode_siswa)
join public.percobaan p using (id_sesi);

-- Tampilan ringkas: satu baris per siswa, permainan, dan tahap.
create view public.ringkasan_siswa with (security_invoker = true) as
with per_soal as (
    select id_sesi, kode_soal,
           count(*) as percobaan,
           bool_or(benar) as terjawab,
           bool_or(benar and percobaan_ke = 1) as benar_langsung,
           sum(lama_detik) as detik
    from public.percobaan
    group by id_sesi, kode_soal
)
select s.kode_siswa, s.kelas, s.kode_sekolah, s.kelompok, e.permainan, e.tahap,
       count(distinct e.id_sesi) as jumlah_sesi,
       count(q.kode_soal) as jumlah_soal,
       count(*) filter (where q.terjawab) as soal_terjawab,
       round(100.0 * count(*) filter (where q.benar_langsung) / nullif(count(q.kode_soal), 0), 1) as persen_benar_langsung,
       round(avg(q.percobaan), 2) as rata_percobaan,
       round(avg(q.detik), 1) as rata_detik_per_soal
from public.siswa s
join public.sesi e using (kode_siswa)
left join per_soal q using (id_sesi)
group by s.kode_siswa, e.permainan, e.tahap;

-- Keamanan: aplikasi tidak bisa membuka tabel, hanya memakai fungsi di bawah.
alter table public.siswa enable row level security;
alter table public.sesi enable row level security;
alter table public.percobaan enable row level security;
alter table public.progres enable row level security;
revoke all on public.siswa, public.sesi, public.percobaan, public.progres,
              public.data_penelitian, public.ringkasan_siswa
    from public, anon, authenticated;

-- Masuk: apakah kode siswa terdaftar?
create function public.cek_siswa(p_kode text) returns boolean
language sql stable security definer set search_path = '' as $$
    select exists (select 1 from public.siswa where kode_siswa = upper(trim(p_kode)));
$$;

-- Mengirim satu sesi dan semua jawabannya. Aman dikirim ulang.
create function public.kirim_sesi(p_sesi jsonb) returns void
language plpgsql security definer set search_path = '' as $$
declare
    v_id uuid := (p_sesi ->> 'id_sesi')::uuid;
    v_kode text := upper(trim(p_sesi ->> 'kode_siswa'));
    v_percobaan jsonb := coalesce(p_sesi -> 'percobaan', '[]'::jsonb);
begin
    if not public.cek_siswa(v_kode) then
        raise exception 'Kode siswa tidak terdaftar';
    end if;
    if jsonb_array_length(v_percobaan) > 300 then
        raise exception 'Percobaan terlalu banyak dalam satu sesi';
    end if;

    insert into public.sesi as lama
        (id_sesi, kode_siswa, permainan, tahap, waktu_mulai, waktu_selesai, tuntas, versi_aplikasi)
    values (v_id, v_kode, p_sesi ->> 'permainan', p_sesi ->> 'tahap',
            (p_sesi ->> 'waktu_mulai')::timestamptz, (p_sesi ->> 'waktu_selesai')::timestamptz,
            coalesce((p_sesi ->> 'tuntas')::boolean, false), p_sesi ->> 'versi_aplikasi')
    on conflict (id_sesi) do update
        set waktu_selesai = coalesce(excluded.waktu_selesai, lama.waktu_selesai),
            tuntas = lama.tuntas or excluded.tuntas
        where lama.kode_siswa = excluded.kode_siswa;
    if not found then
        raise exception 'Sesi ini milik siswa lain';
    end if;

    insert into public.percobaan
        (id_sesi, kode_soal, percobaan_ke, jawaban, benar, jenis_kesalahan, lama_detik, petunjuk_muncul, rincian)
    select v_id, x.kode_soal, x.percobaan_ke, x.jawaban, x.benar, x.jenis_kesalahan, x.lama_detik,
           coalesce(x.petunjuk_muncul, false), coalesce(x.rincian, '{}'::jsonb)
    from jsonb_to_recordset(v_percobaan) as x(
        kode_soal text, percobaan_ke smallint, jawaban text, benar boolean, jenis_kesalahan text,
        lama_detik numeric, petunjuk_muncul boolean, rincian jsonb)
    on conflict do nothing;
end;
$$;

-- Menyimpan level. Level yang sudah lebih jauh tidak pernah mundur.
create function public.simpan_progres(p_kode text, p_permainan text, p_level smallint) returns void
language sql security definer set search_path = '' as $$
    insert into public.progres as lama (kode_siswa, permainan, level_terakhir)
    values (upper(trim(p_kode)), p_permainan, p_level)
    on conflict (kode_siswa, permainan) do update
        set level_terakhir = greatest(lama.level_terakhir, excluded.level_terakhir), diperbarui = now();
$$;

-- Mengambil level saat siswa masuk di HP lain.
create function public.ambil_progres(p_kode text) returns table (permainan text, level_terakhir smallint)
language sql stable security definer set search_path = '' as $$
    select g.permainan, g.level_terakhir from public.progres g where g.kode_siswa = upper(trim(p_kode));
$$;

revoke all on function public.cek_siswa(text), public.kirim_sesi(jsonb),
    public.simpan_progres(text, text, smallint), public.ambil_progres(text) from public, anon, authenticated;
grant execute on function public.cek_siswa(text), public.kirim_sesi(jsonb),
    public.simpan_progres(text, text, smallint), public.ambil_progres(text) to anon, authenticated;

commit;
