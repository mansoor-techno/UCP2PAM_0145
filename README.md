# TernakKU — Aplikasi Mobile (Kotlin, Jetpack Compose)

Aplikasi manajemen katalog ternak yang terhubung ke RESTful API Node.js/Express + MySQL
(source backend ada di branch `backend`).

## Fitur
- **Login & Register** — autentikasi JWT. Token disimpan di DataStore (auto-login).
- **Authorization** — `AuthInterceptor` menambahkan `Authorization: Bearer <token>` ke setiap request `/hewan`.
  Jika server membalas 401/403 (token kadaluarsa/tidak valid), sesi dihapus dan pengguna diarahkan ke Login.
- **CRUDS Hewan** — Create, Read (daftar & detail), Update, Delete, dan **Search** (nama/jenis) + filter status.
- **Penanganan error** — validasi form sesuai aturan backend, pesan error dari server ditampilkan,
  timeout / server mati / tanpa koneksi ditangani (`util/Resource.kt`).

## Arsitektur (MVVM + Navigation Compose)
```
data/
  model/        AuthModels, HewanModels (DTO)
  remote/       ApiService (Retrofit), RetrofitClient, AuthInterceptor
  local/        TokenManager (DataStore)
  repository/   AuthRepository, HewanRepository
ui/
  viewmodel/    Session, Login, Register, HewanList, HewanDetail, HewanForm + AppViewModelProvider
  screens/      LoginScreen, RegisterScreen, HewanListScreen, HewanDetailScreen, HewanFormScreen
  navigation/   Routes, TernakNavGraph (NavHost)
  components/   komponen UI umum
AppContainer.kt  dependency injection manual
```
Alur data: **Screen → ViewModel → Repository → ApiService → Backend**, state dikembalikan lewat `StateFlow`/Compose state.

## Menjalankan
1. Jalankan backend (branch `backend`): MySQL aktif, `npm install`, `npm run dev` (port 3000).
2. Buka project ini di Android Studio, jalankan di **emulator**.
   `BASE_URL` = `http://10.0.2.2:3000/api/v1/` (lihat `app/build.gradle.kts`).
   Untuk HP fisik, ganti dengan IP laptop di jaringan yang sama.
3. Daftar akun di aplikasi, lalu login.
