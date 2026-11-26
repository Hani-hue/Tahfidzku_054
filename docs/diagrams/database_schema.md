# Dokumentasi Database Schema - Sistem TahfidzKu

**Project:** TahfidzKu - Aplikasi Manajemen & Pencatatan Setoran Hafalan Al-Qur'an Santri  
**Arsitektur:** Android Jetpack Compose (MVVM) + REST API (Node.js Express) + MySQL Database  
**Penyusun:** Senior System Analyst & Database Designer  
**Status:** Berdasarkan Implementasi Kode Sumber Aktual (`database_tahfidzku.sql` & Sequelize Models)

---

## 1. Spesifikasi Teknis Lingkungan Basis Data

| Parameter | Konfigurasi / Implementasi Aktual | Keterangan |
| :--- | :--- | :--- |
| **Sistem Manajemen Basis Data (DBMS)** | MySQL 8.x / MariaDB (XAMPP Server) | Sesuai aturan PAM 2026: Room dilarang, MySQL wajib |
| **Nama Basis Data (Database)** | `tahfidzku_db` | Dikonfigurasi di `backend/.env` & `config/database.js` |
| **Storage Engine** | `InnoDB` | Mendukung transaksi ACID, integritas referensial FK, & row-level locking |
| **Character Set & Collation** | `utf8mb4` / `utf8mb4_unicode_ci` | Wajib untuk menyimpan teks Arab ayat Al-Qur'an dan simbol UTF-8 |
| **ORM / Query Interface** | Sequelize 6.x (Node.js) | Auto-sync skema via `sequelize.sync({ alter: true })` |
| **Default Port** | `3306` | Berjalan pada localhost / IP LAN Wi-Fi |

---

## 2. Diagram Skema Relasional (Physical Data Model)

Diagram berikut menampilkan struktur fisik tabel database, tipe data spesifik MySQL, Primary Key (PK), Foreign Key (FK), dan kardinalitas relasi:

