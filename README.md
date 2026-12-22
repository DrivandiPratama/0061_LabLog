# LabLog

**Aplikasi Logbook Praktikum Mahasiswa Berbasis Android Menggunakan Jetpack Compose**

## 1. Deskripsi

LabLog merupakan aplikasi Android yang dikembangkan untuk membantu mahasiswa mencatat dan mengelola aktivitas praktikum secara digital. Aplikasi ini bertujuan agar catatan kegiatan praktikum dapat tersimpan secara terstruktur dan mudah ditemukan kembali.

## 2. Tujuan Project

- Memudahkan mahasiswa mencatat kegiatan praktikum.
- Mengelola data mata praktikum dan sesi praktikum.
- Menyimpan hasil pengamatan dan kesimpulan praktikum.
- Mengelola alat, bahan, dan dokumentasi praktikum.

## 3. Teknologi yang Digunakan

**Mobile Application:**
- Kotlin
- Jetpack Compose
- Android Studio
- Navigation Compose
- MVVM

**Backend API:**
- Node.js
- Express.js
- PostgreSQL Cloud (Neon)
- REST API dan JSON
- JWT Authentication
- Sequelize ORM

## 4. Fitur Aplikasi

| No. | Fitur | Status |
|---|---|---|
| 1 | Login dan Register | UI selesai, API selesai |
| 2 | Mata Praktikum | Backend selesai |
| 3 | Sesi Praktikum | Backend selesai |
| 4 | Logbook Praktikum | Backend selesai |
| 5 | Alat dan Bahan | Backend selesai |
| 6 | Dokumentasi Praktikum | Backend CRUD dan pencarian selesai |
| 7 | Profil Pengguna | Backend selesai |

**Catatan:** Fitur backend telah dibuat dan diuji menggunakan Postman. Integrasi seluruh fitur dengan aplikasi Android masih dalam tahap pengembangan.

## 5. Progress Mingguan (Weekly Progress)

### Minggu 1 (18–20 November 2026)

- **Inisialisasi Project:** Membuat project awal LabLog menggunakan Android Studio.
- **Konfigurasi Project:** Mengatur package name aplikasi menjadi `com.example.lablog`.
- **Struktur Package:** Membuat struktur package awal untuk memisahkan bagian data, model, navigation, UI, dan ViewModel.
- **Pengujian Awal:** Menjalankan aplikasi pada emulator Android dan perangkat fisik.

### Minggu 2 (21–25 November 2026)

- **Antarmuka Login:** Membuat halaman Login menggunakan Jetpack Compose.
- **Antarmuka Register:** Membuat halaman Register dengan input nama lengkap, email, password, dan konfirmasi password.
- **Navigasi Autentikasi:** Mengimplementasikan Navigation Compose untuk perpindahan halaman Login dan Register.
- **Validasi Form:** Menambahkan validasi nama lengkap, email, password, dan konfirmasi password.
- **Pengujian Aplikasi:** Menguji tampilan, navigasi, dan validasi form pada perangkat Android.

**Status Minggu 2: Selesai.**

### Minggu 3 (26 November–4 Desember 2026)

- **Inisialisasi Backend:** Membuat repository API LabLog secara terpisah.
- **Konfigurasi Backend:** Menyiapkan Node.js, Express.js, Sequelize, dan PostgreSQL Cloud Neon.
- **Autentikasi:** Mengimplementasikan Register, Login, Logout, Refresh Token, dan autentikasi JWT.
- **Pengelolaan Data:** Mengimplementasikan CRUD Mata Praktikum, Sesi Praktikum, Log Praktikum, Alat dan Bahan, serta Dokumentasi.
- **Profil Pengguna:** Mengimplementasikan pengambilan dan pembaruan nama pengguna.
- **Pencarian Dokumentasi:** Menambahkan pencarian dokumentasi berdasarkan judul.
- **Pengujian API:** Melakukan pengujian endpoint menggunakan Postman.

**Status Minggu 3: Pengembangan fitur backend selesai, dilanjutkan evaluasi dan dokumentasi API.**

### Minggu 4 (14–20 Desember 2026)

- **Integrasi Retrofit:** Menghubungkan aplikasi Android dengan REST API menggunakan Retrofit.
- **Integrasi Autentikasi:** Mengintegrasikan API Login dan Register serta penyimpanan token JWT menggunakan DataStore.
- **Interceptor Autentikasi:** Menambahkan interceptor untuk mengirim token JWT pada request API yang membutuhkan autentikasi.
- **Fitur Mata Praktikum:** Mengimplementasikan CRUD Mata Praktikum serta menampilkan detail mata praktikum.
- **Fitur Sesi Praktikum:** Mengimplementasikan CRUD Sesi Praktikum, pilihan nomor pertemuan 1–16, dan pemilihan tanggal menggunakan Date Picker.
- **Fitur Log Praktikum:** Mengimplementasikan CRUD Log Praktikum yang terhubung dengan Sesi Praktikum melalui `id_sesi`.
- **Pengujian Aplikasi:** Menguji integrasi API, navigasi, serta fungsi CRUD Mata Praktikum, Sesi Praktikum, dan Log Praktikum.

**Status Minggu 4: Integrasi API serta implementasi fitur Mata Praktikum, Sesi Praktikum, dan Log Praktikum selesai dan telah diuji.**
## 6. Pengembang

**Drivandi Pratama**  
Program Studi Teknologi Informasi  
Universitas Muhammadiyah Yogyakarta

## 7. Repository

**Mobile Repository:**  
[GitHub - 0061_LabLog](https://github.com/DrivandiPratama/0061_LabLog)

**API Repository:**  
[Github - 0061_API_LabLog](https://github.com/DrivandiPratama/0061_API_LabLog.git)

