# Tahfidzku - Aplikasi Manajemen dan Pencatatan Progress Hafalan Santri Pesantren

**Tahfidzku** adalah aplikasi mobile Android berbasis klien-server yang dirancang khusus untuk pesantren tahfidz guna mengelola, mencatat, dan memantau progress setoran hafalan Al-Qur'an santri secara digital, terstruktur, dan transparan.

Proyek ini dibangun untuk memenuhi kriteria **Pedoman Project Akhir Pengembangan Aplikasi Mobile (PAM) 2026** dan selaras 100% dengan **Software Requirements Specification (SRS) Versi 1.1**.

---

## 📱 Tech Stack & Arsitektur

### 1. Frontend (Android Client)
- **Bahasa & UI:** Kotlin + 100% Jetpack Compose (Material Design 3). *Tidak menggunakan XML layout maupun Fragment.*
- **Arsitektur:** Model-View-ViewModel (MVVM) dengan `StateFlow` dan Repository Pattern.
- **Navigasi:** Jetpack Navigation Compose (multi-page routing dengan passing arguments).
- **Komunikasi REST API:** Retrofit 2 + OkHttp3 + Gson Converter.
- **Autentikasi & Token Storage:** JWT Access Token (15 menit) & Refresh Token (7 hari) yang disimpan secara aman di Android Jetpack **Preferences DataStore**.
- **Auto-Token Refresh:** OkHttp `Authenticator` dan `Interceptor` untuk menangani refresh token otomatis secara transparan saat token kadaluwarsa (401).
- **File Storage Lokal:** 
  - Ekspor Rapor Tahfidz Santri ke berkas **PDF** (menggunakan Android `PdfDocument`).
  - Ekspor rekap progress setoran ke berkas **CSV**.
  - Layar manajemen berkas lokal (buka berkas, bagikan lewat Android Share Sheet, dan hapus berkas).
  - Impor data santri dari berkas CSV lokal.

### 2. Backend (REST API Server)
- **Runtime & Framework:** Node.js + Express.js
- **Basis Data:** MySQL (via `mysql2` & `Sequelize` ORM)
- **Keamanan:** `jsonwebtoken` (JWT), `bcrypt` untuk enkripsi sandi dan token hash, `cors`, `dotenv`, input validation sanitization (`express-validator`).
- **Seeder Otomatis:**
  - Akun Default Admin Pesantren.
  - Data Referensi Lengkap **114 Surah Al-Qur'an** (Nomor, Nama Latin, Nama Arab, Jumlah Ayat, Juz Awal).
  - Data awal Ustadz, Halaqah, Santri, dan riwayat setoran contoh.

---

## 👥 Matriks Hak Akses Peran (Role-Based Authorization)

| Fitur Utama | Admin | Ustadz | Santri | Wali |
| :--- | :---: | :---: | :---: | :---: |
| **Kelola Akun & Kode Undangan** | Penuh | — | — | — |
| **Data Santri (CRUDS)** | Penuh | Lihat (Halaqahnya) | — | — |
| **Data Ustadz (CRUDS)** | Penuh | Lihat | — | — |
| **Halaqah (CRUDS)** | Penuh | Lihat | — | — |
| **Setoran & Penilaian (CRUDS)** | Lihat Semua | Penuh (Halaqahnya) | Lihat (Sendiri) | Lihat (Anak) |
| **Target Hafalan (CRUDS)** | Penuh | Penuh (Halaqahnya) | Lihat (Sendiri) | Lihat (Anak) |
| **Kehadiran Sesi Halaqah (CRUDS)**| Penuh | Penuh (Halaqahnya) | Lihat (Sendiri) | Lihat (Anak) |
| **Progress & Peta Hafalan 30 Juz**| Semua | Halaqahnya | Sendiri | Anak |
| **Laporan & Ekspor Berkas Lokal** | Semua | Halaqahnya | Sendiri | Anak |

---

## ⚡ 6 Fitur CRUDS Penuh (Sesuai Syarat Pedoman PAM)

1. **CRUDS Data Santri:** Create, Read, Update, Delete, Search (nama/NIS), Filter Halaqah, serta Impor CSV.
2. **CRUDS Data Ustadz:** Create, Read, Update, Delete, Search (nama/kontak).
3. **CRUDS Halaqah:** Create, Read, Update, Delete, Search nama halaqah, penempatan santri & ustadz pembimbing.
4. **CRUDS Setoran Hafalan:** 
   - Pencatatan cepat setoran (Ziyadah / Muraja'ah Sabqi / Muraja'ah Manzil).
   - Validasi otomatis rentang ayat dan batas jumlah ayat surah.
   - Penilaian Kelancaran, Tajwid, Makhraj dengan kalkulasi otomatis predikat (Mumtaz $\ge 90$, Jayyid Jiddan $80-89$, Jayyid $70-79$, Maqbul $60-69$, Perlu Diulang $<60$).
   - Filter & pencarian riwayat setoran.
   - Soft-delete setoran dengan audit log.
5. **CRUDS Target Hafalan:** Create, Read, Update, Delete target santri/halaqah, perhitungan persentase capaian & status ketercapaian.
6. **CRUDS Kehadiran Halaqah:** Create, Read, Update, Delete presensi sesi (Hadir, Izin, Sakit, Alpa) dan rekap kehadiran.

---

## 📊 Status Implementasi Kebutuhan Fungsional (SRS v1.1)

