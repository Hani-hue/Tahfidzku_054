const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const Target = sequelize.define('Target', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  tipe: {
    type: DataTypes.ENUM('SANTRI', 'HALAQAH'),
    allowNull: false
  },
  subjek_id: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  periode_mulai: {
    type: DataTypes.DATEONLY,
    allowNull: false
  },
  periode_akhir: {
    type: DataTypes.DATEONLY,
    allowNull: false
  },
  target_ayat: {
    type: DataTypes.INTEGER,
    defaultValue: 0
  },
  target_halaman: {
    type: DataTypes.INTEGER,
    defaultValue: 0
  },
  target_juz: {
    type: DataTypes.FLOAT,
    defaultValue: 1.0
  }
}, {
  tableName: 'target',
  timestamps: true,
  createdAt: 'dibuat_pada',
  updatedAt: 'diperbarui_pada'
});

module.exports = Target;
