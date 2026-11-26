# Dokumentasi Activity Diagram - Sistem TahfidzKu

**Project:** TahfidzKu - Aplikasi Manajemen & Pencatatan Setoran Hafalan Al-Qur'an Santri  
**Arsitektur:** Android Jetpack Compose (MVVM) + REST API (Node.js Express) + MySQL Database  
**Penyusun:** Senior System Analyst & Database Designer  
**Status:** Berdasarkan Implementasi Kode Sumber Aktual (Source Code & Database)

---

## 1. Pendahuluan

Activity Diagram memodelkan alur kerja (*workflow*) dinamis dari proses bisnis utama sistem TahfidzKu. Diagram-diagram ini memperlihatkan urutan aktivitas, titik percabangan keputusan (*decision point*), alur paralel, serta alur alternatif (galat/eksepsi) dengan pembagian tanggung jawab menggunakan *swimlane* antar aktor, aplikasi mobile (*client*), API server (*backend*), dan basis data (*MySQL*).

---

## 2. Activity Diagram 1: Login dan Autentikasi Pengguna

Diagram ini memodelkan proses masuk pengguna ke sistem dengan perlindungan pembekuan akun (5x salah kata sandi), token ganda (Access & Refresh Token), serta pengalihan wajib ganti sandi pada login perdana.

```mermaid
flowchart TD
    subgraph Pengguna ["Pengguna (User)"]
        A1([Mulai]) --> A2[Buka Aplikasi TahfidzKu]
        A2 --> A3[Input Username / NIS dan Kata Sandi]
        A3 --> A4[Klik Tombol 'Masuk']
        A18[Input Kata Sandi Baru & Konfirmasi] --> A19[Klik 'Simpan Sandi Baru']
        A21[Masuk ke Halaman Beranda / Dashboard Role] --> A22([Selesai])
        A11_UI[Lihat Pesan Peringatan Akun Terkunci / Galat] --> A3
    end

    subgraph Client ["Aplikasi Mobile (Android)"]
        A4 --> B1[Validasi Input Form Tidak Boleh Kosong]
        B1 --> B2{Form Valid?}
        B2 -- Tidak --> B3[Tampilkan Error Inline di Kolom]
        B3 --> A3
        B2 -- Ya --> B4[Kirim Request POST /api/auth/login]
        B12[Terima Respon Sukses & Token] --> B13[Simpan Access & Refresh Token ke DataStore]
        B13 --> B14{Flag wajib_ganti_sandi == true?}
        B14 -- Ya --> B15[Arahkan ke Layar GantiPasswordScreen]
        B15 --> A18
        B14 -- Tidak --> B16[Identifikasi Role Pengguna]
        B16 --> B17[Arahkan ke Dashboard: Admin / Ustadz / Santri / Wali]
        B17 --> A21
        A19 --> B18[Kirim Request PUT /api/auth/password]
        B18 --> B19[Update Flag wajib_ganti_sandi = false]
        B19 --> B16
        B9[Terima HTTP Error 401 / 403] --> B10[Tampilkan Notifikasi Error / Snackbar]
        B10 --> A11_UI
    end

    subgraph Server ["API Server (Node.js Express)"]
        B4 --> C1[Terima Permintaan Login]
        C1 --> C2[Query Data Pengguna berdasarkan Username]
        C3{Pengguna Ditemukan & Status == 'AKTIF'?}
        C2 --> C3
        C3 -- Tidak --> C4[Return HTTP 401: Username / Sandi Salah atau Akun Nonaktif]
        C4 --> B9
        C3 -- Ya --> C5{Akun Terkunci? 'terkunci_hingga' > Waktu Sekarang}
        C5 -- Ya --> C6[Hitung Sisa Menit Terkunci]
        C6 --> C7[Return HTTP 403: Akun Terkunci 15 Menit]
        C7 --> B9
        C5 -- Tidak --> C8[Verifikasi Password Hash via bcrypt.compare]
        C8 --> C9{Kata Sandi Cocok?}
        C9 -- Tidak --> C10[Increment 'percobaan_gagal' + 1]
        C10 --> C11{percobaan_gagal >= 5?}
        C11 -- Ya --> C12[Set 'terkunci_hingga' = Waktu Sekarang + 15 Menit]
        C12 --> C13[Update Data Pengguna di DB]
        C11 -- Tidak --> C13
        C13 --> C14[Return HTTP 401: Sandi Salah & Info Sisa Percobaan]
        C14 --> B9
        C9 -- Ya --> C15[Reset 'percobaan_gagal' = 0 & 'terkunci_hingga' = NULL]
        C15 --> C16[Generate JWT Access Token 15m & Refresh Token 7d]
        C16 --> C17[Hash Refresh Token & Simpan ke DB]
        C17 --> C18[Kirim Respon HTTP 200 OK & Payload Data Pengguna]
        C18 --> B12
        B18 --> C19[Validasi Sandi Lama & Hash Sandi Baru]
        C19 --> C20[Update password_hash & wajib_ganti_sandi = false di DB]
        C20 --> C21[Return HTTP 200 OK: Sandi Berhasil Diperbarui]
        C21 --> B19
    end

    subgraph DB ["Basis Data (MySQL)"]
        C2 -.-> D1[(Tabel pengguna)]
        C13 -.-> D1
        C15 -.-> D1
        C17 -.-> D2[(Tabel refresh_token)]
        C20 -.-> D1
    end
```

