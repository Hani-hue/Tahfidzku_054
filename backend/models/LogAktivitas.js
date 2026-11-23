const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const LogAktivitas = sequelize.define('LogAktivitas', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  pengguna_id: {
    type: DataTypes.INTEGER,
    allowNull: true
  },
  aksi: {
    type: DataTypes.STRING(50),
    allowNull: false
  },
  entitas: {
    type: DataTypes.STRING(50),
    allowNull: false
  },
  entitas_id: {
    type: DataTypes.INTEGER,
    allowNull: true
  },
  detail: {
    type: DataTypes.TEXT,
    allowNull: true
  }
}, {
  tableName: 'log_aktivitas',
  timestamps: true,
  createdAt: 'waktu',
  updatedAt: false
});

module.exports = LogAktivitas;
