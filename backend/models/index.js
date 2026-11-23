const sequelize = require('../config/database');
const User = require('./User');
const Santri = require('./Santri');
const Ustadz = require('./Ustadz');
const Halaqah = require('./Halaqah');
const Wali = require('./Wali');
const WaliSantri = require('./WaliSantri');
const KodeUndangan = require('./KodeUndangan');
const RefreshToken = require('./RefreshToken');
const Surah = require('./Surah');
const Setoran = require('./Setoran');
const Target = require('./Target');
const Kehadiran = require('./Kehadiran');
const LogAktivitas = require('./LogAktivitas');

// Relasi User dengan profil
User.hasOne(Santri, { foreignKey: 'pengguna_id', as: 'santri' });
Santri.belongsTo(User, { foreignKey: 'pengguna_id', as: 'user' });

User.hasOne(Ustadz, { foreignKey: 'pengguna_id', as: 'ustadz' });
Ustadz.belongsTo(User, { foreignKey: 'pengguna_id', as: 'user' });

User.hasOne(Wali, { foreignKey: 'pengguna_id', as: 'wali' });
Wali.belongsTo(User, { foreignKey: 'pengguna_id', as: 'user' });

User.hasMany(RefreshToken, { foreignKey: 'pengguna_id', as: 'refresh_tokens' });
RefreshToken.belongsTo(User, { foreignKey: 'pengguna_id', as: 'user' });

// Relasi Halaqah dengan Ustadz & Santri
Halaqah.belongsTo(Ustadz, { foreignKey: 'ustadz_id', as: 'ustadz' });
Ustadz.hasMany(Halaqah, { foreignKey: 'ustadz_id', as: 'halaqah' });

Halaqah.hasMany(Santri, { foreignKey: 'halaqah_id', as: 'santri' });
Santri.belongsTo(Halaqah, { foreignKey: 'halaqah_id', as: 'halaqah' });

// Relasi Wali & Santri (Many-to-Many via WaliSantri)
Wali.belongsToMany(Santri, { through: WaliSantri, foreignKey: 'wali_id', otherKey: 'santri_id', as: 'anak' });
Santri.belongsToMany(Wali, { through: WaliSantri, foreignKey: 'santri_id', otherKey: 'wali_id', as: 'wali_list' });

WaliSantri.belongsTo(Wali, { foreignKey: 'wali_id', as: 'wali' });
WaliSantri.belongsTo(Santri, { foreignKey: 'santri_id', as: 'santri' });

// Relasi KodeUndangan
Santri.hasMany(KodeUndangan, { foreignKey: 'santri_id', as: 'kode_undangan' });
KodeUndangan.belongsTo(Santri, { foreignKey: 'santri_id', as: 'santri' });

// Relasi Setoran
Santri.hasMany(Setoran, { foreignKey: 'santri_id', as: 'setoran' });
Setoran.belongsTo(Santri, { foreignKey: 'santri_id', as: 'santri' });

Ustadz.hasMany(Setoran, { foreignKey: 'ustadz_id', as: 'setoran' });
Setoran.belongsTo(Ustadz, { foreignKey: 'ustadz_id', as: 'ustadz' });

Setoran.belongsTo(Surah, { foreignKey: 'surah_awal', as: 'surah_awal_ref' });
Setoran.belongsTo(Surah, { foreignKey: 'surah_akhir', as: 'surah_akhir_ref' });

// Relasi Kehadiran
Santri.hasMany(Kehadiran, { foreignKey: 'santri_id', as: 'kehadiran' });
Kehadiran.belongsTo(Santri, { foreignKey: 'santri_id', as: 'santri' });

Halaqah.hasMany(Kehadiran, { foreignKey: 'halaqah_id', as: 'kehadiran' });
Kehadiran.belongsTo(Halaqah, { foreignKey: 'halaqah_id', as: 'halaqah' });

module.exports = {
  sequelize,
  User,
  Santri,
  Ustadz,
  Halaqah,
  Wali,
  WaliSantri,
  KodeUndangan,
  RefreshToken,
  Surah,
  Setoran,
  Target,
  Kehadiran,
  LogAktivitas
};
