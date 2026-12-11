// 404 untuk route yang tidak terdaftar
exports.notFound = (req, res) => {
  res.status(404).json({
    success: false,
    message: `Endpoint ${req.method} ${req.originalUrl} tidak ditemukan`,
  });
};

// Penanganan error global (body JSON rusak, error Sequelize, error tak terduga)
// eslint-disable-next-line no-unused-vars
exports.errorHandler = (err, req, res, next) => {
  if (err.type === 'entity.parse.failed') {
    return res.status(400).json({ success: false, message: 'Format JSON pada body tidak valid' });
  }
  if (err.name === 'SequelizeValidationError' || err.name === 'SequelizeUniqueConstraintError') {
    return res.status(400).json({
      success: false,
      message: err.errors?.[0]?.message || 'Data tidak valid',
    });
  }
  if (err.name === 'SequelizeConnectionRefusedError' || err.name === 'SequelizeConnectionError') {
    return res.status(503).json({ success: false, message: 'Database tidak dapat dihubungi' });
  }
  console.error(err);
  res.status(err.status || 500).json({
    success: false,
    message: err.status ? err.message : 'Terjadi kesalahan pada server',
  });
};
