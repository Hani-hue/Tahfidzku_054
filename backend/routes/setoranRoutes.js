const express = require('express');
const router = express.Router();
const setoranController = require('../controllers/setoranController');
const { verifyToken, requireRole } = require('../middleware/auth');

router.get('/', verifyToken, setoranController.getAllSetoran);
router.get('/:id', verifyToken, setoranController.getSetoranById);
router.post('/', verifyToken, requireRole('USTADZ', 'ADMIN'), setoranController.createSetoran);
router.put('/:id', verifyToken, requireRole('USTADZ', 'ADMIN'), setoranController.updateSetoran);
router.delete('/:id', verifyToken, requireRole('USTADZ', 'ADMIN'), setoranController.deleteSetoran);

module.exports = router;
