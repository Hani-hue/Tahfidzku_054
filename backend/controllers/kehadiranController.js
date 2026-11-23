const { Op } = require('sequelize');
const { Kehadiran, Santri, Halaqah } = require('../models');

// CRUDS Kehadiran Halaqah (FR-36, FR-37)
exports.getAllKehadiran = async (req, res) => {
  try {
    const { santri_id, halaqah_id, tanggal, search = '' } = req.query;
    let whereClause = {};
    if (santri_id) whereClause.santri_id = santri_id;
    if (halaqah_id) whereClause.halaqah_id = halaqah_id;
    if (tanggal) whereClause.tanggal = tanggal;

    let santriWhere = {};
    if (search.trim()) {
      santriWhere[Op.or] = [
        { nama_lengkap: { [Op.like]: `%${search.trim()}%` } },
        { nis: { [Op.like]: `%${search.trim()}%` } }
      ];
    }

    const kehadiranList = await Kehadiran.findAll({
      where: whereClause,
      include: [
        { model: Santri, as: 'santri', where: santriWhere, attributes: ['id', 'nis', 'nama_lengkap'] },
        { model: Halaqah, as: 'halaqah', attributes: ['id', 'nama'] }
      ],
      order: [['tanggal', 'DESC'], ['id', 'DESC']]
    });

    return res.json({ success: true, data: kehadiranList });
  } catch (error) {
    console.error('getAllKehadiran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil data kehadiran' });
  }
};

exports.createKehadiran = async (req, res) => {
  try {
    const { santri_id, halaqah_id, tanggal, status, keterangan } = req.body;
    if (!santri_id || !halaqah_id || !tanggal || !status) {
      return res.status(400).json({ success: false, message: 'Data kehadiran tidak lengkap' });
    }

    // Upsert kehadiran untuk santri dan tanggal yang sama
    const [kehadiran, created] = await Kehadiran.findOrCreate({
      where: { santri_id, tanggal },
      defaults: { halaqah_id, status, keterangan: keterangan || '' }
    });

    if (!created) {
      await kehadiran.update({ status, keterangan: keterangan || '', halaqah_id });
    }

    return res.status(201).json({
      success: true,
      message: 'Presensi berhasil dicatat',
      data: kehadiran
    });
  } catch (error) {
    console.error('createKehadiran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mencatat kehadiran' });
  }
};

// Batch create presensi untuk satu halaqah
exports.createBatchKehadiran = async (req, res) => {
  try {
    const { halaqah_id, tanggal, presensiList } = req.body; // array of { santri_id, status, keterangan }
    if (!halaqah_id || !tanggal || !Array.isArray(presensiList)) {
      return res.status(400).json({ success: false, message: 'Format batch presensi tidak valid' });
    }

    for (const item of presensiList) {
      const [record, created] = await Kehadiran.findOrCreate({
        where: { santri_id: item.santri_id, tanggal },
        defaults: { halaqah_id, status: item.status || 'HADIR', keterangan: item.keterangan || '' }
      });
      if (!created) {
        await record.update({ status: item.status || 'HADIR', keterangan: item.keterangan || '' });
      }
    }

    return res.json({ success: true, message: `Berhasil mencatat presensi untuk ${presensiList.length} santri` });
  } catch (error) {
    console.error('createBatchKehadiran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mencatat presensi batch' });
  }
};

exports.updateKehadiran = async (req, res) => {
  try {
    const { id } = req.params;
    const kehadiran = await Kehadiran.findByPk(id);
    if (!kehadiran) return res.status(404).json({ success: false, message: 'Data kehadiran tidak ditemukan' });

    const { status, keterangan } = req.body;
    await kehadiran.update({
      status: status || kehadiran.status,
      keterangan: keterangan !== undefined ? keterangan : kehadiran.keterangan
    });

    return res.json({ success: true, message: 'Data kehadiran berhasil diperbarui', data: kehadiran });
  } catch (error) {
    console.error('updateKehadiran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui kehadiran' });
  }
};

exports.deleteKehadiran = async (req, res) => {
  try {
    const { id } = req.params;
    const kehadiran = await Kehadiran.findByPk(id);
    if (!kehadiran) return res.status(404).json({ success: false, message: 'Data kehadiran tidak ditemukan' });
    await kehadiran.destroy();
    return res.json({ success: true, message: 'Data kehadiran berhasil dihapus' });
  } catch (error) {
    console.error('deleteKehadiran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menghapus data kehadiran' });
  }
};

exports.getRekapKehadiran = async (req, res) => {
  try {
    const { halaqah_id, santri_id } = req.query;
    let whereClause = {};
    if (halaqah_id) whereClause.halaqah_id = halaqah_id;
    if (santri_id) whereClause.santri_id = santri_id;

    const data = await Kehadiran.findAll({ where: whereClause });
    const rekap = { HADIR: 0, IZIN: 0, SAKIT: 0, ALPA: 0, total: data.length };
    data.forEach(item => {
      if (rekap[item.status] !== undefined) rekap[item.status]++;
    });

    return res.json({ success: true, data: rekap });
  } catch (error) {
    console.error('getRekapKehadiran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal merekap kehadiran' });
  }
};
