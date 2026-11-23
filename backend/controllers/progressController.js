const { Op } = require('sequelize');
const { Setoran, Santri, Surah, Halaqah } = require('../models');

// Data pemetaan ayat per juz untuk Al-Qur'an (30 Juz)
// Estimasi standar: ~200-240 ayat per juz
const TOTAL_AYAT_ALQURAN = 6236;
const TOTAL_HALAMAN_ALQURAN = 604;

exports.getSantriProgress = async (req, res) => {
  try {
    const { id } = req.params; // santri_id
    const santri = await Santri.findByPk(id, {
      include: [{ model: Halaqah, as: 'halaqah' }]
    });
    if (!santri) {
      return res.status(404).json({ success: false, message: 'Santri tidak ditemukan' });
    }

    // Ambil semua setoran Ziyadah yang Lulus dan tidak dihapus (BR-01)
    const setoranLulus = await Setoran.findAll({
      where: {
        santri_id: id,
        jenis: 'ZIYADAH',
        status: 'LULUS',
        dihapus_pada: null
      },
      include: [
        { model: Surah, as: 'surah_awal_ref' },
        { model: Surah, as: 'surah_akhir_ref' }
      ],
      order: [['tanggal', 'ASC']]
    });

    // Hitung himpunan ayat unik yang sudah dihafal (mencegah hitung ganda BR-01)
    const memorizedAyatMap = new Map(); // key: "surah:ayat"
    const surahSet = new Set();

    setoranLulus.forEach(s => {
      surahSet.add(s.surah_awal);
      if (s.surah_awal === s.surah_akhir) {
        for (let a = s.ayat_awal; a <= s.ayat_akhir; a++) {
          memorizedAyatMap.set(`${s.surah_awal}:${a}`, true);
        }
      } else {
        memorizedAyatMap.set(`${s.surah_awal}:${s.ayat_awal}`, true);
        memorizedAyatMap.set(`${s.surah_akhir}:${s.ayat_akhir}`, true);
      }
    });

    const totalAyatHafal = memorizedAyatMap.size;
    const totalSurahHafal = surahSet.size;
    const estimasiHalaman = Math.round((totalAyatHafal / TOTAL_AYAT_ALQURAN) * TOTAL_HALAMAN_ALQURAN * 10) / 10;
    const estimasiJuz = Math.round((totalAyatHafal / (TOTAL_AYAT_ALQURAN / 30)) * 10) / 10;

    // Hitung rata-rata nilai seluruh setoran
    const semuaSetoran = await Setoran.findAll({
      where: { santri_id: id, dihapus_pada: null }
    });
    const totalNilai = semuaSetoran.reduce((sum, item) => sum + (item.nilai_rata_rata || 0), 0);
    const rataRataNilai = semuaSetoran.length > 0 ? Math.round((totalNilai / semuaSetoran.length) * 10) / 10 : 0;

    // Visualisasi 30 Juz (FR-30, BR-03)
    // Standar 30 Juz Al-Qur'an: perkiraan proporsional juz
    const juzList = [];
    const surahs = await Surah.findAll({ order: [['nomor', 'ASC']] });

    for (let j = 1; j <= 30; j++) {
      // Cari surah yang berada di juz j
      const surahsInJuz = surahs.filter(s => s.juz_awal === j);
      let juzAyatMemorized = 0;
      let totalJuzAyat = 0;

      surahsInJuz.forEach(s => {
        totalJuzAyat += s.jumlah_ayat;
        for (let a = 1; a <= s.jumlah_ayat; a++) {
          if (memorizedAyatMap.has(`${s.nomor}:${a}`)) {
            juzAyatMemorized++;
          }
        }
      });

      let statusJuz = 'BELUM';
      if (juzAyatMemorized > 0 && juzAyatMemorized >= (totalJuzAyat || 200)) {
        statusJuz = 'SUDAH';
      } else if (juzAyatMemorized > 0) {
        statusJuz = 'SEDANG';
      }

      juzList.push({
        juz: j,
        status: statusJuz, // BELUM, SEDANG, SUDAH
        ayat_terhafal: juzAyatMemorized,
        total_ayat: totalJuzAyat || 200
      });
    }

    // Riwayat per bulan (FR-31)
    const monthlyMap = {};
    setoranLulus.forEach(s => {
      const monthKey = s.tanggal.slice(0, 7); // YYYY-MM
      if (!monthlyMap[monthKey]) {
        monthlyMap[monthKey] = { bulan: monthKey, total_ayat: 0, setoran_count: 0 };
      }
      monthlyMap[monthKey].total_ayat += s.jumlah_ayat;
      monthlyMap[monthKey].setoran_count += 1;
    });
    const grafikPerkembangan = Object.values(monthlyMap);

    return res.json({
      success: true,
      data: {
        santri: {
          id: santri.id,
          nama: santri.nama_lengkap,
          nis: santri.nis,
          halaqah: santri.halaqah ? santri.halaqah.nama : '-'
        },
        ringkasan: {
          total_juz: estimasiJuz,
          total_surah: totalSurahHafal,
          total_ayat: totalAyatHafal,
          total_halaman: estimasiHalaman,
          rata_rata_nilai: rataRataNilai,
          total_setoran: semuaSetoran.length
        },
        peta_30_juz: juzList,
        grafik_perkembangan: grafikPerkembangan
      }
    });
  } catch (error) {
    console.error('getSantriProgress error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil progres santri' });
  }
};

// Santri yang belum setor lebih dari N hari (FR-25, FR-33)
exports.getSantriPerluPerhatian = async (req, res) => {
  try {
    const { halaqah_id, batas_hari = 7 } = req.query;
    const thresholdDate = new Date();
    thresholdDate.setDate(thresholdDate.getDate() - parseInt(batas_hari));

    let santriWhere = {};
    if (halaqah_id) santriWhere.halaqah_id = halaqah_id;

    const santriList = await Santri.findAll({
      where: santriWhere,
      include: [
        { model: Halaqah, as: 'halaqah', attributes: ['id', 'nama'] }
      ]
    });

    const hasil = [];
    for (const s of santriList) {
      const lastSetoran = await Setoran.findOne({
        where: { santri_id: s.id, dihapus_pada: null },
        order: [['tanggal', 'DESC']]
      });

      let hariTerakhir = null;
      let perluPerhatian = false;

      if (!lastSetoran) {
        perluPerhatian = true;
        hariTerakhir = 999;
      } else {
        const diffTime = Math.abs(new Date() - new Date(lastSetoran.tanggal));
        const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
        hariTerakhir = diffDays;
        if (diffDays >= parseInt(batas_hari)) {
          perluPerhatian = true;
        }
      }

      if (perluPerhatian) {
        hasil.push({
          santri_id: s.id,
          nis: s.nis,
          nama: s.nama_lengkap,
          halaqah: s.halaqah ? s.halaqah.nama : '-',
          hari_tanpa_setoran: hariTerakhir === 999 ? 'Belum pernah setor' : `${hariTerakhir} hari`,
          tanggal_terakhir: lastSetoran ? lastSetoran.tanggal : '-'
        });
      }
    }

    return res.json({ success: true, batas_hari: parseInt(batas_hari), total: hasil.length, data: hasil });
  } catch (error) {
    console.error('getSantriPerluPerhatian error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memuat santri perlu perhatian' });
  }
};
