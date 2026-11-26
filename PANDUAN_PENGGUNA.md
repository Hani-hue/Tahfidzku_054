 # Panduan Pengguna & Menjalankan Proyek Tahfidzku

Aplikasi **Tahfidzku** adalah platform manajemen dan pencatatan hafalan santri berbasis **Android (Jetpack Compose 100%)** dan **Node.js Express + MySQL**.

---

## 1. Prasyarat Sistem

1. **MySQL Database:** MySQL Server 8.0+ atau XAMPP/MariaDB aktif di port `3306`.
2. **Node.js:** Versi 18 LTS atau 20+ (Node.js v22 sudah terpasang).
3. **Android Studio:** Android Studio Hedgehog / Iguana / Ladybug atau versi terbaru dengan Android SDK Platform 34/35/36.
4. **Java Development Kit (JDK):** OpenJDK 17 atau 21.

---

## 2. Langkah Menjalankan Backend API

### Langkah A: Konfigurasi Database MySQL
1. Buka MySQL Client / phpMyAdmin / DBeaver / terminal MySQL.
2. Buat database bernama `database_tahfidzku`:
   ```sql
   CREATE DATABASE database_tahfidzku CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
3. Alternatif lain: Anda dapat langsung mengimpor file skrip DDL SQL yang sudah disediakan:
   ```bash
   mysql -u root -p database_tahfidzku < backend/database_tahfidzku.sql
   ```

### Langkah B: Instalasi Dependensi Node.js
Buka terminal pada folder `backend/`:
```bash
cd backend
npm install
```

### Langkah C: Konfigurasi File Lingkungan (.env)
Salin `.env.example` menjadi `.env` lalu sesuaikan kredensial MySQL Anda:
```bash
cp .env.example .env
```
Isi konfigurasi dalam `.env`:
```env
PORT=3000
DB_HOST=localhost
DB_PORT=3306
DB_NAME=database_tahfidzku
DB_USER=root
DB_PASSWORD=
JWT_SECRET=rahasia_super_kunci_jwt_tahfidzku_pesantren_2026
JWT_REFRESH_SECRET=rahasia_refresh_jwt_tahfidzku_pesantren_2026
```

### Langkah D: Sinkronisasi Skema & Menjalankan Seeder
Jalankan skrip seeder untuk mengisi data referensi 114 Surah Al-Qur'an dan akun demo 4 peran:
```bash
node seed.js
```

### Langkah E: Menjalankan Server Backend
```bash
node server.js
```
Server akan aktif di: `http://localhost:3000` (Endpoint health: `http://localhost:3000/api/health`).

---

## 3. Akun Pengguna Demo Bawaan (Hasil Seeder)

| Peran | Username | Password | Keterangan |
|---|---|---|---|
| **Admin** | `admin` | `admin123` | Pengelola sistem utama pesantren |
| **Ustadz** | `ustadz.hasan` | `ustadz123` | Ustadz pembina Halaqah Abu Bakar |
| **Santri** | `santri.ahmad` | `santri123` | Santri Ahmad (Halaqah Abu Bakar) |
| **Santri** | `santri.fathimah` | `santri123` | Santriwati Fathimah |
| **Wali** | `wali.budi` | `wali123` | Wali santri Ahmad |

---

## 4. Langkah Menjalankan Aplikasi Android Client

1. Buka folder proyek ini (`d:\Semester 5 antara\PAM\Tester Proyek Akhir`) di **Android Studio**.
2. Pastikan file `local.properties` menunjuk ke path Android SDK Anda, misalnya:
   ```properties
   sdk.dir=D\:\\android studio SDK
   ```
3. **Konfigurasi Alamat IP Server Retrofit:**
   - Jika dijalankan pada **Android Emulator**:
     Buka file `app/src/main/java/com/tahfidzku/app/data/remote/RetrofitClient.kt`. Default URL sudah diatur ke `http://10.0.2.2:3000/api/` (IP alias host pada emulator).
   - Jika dijalankan pada **Device Fisik (Smartphone)**:
     Ubah `BASE_URL` ke IP Wi-Fi komputer Anda (misal `http://192.168.1.50:3000/api/`).
4. Lakukan **Sync Project with Gradle Files**.
5. Pilih konfigurasi run `app` dan tekan tombol **Run (Shift + F10)** pada emulator atau perangkat fisik Android.

---

## 5. Fitur Utama Berdasarkan Peran

### 1. Panel Admin Pesantren
- **Dashboard Ringkasan:** Statistik real-time total santri, ustadz, kelompok halaqah, dan rata-rata setoran harian.
- **Kelola Santri (CRUDS):** Tambah, edit, hapus, cari santri, dan fitur **Impor CSV massal**.
- **Kelola Ustadz (CRUDS):** Manajemen data pembina tahfidz dan penugasan halaqah.
- **Kelola Halaqah (CRUDS):** Pengelompokan santri berdasarkan jadwal halaqah (Subuh/Ashar/Maghrib).
- **Generator Kode Undangan:** Pembuatan kode OTP/token relasi anak untuk diklaim oleh Wali Santri.
- **Laporan & Ekspor:** Mengunduh dan mencetak rekapitulasi data santri ke format PDF dan CSV.

### 2. Panel Ustadz Pembina
- **Beranda Halaqah:** Ringkasan santri di bawah bimbingan halaqah dan jadwal sesi hari ini.
- **Input Setoran (Wizard 4 Langkah):**
  1. Pilih Santri
  2. Pilih Jenis (Ziyadah / Muraja'ah) & Surah (1 - 114)
  3. Masukkan Rentang Ayat Awal - Ayat Akhir
  4. Berikan Predikat Mutu (Mumtaz, Jayyid Jiddan, Jayyid, Maqbul, Rosib) & Catatan Tajwid/Kelancaran
- **Presensi Kehadiran Santri:** Input presensi massal (Hadir, Sakit, Izin, Alpa) dengan tanggal sesi.
- **Riwayat & Monitoring:** Melacak progres juz masing-masing santri secara interaktif.

### 3. Panel Santri
- **Beranda Capaian:** Kartu total hafalan (misal: 3 Juz 12 Halaman), skor rata-rata, dan status setoran terakhir.
- **Peta Hafalan 30 Juz (Interactive Map):** Tampilan visual grid 30 Juz dengan warna status tuntas/berjalan/belum mulai.
- **Target Hafalan:** Pemantauan progres deadline target bulanan/semesteran.
- **Riwayat Pribadi:** Daftar lengkap riwayat setoran beserta catatan evaluasi dari ustadz.

### 4. Panel Wali Santri
- **Monitoring Multi-Anak:** Wali yang memiliki lebih dari satu anak dapat beralih anak dengan satu ketukan.
- **Tautkan Anak Baru:** Fitur memasukkan Kode Undangan yang diterbitkan oleh Admin pesantren.
- **Riwayat & Grafik Kehadiran:** Mengetahui kedisiplinan dan capaian hafalan anak secara transparan dan real-time.
- **Unduh Rapor Tahfidz PDF:** Rapor format resmi tersimpan ke memori perangkat dan dapat dibagikan langsung melalui WhatsApp/Email.

### 5. Manajemen Berkas Lokal (File Storage)
- Akses melalui ikon Berkas di AppBar atau menu navigasi.
- Menampilkan seluruh file PDF rapor dan CSV ekspor yang tersimpan di direktori privat aplikasi.
- Dilengkapi fitur **Buka File**, **Buka dengan Android Share Sheet** (WhatsApp, Drive, Gmail), dan **Hapus File**.
