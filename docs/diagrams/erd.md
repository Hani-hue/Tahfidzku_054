# Dokumentasi Entity Relationship Diagram (ERD) - Sistem TahfidzKu

**Project:** TahfidzKu - Aplikasi Manajemen & Pencatatan Setoran Hafalan Al-Qur'an Santri  
**Arsitektur:** Android Jetpack Compose (MVVM) + REST API (Node.js Express) + MySQL Database  
**Penyusun:** Senior System Analyst & Database Designer  
**Status:** Berdasarkan Implementasi Kode Sumber Aktual (Source Code & Database)

---

## 1. Pendahuluan

Entity Relationship Diagram (ERD) ini memodelkan struktur konseptual dan logikal data sistem **TahfidzKu**. Berdasarkan analisis mendalam terhadap berkas migrasi SQL (`backend/database_tahfidzku.sql`), definisi model Sequelize (`backend/models/`), serta relasi asosiasi (`backend/models/index.js`), sistem memiliki **13 Entitas** yang saling berelasi secara terstruktur dan ternormalisasi (memenuhi bentuk normalisasi 3NF) guna menjamin konsistensi dan integritas data hafalan Al-Qur'an santri.

---

## 2. Diagram ERD (Notasi Crow's Foot)

```mermaid
erDiagram
    %% Entitas Inti Autentikasi & Akun
    PENGGUNA {
        int id PK
        string username UK
        string password_hash
        enum role "ADMIN, USTADZ, SANTRI, WALI"
        string nama_tampil
        enum status "AKTIF, NONAKTIF"
        boolean wajib_ganti_sandi
        int percobaan_gagal
        datetime terkunci_hingga
        datetime dibuat_pada
        datetime diperbarui_pada
    }

    REFRESH_TOKEN {
        int id PK
        int pengguna_id FK
        string token_hash
        datetime berlaku_hingga
        boolean dicabut
        datetime dibuat_pada
        datetime diperbarui_pada
    }

    LOG_AKTIVITAS {
        int id PK
        int pengguna_id FK
        string aksi
        string entitas
        int entitas_id
        datetime waktu
        text detail
    }

    %% Entitas Profil Peran
    USTADZ {
        int id PK
        int pengguna_id FK "nullable"
        string nama_lengkap
        string kontak
        datetime dibuat_pada
        datetime diperbarui_pada
    }

    SANTRI {
        int id PK
        int pengguna_id FK "nullable"
        string nis UK
        string nama_lengkap
        date tanggal_lahir
        string angkatan
        int halaqah_id FK "nullable"
        string nama_wali
        string kontak_wali
        datetime dibuat_pada
        datetime diperbarui_pada
    }

    WALI {
        int id PK
        int pengguna_id FK "nullable"
        string nama_lengkap
        string kontak
        datetime dibuat_pada
        datetime diperbarui_pada
    }

    %% Entitas Asosiatif Many-to-Many
    WALI_SANTRI {
        int id PK
        int wali_id FK
        int santri_id FK
        string hubungan
        datetime dibuat_pada
        datetime diperbarui_pada
    }

    KODE_UNDANGAN {
        int id PK
        string kode UK
        int santri_id FK
        int dibuat_oleh FK "pengguna.id"
        datetime berlaku_hingga
        enum status "AKTIF, TERPAKAI, DICABUT"
        int dipakai_oleh FK "wali.id"
        datetime dibuat_pada
        datetime diperbarui_pada
    }

    %% Entitas Organisasi & Akademik
    HALAQAH {
        int id PK
        string nama
        int ustadz_id FK "nullable"
        string tahun_ajaran
        string jadwal
        string target_juz
        date target_deadline
        datetime dibuat_pada
        datetime diperbarui_pada
    }

    SURAH {
        int nomor PK "1-114"
        string nama_arab
        string nama_latin
        int jumlah_ayat
        int juz_awal
    }

    SETORAN {
        int id PK
        int santri_id FK
        int ustadz_id FK
        date tanggal
        enum jenis "ZIYADAH, SABQI, MANZIL"
        int surah_awal FK "surah.nomor"
        int ayat_awal
        int surah_akhir FK "surah.nomor"
        int ayat_akhir
        int jumlah_ayat
        int nilai_kelancaran
        int nilai_tajwid
        int nilai_makhraj
        float nilai_rata_rata
        string predikat
        int jumlah_kesalahan
        enum status "LULUS, ULANG"
        text catatan
        datetime dihapus_pada "soft delete"
        datetime dibuat_pada
        datetime diperbarui_pada
    }

    TARGET {
        int id PK
        enum tipe "SANTRI, HALAQAH"
        int subjek_id "santri.id atau halaqah.id"
        date periode_mulai
        date periode_akhir
        int target_ayat
        int target_halaman
        float target_juz
        datetime dibuat_pada
        datetime diperbarui_pada
    }

    KEHADIRAN {
        int id PK
        int santri_id FK
        int halaqah_id FK
        date tanggal
        enum status "HADIR, IZIN, SAKIT, ALPA"
        string keterangan
        datetime dibuat_pada
        datetime diperbarui_pada
    }

    %% Definisi Relasi & Kardinalitas (Crow's Foot)
    PENGGUNA ||--o| USTADZ : "memiliki profil (1:0..1)"
    PENGGUNA ||--o| SANTRI : "memiliki profil (1:0..1)"
    PENGGUNA ||--o| WALI : "memiliki profil (1:0..1)"
    PENGGUNA ||--o{ REFRESH_TOKEN : "memiliki sesi (1:N)"
    PENGGUNA ||--o{ LOG_AKTIVITAS : "menghasilkan audit (1:N)"
    PENGGUNA ||--o{ KODE_UNDANGAN : "men-generate (1:N)"

    USTADZ ||--o{ HALAQAH : "membimbing (1:N)"
    HALAQAH ||--o{ SANTRI : "menampung santri (1:N)"

    WALI ||--|{ WALI_SANTRI : "memiliki hubungan (1:N)"
    SANTRI ||--|{ WALI_SANTRI : "dihubungkan ke (1:N)"

    SANTRI ||--o{ KODE_UNDANGAN : "memiliki token registrasi (1:N)"
    WALI ||--o{ KODE_UNDANGAN : "mengklaim kode (0..1:N)"

    SANTRI ||--o{ SETORAN : "menyetorkan hafalan (1:N)"
    USTADZ ||--o{ SETORAN : "menyimak setoran (1:N)"
    SURAH ||--o{ SETORAN : "referensi surah awal (1:N)"
    SURAH ||--o{ SETORAN : "referensi surah akhir (1:N)"

    SANTRI ||--o{ KEHADIRAN : "memiliki catatan absensi (1:N)"
    HALAQAH ||--o{ KEHADIRAN : "sesi pertemuan presensi (1:N)"
```