---

## 3. Activity Diagram 2: Pengelolaan Data Santri oleh Ustadz & Admin

Diagram ini mengilustrasikan pembagian wewenang yang diterapkan dalam sistem:
* **Admin:** Memiliki otoritas CRUD master data santri, input identitas lengkap, pembuatan akun otomatis (NIS & password sementara), penempatan halaqah, dan impor massal CSV.
* **Ustadz:** Mengelola santri secara operasional di kelompok halaqah binaannya (mencari, memantau riwayat, menetapkan target hafalan, dan mengevaluasi).

```mermaid
flowchart TD
    subgraph Aktor ["Aktor (Admin / Ustadz)"]
        S1([Mulai]) --> S2{Peran Aktor?}
        
        %% Cabang Admin
        S2 -- Admin --> S3[Buka Menu 'Kelola Santri']
        S3 --> S4{Pilih Aksi Admin?}
        S4 -- Tambah Manual --> S5[Buka Form Tambah Santri]
        S5 --> S6[Input NIS, Nama Lengkap, Angkatan, Wali, Kontak]
        S6 --> S7[Pilih Tanggal Lahir via DatePicker Dialog]
        S7 --> S8[Pilih Penempatan Halaqah]
        S8 --> S9[Klik Tombol 'Simpan Santri']
        S4 -- Impor CSV --> S10[Pilih Berkas .CSV Santri]
        S10 --> S11[Klik 'Unggah & Impor CSV']
        S4 -- Ubah / Hapus --> S12[Pilih Santri -> Ubah Form / Konfirmasi Hapus]

        %% Cabang Ustadz
        S2 -- Ustadz --> U1[Buka Menu 'Beranda Ustadz' / 'Progress Halaqah']
        U1 --> U2[Lihat Daftar Santri Binaan Halaqah]
        U2 --> U3[Input Kata Kunci Pencarian Nama / NIS]
        U3 --> U4[Pilih Santri Binaan]
        U4 --> U5{Pilih Tindakan Operasional?}
        U5 -- Catat Setoran --> U6[Arahkan ke Layar Input Setoran Santri]
        U5 -- Peta Hafalan --> U7[Arahkan ke Visualisasi Peta 30 Juz Santri]
        U5 -- Target Hafalan --> U8[Buka Layar Penetapan Target Santri]

        S16[Lihat Notifikasi Sukses / Data Terupdate] --> S17([Selesai])
        U6 --> S17
        U7 --> S17
        U8 --> S17
    end

    subgraph Client ["Aplikasi Mobile (Android)"]
        S9 --> C1[Validasi Semua Field Wajib Terisi]
        C1 --> C2{Semua Kolom Valid?}
        C2 -- Tidak --> C3[Tampilkan Pesan Galat Merah di Bawah Kolom Terkait]
        C3 --> S6
        C2 -- Ya --> C4[Kirim Request POST /api/santri]
        S11 --> C5[Parsing Berkas CSV & Kirim POST /api/santri/import-csv]
        S12 --> C6[Kirim Request PUT atau DELETE /api/santri/:id]
        C7[Terima Respon Sukses dari Server] --> S16
        U3 --> C8[Filter Real-Time Santri berdasarkan Nama/NIS]
        C8 --> U4
    end

    subgraph Server ["API Server (Node.js Express)"]
        C4 --> V1[Verifikasi Token & Role Admin]
        V1 --> V2[Cek Keunikan NIS di Database]
        V2 --> V3{NIS Sudah Ada?}
        V3 -- Ya --> V4[Return HTTP 400: NIS Sudah Terdaftar]
        V4 --> C3
        V3 -- Tidak --> V5[Mulai Database Transaction]
        V5 --> V6[Generate Akun Pengguna Baru: username=NIS, pass=santriXXXX]
        V6 --> V7[Insert ke Tabel pengguna dengan flag wajib_ganti_sandi=true]
        V7 --> V8[Insert Data Santri ke Tabel santri terhubung pengguna_id]
        V8 --> V9[Commit Transaction]
        V9 --> V10[Catat ke Tabel log_aktivitas: Aksi 'TAMBAH SANTRI']
        V10 --> V11[Return HTTP 201 Created & Data Santri]
        V11 --> C7

        C5 --> M1[Iterasi Baris CSV -> Buat Pasangan Akun & Santri dalam Transaksi]
        M1 --> C7

        C6 --> E1[Eksekusi Update Profil atau Soft/Hard Delete]
        E1 --> C7
    end

    subgraph DB ["Basis Data (MySQL)"]
        V2 -.-> D_Santri[(Tabel santri)]
        V7 -.-> D_User[(Tabel pengguna)]
        V8 -.-> D_Santri
        V10 -.-> D_Log[(Tabel log_aktivitas)]
    end
```

