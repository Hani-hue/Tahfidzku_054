const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const User = sequelize.define('User', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  username: {
    type: DataTypes.STRING(50),
    allowNull: false,
    unique: true
  },
  password_hash: {
    type: DataTypes.STRING(255),
    allowNull: false
  },
  role: {
    type: DataTypes.ENUM('ADMIN', 'USTADZ', 'SANTRI', 'WALI'),
    allowNull: false,
    defaultValue: 'SANTRI'
  },
  nama_tampil: {
    type: DataTypes.STRING(100),
    allowNull: false
  },
  status: {
    type: DataTypes.ENUM('AKTIF', 'NONAKTIF'),
    allowNull: false,
    defaultValue: 'AKTIF'
  },
  wajib_ganti_sandi: {
    type: DataTypes.BOOLEAN,
    defaultValue: false
  },
  percobaan_gagal: {
    type: DataTypes.INTEGER,
    defaultValue: 0
  },
  terkunci_hingga: {
    type: DataTypes.DATE,
    allowNull: true
  }
}, {
  tableName: 'pengguna',
  timestamps: true,
  createdAt: 'dibuat_pada',
  updatedAt: 'diperbarui_pada'
});

module.exports = User;