---

## 3. Identifikasi dan Deskripsi Entitas

Sistem membedakan entitas menjadi 4 kelompok fungsional:

### 3.1 Kelompok Autentikasi & Keamanan
1. **`PENGGUNA`**: Entitas sentral akun login. Menyimpan kredensial (`username`, `password_hash`), peran hak akses (`role`), status pembekuan akun saat 5 kali gagal sandi (`percobaan_gagal`, `terkunci_hingga`), dan flag `wajib_ganti_sandi` pada login pertama kali.
2. **`REFRESH_TOKEN`**: Menyimpan hash token penyegaran (Refresh Token) berdurasi 7 hari. Mendukung pencabutan sesi (*revocation*) saat pengguna logout (FR-03).
3. **`LOG_AKTIVITAS`**: Audit trail yang mencatat setiap aksi krusial pengguna (siapa, kapan, aksi apa, entitas mana, detail perubahan) untuk akuntabilitas sistem.

### 3.2 Kelompok Master Profil Pengguna & Organisasi
4. **`USTADZ`**: Data profil ustadz pembimbing tahfidz. Terhubung opsional (1:0..1) ke entitas `PENGGUNA` jika ustadz telah diberikan akses login ke aplikasi.
5. **`SANTRI`**: Data profil santri penghafal. Memiliki Nomor Induk Santri (`nis`) yang unik. Terhubung ke akun `PENGGUNA` (username santri menggunakan NIS) dan terdaftar di kelompok `HALAQAH`.
6. **`WALI`**: Data profil orang tua/wali murid santri yang mendaftar via aplikasi.
7. **`WALI_SANTRI`**: Entitas asosiatif (Junction Table) pemecah relasi Many-to-Many (*M:N*) antara `WALI` dan `SANTRI`. Memungkinkan satu orang tua memiliki lebih dari satu anak di pesantren, dan satu santri dapat ditautkan ke ayah maupun ibu.
8. **`KODE_UNDANGAN`**: Token acak (misal: `WALI-RZK2026`) yang digenerate oleh Admin untuk mengamankan registrasi mandiri akun wali santri serta mencegah orang asing mengakses data anak.

### 3.3 Kelompok Akademik Halaqah & Hafalan
9. **`HALAQAH`**: Kelompok belajar tahfidz santri yang dibimbing oleh seorang ustadz. Menyimpan informasi nama halaqah, tahun ajaran, jadwal halaqah, target juz halaqah (misal: "28,29,30"), dan target tenggat periode.
10. **`SURAH`**: Data master referensi statis 114 Surah Al-Qur'an (nomor surah 1–114, nama Arab, nama Latin, jumlah ayat, serta penempatan juz awal surah). Menjadi acuan validasi integritas ayat saat penginputan setoran.
11. **`SETORAN`**: Entitas transaksi utama aplikasi. Mencatat setiap sesi setoran santri: jenis (`ZIYADAH`, `SABQI`, `MANZIL`), rentang surah dan ayat awal hingga akhir, nilai kelancaran, tajwid, makhraj, rata-rata, predikat, jumlah kesalahan, status (`LULUS`/`ULANG`), catatan ustadz, dan timestamp `dihapus_pada` untuk mendukung *soft delete*.