```mermaid
erDiagram
    pengguna {
        INT id PK "AUTO_INCREMENT"
        VARCHAR_50 username UK "NOT NULL"
        VARCHAR_255 password_hash "NOT NULL"
        ENUM role "ADMIN, USTADZ, SANTRI, WALI"
        VARCHAR_100 nama_tampil "NOT NULL"
        ENUM status "AKTIF, NONAKTIF"
        BOOLEAN wajib_ganti_sandi "DEFAULT FALSE"
        INT percobaan_gagal "DEFAULT 0"
        DATETIME terkunci_hingga "NULL"
        DATETIME dibuat_pada "DEFAULT CURRENT_TIMESTAMP"
        DATETIME diperbarui_pada "ON UPDATE CURRENT_TIMESTAMP"
    }

    ustadz {
        INT id PK "AUTO_INCREMENT"
        INT pengguna_id FK "NULL, ON DELETE SET NULL"
        VARCHAR_100 nama_lengkap "NOT NULL"
        VARCHAR_30 kontak "NULL"
        DATETIME dibuat_pada "DEFAULT CURRENT_TIMESTAMP"
        DATETIME diperbarui_pada "ON UPDATE CURRENT_TIMESTAMP"
    }

    halaqah {
        INT id PK "AUTO_INCREMENT"
        VARCHAR_100 nama "NOT NULL"
        INT ustadz_id FK "NULL, ON DELETE SET NULL"
        VARCHAR_20 tahun_ajaran "DEFAULT '2026/2027'"
        VARCHAR_100 jadwal "NULL"
        VARCHAR_255 target_juz "NULL"
        DATE target_deadline "NULL"
        DATETIME dibuat_pada "DEFAULT CURRENT_TIMESTAMP"
        DATETIME diperbarui_pada "ON UPDATE CURRENT_TIMESTAMP"
    }

    santri {
        INT id PK "AUTO_INCREMENT"
        INT pengguna_id FK "NULL, ON DELETE SET NULL"
        VARCHAR_30 nis UK "NOT NULL"
        VARCHAR_100 nama_lengkap "NOT NULL"
        DATE tanggal_lahir "NULL"
        VARCHAR_20 angkatan "NULL"
        INT halaqah_id FK "NULL, ON DELETE SET NULL"
        VARCHAR_100 nama_wali "NULL"
        VARCHAR_30 kontak_wali "NULL"
        DATETIME dibuat_pada "DEFAULT CURRENT_TIMESTAMP"
        DATETIME diperbarui_pada "ON UPDATE CURRENT_TIMESTAMP"
    }

    wali {
        INT id PK "AUTO_INCREMENT"
        INT pengguna_id FK "NULL, ON DELETE SET NULL"
        VARCHAR_100 nama_lengkap "NOT NULL"
        VARCHAR_30 kontak "NULL"
        DATETIME dibuat_pada "DEFAULT CURRENT_TIMESTAMP"
        DATETIME diperbarui_pada "ON UPDATE CURRENT_TIMESTAMP"
    }

    wali_santri {
        INT id PK "AUTO_INCREMENT"
        INT wali_id FK "NOT NULL, ON DELETE CASCADE"
        INT santri_id FK "NOT NULL, ON DELETE CASCADE"
        VARCHAR_50 hubungan "DEFAULT 'Orang Tua'"
        DATETIME dibuat_pada "DEFAULT CURRENT_TIMESTAMP"
        DATETIME diperbarui_pada "ON UPDATE CURRENT_TIMESTAMP"
    }

    kode_undangan {
        INT id PK "AUTO_INCREMENT"
        VARCHAR_32 kode UK "NOT NULL"
        INT santri_id FK "NOT NULL, ON DELETE CASCADE"
        INT dibuat_oleh FK "NULL, ON DELETE SET NULL"
        DATETIME berlaku_hingga "NOT NULL"
        ENUM status "AKTIF, TERPAKAI, DICABUT"
        INT dipakai_oleh FK "NULL, ON DELETE SET NULL"
        DATETIME dibuat_pada "DEFAULT CURRENT_TIMESTAMP"
        DATETIME diperbarui_pada "ON UPDATE CURRENT_TIMESTAMP"
    }

    refresh_token {
        INT id PK "AUTO_INCREMENT"
        INT pengguna_id FK "NOT NULL, ON DELETE CASCADE"
        VARCHAR_255 token_hash "NOT NULL"
        DATETIME berlaku_hingga "NOT NULL"
        BOOLEAN dicabut "DEFAULT FALSE"
        DATETIME dibuat_pada "DEFAULT CURRENT_TIMESTAMP"
        DATETIME diperbarui_pada "ON UPDATE CURRENT_TIMESTAMP"
    }

    surah {
        INT nomor PK "1 - 114"
        VARCHAR_100 nama_arab "NOT NULL"
        VARCHAR_100 nama_latin "NOT NULL"
        INT jumlah_ayat "NOT NULL"
        INT juz_awal "NOT NULL"
    }

    setoran {
        INT id PK "AUTO_INCREMENT"
        INT santri_id FK "NOT NULL, ON DELETE CASCADE"
        INT ustadz_id FK "NOT NULL, ON DELETE CASCADE"
        DATE tanggal "NOT NULL"
        ENUM jenis "ZIYADAH, SABQI, MANZIL"
        INT surah_awal FK "NOT NULL, REFERENCES surah.nomor"
        INT ayat_awal "NOT NULL"
        INT surah_akhir FK "NOT NULL, REFERENCES surah.nomor"
        INT ayat_akhir "NOT NULL"
        INT jumlah_ayat "NOT NULL"
        INT nilai_kelancaran "DEFAULT 80"
        INT nilai_tajwid "DEFAULT 80"
        INT nilai_makhraj "DEFAULT 80"
        FLOAT nilai_rata_rata "DEFAULT 80.0"
        VARCHAR_30 predikat "DEFAULT 'Jayyid Jiddan'"
        INT jumlah_kesalahan "DEFAULT 0"
        ENUM status "LULUS, ULANG"
        TEXT catatan "NULL"
        DATETIME dihapus_pada "NULL (Soft Delete)"
        DATETIME dibuat_pada "DEFAULT CURRENT_TIMESTAMP"
        DATETIME diperbarui_pada "ON UPDATE CURRENT_TIMESTAMP"
    }

    target {
        INT id PK "AUTO_INCREMENT"
        ENUM tipe "SANTRI, HALAQAH"
        INT subjek_id "NOT NULL"
        DATE periode_mulai "NOT NULL"
        DATE periode_akhir "NOT NULL"
        INT target_ayat "DEFAULT 0"
        INT target_halaman "DEFAULT 0"
        FLOAT target_juz "DEFAULT 1.0"
        DATETIME dibuat_pada "DEFAULT CURRENT_TIMESTAMP"
        DATETIME diperbarui_pada "ON UPDATE CURRENT_TIMESTAMP"
    }

    kehadiran {
        INT id PK "AUTO_INCREMENT"
        INT santri_id FK "NOT NULL, ON DELETE CASCADE"
        INT halaqah_id FK "NOT NULL, ON DELETE CASCADE"
        DATE tanggal "NOT NULL"
        ENUM status "HADIR, IZIN, SAKIT, ALPA"
        VARCHAR_255 keterangan "NULL"
        DATETIME dibuat_pada "DEFAULT CURRENT_TIMESTAMP"
        DATETIME diperbarui_pada "ON UPDATE CURRENT_TIMESTAMP"
    }

    log_aktivitas {
        INT id PK "AUTO_INCREMENT"
        INT pengguna_id FK "NULL, ON DELETE SET NULL"
        VARCHAR_50 aksi "NOT NULL"
        VARCHAR_50 entitas "NOT NULL"
        INT entitas_id "NULL"
        DATETIME waktu "DEFAULT CURRENT_TIMESTAMP"
        TEXT detail "NULL"
    }

    %% Relasi Fisik Tabel
    pengguna ||--o| ustadz : "pengguna_id"
    pengguna ||--o| santri : "pengguna_id"
    pengguna ||--o| wali : "pengguna_id"
    pengguna ||--o{ refresh_token : "pengguna_id"
    pengguna ||--o{ log_aktivitas : "pengguna_id"
    pengguna ||--o{ kode_undangan : "dibuat_oleh"

    ustadz ||--o{ halaqah : "ustadz_id"
    halaqah ||--o{ santri : "halaqah_id"

    wali ||--|{ wali_santri : "wali_id"
    santri ||--|{ wali_santri : "santri_id"

    santri ||--o{ kode_undangan : "santri_id"
    wali ||--o{ kode_undangan : "dipakai_oleh"

    santri ||--o{ setoran : "santri_id"
    ustadz ||--o{ setoran : "ustadz_id"
    surah ||--o{ setoran : "surah_awal"
    surah ||--o{ setoran : "surah_akhir"

    santri ||--o{ kehadiran : "santri_id"
    halaqah ||--o{ kehadiran : "halaqah_id"
```

