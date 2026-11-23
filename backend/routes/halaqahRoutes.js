const express = require('express');
const router = express.Router();
const halaqahController = require('../controllers/halaqahController');
const { verifyToken, requireRole } = require('../middleware/auth');

router.get('/', verifyToken, halaqahController.getAllHalaqah);
router.get('/:id', verifyToken, halaqahController.getHalaqahById);
router.post('/', verifyToken, requireRole('ADMIN'), halaqahController.createHalaqah);
router.put('/:id', verifyToken, requireRole('ADMIN'), halaqahController.updateHalaqah);
router.delete('/:id', verifyToken, requireRole('ADMIN'), halaqahController.deleteHalaqah);
router.post('/:id/assign-santri', verifyToken, requireRole('ADMIN'), halaqahController.assignSantri);

module.exports = router;
