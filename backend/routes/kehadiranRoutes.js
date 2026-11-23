const express = require('express');
const router = express.Router();
const kehadiranController = require('../controllers/kehadiranController');
const { verifyToken, requireRole } = require('../middleware/auth');

router.get('/', verifyToken, kehadiranController.getAllKehadiran);
router.get('/rekap', verifyToken, kehadiranController.getRekapKehadiran);
router.post('/', verifyToken, requireRole('USTADZ', 'ADMIN'), kehadiranController.createKehadiran);
router.post('/batch', verifyToken, requireRole('USTADZ', 'ADMIN'), kehadiranController.createBatchKehadiran);
router.put('/:id', verifyToken, requireRole('USTADZ', 'ADMIN'), kehadiranController.updateKehadiran);
router.delete('/:id', verifyToken, requireRole('USTADZ', 'ADMIN'), kehadiranController.deleteKehadiran);

module.exports = router;