---

## 3. Kamus Data Rinci (Data Dictionary)

Berikut rincian metadata ke-13 tabel basis data:

### 3.1 Tabel `pengguna`
Menyimpan data otentikasi akun pengguna sistem (Admin, Ustadz, Santri, Wali).

| Nama Kolom | Tipe Data | Nullable | Default | Kunci / Atribut | Keterangan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `id` | `INT` | No | Auto Increment | **PK** | Identifikator unik akun pengguna |
| `username` | `VARCHAR(50)` | No | - | **UNIQUE** | Nama pengguna unik / NIS bagi santri |
| `password_hash` | `VARCHAR(255)`| No | - | - | Hash kata sandi terenkripsi (bcrypt salt 10) |
| `role` | `ENUM` | No | `'SANTRI'` | - | Nilai: `'ADMIN'`, `'USTADZ'`, `'SANTRI'`, `'WALI'` |
| `nama_tampil` | `VARCHAR(100)`| No | - | - | Nama lengkap yang ditampilkan di aplikasi |
| `status` | `ENUM` | No | `'AKTIF'` | - | Nilai: `'AKTIF'`, `'NONAKTIF'` |
| `wajib_ganti_sandi`| `BOOLEAN` | Yes | `FALSE` | - | Flag ganti sandi saat login perdana |
| `percobaan_gagal` | `INT` | Yes | `0` | - | Penghitung kesalahan login beruntun |
| `terkunci_hingga` | `DATETIME` | Yes | `NULL` | - | Waktu pembekuan akun saat 5x salah sandi |
| `dibuat_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Waktu pembuatan data akun |
| `diperbarui_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Waktu pembaruan data terakhir |

