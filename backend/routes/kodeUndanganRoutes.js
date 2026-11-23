const express = require('express');
const router = express.Router();
const kodeUndanganController = require('../controllers/kodeUndanganController');
const { verifyToken, requireRole } = require('../middleware/auth');

router.get('/', verifyToken, requireRole('ADMIN'), kodeUndanganController.getAllKodeUndangan);
router.post('/', verifyToken, requireRole('ADMIN'), kodeUndanganController.createKodeUndangan);
router.delete('/:id', verifyToken, requireRole('ADMIN'), kodeUndanganController.revokeKodeUndangan);
router.post('/tambah-anak', verifyToken, requireRole('WALI'), kodeUndanganController.tambahAnakWali);

module.exports = router;
