const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const Ustadz = sequelize.define('Ustadz', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  pengguna_id: {
    type: DataTypes.INTEGER,
    allowNull: true
  },
  nama_lengkap: {
    type: DataTypes.STRING(100),
    allowNull: false
  },
  kontak: {
    type: DataTypes.STRING(30),
    allowNull: true
  }
}, {
  tableName: 'ustadz',
  timestamps: true,
  createdAt: 'dibuat_pada',
  updatedAt: 'diperbarui_pada'
});

module.exports = Ustadz;