---

### 3.2 Tabel `ustadz`
Menyimpan data profil ustadz pembimbing halaqah.

| Nama Kolom | Tipe Data | Nullable | Default | Kunci / Atribut | Keterangan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `id` | `INT` | No | Auto Increment | **PK** | Identifikator unik ustadz |
| `pengguna_id` | `INT` | Yes | `NULL` | **FK** | Referensi ke `pengguna.id` (ON DELETE SET NULL) |
| `nama_lengkap` | `VARCHAR(100)`| No | - | - | Nama lengkap dan gelar ustadz |
| `kontak` | `VARCHAR(30)` | Yes | `NULL` | - | Nomor WhatsApp / telepon ustadz |
| `dibuat_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp pembuatan |
| `diperbarui_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp update terakhir |

---

### 3.3 Tabel `halaqah`
Menyimpan kelompok belajar tahfidz dan target juz kelompok.

| Nama Kolom | Tipe Data | Nullable | Default | Kunci / Atribut | Keterangan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `id` | `INT` | No | Auto Increment | **PK** | Identifikator unik halaqah |
| `nama` | `VARCHAR(100)`| No | - | - | Nama kelompok halaqah (misal: Halaqah Al-Fatihah) |
| `ustadz_id` | `INT` | Yes | `NULL` | **FK** | Referensi ke `ustadz.id` (ON DELETE SET NULL) |
| `tahun_ajaran` | `VARCHAR(20)` | No | `'2026/2027'` | - | Periode tahun ajaran akademik |
| `jadwal` | `VARCHAR(100)`| Yes | `NULL` | - | Jadwal sesi (misal: Ba'da Subuh & Maghrib) |
| `target_juz` | `VARCHAR(255)`| Yes | `NULL` | - | Daftar target juz kelompok (misal: "28,29,30") |
| `target_deadline` | `DATE` | Yes | `NULL` | - | Batas tenggat waktu pencapaian target |
| `dibuat_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp pembuatan |
| `diperbarui_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp update terakhir |

---

### 3.4 Tabel `santri`
Menyimpan data pokok santri penghafal Al-Qur'an.

| Nama Kolom | Tipe Data | Nullable | Default | Kunci / Atribut | Keterangan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `id` | `INT` | No | Auto Increment | **PK** | Identifikator unik santri |
| `pengguna_id` | `INT` | Yes | `NULL` | **FK** | Referensi ke `pengguna.id` (ON DELETE SET NULL) |
| `nis` | `VARCHAR(30)` | No | - | **UNIQUE** | Nomor Induk Santri (unik nasional/lembaga) |
| `nama_lengkap` | `VARCHAR(100)`| No | - | - | Nama lengkap santri |
| `tanggal_lahir` | `DATE` | Yes | `NULL` | - | Tanggal lahir santri |
| `angkatan` | `VARCHAR(20)` | Yes | `NULL` | - | Tahun angkatan santri (misal: "2026") |
| `halaqah_id` | `INT` | Yes | `NULL` | **FK** | Referensi ke `halaqah.id` (ON DELETE SET NULL) |
| `nama_wali` | `VARCHAR(100)`| Yes | `NULL` | - | Nama orang tua / wali darurat |
| `kontak_wali` | `VARCHAR(30)` | Yes | `NULL` | - | Nomor kontak WhatsApp wali |
| `dibuat_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp pembuatan |
| `diperbarui_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp update terakhir |

---

### 3.5 Tabel `wali`
Menyimpan data orang tua / wali santri.

| Nama Kolom | Tipe Data | Nullable | Default | Kunci / Atribut | Keterangan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `id` | `INT` | No | Auto Increment | **PK** | Identifikator unik wali |
| `pengguna_id` | `INT` | Yes | `NULL` | **FK** | Referensi ke `pengguna.id` (ON DELETE SET NULL) |
| `nama_lengkap` | `VARCHAR(100)`| No | - | - | Nama lengkap orang tua / wali |
| `kontak` | `VARCHAR(30)` | Yes | `NULL` | - | Nomor WhatsApp aktif |
| `dibuat_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp pembuatan |
| `diperbarui_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp update terakhir |

---

### 3.6 Tabel `wali_santri` (Tabel Asosiatif M:N)
Menghubungkan orang tua dengan satu atau banyak santri (anak).

| Nama Kolom | Tipe Data | Nullable | Default | Kunci / Atribut | Keterangan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `id` | `INT` | No | Auto Increment | **PK** | Identifikator relasi |
| `wali_id` | `INT` | No | - | **FK** | Referensi ke `wali.id` (ON DELETE CASCADE) |
| `santri_id` | `INT` | No | - | **FK** | Referensi ke `santri.id` (ON DELETE CASCADE) |
| `hubungan` | `VARCHAR(50)` | Yes | `'Orang Tua'`| - | Hubungan kekeluargaan (Ayah/Ibu/Wali) |
| `dibuat_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp penautan |
| `diperbarui_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp update terakhir |

---

### 3.7 Tabel `kode_undangan`
Token aktivasi pendaftaran mandiri akun wali santri.

| Nama Kolom | Tipe Data | Nullable | Default | Kunci / Atribut | Keterangan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `id` | `INT` | No | Auto Increment | **PK** | Identifikator kode |
| `kode` | `VARCHAR(32)` | No | - | **UNIQUE** | String token (misal: "WALI-RZK2026") |
| `santri_id` | `INT` | No | - | **FK** | Referensi ke `santri.id` (ON DELETE CASCADE) |
| `dibuat_oleh` | `INT` | Yes | `NULL` | **FK** | Referensi ke `pengguna.id` pembuat kode |
| `berlaku_hingga` | `DATETIME` | No | - | - | Waktu kedaluwarsa kode undangan |
| `status` | `ENUM` | No | `'AKTIF'` | - | Nilai: `'AKTIF'`, `'TERPAKAI'`, `'DICABUT'` |
| `dipakai_oleh` | `INT` | Yes | `NULL` | **FK** | Referensi ke `wali.id` yang mengklaim kode |
| `dibuat_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp pembuatan |
| `diperbarui_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp update terakhir |

---

### 3.8 Tabel `refresh_token`
Penyimpanan hash refresh token untuk sesi login jangka panjang (7 hari).

| Nama Kolom | Tipe Data | Nullable | Default | Kunci / Atribut | Keterangan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `id` | `INT` | No | Auto Increment | **PK** | Identifikator sesi |
| `pengguna_id` | `INT` | No | - | **FK** | Referensi ke `pengguna.id` (ON DELETE CASCADE) |
| `token_hash` | `VARCHAR(255)`| No | - | - | Hash bcrypt dari JWT Refresh Token |
| `berlaku_hingga` | `DATETIME` | No | - | - | Batas masa aktif token |
| `dicabut` | `BOOLEAN` | Yes | `FALSE` | - | True jika pengguna logout (token revoked) |
| `dibuat_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp sesi login dibuat |
| `diperbarui_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp update terakhir |

---

### 3.9 Tabel `surah`
Tabel master statis 114 Surah Al-Qur'an sebagai acuan validasi batas ayat setoran.

| Nama Kolom | Tipe Data | Nullable | Default | Kunci / Atribut | Keterangan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `nomor` | `INT` | No | - | **PK** | Nomor urut surah (1 = Al-Fatihah, 114 = An-Nas) |
| `nama_arab` | `VARCHAR(100)`| No | - | - | Nama surah dalam aksara Arab (utf8mb4) |
| `nama_latin` | `VARCHAR(100)`| No | - | - | Nama surah fonetik Latin (misal: "Al-Baqarah") |
| `jumlah_ayat` | `INT` | No | - | - | Total ayat valid di dalam surah |
| `juz_awal` | `INT` | No | - | - | Nomor juz awal surah tersebut berada (1 - 30) |

---

### 3.10 Tabel `setoran`
Tabel transaksi utama untuk mencatat setiap sesi setoran hafalan Al-Qur'an.

| Nama Kolom | Tipe Data | Nullable | Default | Kunci / Atribut | Keterangan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `id` | `INT` | No | Auto Increment | **PK** | Identifikator unik setoran |
| `santri_id` | `INT` | No | - | **FK** | Referensi ke `santri.id` (ON DELETE CASCADE) |
| `ustadz_id` | `INT` | No | - | **FK** | Referensi ke `ustadz.id` (ON DELETE CASCADE) |
| `tanggal` | `DATE` | No | - | - | Tanggal sesi setoran dilaksanakan |
| `jenis` | `ENUM` | No | - | - | Nilai: `'ZIYADAH'`, `'SABQI'`, `'MANZIL'` |
| `surah_awal` | `INT` | No | - | **FK** | Referensi ke `surah.nomor` awal |
| `ayat_awal` | `INT` | No | - | - | Nomor ayat awal yang disetor |
| `surah_akhir` | `INT` | No | - | **FK** | Referensi ke `surah.nomor` akhir |
| `ayat_akhir` | `INT` | No | - | - | Nomor ayat akhir yang disetor |
| `jumlah_ayat` | `INT` | No | - | - | Total ayat terhitung pada rentang setoran |
| `nilai_kelancaran`| `INT` | No | `80` | - | Nilai aspek kelancaran bacaan (0 - 100) |
| `nilai_tajwid` | `INT` | No | `80` | - | Nilai aspek hukum tajwid (0 - 100) |
| `nilai_makhraj` | `INT` | No | `80` | - | Nilai aspek makharijul huruf (0 - 100) |
| `nilai_rata_rata`| `FLOAT` | No | `80.0` | - | Rata-rata terhitung otomatis |
| `predikat` | `VARCHAR(30)` | No | `'Jayyid Jiddan'`| - | Predikat mutu (Mumtaz, Jayyid Jiddan, dst.) |
| `jumlah_kesalahan`| `INT` | Yes | `0` | - | Frekuensi salah baca / keliru harakat |
| `status` | `ENUM` | No | `'LULUS'` | - | Nilai: `'LULUS'`, `'ULANG'` (ambang batas >= 60) |
| `catatan` | `TEXT` | Yes | `NULL` | - | Catatan evaluasi / bimbingan dari ustadz |
| `dihapus_pada` | `DATETIME` | Yes | `NULL` | - | Kolom **Soft Delete** |
| `dibuat_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp pencatatan |
| `diperbarui_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp update terakhir |

---

### 3.11 Tabel `target`
Menyimpan kuantitas target capaian hafalan.

| Nama Kolom | Tipe Data | Nullable | Default | Kunci / Atribut | Keterangan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `id` | `INT` | No | Auto Increment | **PK** | Identifikator unik target |
| `tipe` | `ENUM` | No | - | - | Nilai: `'SANTRI'` atau `'HALAQAH'` |
| `subjek_id` | `INT` | No | - | - | ID santri atau ID halaqah yang ditargetkan |
| `periode_mulai` | `DATE` | No | - | - | Tanggal awal periode target |
| `periode_akhir` | `DATE` | No | - | - | Tanggal batas akhir periode target |
| `target_ayat` | `INT` | Yes | `0` | - | Target kuantitas total ayat |
| `target_halaman` | `INT` | Yes | `0` | - | Target kuantitas total halaman mushaf |
| `target_juz` | `FLOAT` | Yes | `1.0` | - | Target kuantitas total juz |
| `dibuat_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp pembuatan |
| `diperbarui_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp update terakhir |

---

### 3.12 Tabel `kehadiran`
Menyimpan rekaman presensi kehadiran santri pada sesi halaqah.

| Nama Kolom | Tipe Data | Nullable | Default | Kunci / Atribut | Keterangan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `id` | `INT` | No | Auto Increment | **PK** | Identifikator kehadiran |
| `santri_id` | `INT` | No | - | **FK** | Referensi ke `santri.id` (ON DELETE CASCADE) |
| `halaqah_id` | `INT` | No | - | **FK** | Referensi ke `halaqah.id` (ON DELETE CASCADE) |
| `tanggal` | `DATE` | No | - | - | Tanggal sesi halaqah dilaksanakan |
| `status` | `ENUM` | No | `'HADIR'` | - | Nilai: `'HADIR'`, `'IZIN'`, `'SAKIT'`, `'ALPA'` |
| `keterangan` | `VARCHAR(255)`| Yes | `NULL` | - | Alasan izin / sakit / catatan kehadiran |
| `dibuat_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp pembuatan |
| `diperbarui_pada` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Timestamp update terakhir |

---

### 3.13 Tabel `log_aktivitas`
Audit log sistem untuk melacak aktivitas operasional.

| Nama Kolom | Tipe Data | Nullable | Default | Kunci / Atribut | Keterangan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `id` | `INT` | No | Auto Increment | **PK** | Identifikator log |
| `pengguna_id` | `INT` | Yes | `NULL` | **FK** | Referensi ke `pengguna.id` (ON DELETE SET NULL) |
| `aksi` | `VARCHAR(50)` | No | - | - | Jenis aksi (misal: "LOGIN", "SETORAN BARU") |
| `entitas` | `VARCHAR(50)` | No | - | - | Nama tabel target (misal: "setoran", "santri") |
| `entitas_id` | `INT` | Yes | `NULL` | - | ID baris entitas terkait |
| `waktu` | `DATETIME` | Yes | `CURRENT_TIMESTAMP` | - | Waktu eksekusi aksi |
| `detail` | `TEXT` | Yes | `NULL` | - | Rincian data perubahan / payload |

---

## 4. Analisis Indeks & Optimasi Kinerja Database

Untuk menjaga kecepatan query pada skala ribuan setoran dan santri, database mengimplementasikan indeks-indeks berikut:

1. **Unique Indexes**:
   * `pengguna.username`: Menjamin tidak ada duplikasi nama login.
   * `santri.nis`: Menjamin Nomor Induk Santri bersifat tunggal.
   * `kode_undangan.kode`: Menjamin keunikan token pendaftaran wali.
2. **Composite / Lookup Indexes**:
   * `setoran(santri_id, jenis, status, dihapus_pada)`: Mempercepat kalkulasi analitik hafalan unik santri (BR-01) saat membuka layar Beranda dan Peta 30 Juz.
   * `setoran(tanggal, santri_id)`: Mengoptimalkan pemuatan riwayat setoran terurut waktu.
   * `kehadiran(santri_id, tanggal)`: Digunakan untuk logika upsert (*findOrCreate*) pada presensi sesi harian.
3. **Penyimpanan Teks Arab Al-Qur'an**:
   * Penggunaan `CHARACTER SET utf8mb4` pada database dan tabel `surah` memastikan seluruh tanda waqaf, harakat, dan kaligrafi nama surah Al-Qur'an tersimpan secara presisi tanpa mengalami *character corruption* (*mojibake*).
