# TernakKU — RESTful Backend

Express + Sequelize + MySQL, diamankan dengan JWT.

## Menjalankan
1. Jalankan MySQL (mis. XAMPP) dan buat database: `CREATE DATABASE ternak;`
2. Sesuaikan `.env` (DB_NAME, DB_USER, DB_PASSWORD, PORT, JWT_SECRET).
3. `npm install`
4. `npm run dev` (atau `npm start`). Tabel `Accounts` dan `Hewans` dibuat otomatis oleh `sequelize.sync()`.
5. Cek: `GET http://localhost:3000/health`

## Endpoint (`/api/v1`)
| Method | Path | Auth | Keterangan |
|---|---|---|---|
| POST | /auth/register | - | `{ username, email, password }` |
| POST | /auth/login | - | `{ email, password }` → `{ token, user }` |
| GET | /hewan | Bearer | Daftar hewan |
| GET | /hewan/:id | Bearer | Detail hewan |
| POST | /hewan | Bearer | `{ nama, jenis, tanggal_lahir?, harga, status? }` |
| PUT | /hewan/:id | Bearer | Field yang ingin diubah |
| DELETE | /hewan/:id | Bearer | Hapus hewan |

## Penanganan error
- 400 validasi (express-validator) → `{ success:false, message, errors[] }`
- 400 body JSON rusak, 401 token tidak ada, 403 token tidak valid/kadaluarsa
- 404 data/endpoint tidak ditemukan, 503 database tidak terhubung, 500 error lain