| Kode Kebutuhan | Deskripsi | Status |
| :--- | :--- | :---: |
| **FR-01 s/d FR-05** | Login, JWT Access/Refresh Token, DataStore, Logout, Auto-refresh | ✅ Selesai |
| **FR-06 s/d FR-14** | Seeding Admin, Akun Ustadz/Santri, Kode Undangan Wali, Reset Sandi | ✅ Selesai |
| **FR-15 s/d FR-16** | Role-Based UI & Otorisasi API (403 Forbidden check) | ✅ Selesai |
| **FR-17** | Data Referensi 114 Surah Al-Qur'an offline/seeder | ✅ Selesai |
| **FR-18 s/d FR-21** | CRUDS Santri, Ustadz, Halaqah, Impor CSV Santri | ✅ Selesai |
| **FR-22 s/d FR-28** | CRUDS Setoran, Validasi Ayat, Kalkulasi Nilai & Predikat, Quick Input | ✅ Selesai |
| **FR-29 s/d FR-33** | Peta Hafalan 30 Juz, Total Progres, Indikator Belum Setor > N Hari | ✅ Selesai |
| **FR-34 s/d FR-35** | CRUDS Target Hafalan & Persentase Capaian | ✅ Selesai |
| **FR-36 s/d FR-37** | CRUDS Kehadiran Sesi Halaqah & Rekap Presensi | ✅ Selesai |
| **FR-38 s/d FR-41** | Laporan Progress, Ekspor PDF/CSV, Layar Berkas Lokal, Rapor Tahfidz | ✅ Selesai |
| **FR-42 s/d FR-43** | Validasi Input Form Dinamis, Indikator Loading, Retry Error Handling | ✅ Selesai |

---

## 📅 Log Progress Mingguan (Wajib Commit Berkala)

- **Minggu 1 (Inisiasi & Analisis):**
  - Penyusunan dan finalisasi SRS v1.1 menyesuaikan Pedoman Project Akhir PAM 2026.
  - Perancangan skema basis data MySQL (12 entitas relasional) & perancangan daftar endpoint REST API.
  - Inisialisasi struktur arsitektur Android MVVM (Jetpack Compose) dan repositori git.
- **Minggu 2 (Backend Core & Autentikasi):**
  - Implementasi REST API Express.js, konfigurasi koneksi MySQL Sequelize.
  - Pembuatan seeder data 114 Surah Al-Qur'an dan default Admin pesantren.
  - Implementasi endpoint Autentikasi JWT (Login, Access Token 15 menit, Refresh Token 7 hari, Logout, Change Password).
  - Implementasi sistem Kode Undangan Wali (FR-09 & FR-10).
- **Minggu 3 (Data Master & Halaqah):**
  - Endpoint & UI Compose untuk CRUDS Santri, Ustadz, dan Halaqah.
  - Fitur pencarian debounce dan filtering halaqah.
  - Implementasi DataStore di Android untuk manajemen token dan sesi pengguna.
- **Minggu 4 (Setoran Hafalan, Penilaian & Kehadiran):**
  - Form pencatatan setoran hafalan cepat (Ziyadah, Sabqi, Manzil) dengan validasi ayat Al-Qur'an.
  - Logika kalkulasi predikat otomatis (Mumtaz, Jayyid, dll.) dan soft-delete.
  - Fitur presensi kehadiran sesi halaqah santri.
- **Minggu 5 (Progress Hafalan, Target & Ekspor Berkas):**
  - Visualisasi interaktif Peta Hafalan 30 Juz Al-Qur'an.
  - CRUDS Target Hafalan dan monitoring capaian progres santri.
  - Pembuatan generator Rapor Tahfidz PDF (`PdfDocument`) dan berkas CSV lokal.
  - Layar manajemen berkas lokal dan integrasi Android Share Sheet.
- **Minggu 6 (Pengujian, Refactoring & Finalisasi):**
  - Pengujian end-to-end multi-role (Admin, Ustadz, Santri, Wali).
  - Penanganan error handling, state offline/retry connection, dan validasi form komprehensif.
  - Dokumentasi penggunaan dan persiapan presentasi demo.

---

## 🚀 Petunjuk Menjalankan Project

### A. Menjalankan Backend API (Node.js & MySQL)
1. Pastikan **MySQL** aktif (misalnya melalui XAMPP atau MySQL Service).
2. Buat database baru bernama `tahfidzku_db`:
   ```sql
   CREATE DATABASE tahfidzku_db;
   ```
3. Buka terminal pada folder `backend/`:
   ```bash
   cd backend
   npm install
   ```
4. Salin berkas konfigurasi `.env.example` ke `.env`:
   ```env
   PORT=5000
   DB_HOST=127.0.0.1
   DB_PORT=3306
   DB_NAME=tahfidzku_db
   DB_USER=root
   DB_PASS=
   JWT_ACCESS_SECRET=tahfidzku_super_secret_access_key_2026
   JWT_REFRESH_SECRET=tahfidzku_super_secret_refresh_key_2026
   ```
5. Jalankan migrasi dan seeding awal:
   ```bash
   node seed.js
   ```
6. Jalankan server:
   ```bash
   npm run dev
   # atau: node server.js
   ```
   *Server berjalan di `http://localhost:5000` (atau `http://10.0.2.2:5000` untuk emulator Android).*

### B. Menjalankan Aplikasi Android
1. Buka folder root project di **Android Studio**.
2. Sync Project dengan Gradle Files.
3. Jalankan aplikasi pada emulator atau perangkat fisik Android (Min SDK 26 / Android 8.0+).
4. Kredensial Akun Default (hasil seeding):
   - **Admin:** Username: `admin`, Kata Sandi: `admin1234`
   - **Ustadz:** Username: `ustadz_ahmad`, Kata Sandi: `ustadz1234`
   - **Santri:** Username: `2026001` (NIS), Kata Sandi: `santri1234`
   - **Wali:** Mendaftar mandiri via tombol "Daftar Wali" menggunakan Kode Undangan yang di-generate Admin.
