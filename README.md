# OATime - Pengingat Minum Obat TB (Android, Java)

Aplikasi pendamping pasien TB: jadwal OAT, pengingat harian bernada khas, konfirmasi minum obat, konsultasi gejala, dan riwayat kesehatan.
Kasus B - Pilihan 2, SI504 Pemrograman Aplikasi Bergerak.

## Cara membuka
1. Android Studio (Hedgehog atau lebih baru) -> File > Open -> pilih folder `OATime`.
2. Tunggu Gradle Sync selesai (butuh internet), JDK 17 bawaan Android Studio.
3. Jalankan di HP atau emulator (Android 7.0 / API 24 ke atas).

## Alur
Login/Registrasi -> Data diri dan pengobatan -> Dashboard -> Atur jadwal OAT -> Notifikasi harian -> Konfirmasi (Sudah Diminum / Belum) -> Riwayat

## Database
**Lokal: Room (SQLite)**, `oatime.db`, enam tabel (`users`, `profiles`, `schedules`, `intakes`, `complaints`, `prescriptions`). Dilihat lewat App Inspection > Database Inspector. Aplikasi selalu membaca dari sini, jadi pengingat tetap bunyi walau offline.

**Cloud: Supabase (PostgreSQL)**. Skema dan keamanan (RLS) ada di `docs/oatime_supabase.sql`.
Login memakai Supabase Auth. Setiap perubahan dikirim ke cloud di latar belakang. Bila ada perubahan lokal yang belum terkirim, data lokal menang. Selain itu data cloud menggantikan data lokal.

### Memasang Supabase
1. Jalankan `docs/oatime_supabase.sql` di Supabase > SQL Editor.
2. Matikan Authentication > Providers > Email > **Confirm email**.
3. Salin Project URL dan anon public key (Project Settings > API) ke `app/src/main/java/com/oatime/app/Config.java`.
4. Sync Gradle, lalu Run.

| File Supabase | Fungsi |
|---|---|
| `Config.java` | URL dan anon key |
| `SupabaseClient.java` | Auth (daftar, login, refresh) dan REST (select, upsert, delete) |
| `SyncManager.java` | Kirim ke cloud (latar belakang) dan tarik dari cloud |
| `Store.java` | Room + pemicu sinkronisasi |

## Tampilan HP dan tablet (responsif)
| Perangkat | Tampilan |
|---|---|
| HP | Menu di bawah, Beranda satu kolom, daftar satu kolom |
| Tablet (lebar layar 600dp ke atas) | Menu pindah ke samping (navigation rail), Beranda dua kolom (progres di kiri, jadwal hari ini di kanan), daftar jadwal, riwayat, dan keluhan dua kolom |
| Layar lebar | Formulir (login, data pengobatan, keluhan, profil) dibatasi 520-640dp dan diletakkan di tengah |

Cara uji tablet di Android Studio: Device Manager > Create Device > Tablet (mis. Pixel Tablet), lalu putar layar untuk landscape.

## Pengingat
AlarmManager + notifikasi dengan nada khas (`res/raw/oatime_chime.wav`), getar, dan tombol Sudah Diminum. Dijadwalkan ulang otomatis setiap hari dan setelah HP restart.

## Catatan
- Aplikasi hanya pengingat. Pasien tetap mengikuti arahan tenaga kesehatan.
- Keluhan tersimpan lokal dan belum terhubung ke server petugas.
