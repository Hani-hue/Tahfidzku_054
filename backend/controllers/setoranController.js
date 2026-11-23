const { Op } = require('sequelize');
const { Setoran, Santri, Ustadz, Surah, Halaqah, WaliSantri, LogAktivitas } = require('../models');

// Helper kalkulasi predikat (BR-02)
const hitungPredikat = (rataRata) => {
  if (rataRata >= 90) return 'Mumtaz';
  if (rataRata >= 80) return 'Jayyid Jiddan';
  if (rataRata >= 70) return 'Jayyid';
  if (rataRata >= 60) return 'Maqbul';
  return 'Perlu Diulang';
};

// CRUDS Setoran Hafalan
exports.getAllSetoran = async (req, res) => {
  try {
    const {
      santri_id,
      jenis,
      status,
      surah,
      tanggal_awal,
      tanggal_akhir,
      search = '',
      page = 1,
      limit = 20
    } = req.query;

    const offset = (Math.max(1, parseInt(page)) - 1) * parseInt(limit);
    let whereClause = { dihapus_pada: null }; // Exclude soft deleted

    // Filter hak akses peran (FR-16)
    if (req.user.role === 'SANTRI') {
      const santri = await Santri.findOne({ where: { pengguna_id: req.user.id } });
      if (!santri) return res.json({ success: true, total: 0, data: [] });
      whereClause.santri_id = santri.id;
    } else if (req.user.role === 'WALI') {
      const waliSantri = await WaliSantri.findAll({
        include: [{ model: Santri, as: 'santri' }],
        where: { '$wali.pengguna_id$': req.user.id },
        include: [{ model: require('../models/Wali'), as: 'wali', where: { pengguna_id: req.user.id } }]
      });
      const anakIds = waliSantri.map(w => w.santri_id);
      whereClause.santri_id = { [Op.in]: anakIds };
    } else if (req.user.role === 'USTADZ') {
      const ustadz = await Ustadz.findOne({ where: { pengguna_id: req.user.id } });
      if (ustadz) {
        // Ambil santri di halaqah ustadz ini
        const halaqahs = await Halaqah.findAll({ where: { ustadz_id: ustadz.id } });
        const halaqahIds = halaqahs.map(h => h.id);
        const santris = await Santri.findAll({ where: { halaqah_id: { [Op.in]: halaqahIds } } });
        const santriIds = santris.map(s => s.id);
        whereClause.santri_id = { [Op.in]: santriIds };
      }
    }

    if (santri_id) whereClause.santri_id = santri_id;
    if (jenis) whereClause.jenis = jenis;
    if (status) whereClause.status = status;
    if (surah) whereClause.surah_awal = surah;
    if (tanggal_awal && tanggal_akhir) {
      whereClause.tanggal = { [Op.between]: [tanggal_awal, tanggal_akhir] };
    } else if (tanggal_awal) {
      whereClause.tanggal = { [Op.gte]: tanggal_awal };
    }

    let santriWhere = {};
    if (search.trim()) {
      santriWhere[Op.or] = [
        { nama_lengkap: { [Op.like]: `%${search.trim()}%` } },
        { nis: { [Op.like]: `%${search.trim()}%` } }
      ];
    }

    const { count, rows } = await Setoran.findAndCountAll({
      where: whereClause,
      include: [
        {
          model: Santri,
          as: 'santri',
          where: santriWhere,
          attributes: ['id', 'nis', 'nama_lengkap', 'halaqah_id']
        },
        { model: Ustadz, as: 'ustadz', attributes: ['id', 'nama_lengkap'] },
        { model: Surah, as: 'surah_awal_ref', attributes: ['nomor', 'nama_latin', 'nama_arab', 'jumlah_ayat'] },
        { model: Surah, as: 'surah_akhir_ref', attributes: ['nomor', 'nama_latin', 'nama_arab', 'jumlah_ayat'] }
      ],
      order: [['tanggal', 'DESC'], ['id', 'DESC']],
      limit: parseInt(limit),
      offset
    });

    return res.json({
      success: true,
      total: count,
      page: parseInt(page),
      totalPages: Math.ceil(count / parseInt(limit)),
      data: rows
    });
  } catch (error) {
    console.error('getAllSetoran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil riwayat setoran' });
  }
};