---

## 4. Activity Diagram 3: Pencatatan Setoran Hafalan Baru (Ziyadah)

Proses inti ustadz dalam mencatat penambahan ayat baru yang disetorkan santri, dilengkapi validasi batas ayat Al-Qur'an (1-114), penilaian 3 aspek (Kelancaran, Tajwid, Makhraj), perhitungan nilai rata-rata otomatis, predikat mutu, dan pencegahan duplikasi hitungan ayat (BR-01 & BR-02).

```mermaid
flowchart TD
    subgraph Ustadz ["Ustadz Pembimbing"]
        Z1([Mulai]) --> Z2[Pilih Santri yang Menyetor]
        Z2 --> Z3[Buka Form Setoran Hafalan]
        Z3 --> Z4[Pilih Jenis Setoran: 'ZIYADAH']
        Z4 --> Z5[Pilih Surah Awal & Masukkan Ayat Awal]
        Z5 --> Z6[Pilih Surah Akhir & Masukkan Ayat Akhir]
        Z6 --> Z7[Simak Hafalan Santri Secara Langsung]
        Z7 --> Z8[Input Nilai Kelancaran 0-100]
        Z8 --> Z9[Input Nilai Tajwid 0-100]
        Z9 --> Z10[Input Nilai Makhraj 0-100]
        Z10 --> Z11[Input Jumlah Kesalahan & Catatan Pembimbing]
        Z11 --> Z12[Klik Tombol 'Simpan Setoran']
        Z19[Terima Konfirmasi Sukses & Ringkasan Nilai / Predikat] --> Z20([Selesai])
        Z_Err[Perbaiki Rentang Surah / Ayat yang Salah] --> Z5
    end

    subgraph Client ["Aplikasi Mobile (Android)"]
        Z12 --> K1[Validasi Kelengkapan Nilai & Rentang Ayat Lokal]
        K1 --> K2{Input Lengkap & Angka Valid?}
        K2 -- Tidak --> K3[Tampilkan Notifikasi Error Form]
        K3 --> Z11
        K2 -- Ya --> K4[Kirim POST /api/setoran dengan Authorization Header]
        K5[Terima Respon 201 Created] --> K6[Tampilkan Snackbar Sukses & Reset Form]
        K6 --> Z19
        K7[Terima Galat HTTP 400] --> K8[Tampilkan Pesan Error Validasi Surah/Ayat]
        K8 --> Z_Err
    end

    subgraph Server ["API Server (Node.js Express)"]
        K4 --> S1[Verifikasi Token & Hak Akses Ustadz/Admin]
        S1 --> S2[Ambil Referensi Surah dari Tabel surah]
        S2 --> S3{Surah Valid 1-114 & Ayat Tidak Melebihi Maksimal Surah?}
        S3 -- Tidak --> S4[Return HTTP 400: Nomor Surah atau Ayat Melebihi Batas Surah]
        S4 --> K7
        S3 -- Ya --> S5{Ayat Awal <= Ayat Akhir pada Surah yang Sama?}
        S5 -- Tidak --> S6[Return HTTP 400: Rentang Ayat Terbalik]
        S6 --> K7
        S5 -- Ya --> S7[Hitung Jumlah Ayat yang Disetor]
        S7 --> S8[Kalkulasi Nilai Rata-Rata: (Kelancaran + Tajwid + Makhraj) / 3]
        S8 --> S9[Tentukan Predikat Otomatis: Mumtaz / Jayyid Jiddan / Jayyid / Maqbul / Perlu Diulang]
        S9 --> S10[Tentukan Status: Nilai >= 60 ? 'LULUS' : 'ULANG']
        S10 --> S11[Insert Data ke Tabel setoran]
        S11 --> S12[Catat Audit Trail ke Tabel log_aktivitas]
        S12 --> S13[Return HTTP 201 Created & Objek Setoran Lengkap]
        S13 --> K5
    end

    subgraph DB ["Basis Data (MySQL)"]
        S2 -.-> D_Surah[(Tabel surah)]
        S11 -.-> D_Setoran[(Tabel setoran)]
        S12 -.-> D_Log[(Tabel log_aktivitas)]
    end
```

