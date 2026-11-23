const { Op } = require('sequelize');
const { Santri, Halaqah, Setoran, Kehadiran, Surah, Ustadz } = require('../models');

// Data Laporan Progress & Rapor Tahfidz (FR-38, FR-41)
exports.getLaporan = async (req, res) => {
  try {
    const { santri_id, halaqah_id, tanggal_mulai, tanggal_selesai } = req.query;

    let santriWhere = {};
    if (santri_id) santriWhere.id = santri_id;
    if (halaqah_id) santriWhere.halaqah_id = halaqah_id;

    const santriList = await Santri.findAll({
      where: santriWhere,
      include: [
        {
          model: Halaqah,
          as: 'halaqah',
          include: [{ model: Ustadz, as: 'ustadz', attributes: ['id', 'nama_lengkap'] }]
        }
      ]
    });

    const hasil = await Promise.all(santriList.map(async (s) => {
      let setoranWhere = { santri_id: s.id, dihapus_pada: null };
      let kehadiranWhere = { santri_id: s.id };

      if (tanggal_mulai && tanggal_selesai) {
        setoranWhere.tanggal = { [Op.between]: [tanggal_mulai, tanggal_selesai] };
        kehadiranWhere.tanggal = { [Op.between]: [tanggal_mulai, tanggal_selesai] };
      }

      // Ambil setoran
      const setoranList = await Setoran.findAll({
        where: setoranWhere,
        include: [{ model: Surah, as: 'surah_awal_ref', attributes: ['nama_latin'] }]
      });

      const setoranLulus = setoranList.filter(item => item.status === 'LULUS');
      const totalAyatZiyadah = setoranLulus
        .filter(item => item.jenis === 'ZIYADAH')
        .reduce((sum, item) => sum + item.jumlah_ayat, 0);

      const totalNilai = setoranList.reduce((sum, item) => sum + (item.nilai_rata_rata || 0), 0);
      const rataRataNilai = setoranList.length > 0 ? Math.round((totalNilai / setoranList.length) * 10) / 10 : 0;

      // Ambil kehadiran
      const presensiList = await Kehadiran.findAll({ where: kehadiranWhere });
      const rekapPresensi = { HADIR: 0, IZIN: 0, SAKIT: 0, ALPA: 0 };
      presensiList.forEach(p => {
        if (rekapPresensi[p.status] !== undefined) rekapPresensi[p.status]++;
      });

      // Catatan ustadz terbaru
      const lastSetoranWithNotes = setoranList.filter(item => item.catatan && item.catatan.trim() !== '');
      const catatanTerakhir = lastSetoranWithNotes.length > 0
        ? lastSetoranWithNotes[lastSetoranWithNotes.length - 1].catatan
        : 'Pertahankan kedisiplinan dan tingkatkan muraja\'ah.';

      return {
        santri_id: s.id,
        nis: s.nis,
        nama: s.nama_lengkap,
        angkatan: s.angkatan,
        halaqah: s.halaqah ? s.halaqah.nama : '-',
        ustadz_pembimbing: (s.halaqah && s.halaqah.ustadz) ? s.halaqah.ustadz.nama_lengkap : '-',
        total_ayat_ziyadah: totalAyatZiyadah,
        estimasi_juz: Math.round((totalAyatZiyadah / 207) * 10) / 10,
        rata_rata_nilai: rataRataNilai,
        total_setoran: setoranList.length,
        kehadiran: rekapPresensi,
        catatan_ustadz: catatanTerakhir
      };
    }));

    return res.json({ success: true, data: hasil });
  } catch (error) {
    console.error('getLaporan error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menghasilkan data laporan' });
  }
};
