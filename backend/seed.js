const bcrypt = require('bcrypt');
const mysql = require('mysql2/promise');
require('dotenv').config();

const {
  sequelize,
  User,
  Santri,
  Ustadz,
  Halaqah,
  Wali,
  WaliSantri,
  KodeUndangan,
  Surah,
  Setoran,
  Target,
  Kehadiran
} = require('./models');
const surahList = require('./data/surahData');

async function ensureDatabaseExists() {
  const dbName = process.env.DB_NAME || 'tahfidzku_db';
  const host = process.env.DB_HOST || '127.0.0.1';
  const port = process.env.DB_PORT || 3306;
  const user = process.env.DB_USER || 'root';
  const password = process.env.DB_PASS || '';

  try {
    const connection = await mysql.createConnection({ host, port, user, password });
    await connection.query(`CREATE DATABASE IF NOT EXISTS \`${dbName}\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`);
    await connection.end();
    console.log(`✅ Basis data '${dbName}' siap digunakan.`);
  } catch (err) {
    console.warn(`⚠️ Peringatan saat membuat database '${dbName}':`, err.message);
  }
}

async function seedDatabase() {
  try {
    await ensureDatabaseExists();

    console.log('🔄 Menghubungkan ke basis data MySQL...');
    await sequelize.authenticate();
    console.log('✅ Koneksi MySQL berhasil.');

    // Sinkronkan model dengan tabel
    await sequelize.sync({ alter: true });
    console.log('✅ Tabel basis data berhasil disinkronisasi.');

    // 1. Seed 114 Surah Al-Qur'an (FR-17)
    const surahCount = await Surah.count();
    if (surahCount === 0) {
      console.log('📖 Mengisi data 114 Surah Al-Qur\'an...');
      await Surah.bulkCreate(surahList);
      console.log('✅ 114 Surah berhasil di-seed.');
    } else {
      console.log(`ℹ️ Data Surah sudah ada (${surahCount} surah).`);
    }

    // 2. Seed Akun Default Admin (FR-06)
    const adminExist = await User.findOne({ where: { username: 'admin' } });
    let adminUser;
    if (!adminExist) {
      console.log('👤 Membuat akun default Admin...');
      const adminPassHash = await bcrypt.hash('admin1234', 10);
      adminUser = await User.create({
        username: 'admin',
        password_hash: adminPassHash,
        role: 'ADMIN',
        nama_tampil: 'Ustadz Pengelola (Admin)',
        status: 'AKTIF',
        wajib_ganti_sandi: false
      });
      console.log('✅ Akun Admin berhasil dibuat (username: admin, pass: admin1234).');
    } else {
      adminUser = adminExist;
    }

    // 3. Seed Ustadz & Akun (FR-07)
    let u1 = await Ustadz.findOne({ where: { nama_lengkap: 'Ustadz Ahmad Fauzi, S.Pd.I' } });
    if (!u1) {
      const ustadzPass = await bcrypt.hash('ustadz1234', 10);
      const userU1 = await User.create({
        username: 'ustadz_ahmad',
        password_hash: ustadzPass,
        role: 'USTADZ',
        nama_tampil: 'Ustadz Ahmad Fauzi',
        status: 'AKTIF',
        wajib_ganti_sandi: false
      });
      u1 = await Ustadz.create({
        pengguna_id: userU1.id,
        nama_lengkap: 'Ustadz Ahmad Fauzi, S.Pd.I',
        kontak: '081234567891'
      });
      console.log('✅ Ustadz Ahmad berhasil dibuat (username: ustadz_ahmad, pass: ustadz1234).');
    }

    let u2 = await Ustadz.findOne({ where: { nama_lengkap: 'Ustadz Hidayatullah, Lc' } });
    if (!u2) {
      const ustadzPass2 = await bcrypt.hash('ustadz1234', 10);
      const userU2 = await User.create({
        username: 'ustadz_hidayat',
        password_hash: ustadzPass2,
        role: 'USTADZ',
        nama_tampil: 'Ustadz Hidayatullah, Lc',
        status: 'AKTIF',
        wajib_ganti_sandi: false
      });
      u2 = await Ustadz.create({
        pengguna_id: userU2.id,
        nama_lengkap: 'Ustadz Hidayatullah, Lc',
        kontak: '081234567892'
      });
      console.log('✅ Ustadz Hidayatullah berhasil dibuat.');
    }

    // 4. Seed Halaqah (FR-20)
    let h1 = await Halaqah.findOne({ where: { nama: 'Halaqah Al-Fatihah (Takhassus)' } });
    if (!h1) {
      h1 = await Halaqah.create({
        nama: 'Halaqah Al-Fatihah (Takhassus)',
        ustadz_id: u1.id,
        tahun_ajaran: '2026/2027',
        jadwal: 'Ba\'da Subuh & Ba\'da Ashar',
        target_juz: '28,29,30',
        target_deadline: '2026-12-31'
      });
      console.log('✅ Halaqah Al-Fatihah dibuat.');
    } else {
      await h1.update({
        target_juz: h1.target_juz || '28,29,30',
        target_deadline: h1.target_deadline || '2026-12-31'
      });
    }

    let h2 = await Halaqah.findOne({ where: { nama: 'Halaqah Al-Ikhlas (Reguler)' } });
    if (!h2) {
      h2 = await Halaqah.create({
        nama: 'Halaqah Al-Ikhlas (Reguler)',
        ustadz_id: u2.id,
        tahun_ajaran: '2026/2027',
        jadwal: 'Ba\'da Maghrib & Ba\'da Isya',
        target_juz: '30',
        target_deadline: '2026-12-31'
      });
      console.log('✅ Halaqah Al-Ikhlas dibuat.');
    } else {
      await h2.update({
        target_juz: h2.target_juz || '30',
        target_deadline: h2.target_deadline || '2026-12-31'
      });
    }

    // 5. Seed Santri & Akun (FR-07)
    let s1 = await Santri.findOne({ where: { nis: '2026001' } });
    if (!s1) {
      const sPass = await bcrypt.hash('santri1234', 10);
      const userS1 = await User.create({
        username: '2026001',
        password_hash: sPass,
        role: 'SANTRI',
        nama_tampil: 'Muhammad Rizky',
        status: 'AKTIF',
        wajib_ganti_sandi: false
      });
      s1 = await Santri.create({
        pengguna_id: userS1.id,
        nis: '2026001',
        nama_lengkap: 'Muhammad Rizky',
        tanggal_lahir: '2010-04-12',
        angkatan: '2026',
        halaqah_id: h1.id,
        nama_wali: 'Budi Santoso',
        kontak_wali: '081398765432'
      });
      console.log('✅ Santri Muhammad Rizky dibuat (username: 2026001, pass: santri1234).');
    }

    let s2 = await Santri.findOne({ where: { nis: '2026002' } });
    if (!s2) {
      const sPass2 = await bcrypt.hash('santri1234', 10);
      const userS2 = await User.create({
        username: '2026002',
        password_hash: sPass2,
        role: 'SANTRI',
        nama_tampil: 'Aisyah Nur Rahma',
        status: 'AKTIF',
        wajib_ganti_sandi: false
      });
      s2 = await Santri.create({
        pengguna_id: userS2.id,
        nis: '2026002',
        nama_lengkap: 'Aisyah Nur Rahma',
        tanggal_lahir: '2011-08-20',
        angkatan: '2026',
        halaqah_id: h1.id,
        nama_wali: 'Rahmat Hidayat',
        kontak_wali: '081398765433'
      });
      console.log('✅ Santri Aisyah Nur Rahma dibuat.');
    }

    let s3 = await Santri.findOne({ where: { nis: '2026003' } });
    if (!s3) {
      const sPass3 = await bcrypt.hash('santri1234', 10);
      const userS3 = await User.create({
        username: '2026003',
        password_hash: sPass3,
        role: 'SANTRI',
        nama_tampil: 'Fajar Pratama',
        status: 'AKTIF',
        wajib_ganti_sandi: false
      });
      s3 = await Santri.create({
        pengguna_id: userS3.id,
        nis: '2026003',
        nama_lengkap: 'Fajar Pratama',
        tanggal_lahir: '2010-11-05',
        angkatan: '2026',
        halaqah_id: h2.id,
        nama_wali: 'Bambang Supriyadi',
        kontak_wali: '081398765434'
      });
      console.log('✅ Santri Fajar Pratama dibuat.');
    }

    // 6. Seed Wali & Hubungkan ke Santri (FR-10, FR-11)
    let w1 = await Wali.findOne({ where: { nama_lengkap: 'Budi Santoso' } });
    if (!w1) {
      const wPass = await bcrypt.hash('wali1234', 10);
      const userW1 = await User.create({
        username: 'wali_budi',
        password_hash: wPass,
        role: 'WALI',
        nama_tampil: 'Budi Santoso (Wali)',
        status: 'AKTIF',
        wajib_ganti_sandi: false
      });
      w1 = await Wali.create({
        pengguna_id: userW1.id,
        nama_lengkap: 'Budi Santoso',
        kontak: '081398765432'
      });
      await WaliSantri.findOrCreate({
        where: { wali_id: w1.id, santri_id: s1.id },
        defaults: { hubungan: 'Ayah Kandung' }
      });
      console.log('✅ Wali Budi Santoso dibuat (username: wali_budi, pass: wali1234).');
    }

    // 7. Seed Kode Undangan Aktif (FR-09)
    await KodeUndangan.findOrCreate({
      where: { kode: 'WALI-RZK2026' },
      defaults: {
        santri_id: s2.id,
        dibuat_oleh: adminUser.id,
        berlaku_hingga: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000),
        status: 'AKTIF'
      }
    });

    // 8. Seed Setoran Hafalan Awal (FR-22, FR-24)
    const setoranCount = await Setoran.count();
    if (setoranCount === 0) {
      console.log('📝 Menambahkan contoh setoran hafalan awal...');
      await Setoran.bulkCreate([
        {
          santri_id: s1.id,
          ustadz_id: u1.id,
          tanggal: '2026-11-18',
          jenis: 'ZIYADAH',
          surah_awal: 78, // An-Naba'
          ayat_awal: 1,
          surah_akhir: 78,
          ayat_akhir: 20,
          jumlah_ayat: 20,
          nilai_kelancaran: 92,
          nilai_tajwid: 90,
          nilai_makhraj: 94,
          nilai_rata_rata: 92.0,
          predikat: 'Mumtaz',
          jumlah_kesalahan: 0,
          status: 'LULUS',
          catatan: 'Bacaan tartil, makhraj huruf sangat baik'
        },
        {
          santri_id: s1.id,
          ustadz_id: u1.id,
          tanggal: '2026-11-20',
          jenis: 'ZIYADAH',
          surah_awal: 78,
          ayat_awal: 21,
          surah_akhir: 78,
          ayat_akhir: 40,
          jumlah_ayat: 20,
          nilai_kelancaran: 86,
          nilai_tajwid: 85,
          nilai_makhraj: 88,
          nilai_rata_rata: 86.3,
          predikat: 'Jayyid Jiddan',
          jumlah_kesalahan: 1,
          status: 'LULUS',
          catatan: 'Perhatikan ghunnah pada ayat 30'
        },
        {
          santri_id: s1.id,
          ustadz_id: u1.id,
          tanggal: '2026-11-22',
          jenis: 'SABQI',
          surah_awal: 78,
          ayat_awal: 1,
          surah_akhir: 78,
          ayat_akhir: 40,
          jumlah_ayat: 40,
          nilai_kelancaran: 95,
          nilai_tajwid: 90,
          nilai_makhraj: 92,
          nilai_rata_rata: 92.3,
          predikat: 'Mumtaz',
          jumlah_kesalahan: 0,
          status: 'LULUS',
          catatan: 'Murajaah sabqi lancar dan memuaskan'
        },
        {
          santri_id: s2.id,
          ustadz_id: u1.id,
          tanggal: '2026-11-21',
          jenis: 'ZIYADAH',
          surah_awal: 1, // Al-Fatihah
          ayat_awal: 1,
          surah_akhir: 1,
          ayat_akhir: 7,
          jumlah_ayat: 7,
          nilai_kelancaran: 95,
          nilai_tajwid: 95,
          nilai_makhraj: 95,
          nilai_rata_rata: 95.0,
          predikat: 'Mumtaz',
          jumlah_kesalahan: 0,
          status: 'LULUS',
          catatan: 'Al-Fatihah selesai dengan sempurna'
        }
      ]);
      console.log('✅ Setoran awal berhasil di-seed.');
    }

    // 9. Seed Target Hafalan (FR-34)
    await Target.findOrCreate({
      where: { tipe: 'SANTRI', subjek_id: s1.id },
      defaults: {
        periode_mulai: '2026-11-01',
        periode_akhir: '2026-11-30',
        target_ayat: 100,
        target_halaman: 5,
        target_juz: 0.5
      }
    });

    // 10. Seed Kehadiran (FR-36)
    await Kehadiran.findOrCreate({
      where: { santri_id: s1.id, tanggal: '2026-11-22' },
      defaults: { halaqah_id: h1.id, status: 'HADIR', keterangan: 'Hadir tepat waktu' }
    });
    await Kehadiran.findOrCreate({
      where: { santri_id: s2.id, tanggal: '2026-11-22' },
      defaults: { halaqah_id: h1.id, status: 'HADIR', keterangan: 'Hadir tepat waktu' }
    });

    console.log('🎉 SEEDING SELESAI DENGAN SUKSES!');
    console.log('--------------------------------------------------');
    console.log('Kredensial Login Tersedia:');
    console.log('1. Admin   : username: admin          | pass: admin1234');
    console.log('2. Ustadz  : username: ustadz_ahmad   | pass: ustadz1234');
    console.log('3. Santri  : username: 2026001        | pass: santri1234');
    console.log('4. Wali    : username: wali_budi      | pass: wali1234');
    console.log('5. Kode Reg: WALI-RZK2026 (Untuk pendaftaran wali baru)');
    console.log('--------------------------------------------------');
  } catch (error) {
    console.error('❌ Terjadi kesalahan saat seeding:', error);
  } finally {
    process.exit(0);
  }
}

seedDatabase();
