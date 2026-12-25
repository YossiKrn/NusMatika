-- Rancangan database NusMatika untuk Supabase.
-- Jalankan satu kali di SQL Editor. Panduan: docs/PERSIAPAN_LOGIN.md
-- Jika ada satu perintah yang gagal, seluruhnya dibatalkan.

begin;

-- Satu baris per pemain. UUID berasal dari akun Supabase.
create table public.profiles (
    id uuid primary key default auth.uid() references auth.users (id) on delete cascade,
    nama_panggilan text check (char_length(nama_panggilan) between 1 and 40),
    created_at timestamptz not null default now()
);

-- Satu baris per pemain per permainan.
create table public.progress (
    user_id uuid not null default auth.uid() references auth.users (id) on delete cascade,
    game text not null check (game in ('dakon', 'balapkarung', 'kelereng', 'petakumpet', 'engklek')),
    -- Batas 64 KB menjaga database tetap kecil.
    data jsonb not null default '{}'::jsonb check (octet_length(data::text) <= 65536),
    updated_at timestamptz not null default now(),
    primary key (user_id, game)
);

-- Waktu simpan selalu memakai jam server, bukan jam HP.
create function public.set_updated_at() returns trigger
language plpgsql
set search_path = ''
as $$
begin
    new.updated_at := now();
    return new;
end;
$$;

create trigger progress_updated_at
    before insert or update on public.progress
    for each row execute function public.set_updated_at();

-- RLS: tanpa aturan yang cocok, semua akses ditolak.
alter table public.profiles enable row level security;
alter table public.progress enable row level security;

-- Pengunjung tanpa login (anon) tidak mendapat akses apa pun.
revoke all on public.profiles, public.progress from anon, authenticated;
grant select, insert, update, delete on public.profiles, public.progress to authenticated;

-- Setiap pemain hanya bisa mengakses datanya sendiri.
create policy "profil sendiri: baca" on public.profiles
    for select to authenticated using ((select auth.uid()) = id);
create policy "profil sendiri: tambah" on public.profiles
    for insert to authenticated with check ((select auth.uid()) = id);
create policy "profil sendiri: ubah" on public.profiles
    for update to authenticated using ((select auth.uid()) = id) with check ((select auth.uid()) = id);
create policy "profil sendiri: hapus" on public.profiles
    for delete to authenticated using ((select auth.uid()) = id);

create policy "progres sendiri: baca" on public.progress
    for select to authenticated using ((select auth.uid()) = user_id);
create policy "progres sendiri: tambah" on public.progress
    for insert to authenticated with check ((select auth.uid()) = user_id);
create policy "progres sendiri: ubah" on public.progress
    for update to authenticated using ((select auth.uid()) = user_id) with check ((select auth.uid()) = user_id);
create policy "progres sendiri: hapus" on public.progress
    for delete to authenticated using ((select auth.uid()) = user_id);

commit;