exports.getSetoranById = async (req, res) => {
  try {
    const { id } = req.params;
    const setoran = await Setoran.findOne({
      where: { id, dihapus_pada: null },
      include: [
        { model: Santri, as: 'santri' },
        { model: Ustadz, as: 'ustadz' },
        { model: Surah, as: 'surah_awal_ref' },
        { model: Surah, as: 'surah_akhir_ref' }
      ]
    });
    if (!setoran) {
      return res.status(404).json({ success: false, message: 'Data setoran tidak ditemukan' });
    }
    return res.json({ success: true, data: setoran });
  } catch (error) {
    console.error('getSetoranById error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil detail setoran' });
  }
};

exports.createSetoran = async (req, res) => {
  try {
    const {
      santri_id,
      tanggal,
      jenis,
      surah_awal,
      ayat_awal,
      surah_akhir,
      ayat_akhir,
      nilai_kelancaran = 80,
      nilai_tajwid = 80,
      nilai_makhraj = 80,
      jumlah_kesalahan = 0,
      status,
      catatan
    } = req.body;

    // Dapatkan ustadz_id dari pengguna login atau payload
    let ustadz_id = req.body.ustadz_id;
    if (req.user && req.user.role === 'USTADZ') {
      const ustadz = await Ustadz.findOne({ where: { pengguna_id: req.user.id } });
      if (ustadz) ustadz_id = ustadz.id;
    }

    if (!santri_id || !tanggal || !jenis || !surah_awal || !ayat_awal) {
      return res.status(400).json({ success: false, message: 'Data setoran belum lengkap' });
    }

    const sAkhir = surah_akhir || surah_awal;
    const aAkhir = ayat_akhir || ayat_awal;

    // Validasi surah dan ayat (FR-23)
    const surahAwalRef = await Surah.findByPk(surah_awal);
    const surahAkhirRef = await Surah.findByPk(sAkhir);

    if (!surahAwalRef || !surahAkhirRef) {
      return res.status(400).json({ success: false, message: 'Nomor Surah tidak valid (1-114)' });
    }

    if (ayat_awal < 1 || ayat_awal > surahAwalRef.jumlah_ayat) {
      return res.status(400).json({
        success: false,
        message: `Ayat awal (${ayat_awal}) tidak valid untuk Surah ${surahAwalRef.nama_latin} (total ${surahAwalRef.jumlah_ayat} ayat)`
      });
    }

    if (aAkhir < 1 || aAkhir > surahAkhirRef.jumlah_ayat) {
      return res.status(400).json({
        success: false,
        message: `Ayat akhir (${aAkhir}) tidak valid untuk Surah ${surahAkhirRef.nama_latin} (total ${surahAkhirRef.jumlah_ayat} ayat)`
      });
    }

    if (surah_awal === sAkhir && ayat_awal > aAkhir) {
      return res.status(400).json({ success: false, message: 'Ayat awal tidak boleh lebih besar dari ayat akhir' });
    }

    // Hitung jumlah ayat
    let jumlahAyat = 0;
    if (surah_awal === sAkhir) {
      jumlahAyat = (aAkhir - ayat_awal) + 1;
    } else {
      jumlahAyat = (surahAwalRef.jumlah_ayat - ayat_awal + 1) + aAkhir; // estimasi 2 surah
    }

    // Hitung nilai rata-rata dan predikat (FR-24, BR-02)
    const rataRata = Math.round(((parseFloat(nilai_kelancaran) + parseFloat(nilai_tajwid) + parseFloat(nilai_makhraj)) / 3) * 10) / 10;
    const predikatOtomatis = hitungPredikat(rataRata);
    const statusFinal = status || (rataRata >= 60 ? 'LULUS' : 'ULANG');

    const newSetoran = await Setoran.create({
      santri_id,
      ustadz_id: ustadz_id || 1,
      tanggal,
      jenis,
      surah_awal,
      ayat_awal,
      surah_akhir: sAkhir,
      ayat_akhir: aAkhir,
      jumlah_ayat: jumlahAyat,
      nilai_kelancaran,
      nilai_tajwid,
      nilai_makhraj,
      nilai_rata_rata: rataRata,
      predikat: predikatOtomatis,
      jumlah_kesalahan: jumlah_kesalahan || 0,
      status: statusFinal,
      catatan: catatan || ''
    });

    // Catat audit log (NFR-11, NFR-13)
    await LogAktivitas.create({
      pengguna_id: req.user ? req.user.id : null,
      aksi: 'CREATE',
      entitas: 'Setoran',
      entitas_id: newSetoran.id,
      detail: `Input setoran ${jenis} untuk santri_id ${santri_id}: Surah ${surah_awal}:${ayat_awal}-${aAkhir}`
    });

    return res.status(201).json({
      success: true,
      message: 'Setoran hafalan berhasil dicatat',
      data: newSetoran
    });
  } catch (error) {
    console.error('createSetoran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mencatat setoran' });
  }
};

