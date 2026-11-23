const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const Surah = sequelize.define('Surah', {
  nomor: {
    type: DataTypes.INTEGER,
    primaryKey: true
  },
  nama_arab: {
    type: DataTypes.STRING(100),
    allowNull: false
  },
  nama_latin: {
    type: DataTypes.STRING(100),
    allowNull: false
  },
  jumlah_ayat: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  juz_awal: {
    type: DataTypes.INTEGER,
    allowNull: false
  }
}, {
  tableName: 'surah',
  timestamps: false
});

module.exports = Surah;
