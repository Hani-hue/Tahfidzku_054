# REST API Tahfidzku — Server Backend Manajemen Hafalan Santri

[![Platform](https://img.shields.io/badge/Platform-Node.js%20v20%2B-339933?logo=nodedotjs&logoColor=white)](https://nodejs.org/)
[![Framework](https://img.shields.io/badge/Framework-Express.js%204-000000?logo=express&logoColor=white)](https://expressjs.com/)
[![Database](https://img.shields.io/badge/Database-MySQL%208.0%20%7C%20Sequelize-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Auth](https://img.shields.io/badge/Authentication-JWT%20%2B%20Bcrypt-FF6F00)](https://jwt.io/)
[![Repository](https://img.shields.io/badge/Repository-PUBLIC-success)]()

Repositori ini berisi implementasi **Server REST API Kustom** untuk sistem **Tahfidzku** (Sistem Manajemen & Pencatatan Progres Hafalan Santri Pesantren). Repositori ini dibangun terpisah (*decoupled repository*) dari aplikasi klien Android sesuai ketentuan pengumpulan tugas **Pedoman Project Akhir Pengembangan Aplikasi Mobile (PAM) 2026**.

> **Format Penamaan Repositori Resmi:**
> - **API Repository:** `4NIMBelakang_API_Tahfidzku` (Status: **PUBLIC**)
> - **Mobile Repository:** `4NIMBelakang_Tahfidzku` (Status: **PUBLIC**)

---

## 🛠️ Tech Stack & Dependensi Backend

- **Runtime Environment:** Node.js (v18.x / v20.x / v22.x LTS)
- **Web Framework:** Express.js 4.21.2
- **Basis Data:** MySQL Server 8.0.x / MariaDB 10.4+ (Storage Engine: InnoDB, Charset: `utf8mb4`)
- **Object-Relational Mapping (ORM):** Sequelize 6.37.5
- **Driver Database:** `mysql2` 3.11.0
- **Keamanan & Enkripsi:** 
  - `bcrypt` 5.1.1 (Enkripsi kata sandi *salt rounds* 10)
  - `jsonwebtoken` 9.0.2 (Otentikasi ganda: Access Token 15 menit & Refresh Token 7 hari)
  - Proteksi *Brute-Force Login* (Kunci akun 15 menit setelah 5x gagal)
- **Validasi Input:** `express-validator` 7.1.0
- **Middleware:** `cors` 2.8.5 terintegrasi untuk akses lintas domain & mobile emulator.

---

## 🗄️ Model Data Relasional (13 Entitas 3NF)

```
[pengguna] (id, username, password_hash, role: ADMIN/USTADZ/SANTRI/WALI, status, wajib_ganti_sandi)
   ├── (1:1)──> [santri] (id, pengguna_id, halaqah_id, nis, nama_lengkap, ...)
   │               ├── (1:N)──> [setoran] (id, santri_id, surah_awal, ayat_awal, ...)
   │               ├── (1:N)──> [target] (id, subjek_id, target_halaman, target_juz, ...)
   │               ├── (1:N)──> [kehadiran] (id, santri_id, halaqah_id, tanggal, status)
   │               ├── (1:N)──> [kode_undangan] (id, santri_id, kode, status)
   │               └── (N:M)──> [wali_santri] <──(1:N)── [wali]
   ├── (1:1)──> [ustadz] (id, pengguna_id, nama_lengkap, kontak, ...)
   │               └── (1:N)──> [halaqah] (id, ustadz_id, nama, jadwal, target_juz)
   ├── (1:1)──> [wali] (id, pengguna_id, nama_lengkap, kontak, ...)
   ├── (1:N)──> [refresh_token] (id, pengguna_id, token_hash, berlaku_hingga)
   └── (1:N)──> [log_aktivitas] (id, pengguna_id, aksi, entitas, waktu)

[surah] (nomor: 1-114, nama_arab, nama_latin, jumlah_ayat, juz_awal)
   └── (1:N)──> [setoran]
```

---

## 🚀 Panduan Instalasi & Menjalankan Server

### 1. Prasyarat Sistem
- MySQL Server 8.0+ atau XAMPP/MariaDB aktif di port `3306`.
- Node.js versi 18 LTS atau lebih baru.

### 2. Langkah Menjalankan
```bash
# 1. Masuk ke direktori repositori API
cd 4NIMBelakang_API_Tahfidzku

# 2. Instal seluruh dependensi Node.js
npm install

# 3. Konfigurasi Environment Variables (.env)
cp .env.example .env
```

Sesuaikan file `.env` dengan kredensial MySQL Anda:
```env
PORT=3000
DB_HOST=localhost
DB_PORT=3306
DB_NAME=tahfidzku_db
DB_USER=root
DB_PASSWORD=
JWT_SECRET=rahasia_super_kunci_jwt_tahfidzku_pesantren_2026
JWT_REFRESH_SECRET=rahasia_refresh_jwt_tahfidzku_pesantren_2026
```

```bash
# 4. Inisialisasi Database & Seeder Data (114 Surah + Akun Demo)
node seed.js

# 5. Jalankan Server API
node server.js
```

Server akan aktif pada: `http://localhost:3000` (atau `http://10.0.2.2:3000` dari Android Emulator).  
Uji koneksi melalui browser/Postman: `http://localhost:3000/api/health`.

---

## 👥 Akun Demo Pengujian Bawaan (*Seeder*)

| Role | Username | Password | Keterangan |
|---|---|---|---|
| **Admin** | `admin` | `admin123` | Administrator utama pesantren |
| **Ustadz** | `ustadz.hasan` | `ustadz123` | Ustadz pembina Halaqah Abu Bakar |
| **Santri** | `santri.ahmad` | `santri123` | Santri Ahmad (Halaqah Abu Bakar) |
| **Santri** | `santri.fathimah`| `santri123` | Santriwati Fathimah |
| **Wali** | `wali.budi` | `wali123` | Wali santri Ahmad |

---

## 📑 Ringkasan Rute REST API

### 1. Autentikasi (`/api/auth`)
- `POST /api/auth/login` — Login pengguna & penerbitan token JWT.
- `POST /api/auth/register-wali` — Registrasi mandiri akun Wali via kode undangan.
- `POST /api/auth/refresh-token` — Perpanjangan Access Token tanpa login ulang.
- `POST /api/auth/logout` — Logout & pencabutan Refresh Token di database.
- `GET /api/auth/me` — Ambil profil pengguna saat ini.
- `PUT /api/auth/ganti-password` — Ganti kata sandi mandiri.

### 2. Modul Master Data (6 Fitur CRUDS)
- `/api/santri` — **[CRUDS #1]** Kelola santri & impor CSV massal.
- `/api/ustadz` — **[CRUDS #2]** Kelola profil dan penugasan ustadz pembina.
- `/api/halaqah` — **[CRUDS #3]** Kelola kelompok belajar & target juz halaqah.
- `/api/setoran` — **[CRUDS #4]** Pencatatan setoran hafalan (Ziyadah/Muraja'ah).
- `/api/target` — **[CRUDS #5]** Manajemen target capaian hafalan.
- `/api/kehadiran` — **[CRUDS #6]** Presensi kehadiran halaqah batch/tunggal.

### 3. Monitoring & Pelaporan
- `/api/progress/santri/:id` — Agregasi peta hafalan 30 Juz Al-Qur'an per santri.
- `/api/progress/halaqah/:id` — Rekap kemajuan hafalan santri se-halaqah.
- `/api/laporan/rapor/:santriId` — Data komprehensif cetak Rapor Tahfidz PDF.
- `/api/laporan/ekspor/csv` — Ekspor riwayat setoran format CSV.
- `/api/kode-undangan` — Generator OTP relasi anak untuk wali santri.
- `/api/surah` — Referensi resmi 114 Surah Al-Qur'an dan jumlah ayat.

---

## 🔗 Kaitan dengan Repositori Mobile
Repositori aplikasi klien Android: **`4NIMBelakang_Tahfidzku`** (Jetpack Compose 100%, Material 3, MVVM + StateFlow, Retrofit).