---

## 5. Activity Diagram 4: Pencatatan Muroja'ah (Sabqi & Manzil)

Muroja'ah adalah pilar penting dalam tahfidz untuk menjaga hafalan yang telah disetor agar tidak hilang (*mutqin*). Sistem membedakan dua jenis muroja'ah:
1. **SABQI:** Muroja'ah hafalan baru/dekat (disetor beberapa hari terakhir).
2. **MANZIL:** Muroja'ah hafalan lama yang sudah dihafal lebih dari 1 juz atau telah khatam.

```mermaid
flowchart TD
    subgraph Ustadz ["Ustadz Pembimbing"]
        M1([Mulai]) --> M2[Pilih Santri di Halaqah]
        M2 --> M3[Buka Form Setoran Hafalan]
        M3 --> M4[Pilih Jenis: 'SABQI' atau 'MANZIL']
        M4 --> M5[Pilih Rentang Surah & Ayat Muroja'ah]
        M5 --> M6[Simak Bacaan Santri Secara Khusyuk]
        M6 --> M7[Input Skor Kelancaran, Tajwid, & Makhraj]
        M7 --> M8[Input Catatan Perbaikan / Evaluasi Tajwid]
        M8 --> M9[Klik 'Simpan Muroja'ah']
        M16[Lihat Hasil Predikat & Status Muroja'ah Santri] --> M17([Selesai])
    end

    subgraph Client ["Aplikasi Mobile (Android)"]
        M9 --> CL1[Validasi Form & Nilai]
        CL1 --> CL2[Kirim Request POST /api/setoran]
        CL3[Terima Respon Sukses] --> CL4[Perbarui Riwayat Setoran & Peta 30 Juz]
        CL4 --> M16
    end

    subgraph Server ["API Server (Node.js Express)"]
        CL2 --> SV1[Validasi Token & Role Ustadz/Admin]
        SV1 --> SV2[Validasi Batas Surah & Rentang Ayat terhadap Tabel surah]
        SV2 --> SV3[Hitung Nilai Rata-Rata & Predikat Otomatis]
        SV3 --> SV4{Nilai Rata-Rata >= 60?}
        SV4 -- Ya --> SV5[Set Status = 'LULUS' - Tingkat Mutqin Terpelihara]
        SV4 -- Tidak --> SV6[Set Status = 'ULANG' - Santri Wajib Mengulang Muroja'ah]
        SV5 --> SV7[Insert ke Tabel setoran dengan jenis 'SABQI'/'MANZIL']
        SV6 --> SV7
        SV7 --> SV8[Catat Log Aktivitas Pengguna]
        SV8 --> SV9[Return HTTP 201 Created & Data Setoran]
        SV9 --> CL3
    end

    subgraph DB ["Basis Data (MySQL)"]
        SV2 -.-> D_Surah[(Tabel surah)]
        SV7 -.-> D_Setoran[(Tabel setoran)]
        SV8 -.-> D_Log[(Tabel log_aktivitas)]
    end
```

---

## 6. Activity Diagram 5: Pemantauan Perkembangan Hafalan oleh Wali Santri

Diagram ini memodelkan interaksi orang tua/wali santri dalam memantau capaian hafalan anak secara transparan dan *real-time*.

