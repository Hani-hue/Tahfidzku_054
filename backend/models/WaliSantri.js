const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const WaliSantri = sequelize.define('WaliSantri', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  wali_id: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  santri_id: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  hubungan: {
    type: DataTypes.STRING(50),
    defaultValue: 'Orang Tua'
  }
}, {
  tableName: 'wali_santri',
  timestamps: true,
  createdAt: 'dibuat_pada',
  updatedAt: 'diperbarui_pada'
});

module.exports = WaliSantri;
