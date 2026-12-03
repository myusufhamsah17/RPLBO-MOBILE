# KopiKas Android POS

Aplikasi POS Android native dengan Kotlin, Jetpack Compose, Retrofit, dan Supabase.

## Aktifkan database POS

Database yang sudah dipakai web perlu ditambah tabel shift, pencatatan closing, dan fungsi transaksi POS.

1. Buka Supabase Dashboard → **SQL Editor**.
2. Jalankan isi [migration POS](../RPLBO/supabase/migrations/20261120030000_pos_app.sql).
3. Jika fungsi pembukaan shift perlu diperbarui, jalankan [migration perbaikan akses shift](../RPLBO/supabase/migrations/20261120040000_pos_shift_access_fix.sql).
4. Untuk akun driver yang juga berjualan, jalankan [migration akses POS driver](../RPLBO/supabase/migrations/20261128060000_driver_pos_access.sql).
5. Untuk mengaktifkan ubah nama dan foto profil, jalankan [migration profil pengguna](../RPLBO/supabase/migrations/20261203220000_user_profile_editing.sql).
6. Jangan jalankan ulang `supabase_schema.sql` untuk pembaruan ini; file tersebut adalah reset/bootstrap yang menghapus data operasional.

Migration POS bersifat tambahan dan tidak menghapus data yang sudah ada.

## Login dan penggunaan

- Login memakai email akun Supabase Auth dan PIN 8 digit sebagai password.
- Akun harus memiliki profil `public.users` aktif dengan role `driver`, `kasir`, `manager`, atau `owner`. Role driver memerlukan migration akses POS driver di atas.
- Saat shift baru dibuka, aplikasi meminta modal awal. Jika akun sudah punya shift yang masih terbuka, shift itu dilanjutkan dan modal lama dipakai.
- Katalog, transaksi tunai/QRIS, stok produk, dan closing mengambil/menyimpan data melalui Supabase.
- Mode demo menampilkan kode simulasi dan masih membutuhkan konfirmasi kasir. Setelah Edge Function Midtrans dikonfigurasi, mode online membuat QRIS dinamis dan memeriksa status `settlement` sebelum transaksi POS dapat dicatat.
- Untuk QRIS dinamis produksi/sandbox, deploy dua Edge Function pada folder `supabase/functions/pos-create-qris` dan `supabase/functions/pos-qris-status`. Dari root proyek mobile, jalankan `npx --yes supabase@latest init` satu kali jika konfigurasi Supabase lokal belum ada, lalu `npx --yes supabase@latest login`. Atur `MIDTRANS_SERVER_KEY` (Server Key Midtrans) dan `MIDTRANS_PRODUCTION` (`false` untuk sandbox, `true` untuk produksi) pada Supabase Dashboard → Edge Functions → Secrets. Jangan pernah memasukkan Server Key ke `BuildConfig`, resource, source aplikasi, atau chat. Deploy ke project yang benar dengan `npx --yes supabase@latest functions deploy pos-create-qris --remote=<project-ref>` dan `npx --yes supabase@latest functions deploy pos-qris-status --remote=<project-ref>`; ganti `<project-ref>` dengan ref project Supabase.
- Token sesi disimpan di memori aplikasi. Setelah aplikasi dimulai ulang, login kembali; shift yang masih terbuka akan dilanjutkan.
- Profil dapat mengubah nama tampilan dan memilih foto dari galeri. Foto dikompresi lalu disimpan di bucket Supabase `profile-photos`; pada emulator, pindahkan foto dari laptop ke emulator terlebih dahulu agar tersedia di galeri.
- Jika migration profil belum diterapkan di project Supabase yang dipakai aplikasi, login tetap berjalan dengan kolom profil lama dan opsi ubah profil dinonaktifkan sampai migration dijalankan.
- Tombol **Coba mode demo** dapat dipakai untuk menguji katalog, pencarian, keranjang, pembayaran simulasi, dan hitung kas tanpa akun Supabase. Data demo hanya tersimpan selama aplikasi berjalan.
- Antrean pesanan, rekap kehadiran di aplikasi Android, arsip kas lama, dan printer masih berupa tampilan demo atau belum terhubung ke layanan/perangkat. Rekap kehadiran operasional tersedia di web admin.
- Pengingat salat berjalan hanya saat aplikasi terbuka dan diaktifkan; jadwal diambil dari layanan Aladhan untuk Pekanbaru.

## Pemantauan lokasi driver

- Setelah akun ber-role `driver` atau `kasir` login, aplikasi otomatis meminta izin lokasi dan mulai membagikan GPS setelah izin diberikan. Tidak ada tombol mulai/hentikan pemantauan.
- GPS dijeda saat aplikasi masuk ke latar atau pengguna menekan **Istirahat**. Saat aplikasi dibuka kembali, GPS dilanjutkan; saat **Selesai istirahat** ditekan, status kembali aktif dan GPS dilanjutkan.
- Halaman web **Pemantauan Driver** menerima posisi dan status aktif/istirahat melalui Supabase Realtime. Terapkan migrasi secara berurutan: `../RPLBO/supabase/migrations/20261119010000_driver_locations.sql` jika tabel belum ada, kemudian `20261202050000_driver_location_tracking_status.sql`, `20261202060000_driver_location_work_status.sql`, `20261203010000_driver_attendance_from_location.sql`, `20261203020000_driver_attendance_on_gps_activity.sql`, dan `20261204010000_driver_attendance_eight_hour_rule.sql`.
- Rekap kehadiran web menghitung durasi saat status kerja `active`; jeda dan status `offline` tidak dihitung. Minimal 8 jam pada satu tanggal WIB berarti **Hadir**. Hari berjalan berstatus **Belum 8 jam** sampai target tercapai; jika saat pergantian tanggal durasinya masih kurang dari 8 jam, status menjadi **Tidak hadir**. Data sebelum migration aturan 8 jam tetap ditampilkan sebagai data GPS lama karena durasi aktifnya tidak dapat dipastikan dari riwayat yang tersedia.
- Database menyimpan posisi terakhir, bukan riwayat perjalanan. Admin menandai data yang tidak diperbarui selama dua menit sebagai terlambat.

## Uji coba lokal

1. Jalankan `.\gradlew.bat :app:assembleDebug` dari PowerShell di folder proyek.
2. Jalankan emulator Android atau hubungkan perangkat dengan USB debugging aktif.
3. Pasang APK dengan `adb install -r .\app\build\outputs\apk\debug\app-debug.apk`, lalu buka **KopiKas**.
4. Pilih **Coba mode demo** untuk menguji alur tanpa koneksi Supabase.

Untuk pengujian backend, jalankan migration di bagian sebelumnya, siapkan akun kasir aktif, lalu gunakan koneksi internet pada emulator/perangkat.

## Keamanan konfigurasi

URL Supabase dan publishable/anon key digunakan oleh aplikasi Android. Jangan pernah menaruh `service_role` key di aplikasi, `BuildConfig`, atau chat. Permintaan database memakai access token hasil Supabase Auth, bukan publishable key sebagai identitas pengguna.

## Jalankan di Android Studio

1. Buka folder `RPLBO MOBILE` di Android Studio.
2. Pastikan JDK 17 dan Android SDK API 35 tersedia, lalu pilih **Sync Project with Gradle Files**.
3. Setelah migration dijalankan dan akun kasir siap, pilih emulator/perangkat Android lalu tekan **Run**.

Build dari PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
```
