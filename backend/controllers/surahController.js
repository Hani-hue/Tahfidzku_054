const { Surah } = require('../models');

exports.getAllSurah = async (req, res) => {
  try {
    const surahs = await Surah.findAll({
      order: [['nomor', 'ASC']]
    });
    return res.json({ success: true, data: surahs });
  } catch (error) {
    console.error('getAllSurah error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memuat data surah Al-Qur\'an' });
  }
};

exports.getSurahByNomor = async (req, res) => {
  try {
    const { nomor } = req.params;
    const surah = await Surah.findByPk(nomor);
    if (!surah) {
      return res.status(404).json({ success: false, message: 'Surah tidak ditemukan' });
    }
    return res.json({ success: true, data: surah });
  } catch (error) {
    console.error('getSurahByNomor error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memuat detail surah' });
  }
};
