const { Op } = require('sequelize');
const bcrypt = require('bcrypt');
const { Ustadz, User, Halaqah, sequelize } = require('../models');

exports.getAllUstadz = async (req, res) => {
  try {
    const { search = '' } = req.query;
    let whereClause = {};
    if (search.trim()) {
      whereClause.nama_lengkap = { [Op.like]: `%${search.trim()}%` };
    }

    const ustadzList = await Ustadz.findAll({
      where: whereClause,
      include: [
        { model: Halaqah, as: 'halaqah', attributes: ['id', 'nama', 'jadwal'] },
        { model: User, as: 'user', attributes: ['id', 'username', 'status', 'wajib_ganti_sandi'] }
      ],
      order: [['nama_lengkap', 'ASC']]
    });

    return res.json({ success: true, data: ustadzList });
  } catch (error) {
    console.error('getAllUstadz error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil data ustadz' });
  }
};

exports.getUstadzById = async (req, res) => {
  try {
    const { id } = req.params;
    const ustadz = await Ustadz.findByPk(id, {
      include: [
        { model: Halaqah, as: 'halaqah' },
        { model: User, as: 'user', attributes: ['id', 'username', 'status', 'wajib_ganti_sandi'] }
      ]
    });
    if (!ustadz) {
      return res.status(404).json({ success: false, message: 'Data ustadz tidak ditemukan' });
    }
    return res.json({ success: true, data: ustadz });
  } catch (error) {
    console.error('getUstadzById error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil detail ustadz' });
  }
};

exports.createUstadz = async (req, res) => {
  const transaction = await sequelize.transaction();
  try {
    const { nama_lengkap, kontak, username, password } = req.body;
    if (!nama_lengkap || !username) {
      await transaction.rollback();
      return res.status(400).json({ success: false, message: 'Nama lengkap dan username wajib diisi' });
    }

    const exist = await User.findOne({ where: { username }, transaction });
    if (exist) {
      await transaction.rollback();
      return res.status(400).json({ success: false, message: 'Username sudah digunakan' });
    }

    const defaultPassword = password || 'ustadz1234';
    const passwordHash = await bcrypt.hash(defaultPassword, 10);

    const newUser = await User.create({
      username,
      password_hash: passwordHash,
      role: 'USTADZ',
      nama_tampil: nama_lengkap,
      status: 'AKTIF',
      wajib_ganti_sandi: true
    }, { transaction });

    const newUstadz = await Ustadz.create({
      pengguna_id: newUser.id,
      nama_lengkap,
      kontak: kontak || ''
    }, { transaction });

    await transaction.commit();

    return res.status(201).json({
      success: true,
      message: 'Ustadz dan akun berhasil dibuat',
      data: newUstadz,
      kredensial: {
        username,
        password_sementara: defaultPassword
      }
    });
  } catch (error) {
    await transaction.rollback();
    console.error('createUstadz error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menambahkan ustadz' });
  }
};

exports.updateUstadz = async (req, res) => {
  try {
    const { id } = req.params;
    const { nama_lengkap, kontak } = req.body;

    const ustadz = await Ustadz.findByPk(id);
    if (!ustadz) {
      return res.status(404).json({ success: false, message: 'Data ustadz tidak ditemukan' });
    }

    await ustadz.update({
      nama_lengkap: nama_lengkap || ustadz.nama_lengkap,
      kontak: kontak !== undefined ? kontak : ustadz.kontak
    });

    if (ustadz.pengguna_id && nama_lengkap) {
      await User.update({ nama_tampil: nama_lengkap }, { where: { id: ustadz.pengguna_id } });
    }

    return res.json({ success: true, message: 'Data ustadz berhasil diperbarui', data: ustadz });
  } catch (error) {
    console.error('updateUstadz error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui ustadz' });
  }
};

exports.deleteUstadz = async (req, res) => {
  try {
    const { id } = req.params;
    const ustadz = await Ustadz.findByPk(id);
    if (!ustadz) {
      return res.status(404).json({ success: false, message: 'Data ustadz tidak ditemukan' });
    }

    if (ustadz.pengguna_id) {
      await User.destroy({ where: { id: ustadz.pengguna_id } });
    }
    await ustadz.destroy();

    return res.json({ success: true, message: 'Ustadz berhasil dihapus' });
  } catch (error) {
    console.error('deleteUstadz error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menghapus ustadz' });
  }
};
