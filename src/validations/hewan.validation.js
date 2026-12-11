const { body, param } = require('express-validator');

const STATUS = ['tersedia', 'terjual'];

exports.idParam = [
  param('id').isInt({ min: 1 }).withMessage('ID hewan harus berupa angka positif'),
];

exports.createHewan = [
  body('nama').trim().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .notEmpty().withMessage('Harga wajib diisi')
    .isInt({ gt: 0 }).withMessage('Harga harus berupa angka lebih dari 0')
    .toInt(),
  body('tanggal_lahir')
    .optional({ values: 'falsy' })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status').optional().isIn(STATUS).withMessage('Status harus tersedia atau terjual'),
];

exports.updateHewan = [
  ...exports.idParam,
  body('nama').optional().trim().notEmpty().withMessage('Nama hewan tidak boleh kosong'),
  body('jenis').optional().trim().notEmpty().withMessage('Jenis hewan tidak boleh kosong'),
  body('harga').optional().isInt({ gt: 0 }).withMessage('Harga harus berupa angka lebih dari 0').toInt(),
  body('tanggal_lahir')
    .optional({ values: 'falsy' })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status').optional().isIn(STATUS).withMessage('Status harus tersedia atau terjual'),
];
