const express = require('express');
const router = express.Router();
const targetController = require('../controllers/targetController');
const { verifyToken, requireRole } = require('../middleware/auth');

router.get('/', verifyToken, targetController.getAllTarget);
router.post('/', verifyToken, requireRole('ADMIN', 'USTADZ'), targetController.createTarget);
router.put('/:id', verifyToken, requireRole('ADMIN', 'USTADZ'), targetController.updateTarget);
router.delete('/:id', verifyToken, requireRole('ADMIN', 'USTADZ'), targetController.deleteTarget);

module.exports = router;