exports.updateSetoran = async (req, res) => {
  try {
    const { id } = req.params;
    const setoran = await Setoran.findOne({ where: { id, dihapus_pada: null } });
    if (!setoran) {
      return res.status(404).json({ success: false, message: 'Data setoran tidak ditemukan' });
    }

    const {
      nilai_kelancaran,
      nilai_tajwid,
      nilai_makhraj,
      jumlah_kesalahan,
      status,
      catatan
    } = req.body;

    const k = nilai_kelancaran !== undefined ? parseFloat(nilai_kelancaran) : setoran.nilai_kelancaran;
    const t = nilai_tajwid !== undefined ? parseFloat(nilai_tajwid) : setoran.nilai_tajwid;
    const m = nilai_makhraj !== undefined ? parseFloat(nilai_makhraj) : setoran.nilai_makhraj;
    const rataRata = Math.round(((k + t + m) / 3) * 10) / 10;
    const predikat = hitungPredikat(rataRata);

    await setoran.update({
      nilai_kelancaran: k,
      nilai_tajwid: t,
      nilai_makhraj: m,
      nilai_rata_rata: rataRata,
      predikat,
      jumlah_kesalahan: jumlah_kesalahan !== undefined ? jumlah_kesalahan : setoran.jumlah_kesalahan,
      status: status || setoran.status,
      catatan: catatan !== undefined ? catatan : setoran.catatan
    });

    await LogAktivitas.create({
      pengguna_id: req.user ? req.user.id : null,
      aksi: 'UPDATE',
      entitas: 'Setoran',
      entitas_id: setoran.id,
      detail: `Ubah nilai setoran id ${setoran.id}`
    });

    return res.json({ success: true, message: 'Setoran berhasil diperbarui', data: setoran });
  } catch (error) {
    console.error('updateSetoran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui setoran' });
  }
};

// Soft delete setoran (BR-05)
exports.deleteSetoran = async (req, res) => {
  try {
    const { id } = req.params;
    const setoran = await Setoran.findOne({ where: { id, dihapus_pada: null } });
    if (!setoran) {
      return res.status(404).json({ success: false, message: 'Data setoran tidak ditemukan' });
    }

    await setoran.update({ dihapus_pada: new Date() });

    await LogAktivitas.create({
      pengguna_id: req.user ? req.user.id : null,
      aksi: 'DELETE',
      entitas: 'Setoran',
      entitas_id: setoran.id,
      detail: `Soft delete setoran id ${setoran.id}`
    });

    return res.json({ success: true, message: 'Setoran berhasil dihapus (soft delete)' });
  } catch (error) {
    console.error('deleteSetoran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menghapus setoran' });
  }
};
