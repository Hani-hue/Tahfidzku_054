const express = require('express');
const router = express.Router();
const santriController = require('../controllers/santriController');
const { verifyToken, requireRole } = require('../middleware/auth');

router.get('/', verifyToken, santriController.getAllSantri);
router.get('/:id', verifyToken, santriController.getSantriById);
router.post('/', verifyToken, requireRole('ADMIN'), santriController.createSantri);
router.put('/:id', verifyToken, requireRole('ADMIN'), santriController.updateSantri);
router.delete('/:id', verifyToken, requireRole('ADMIN'), santriController.deleteSantri);
router.post('/import-csv', verifyToken, requireRole('ADMIN'), santriController.importCsvSantri);

module.exports = router;
