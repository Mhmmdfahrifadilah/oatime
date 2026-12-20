-- =====================================================================
-- OATime - skema database Supabase (PostgreSQL)
-- Cara pakai: Supabase > SQL Editor > New query > tempel semua > Run
-- Aman dijalankan ulang (memakai IF NOT EXISTS dan DROP POLICY IF EXISTS).
-- =====================================================================

-- ---------- 1. TABEL ----------
-- user_id terisi otomatis dari akun yang sedang login (auth.uid()),
-- jadi aplikasi tidak perlu mengirimnya.

-- Profil dan data pengobatan (1 baris per pasien)
create table if not exists public.profiles (
  user_id      uuid primary key default auth.uid()
               references auth.users(id) on delete cascade,
  name         text not null,
  age          int  not null check (age between 1 and 120),
  puskesmas    text not null,
  start_date   date not null,
  next_control date,
  months       int  not null default 6 check (months in (6, 9, 12)),
  updated_at   timestamptz not null default now()
);

-- Jadwal minum obat
create table if not exists public.schedules (
  user_id uuid not null default auth.uid()
          references auth.users(id) on delete cascade,
  id      int  not null,                       -- id jadwal dari aplikasi
  drug    text not null,
  dose    text not null default '',
  note    text not null default '',
  hour    int  not null check (hour between 0 and 23),
  minute  int  not null check (minute between 0 and 59),
  active  boolean not null default true,
  primary key (user_id, id)
);

-- Catatan konsumsi obat (Sudah Diminum / Belum Diminum)
create table if not exists public.intakes (
  user_id      uuid not null default auth.uid()
               references auth.users(id) on delete cascade,
  intake_date  date not null,
  schedule_id  int  not null,
  status       text not null check (status in ('DIMINUM', 'BELUM')),
  confirmed_at text not null default '',       -- jam konfirmasi, mis. 07.12
  primary key (user_id, intake_date, schedule_id)
);

-- Keluhan pasien (dapat dibaca dan ditindaklanjuti petugas lewat Table Editor)
create table if not exists public.complaints (
  user_id      uuid not null default auth.uid()
               references auth.users(id) on delete cascade,
  id           text not null,
  when_at      text not null default '',       -- waktu keluhan dari aplikasi
  severity     text not null check (severity in ('Ringan', 'Sedang', 'Berat')),
  symptoms     text[] not null default '{}',
  note         text not null default '',
  status       text not null default 'Terkirim'
               check (status in ('Terkirim', 'Dibaca', 'Ditindaklanjuti')),
  officer_note text not null default '',       -- diisi petugas
  created_at   timestamptz not null default now(),
  primary key (user_id, id)
);

-- Riwayat resep
create table if not exists public.prescriptions (
  user_id uuid not null default auth.uid()
          references auth.users(id) on delete cascade,
  id      text not null,
  rx_date date not null,
  drug    text not null,
  dose    text not null default '',
  days    int  not null default 0,
  source  text not null default '',
  note    text not null default '',
  primary key (user_id, id)
);

-- ---------- 2. KEAMANAN (Row Level Security) ----------
-- Wajib: anon key ada di dalam aplikasi, jadi tanpa RLS siapa pun bisa
-- membaca data semua pasien. Dengan policy ini setiap pasien hanya bisa
-- melihat dan mengubah datanya sendiri.

alter table public.profiles      enable row level security;
alter table public.schedules     enable row level security;
alter table public.intakes       enable row level security;
alter table public.complaints    enable row level security;
alter table public.prescriptions enable row level security;

drop policy if exists profiles_owner      on public.profiles;
drop policy if exists schedules_owner     on public.schedules;
drop policy if exists intakes_owner       on public.intakes;
drop policy if exists complaints_owner    on public.complaints;
drop policy if exists prescriptions_owner on public.prescriptions;

create policy profiles_owner on public.profiles
  for all to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

create policy schedules_owner on public.schedules
  for all to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

create policy intakes_owner on public.intakes
  for all to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

create policy complaints_owner on public.complaints
  for all to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

create policy prescriptions_owner on public.prescriptions
  for all to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

-- Pengguna belum login (anon) tidak boleh menyentuh tabel sama sekali
revoke all on public.profiles, public.schedules, public.intakes,
              public.complaints, public.prescriptions from anon;

grant select, insert, update, delete
  on public.profiles, public.schedules, public.intakes,
     public.complaints, public.prescriptions
  to authenticated;

-- ---------- 3. PEMERIKSAAN ----------
-- Hasilnya harus 5 baris dengan rowsecurity = true
select tablename, rowsecurity
from pg_tables
where schemaname = 'public'
  and tablename in ('profiles', 'schedules', 'intakes', 'complaints', 'prescriptions')
order by tablename;
