# Dokumentasi REST API Tahfidzku v1.1

Aplikasi **Tahfidzku** menggunakan arsitektur backend REST API berbasis **Node.js + Express.js** dengan database relasional **MySQL** (diakses melalui Sequelize ORM). Seluruh endpoint menggunakan format pertukaran data JSON dan sistem otentikasi stateless menggunakan **JWT (JSON Web Token)**.

---

## 1. Konvensi Umum API

- **Base URL:** `http://localhost:3000/api` (atau `http://10.0.2.2:3000/api` untuk Android Emulator)
- **Format Respons:**
```json
{
  "sukses": true,
  "pesan": "Deskripsi pesan status",
  "data": { ... }
}
```
- **Format Header Otorisasi:**
```http
Authorization: Bearer <access_token>
```
- **Durasi Token:**
  - `accessToken`: 15 Menit
  - `refreshToken`: 7 Hari

---

## 2. Ringkasan Endpoint

### A. Autentikasi (`/api/auth`)
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| POST | `/api/auth/login` | Publik | Login pengguna (Admin, Ustadz, Santri, Wali) |
| POST | `/api/auth/register-wali` | Publik | Registrasi mandiri akun Wali Santri |
| POST | `/api/auth/refresh-token` | Publik | Memperbarui Access Token menggunakan Refresh Token |
| POST | `/api/auth/logout` | Terotentikasi | Logout dan menghapus Refresh Token di database |
| GET | `/api/auth/me` | Terotentikasi | Mendapatkan data profil pengguna saat ini |
| PUT | `/api/auth/ganti-password`| Terotentikasi | Mengganti kata sandi |

### B. Manajemen Santri (`/api/santri`) - [CRUDS #1]
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/santri` | Admin, Ustadz | Ambil daftar santri (dukungan pencarian & filter halaqah) |
| GET | `/api/santri/:id` | Admin, Ustadz, Santri, Wali | Ambil detail satu santri |
| POST | `/api/santri` | Admin | Tambah data santri baru (otomatis buat akun) |
| PUT | `/api/santri/:id` | Admin | Perbarui data santri |
| DELETE | `/api/santri/:id`| Admin | Hapus data santri |
| POST | `/api/santri/impor-csv` | Admin | Impor massal data santri melalui CSV |

### C. Manajemen Ustadz (`/api/ustadz`) - [CRUDS #2]
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/ustadz` | Admin | Ambil daftar seluruh ustadz pembina |
| GET | `/api/ustadz/:id` | Admin, Ustadz | Ambil profil ustadz |
| POST | `/api/ustadz` | Admin | Tambah data ustadz baru (otomatis buat akun) |
| PUT | `/api/ustadz/:id` | Admin | Perbarui data ustadz |
| DELETE | `/api/ustadz/:id`| Admin | Hapus data ustadz |

### D. Manajemen Halaqah (`/api/halaqah`) - [CRUDS #3]
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/halaqah` | Admin, Ustadz | Ambil daftar seluruh kelompok halaqah |
| GET | `/api/halaqah/:id` | Admin, Ustadz | Ambil detail halaqah dan daftar santri anggotanya |
| POST | `/api/halaqah` | Admin | Buat kelompok halaqah baru |
| PUT | `/api/halaqah/:id` | Admin | Perbarui nama/waktu/ustadz halaqah |
| DELETE | `/api/halaqah/:id`| Admin | Hapus kelompok halaqah |

### E. Setoran Hafalan (`/api/setoran`) - [CRUDS #4]
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/setoran` | Admin, Ustadz, Santri, Wali | Ambil riwayat setoran (filter santri, tanggal, jenis) |
| GET | `/api/setoran/:id` | Admin, Ustadz, Santri, Wali | Ambil detail satu setoran hafalan |
| POST | `/api/setoran` | Ustadz | Catat setoran hafalan baru (Ziyadah/Muraja'ah) |
| PUT | `/api/setoran/:id` | Ustadz | Perbarui/koreksi catatan setoran |
| DELETE | `/api/setoran/:id`| Admin, Ustadz | Hapus riwayat setoran |

### F. Target Hafalan (`/api/target`) - [CRUDS #5]
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/target` | Admin, Ustadz, Santri, Wali | Ambil daftar target (filter santri, status) |
| POST | `/api/target` | Admin, Ustadz | Tetapkan target hafalan baru untuk santri |
| PUT | `/api/target/:id` | Admin, Ustadz | Perbarui target atau perbarui capaian |
| DELETE | `/api/target/:id`| Admin | Hapus target hafalan |

### G. Presensi Kehadiran (`/api/kehadiran`) - [CRUDS #6]
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/kehadiran` | Admin, Ustadz, Santri, Wali | Ambil rekapan kehadiran halaqah |
| POST | `/api/kehadiran` | Ustadz | Input presensi santri (dukungan input batch/tunggal) |
| PUT | `/api/kehadiran/:id`| Ustadz | Koreksi status kehadiran santri |
| DELETE | `/api/kehadiran/:id`| Admin, Ustadz | Hapus data presensi |

### H. Progres & Peta Hafalan (`/api/progress`)
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/progress/santri/:id` | Semua Peran | Rekapitulasi progres hafalan 30 Juz per santri |
| GET | `/api/progress/halaqah/:id`| Admin, Ustadz | Monitoring agregat kemajuan hafalan se-halaqah |

### I. Laporan & Ekspor (`/api/laporan`)
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/laporan/ringkasan` | Admin | Ringkasan statistik pesantren untuk dashboard |
| GET | `/api/laporan/rapor/:santriId`| Semua Peran | Data komprehensif untuk cetak Rapor Tahfidz PDF |
| GET | `/api/laporan/ekspor/csv` | Admin, Ustadz | Ekspor data setoran/hafalan ke format CSV |

### J. Kode Undangan Wali Santri (`/api/kode-undangan`)
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/kode-undangan` | Admin | Pantau status kode undangan santri |
| POST | `/api/kode-undangan/generate/:santriId` | Admin | Buat kode undangan baru untuk santri |
| POST | `/api/kode-undangan/klaim` | Wali | Klaim kode undangan untuk menautkan anak ke akun Wali |

### K. Referensi Surah Al-Qur'an (`/api/surah`)
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/surah` | Publik / Terotentikasi | Daftar lengkap 114 Surah Al-Qur'an beserta jumlah ayat |
| GET | `/api/surah/:nomor` | Publik / Terotentikasi | Detail satu surah berdasarkan nomor urut (1-114) |
