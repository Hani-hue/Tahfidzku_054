const { Op } = require('sequelize');
const { Halaqah, Ustadz, Santri } = require('../models');

exports.getAllHalaqah = async (req, res) => {
  try {
    const { search = '' } = req.query;
    let whereClause = {};
    if (search.trim()) {
      whereClause.nama = { [Op.like]: `%${search.trim()}%` };
    }

    const halaqahList = await Halaqah.findAll({
      where: whereClause,
      include: [
        { model: Ustadz, as: 'ustadz', attributes: ['id', 'nama_lengkap', 'kontak'] },
        { model: Santri, as: 'santri', attributes: ['id', 'nis', 'nama_lengkap', 'angkatan'] }
      ],
      order: [['nama', 'ASC']]
    });

    return res.json({ success: true, data: halaqahList });
  } catch (error) {
    console.error('getAllHalaqah error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil data halaqah' });
  }
};

exports.getHalaqahById = async (req, res) => {
  try {
    const { id } = req.params;
    const halaqah = await Halaqah.findByPk(id, {
      include: [
        { model: Ustadz, as: 'ustadz', attributes: ['id', 'nama_lengkap', 'kontak'] },
        { model: Santri, as: 'santri', attributes: ['id', 'nis', 'nama_lengkap', 'angkatan', 'nama_wali', 'kontak_wali'] }
      ]
    });
    if (!halaqah) {
      return res.status(404).json({ success: false, message: 'Data halaqah tidak ditemukan' });
    }
    return res.json({ success: true, data: halaqah });
  } catch (error) {
    console.error('getHalaqahById error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil detail halaqah' });
  }
};

exports.createHalaqah = async (req, res) => {
  try {
    const { nama, ustadz_id, jadwal, tahun_ajaran, target_juz, target_deadline } = req.body;
    if (!nama) {
      return res.status(400).json({ success: false, message: 'Nama halaqah wajib diisi' });
    }

    const newHalaqah = await Halaqah.create({
      nama,
      ustadz_id: ustadz_id || null,
      jadwal: jadwal || 'Setiap Ba\'da Subuh & Maghrib',
      tahun_ajaran: tahun_ajaran || '2026/2027',
      target_juz: target_juz || null,
      target_deadline: target_deadline || null
    });

    return res.status(201).json({ success: true, message: 'Halaqah berhasil dibuat', data: newHalaqah });
  } catch (error) {
    console.error('createHalaqah error:', error);
    return res.status(500).json({ success: false, message: 'Gagal membuat halaqah' });
  }
};

exports.updateHalaqah = async (req, res) => {
  try {
    const { id } = req.params;
    const { nama, ustadz_id, jadwal, tahun_ajaran, target_juz, target_deadline } = req.body;

    const halaqah = await Halaqah.findByPk(id);
    if (!halaqah) {
      return res.status(404).json({ success: false, message: 'Data halaqah tidak ditemukan' });
    }

    await halaqah.update({
      nama: nama || halaqah.nama,
      ustadz_id: ustadz_id !== undefined ? ustadz_id : halaqah.ustadz_id,
      jadwal: jadwal || halaqah.jadwal,
      tahun_ajaran: tahun_ajaran || halaqah.tahun_ajaran,
      target_juz: target_juz !== undefined ? target_juz : halaqah.target_juz,
      target_deadline: target_deadline !== undefined ? target_deadline : halaqah.target_deadline
    });

    return res.json({ success: true, message: 'Data halaqah berhasil diperbarui', data: halaqah });
  } catch (error) {
    console.error('updateHalaqah error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui halaqah' });
  }
};

exports.deleteHalaqah = async (req, res) => {
  try {
    const { id } = req.params;
    const halaqah = await Halaqah.findByPk(id);
    if (!halaqah) {
      return res.status(404).json({ success: false, message: 'Data halaqah tidak ditemukan' });
    }

    // Lepaskan santri yang ada di halaqah ini
    await Santri.update({ halaqah_id: null }, { where: { halaqah_id: id } });
    await halaqah.destroy();

    return res.json({ success: true, message: 'Halaqah berhasil dihapus' });
  } catch (error) {
    console.error('deleteHalaqah error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menghapus halaqah' });
  }
};

// Pindahkan atau masukkan santri ke halaqah (FR-20)
exports.assignSantri = async (req, res) => {
  try {
    const { id } = req.params; // halaqah_id
    const { santri_ids } = req.body; // array of santri_id

    if (!Array.isArray(santri_ids)) {
      return res.status(400).json({ success: false, message: 'santri_ids harus berupa array' });
    }

    await Santri.update(
      { halaqah_id: id },
      { where: { id: { [Op.in]: santri_ids } } }
    );

    return res.json({ success: true, message: 'Santri berhasil ditempatkan ke halaqah' });
  } catch (error) {
    console.error('assignSantri error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menempatkan santri ke halaqah' });
  }
};
