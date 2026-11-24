const express = require('express');
const cors = require('cors');
const mysql = require('mysql2/promise');
require('dotenv').config();

const { sequelize } = require('./models');
const apiRoutes = require('./routes');

async function ensureDatabaseExists() {
  const dbName = process.env.DB_NAME || 'tahfidzku_db';
  const host = process.env.DB_HOST || '127.0.0.1';
  const port = process.env.DB_PORT || 3306;
  const user = process.env.DB_USER || 'root';
  const password = process.env.DB_PASS || '';

  try {
    const connection = await mysql.createConnection({ host, port, user, password });
    await connection.query(`CREATE DATABASE IF NOT EXISTS \`${dbName}\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`);
    await connection.end();
  } catch (err) {
    // Abaikan jika sudah ada
  }
}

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
    await ensureDatabaseExists();
    await sequelize.authenticate();
    await sequelize.sync({ alter: true });
    console.log('✅ Koneksi MySQL berhasil terhubung dan skema tersinkronisasi.');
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
