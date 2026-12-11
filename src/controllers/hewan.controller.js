const HewanService = require('../services/hewan.service');

// Hanya field yang dikenal yang diteruskan ke database (mencegah mass-assignment id/createdAt)
const pick = (body) => {
  const out = {};
  for (const key of ['nama', 'jenis', 'harga', 'status']) {
    if (body[key] !== undefined) out[key] = body[key];
  }
  if (body.tanggal_lahir !== undefined) out.tanggal_lahir = body.tanggal_lahir || null;
  return out;
};

exports.getMany = async (req, res) => {
  try {
    const data = await HewanService.getAll();
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

exports.getOne = async (req, res) => {
  try {
    const data = await HewanService.getById(req.params.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    res.status(404).json({ success: false, message: err.message });
  }
};

exports.create = async (req, res) => {
  try {
    const data = await HewanService.create(pick(req.body));
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (err) {
    res.status(400).json({ success: false, message: err.message });
  }
};

exports.update = async (req, res) => {
  try {
    const data = await HewanService.update(req.params.id, pick(req.body));
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (err) {
    res.status(err.message === 'Hewan tidak ditemukan' ? 404 : 400).json({ success: false, message: err.message });
  }
};

exports.remove = async (req, res) => {
  try {
    const result = await HewanService.delete(req.params.id);
    res.json({ success: true, ...result });
  } catch (err) {
    res.status(err.message === 'Hewan tidak ditemukan' ? 404 : 400).json({ success: false, message: err.message });
  }
};