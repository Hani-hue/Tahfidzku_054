const express = require('express');
const router = express.Router();
const penggunaController = require('../controllers/penggunaController');
const { verifyToken, requireRole } = require('../middleware/auth');

router.post('/:id/reset-sandi', verifyToken, requireRole('ADMIN'), penggunaController.resetPassword);
router.put('/:id/status', verifyToken, requireRole('ADMIN'), penggunaController.updateStatus);

module.exports = router;