### 3.4 Kelompok Presensi & Target
12. **`KEHADIRAN`**: Catatan presensi santri per sesi halaqah pada tanggal tertentu (`HADIR`, `IZIN`, `SAKIT`, `ALPA`) dengan keterangan opsional.
13. **`TARGET`**: Penetapan target kuantitas hafalan (jumlah ayat, halaman, dan juz) dalam rentang periode tertentu. Mendukung relasi polimorfik logis: `tipe = 'SANTRI'` (target individu) atau `tipe = 'HALAQAH'` (target kelompok).

---

## 4. Analisis Kardinalitas dan Derajat Relasi

| Relasi Antar Entitas | Jenis Relasi | Kardinalitas | Penjelasan Bisnis & Integritas Data |
| :--- | :---: | :---: | :--- |
| **PENGGUNA - USTADZ** | One-to-One (Opsional) | `1 : 0..1` | Satu akun pengguna dapat bertindak sebagai satu profil ustadz. Admin murni tidak memiliki relasi ke profil ustadz. |
| **PENGGUNA - SANTRI** | One-to-One (Opsional) | `1 : 0..1` | Satu akun pengguna santri terikat tepat pada satu profil santri dengan username sama dengan NIS santri. |
| **PENGGUNA - WALI** | One-to-One (Opsional) | `1 : 0..1` | Akun pengguna ber-role `WALI` terhubung ke satu entitas profil wali santri. |
| **PENGGUNA - REFRESH_TOKEN** | One-to-Many | `1 : 0..N` | Satu pengguna dapat memiliki beberapa sesi login aktif pada beberapa perangkat gawai. |
| **USTADZ - HALAQAH** | One-to-Many | `1 : 0..N` | Satu ustadz dapat membimbing beberapa kelompok halaqah (misal: Halaqah Subuh dan Halaqah Ashar). Satu halaqah dipimpin oleh paling banyak 1 ustadz pembimbing. |
| **HALAQAH - SANTRI** | One-to-Many | `1 : 0..N` | Satu halaqah menampung banyak santri. Seorang santri hanya ditempatkan pada satu halaqah aktif (`halaqah_id` bersifat nullable jika belum ditempatkan). |
| **WALI - SANTRI** | Many-to-Many | `M : N` | Diselesaikan melalui tabel asosiasi `WALI_SANTRI`. Satu wali dapat memiliki banyak anak santri, dan santri dapat ditautkan ke lebih dari satu wali. |
| **SANTRI - KODE_UNDANGAN** | One-to-Many | `1 : 0..N` | Seorang santri dapat dibuatkan beberapa kode undangan (misal jika kode sebelumnya kedaluwarsa atau dicabut oleh Admin). |
| **SANTRI - SETORAN** | One-to-Many | `1 : 0..N` | Satu santri memiliki catatan riwayat banyak setoran hafalan sepanjang masa belajarnya. |
| **USTADZ - SETORAN** | One-to-Many | `1 : 0..N` | Satu ustadz menyimak dan menilai banyak sesi setoran dari berbagai santri. |
| **SURAH - SETORAN** | One-to-Many | `1 : 0..N` | Entitas `SURAH` dirujuk sebanyak dua kali oleh `SETORAN`: sebagai `surah_awal` dan `surah_akhir`. |
| **SANTRI - KEHADIRAN** | One-to-Many | `1 : 0..N` | Setiap santri memiliki rekaman presensi harian per sesi halaqah. Unik pada pasangan `(santri_id, tanggal)`. |
| **HALAQAH - KEHADIRAN** | One-to-Many | `1 : 0..N` | Presensi diagregasikan berdasarkan kelompok halaqah pada tanggal sesi pertemuan. |

---

## 5. Aturan Bisnis Integritas Referensial (Referential Actions)

1. **Cascade Delete (`ON DELETE CASCADE`)**:
   * Jika data `santri` dihapus, seluruh riwayat `setoran`, `kehadiran`, relasi `wali_santri`, dan `kode_undangan` santri bersangkutan otomatis ikut terhapus.
   * Jika data `wali` dihapus, relasi pada `wali_santri` otomatis terhapus.
   * Jika data `pengguna` dihapus, sesi `refresh_token` miliknya otomatis terhapus.
2. **Set Null (`ON DELETE SET NULL`)**:
   * Jika akun `pengguna` dihapus, data profil di `santri`, `ustadz`, atau `wali` tetap tersimpan untuk keperluan arsip historis dengan kolom `pengguna_id = NULL`.
   * Jika entitas `halaqah` dihapus, santri yang tergabung tidak dihapus, melainkan status penempatan halaqahnya diubah menjadi `halaqah_id = NULL`.
   * Jika ustadz pembimbing keluar/dihapus, kolom `ustadz_id` pada tabel `halaqah` di-set menjadi `NULL` sampai ustadz pengganti ditugaskan.
3. **Soft Delete pada Transaksi Setoran**:
   * Penghapusan data setoran oleh Ustadz atau Admin tidak menghapus baris fisik dari database, melainkan mengisi kolom timestamp `dihapus_pada = NOW()`. Seluruh query analitik capaian hafalan (total ayat, estimasi juz, nilai rata-rata) otomatis memfilter `WHERE dihapus_pada IS NULL` untuk menjamin integritas rekapitulasi nilai santri.
