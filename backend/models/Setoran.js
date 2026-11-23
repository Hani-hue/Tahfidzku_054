const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const Setoran = sequelize.define('Setoran', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  santri_id: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  ustadz_id: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  tanggal: {
    type: DataTypes.DATEONLY,
    allowNull: false
  },
  jenis: {
    type: DataTypes.ENUM('ZIYADAH', 'SABQI', 'MANZIL'),
    allowNull: false
  },
  surah_awal: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  ayat_awal: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  surah_akhir: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  ayat_akhir: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  jumlah_ayat: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  nilai_kelancaran: {
    type: DataTypes.INTEGER,
    allowNull: false,
    defaultValue: 80
  },
  nilai_tajwid: {
    type: DataTypes.INTEGER,
    allowNull: false,
    defaultValue: 80
  },
  nilai_makhraj: {
    type: DataTypes.INTEGER,
    allowNull: false,
    defaultValue: 80
  },
  nilai_rata_rata: {
    type: DataTypes.FLOAT,
    allowNull: false,
    defaultValue: 80
  },
  predikat: {
    type: DataTypes.STRING(30),
    allowNull: false,
    defaultValue: 'Jayyid Jiddan'
  },
  jumlah_kesalahan: {
    type: DataTypes.INTEGER,
    defaultValue: 0
  },
  status: {
    type: DataTypes.ENUM('LULUS', 'ULANG'),
    allowNull: false,
    defaultValue: 'LULUS'
  },
  catatan: {
    type: DataTypes.TEXT,
    allowNull: true
  },
  dihapus_pada: {
    type: DataTypes.DATE,
    allowNull: true
  }
}, {
  tableName: 'setoran',
  timestamps: true,
  createdAt: 'dibuat_pada',
  updatedAt: 'diperbarui_pada'
});

module.exports = Setoran;
