const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const KodeUndangan = sequelize.define('KodeUndangan', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  kode: {
    type: DataTypes.STRING(32),
    allowNull: false,
    unique: true
  },
  santri_id: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  dibuat_oleh: {
    type: DataTypes.INTEGER,
    allowNull: true
  },
  berlaku_hingga: {
    type: DataTypes.DATE,
    allowNull: false
  },
  status: {
    type: DataTypes.ENUM('AKTIF', 'TERPAKAI', 'DICABUT'),
    allowNull: false,
    defaultValue: 'AKTIF'
  },
  dipakai_oleh: {
    type: DataTypes.INTEGER,
    allowNull: true
  }
}, {
  tableName: 'kode_undangan',
  timestamps: true,
  createdAt: 'dibuat_pada',
  updatedAt: 'diperbarui_pada'
});

module.exports = KodeUndangan;
