const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const Santri = sequelize.define('Santri', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  pengguna_id: {
    type: DataTypes.INTEGER,
    allowNull: true
  },
  nis: {
    type: DataTypes.STRING(30),
    allowNull: false,
    unique: true
  },
  nama_lengkap: {
    type: DataTypes.STRING(100),
    allowNull: false
  },
  tanggal_lahir: {
    type: DataTypes.DATEONLY,
    allowNull: true
  },
  angkatan: {
    type: DataTypes.STRING(20),
    allowNull: true
  },
  halaqah_id: {
    type: DataTypes.INTEGER,
    allowNull: true
  },
  nama_wali: {
    type: DataTypes.STRING(100),
    allowNull: true
  },
  kontak_wali: {
    type: DataTypes.STRING(30),
    allowNull: true
  }
}, {
  tableName: 'santri',
  timestamps: true,
  createdAt: 'dibuat_pada',
  updatedAt: 'diperbarui_pada'
});

module.exports = Santri;
