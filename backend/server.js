const express = require('express');
const cors = require('cors');
require('dotenv').config();

const { sequelize } = require('./models');
const apiRoutes = require('./routes');

const app = express();
const PORT = process.env.PORT || 5000;

// Middleware
app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// Request Logger sederhana
app.use((req, res, next) => {
  console.log(`[${new Date().toISOString()}] ${req.method} ${req.url}`);
  next();
});

// Health check endpoint
app.get('/api/health', (req, res) => {
  res.json({
    status: 'OK',
    app: 'Tahfidzku REST API Server',
    version: '1.0.0',
    timestamp: new Date()
  });
});

// Mount Routes
app.use('/api', apiRoutes);

// 404 Handler
app.use((req, res) => {
  res.status(404).json({ success: false, message: `Rute ${req.originalUrl} tidak ditemukan` });
});

// Global Error Handler
app.use((err, req, res, next) => {
  console.error('Unhandled Server Error:', err);
  res.status(err.status || 500).json({
    success: false,
    message: err.message || 'Terjadi kesalahan internal pada server'
  });
});

// Start Server
async function startServer() {
  try {
    await sequelize.authenticate();
    console.log('✅ Koneksi MySQL berhasil terhubung.');
    app.listen(PORT, '0.0.0.0', () => {
      console.log(`🚀 Tahfidzku REST API berjalan di http://localhost:${PORT}`);
      console.log(`📱 Untuk Android Emulator gunakan: http://10.0.2.2:${PORT}/api`);
    });
  } catch (error) {
    console.error('❌ Gagal menghubungkan ke basis data MySQL:', error.message);
    console.log('⚠️ Pastikan MySQL aktif (misalnya melalui XAMPP atau Laragon).');
    app.listen(PORT, '0.0.0.0', () => {
      console.log(`🚀 Tahfidzku REST API berjalan di http://localhost:${PORT} (Menunggu koneksi DB)`);
    });
  }
}

startServer();
