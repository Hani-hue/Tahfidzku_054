const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const Halaqah = sequelize.define('Halaqah', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  nama: {
    type: DataTypes.STRING(100),
    allowNull: false
  },
  ustadz_id: {
    type: DataTypes.INTEGER,
    allowNull: true
  },
  tahun_ajaran: {
    type: DataTypes.STRING(20),
    allowNull: false,
    defaultValue: '2026/2027'
  },
  jadwal: {
    type: DataTypes.STRING(100),
    allowNull: true
  },
  target_juz: {
    type: DataTypes.STRING(255), // comma-separated juz e.g. "28,29,30"
    allowNull: true
  },
  target_deadline: {
    type: DataTypes.DATEONLY,
    allowNull: true
  }
}, {
  tableName: 'halaqah',
  timestamps: true,
  createdAt: 'dibuat_pada',
  updatedAt: 'diperbarui_pada'
});

module.exports = Halaqah;