```mermaid
flowchart TD
    subgraph Wali ["Wali Santri (Orang Tua)"]
        W1([Mulai]) --> W2[Buka Aplikasi TahfidzKu]
        W2 --> W3{Sudah Memiliki Akun Wali?}
        W3 -- Belum --> W4[Klik 'Daftar sebagai Wali Santri']
        W4 --> W5[Input Kode Undangan dari Pesantren misal: WALI-RZK2026]
        W5 --> W6[Isi Nama Lengkap, Nomor Kontak, Username & Sandi Baru]
        W6 --> W7[Klik 'Daftar Sekarang']
        W3 -- Sudah --> W8[Login dengan Username & Password Wali]
        W7 --> W8
        W8 --> W9[Buka Halaman Beranda Wali Santri]
        W9 --> W10{Memiliki Lebih dari 1 Anak Terdaftar?}
        W10 -- Ya --> W11[Pilih Kartu Profil Anak yang Ingin Dipantau]
        W10 -- Tidak --> W12[Profil Anak Tunggal Otomatis Terpilih]
        W11 --> W13[Lihat Ringkasan Metrik: Total Juz, Total Ayat, Nilai Rata-rata, Presensi]
        W12 --> W13
        W13 --> W14{Pilih Aksi Monitoring?}
        
        %% Cabang Monitoring
        W14 -- Peta 30 Juz --> W15[Klik 'Buka Peta 30 Juz']
        W15 --> W16[Amati Visualisasi Grid 30 Juz: Hijau/Khatam, Kuning/Proses, Abu/Belum]
        
        W14 -- Riwayat Setoran --> W17[Buka Tab 'Riwayat Setoran']
        W17 --> W18[Lihat Daftar Setoran Ziyadah & Muroja'ah beserta Catatan Ustadz]
        
        W14 -- Hubungkan Anak Lain --> W19[Buka Menu 'Tambah Anak']
        W19 --> W20[Masukkan Kode Undangan Anak Baru]
        W20 --> W21[Klik 'Hubungkan Anak']

        W16 --> W22([Selesai])
        W18 --> W22
        W21 --> W9
    end

    subgraph Client ["Aplikasi Mobile (Android)"]
        W7 --> CW1[Kirim POST /api/auth/register-wali]
        W8 --> CW2[Kirim POST /api/auth/login]
        CW2 --> CW3[Simpan Token & Muat Daftar Anak Terhubung]
        W15 --> CW4[Kirim GET /api/progress/santri/:id]
        W17 --> CW5[Kirim GET /api/setoran?santri_id=:id]
        W21 --> CW6[Kirim POST /api/kode-undangan/tambah-anak]
        CW7[Render Visualisasi Peta 30 Juz & Grafik Bulanan] --> W16
        CW8[Render Daftar Kartu Riwayat Setoran & Predikat] --> W18
        CW9[Tampilkan Notifikasi Anak Berhasil Dihubungkan] --> W21
    end

    subgraph Server ["API Server (Node.js Express)"]
        CW1 --> SV_Reg[Validasi Kode Undangan di Tabel kode_undangan]
        SV_Reg --> SV_Reg2{Kode Valid, Aktif, & Belum Kedaluwarsa?}
        SV_Reg2 -- Tidak --> SV_RegErr[Return HTTP 400: Kode Tidak Valid / Kedaluwarsa]
        SV_RegErr --> W5
        SV_Reg2 -- Ya --> SV_Reg3[Insert pengguna Role 'WALI' & Insert wali]
        SV_Reg3 --> SV_Reg4[Hubungkan di wali_santri & Update status kode = 'TERPAKAI']
        SV_Reg4 --> SV_RegOK[Return HTTP 201 Created]
        SV_RegOK --> W8

        CW4 --> SV_Peta[Query Setoran Lulus Jenis 'ZIYADAH' Santri Terkait]
        SV_Peta --> SV_Peta2[Hitung Himpunan Ayat Unik & Estimasi Juz per Surah]
        SV_Peta2 --> SV_Peta3[Return Data Ringkasan, Peta 30 Juz, & Grafik Bulanan]
        SV_Peta3 --> CW7

        CW5 --> SV_Setoran[Query Tabel setoran difilter santri_id anak wali]
        SV_Setoran --> SV_Setoran2[Return Riwayat Setoran Terurut Tanggal Terbaru]
        SV_Setoran2 --> CW8

        CW6 --> SV_Tmb[Validasi Kode Undangan Baru & Hubungkan di tabel wali_santri]
        SV_Tmb --> CW9
    end

    subgraph DB ["Basis Data (MySQL)"]
        SV_Reg -.-> D_Kode[(Tabel kode_undangan)]
        SV_Reg3 -.-> D_User[(Tabel pengguna)]
        SV_Reg3 -.-> D_Wali[(Tabel wali)]
        SV_Reg4 -.-> D_WaliSantri[(Tabel wali_santri)]
        SV_Peta -.-> D_Setoran[(Tabel setoran)]
        SV_Setoran -.-> D_Setoran
    end
```
