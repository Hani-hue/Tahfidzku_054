const express = require('express');
const router = express.Router();
const surahController = require('../controllers/surahController');

router.get('/', surahController.getAllSurah);
router.get('/:nomor', surahController.getSurahByNomor);

module.exports = router;
