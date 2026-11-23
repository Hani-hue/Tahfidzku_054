const express = require('express');
const router = express.Router();
const authController = require('../controllers/authController');
const { verifyToken } = require('../middleware/auth');

router.post('/login', authController.login);
router.post('/refresh', authController.refresh);
router.post('/logout', verifyToken, authController.logout);
router.post('/register-wali', authController.registerWali);
router.put('/password', verifyToken, authController.changePassword);

module.exports = router;
