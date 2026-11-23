const { Op } = require('sequelize');
const bcrypt = require('bcrypt');
const { Santri, User, Halaqah, sequelize } = require('../models');

// CRUDS Santri
exports.getAllSantri = async (req, res) => {
  try {
    const { search = '', halaqah_id, page = 1, limit = 20 } = req.query;
    const offset = (Math.max(1, parseInt(page)) - 1) * parseInt(limit);

    let whereClause = {};
    if (search.trim()) {
      whereClause[Op.or] = [
        { nama_lengkap: { [Op.like]: `%${search.trim()}%` } },
        { nis: { [Op.like]: `%${search.trim()}%` } }
      ];
    }
    if (halaqah_id) {
      whereClause.halaqah_id = halaqah_id;
    }

    const { count, rows } = await Santri.findAndCountAll({
      where: whereClause,
      include: [
        { model: Halaqah, as: 'halaqah', attributes: ['id', 'nama', 'jadwal'] },
        { model: User, as: 'user', attributes: ['id', 'username', 'status', 'wajib_ganti_sandi'] }
      ],
      order: [['nama_lengkap', 'ASC']],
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
    console.error('getAllSantri error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil data santri' });
  }
};

exports.getSantriById = async (req, res) => {
  try {
    const { id } = req.params;
    const santri = await Santri.findByPk(id, {
      include: [
        { model: Halaqah, as: 'halaqah' },
        { model: User, as: 'user', attributes: ['id', 'username', 'status', 'wajib_ganti_sandi'] }
      ]
    });
    if (!santri) {
      return res.status(404).json({ success: false, message: 'Data santri tidak ditemukan' });
    }
    return res.json({ success: true, data: santri });
  } catch (error) {
    console.error('getSantriById error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil detail santri' });
  }
};

exports.createSantri = async (req, res) => {
  const transaction = await sequelize.transaction();
  try {
    const { nis, nama_lengkap, tanggal_lahir, angkatan, halaqah_id, nama_wali, kontak_wali } = req.body;
    if (!nis || !nama_lengkap) {
      await transaction.rollback();
      return res.status(400).json({ success: false, message: 'NIS dan Nama Lengkap wajib diisi' });
    }

    const exist = await Santri.findOne({ where: { nis }, transaction });
    if (exist) {
      await transaction.rollback();
      return res.status(400).json({ success: false, message: 'NIS sudah terdaftar' });
    }

    // Buat akun pengguna otomatis untuk santri (FR-07)
    // Username = NIS, default password sementara = santri1234
    const defaultPassword = 'santri' + nis.slice(-4);
    const passwordHash = await bcrypt.hash(defaultPassword, 10);
    const newUser = await User.create({
      username: nis,
      password_hash: passwordHash,
      role: 'SANTRI',
      nama_tampil: nama_lengkap,
      status: 'AKTIF',
      wajib_ganti_sandi: true
    }, { transaction });

    const newSantri = await Santri.create({
      pengguna_id: newUser.id,
      nis,
      nama_lengkap,
      tanggal_lahir: tanggal_lahir || null,
      angkatan: angkatan || '2026',
      halaqah_id: halaqah_id || null,
      nama_wali: nama_wali || '',
      kontak_wali: kontak_wali || ''
    }, { transaction });

    await transaction.commit();

    return res.status(201).json({
      success: true,
      message: 'Santri dan akun berhasil dibuat',
      data: newSantri,
      kredensial: {
        username: nis,
        password_sementara: defaultPassword
      }
    });
  } catch (error) {
    await transaction.rollback();
    console.error('createSantri error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menambahkan santri' });
  }
};

exports.updateSantri = async (req, res) => {
  try {
    const { id } = req.params;
    const { nama_lengkap, tanggal_lahir, angkatan, halaqah_id, nama_wali, kontak_wali } = req.body;

    const santri = await Santri.findByPk(id);
    if (!santri) {
      return res.status(404).json({ success: false, message: 'Data santri tidak ditemukan' });
    }

    await santri.update({
      nama_lengkap: nama_lengkap || santri.nama_lengkap,
      tanggal_lahir: tanggal_lahir || santri.tanggal_lahir,
      angkatan: angkatan || santri.angkatan,
      halaqah_id: halaqah_id !== undefined ? halaqah_id : santri.halaqah_id,
      nama_wali: nama_wali !== undefined ? nama_wali : santri.nama_wali,
      kontak_wali: kontak_wali !== undefined ? kontak_wali : santri.kontak_wali
    });

    if (santri.pengguna_id && nama_lengkap) {
      await User.update({ nama_tampil: nama_lengkap }, { where: { id: santri.pengguna_id } });
    }

    return res.json({ success: true, message: 'Data santri berhasil diperbarui', data: santri });
  } catch (error) {
    console.error('updateSantri error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui data santri' });
  }
};

exports.deleteSantri = async (req, res) => {
  try {
    const { id } = req.params;
    const santri = await Santri.findByPk(id);
    if (!santri) {
      return res.status(404).json({ success: false, message: 'Data santri tidak ditemukan' });
    }

    if (santri.pengguna_id) {
      await User.destroy({ where: { id: santri.pengguna_id } });
    }
    await santri.destroy();

    return res.json({ success: true, message: 'Santri berhasil dihapus' });
  } catch (error) {
    console.error('deleteSantri error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menghapus santri' });
  }
};

// Impor CSV Santri (FR-21)
exports.importCsvSantri = async (req, res) => {
  const { dataList } = req.body; // array of { nis, nama_lengkap, angkatan, nama_wali, kontak_wali }
  if (!Array.isArray(dataList) || dataList.length === 0) {
    return res.status(400).json({ success: false, message: 'Format data CSV tidak valid atau kosong' });
  }

  let berhasil = 0;
  let gagal = 0;
  const errors = [];

  for (const item of dataList) {
    try {
      if (!item.nis || !item.nama_lengkap) {
        gagal++;
        errors.push(`Baris NIS ${item.nis || '-'}: NIS dan Nama wajib diisi`);
        continue;
      }
      const existing = await Santri.findOne({ where: { nis: item.nis.trim() } });
      if (existing) {
        gagal++;
        errors.push(`NIS ${item.nis}: Sudah ada di database`);
        continue;
      }

      const defaultPassword = 'santri' + item.nis.slice(-4);
      const passwordHash = await bcrypt.hash(defaultPassword, 10);
      const user = await User.create({
        username: item.nis.trim(),
        password_hash: passwordHash,
        role: 'SANTRI',
        nama_tampil: item.nama_lengkap.trim(),
        status: 'AKTIF',
        wajib_ganti_sandi: true
      });

      await Santri.create({
        pengguna_id: user.id,
        nis: item.nis.trim(),
        nama_lengkap: item.nama_lengkap.trim(),
        angkatan: item.angkatan || '2026',
        nama_wali: item.nama_wali || '',
        kontak_wali: item.kontak_wali || ''
      });
      berhasil++;
    } catch (err) {
      gagal++;
      errors.push(`NIS ${item.nis}: ${err.message}`);
    }
  }

  return res.json({
    success: true,
    message: `Impor selesai: ${berhasil} berhasil, ${gagal} gagal.`,
    berhasil,
    gagal,
    errors
  });
};
