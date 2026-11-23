const express = require('express');
const router = express.Router();

const authRoutes = require('./authRoutes');
const santriRoutes = require('./santriRoutes');
const ustadzRoutes = require('./ustadzRoutes');
const halaqahRoutes = require('./halaqahRoutes');
const setoranRoutes = require('./setoranRoutes');
const targetRoutes = require('./targetRoutes');
const kehadiranRoutes = require('./kehadiranRoutes');
const progressRoutes = require('./progressRoutes');
const laporanRoutes = require('./laporanRoutes');
const kodeUndanganRoutes = require('./kodeUndanganRoutes');
const penggunaRoutes = require('./penggunaRoutes');
const surahRoutes = require('./surahRoutes');

router.use('/auth', authRoutes);
router.use('/santri', santriRoutes);
router.use('/ustadz', ustadzRoutes);
router.use('/halaqah', halaqahRoutes);
router.use('/setoran', setoranRoutes);
router.use('/target', targetRoutes);
router.use('/kehadiran', kehadiranRoutes);
router.use('/progress', progressRoutes);
router.use('/laporan', laporanRoutes);
router.use('/kode-undangan', kodeUndanganRoutes);
router.use('/pengguna', penggunaRoutes);
router.use('/surah', surahRoutes);

module.exports = router;
