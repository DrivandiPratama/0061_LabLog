# LabLog

**Aplikasi Logbook Praktikum Mahasiswa Berbasis Android Menggunakan Jetpack Compose**

## 1. Deskripsi

LabLog merupakan aplikasi Android yang dikembangkan untuk membantu mahasiswa mencatat dan mengelola aktivitas praktikum secara digital. Aplikasi ini bertujuan agar catatan kegiatan praktikum dapat tersimpan secara terstruktur, terorganisasi, dan mudah ditemukan kembali.

LabLog memungkinkan mahasiswa mengelola mata praktikum, sesi pertemuan, catatan logbook, alat dan bahan, serta dokumentasi foto dalam satu aplikasi.

Aplikasi ini dikembangkan menggunakan arsitektur Model-View-ViewModel (MVVM) dengan integrasi REST API dan database PostgreSQL Cloud (Neon).

## 2. Tujuan Project

- Memudahkan mahasiswa dalam mencatat kegiatan praktikum secara digital.
- Mengelola data mata praktikum dan sesi praktikum secara terstruktur.
- Menyimpan tujuan praktikum, langkah kerja, hasil pengamatan, dan kesimpulan.
- Mengelola alat dan bahan yang digunakan dalam setiap sesi praktikum.
- Menyimpan dokumentasi foto kegiatan praktikum.
- Memudahkan pencarian kembali data dan catatan praktikum.
- Menjaga keamanan data praktikum berdasarkan kepemilikan akun pengguna.

## 3. Teknologi yang Digunakan

### 3.1 Mobile Application

- Kotlin
- Jetpack Compose
- Android Studio
- Material Design 3
- Navigation Compose
- Model-View-ViewModel (MVVM)
- Repository Pattern
- Retrofit
- OkHttp
- Gson Converter
- Kotlin Coroutines
- Preferences DataStore
- Android Photo Picker
- Internal Storage

### 3.2 Backend API

- Node.js
- Express.js
- PostgreSQL Cloud (Neon)
- Sequelize ORM
- REST API
- JSON
- JWT Authentication
- Access Token dan Refresh Token
- Bcrypt Password Hashing
- SHA-256 Refresh Token Hashing

### 3.3 Development Tools

- Android Studio
- Visual Studio Code
- Postman
- Neon Console
- Git
- GitHub

## 4. Fitur Aplikasi

| No. | Fitur | Status |
|---|---|---|
| 1 | Login dan Register | ✅ Selesai |
| 2 | Mata Praktikum | ✅ CRUDS selesai |
| 3 | Sesi Praktikum | ✅ CRUDS selesai |
| 4 | Logbook Praktikum | ✅ CRUDS selesai |
| 5 | Alat dan Bahan | ✅ CRUDS selesai |
| 6 | Dokumentasi Praktikum | ✅ CRUDS dan penyimpanan foto lokal selesai |
| 7 | Profil Pengguna | ✅ Selesai |
| 8 | Automatic Refresh Token | ✅ Selesai dan diuji |
| 9 | Logout dan pencabutan Refresh Token | ✅ Selesai dan diuji |

**Keterangan**

CRUDS merupakan Create, Read, Update, Delete, dan Search.

Seluruh fitur utama telah diintegrasikan dengan REST API. Data praktikum disimpan menggunakan PostgreSQL Cloud (Neon), sedangkan foto dokumentasi disimpan pada penyimpanan lokal perangkat Android dan metadata foto disimpan dalam database.

### 4.1 Autentikasi Pengguna

- Registrasi akun pengguna.
- Login menggunakan email dan password.
- Validasi kelengkapan data.
- Validasi konfirmasi password.
- Penyimpanan password menggunakan bcrypt pada backend.
- Autentikasi menggunakan JWT Access Token dan Refresh Token.
- Penyimpanan sesi pengguna menggunakan DataStore.
- Pembaruan Access Token secara otomatis.
- Logout dan pencabutan Refresh Token pada backend.

### 4.2 Mata Praktikum

- Menambahkan mata praktikum.
- Menampilkan daftar mata praktikum.
- Menampilkan detail mata praktikum.
- Mengubah data mata praktikum.
- Menghapus mata praktikum.
- Mencari mata praktikum berdasarkan nama.
- Validasi duplikasi nama mata praktikum.

### 4.3 Sesi Praktikum

- Menambahkan sesi praktikum.
- Menampilkan daftar sesi berdasarkan mata praktikum.
- Menampilkan informasi detail sesi praktikum.
- Mengubah dan menghapus sesi praktikum.
- Memilih nomor pertemuan 1–16 menggunakan dropdown.
- Memilih tanggal menggunakan Date Picker.
- Membatasi pemilihan tanggal agar tidak melebihi tanggal hari ini.
- Validasi duplikasi nomor pertemuan.
- Mengurutkan sesi berdasarkan nomor pertemuan.
- Mencari sesi berdasarkan judul atau nomor pertemuan.

### 4.4 Logbook Praktikum

- Menambahkan catatan kegiatan praktikum.
- Menampilkan daftar logbook berdasarkan sesi praktikum.
- Menampilkan detail catatan kegiatan.
- Mencatat judul kegiatan.
- Mencatat tujuan praktikum.
- Mencatat langkah kerja.
- Mencatat hasil pengamatan.
- Mencatat kesimpulan.
- Mengubah dan menghapus catatan logbook.
- Mencari catatan berdasarkan judul kegiatan.
- Mendukung lebih dari satu catatan logbook dalam satu sesi praktikum.

### 4.5 Alat dan Bahan

- Menambahkan data alat dan bahan.
- Menampilkan daftar alat dan bahan berdasarkan sesi praktikum.
- Mencatat nama, jenis, jumlah, dan keterangan.
- Memilih jenis perlengkapan berupa Alat atau Bahan.
- Mengubah dan menghapus data alat dan bahan.
- Mencari data berdasarkan nama atau jenis.
- Menampilkan jumlah data alat dan bahan.
- Menampilkan pesan validasi pada formulir.

### 4.6 Dokumentasi Praktikum

- Menambahkan dokumentasi berdasarkan logbook praktikum.
- Memilih foto dari galeri perangkat.
- Menampilkan pratinjau foto sebelum disimpan.
- Menyimpan foto pada penyimpanan internal aplikasi.
- Membuat nama dan lokasi file secara otomatis.
- Menyimpan metadata dokumentasi ke database.
- Menampilkan kembali foto dokumentasi.
- Memperbesar tampilan foto.
- Mengubah judul dan mengganti foto dokumentasi.
- Menghapus dokumentasi beserta salinan foto lokal.
- Mencari dokumentasi berdasarkan judul.

### 4.7 Profil Pengguna

- Menampilkan informasi profil pengguna.
- Menampilkan nama, email, dan role pengguna.
- Mengubah nama pengguna.
- Menyimpan perubahan profil ke database.
- Memperbarui nama pengguna pada halaman Home.
- Menyediakan fitur logout dengan dialog konfirmasi.

## 5. Progress Mingguan (Weekly Progress)

### Minggu 1 (18–20 November 2026)

- **Inisialisasi Project** — Membuat project awal LabLog menggunakan Android Studio.
- **Konfigurasi Project** — Mengatur package name aplikasi menjadi `com.example.lablog`.
- **Struktur Package** — Membuat struktur package awal untuk memisahkan bagian data, model, navigation, UI, dan ViewModel.
- **Pengujian Awal** — Menjalankan aplikasi pada emulator Android dan perangkat fisik.

**Status Minggu 1 — Selesai.**

### Minggu 2 (21–25 November 2026)

- **Antarmuka Login** — Membuat halaman Login menggunakan Jetpack Compose.
- **Antarmuka Register** — Membuat halaman Register dengan input nama lengkap, email, password, dan konfirmasi password.
- **Navigasi Autentikasi** — Mengimplementasikan Navigation Compose untuk perpindahan halaman Login dan Register.
- **Validasi Form** — Menambahkan validasi nama lengkap, email, password, dan konfirmasi password.
- **Pengujian Aplikasi** — Menguji tampilan, navigasi, dan validasi form pada perangkat Android.

**Status Minggu 2 — Selesai.**

### Minggu 3 (26 November–4 Desember 2026)

- **Inisialisasi Backend** — Membuat repository API LabLog secara terpisah.
- **Konfigurasi Backend** — Menyiapkan Node.js, Express.js, Sequelize, dan PostgreSQL Cloud Neon.
- **Autentikasi** — Mengimplementasikan Register, Login, Logout, Refresh Token, dan autentikasi JWT.
- **Keamanan Password** — Mengimplementasikan hashing password menggunakan bcrypt.
- **Pengelolaan Data** — Mengimplementasikan CRUD Mata Praktikum, Sesi Praktikum, Log Praktikum, Alat dan Bahan, serta Dokumentasi.
- **Profil Pengguna** — Mengimplementasikan pengambilan dan pembaruan nama pengguna.
- **Pencarian Dokumentasi** — Menambahkan pencarian dokumentasi berdasarkan judul.
- **Pengujian API** — Melakukan pengujian endpoint menggunakan Postman.

**Status Minggu 3 — Pengembangan fitur backend selesai, dilanjutkan evaluasi dan dokumentasi API.**

### Minggu 4 (14–20 Desember 2026)

- **Integrasi Retrofit** — Menghubungkan aplikasi Android dengan REST API menggunakan Retrofit.
- **Integrasi Autentikasi** — Mengintegrasikan API Login dan Register serta penyimpanan token JWT menggunakan DataStore.
- **Interceptor Autentikasi** — Menambahkan interceptor untuk mengirim token JWT pada request API yang membutuhkan autentikasi.
- **Fitur Mata Praktikum** — Mengimplementasikan CRUD Mata Praktikum serta menampilkan detail mata praktikum.
- **Fitur Sesi Praktikum** — Mengimplementasikan CRUD Sesi Praktikum, pilihan nomor pertemuan 1–16, dan pemilihan tanggal menggunakan Date Picker.
- **Validasi Sesi Praktikum** — Menambahkan validasi nomor pertemuan, tanggal, dan duplikasi pertemuan.
- **Fitur Log Praktikum** — Mengimplementasikan CRUD Log Praktikum yang terhubung dengan Sesi Praktikum melalui `id_sesi`.
- **Pengujian Aplikasi** — Menguji integrasi API, navigasi, serta fungsi CRUD Mata Praktikum, Sesi Praktikum, dan Log Praktikum.

**Status Minggu 4 — Integrasi API serta implementasi fitur Mata Praktikum, Sesi Praktikum, dan Log Praktikum selesai dan telah diuji.**

### Minggu 5 (21–27 Desember 2026)

- **Fitur Alat dan Bahan** — Mengimplementasikan CRUD alat dan bahan berdasarkan sesi praktikum.
- **Validasi Alat dan Bahan** — Menambahkan validasi nama, jenis, jumlah, dan pesan kesalahan pada formulir.
- **Fitur Dokumentasi** — Mengintegrasikan pengelolaan dokumentasi berdasarkan catatan logbook melalui `id_log`.
- **Pencarian Dokumentasi** — Mengimplementasikan pencarian dokumentasi berdasarkan judul.
- **Fitur Profil Pengguna** — Mengimplementasikan halaman profil, menampilkan informasi akun, serta memperbarui nama pengguna.
- **Manajemen Data Pengguna** — Menyimpan dan memperbarui nama pengguna menggunakan DataStore.
- **Pembaruan UI/UX** — Memperbarui tampilan halaman Login, Register, Home, Profil, Mata Praktikum, Sesi Praktikum, Logbook, Alat dan Bahan, serta Dokumentasi.
- **Pembaruan Tema** — Menyesuaikan warna, tipografi, ikon, dan komponen antarmuka menggunakan Material Design 3.
- **Penyempurnaan Navigasi** — Menyesuaikan alur navigasi antarhalaman berdasarkan hubungan data praktikum.
- **Penyempurnaan Dashboard** — Menyederhanakan menu utama dan memindahkan fitur logout ke halaman Profil.
- **Pengujian Aplikasi** — Menguji navigasi, validasi formulir, dan integrasi fitur dengan backend.

**Status Minggu 5 — Integrasi fitur utama dan pembaruan antarmuka selesai.**

### Minggu 6 (28–30 Desember 2026)

- **Evaluasi SRS** — Melakukan evaluasi kesesuaian implementasi aplikasi dengan kebutuhan fungsional dan nonfungsional pada dokumen Software Requirement Specification (SRS).
- **Pencarian Mata Praktikum** — Menambahkan pencarian berdasarkan nama mata praktikum.
- **Pencarian Sesi Praktikum** — Menambahkan pencarian berdasarkan judul sesi dan nomor pertemuan.
- **Pencarian Log Praktikum** — Menambahkan pencarian berdasarkan judul kegiatan.
- **Pencarian Alat dan Bahan** — Menambahkan pencarian berdasarkan nama dan jenis.
- **Reusable Component** — Membuat komponen pencarian bersama untuk mengurangi duplikasi kode.
- **Pemilihan Foto** — Mengimplementasikan pemilihan foto dari galeri menggunakan Android Photo Picker.
- **Penyimpanan Foto Lokal** — Mengimplementasikan penyimpanan foto pada penyimpanan internal aplikasi Android.
- **Preview Dokumentasi** — Menambahkan pratinjau foto sebelum disimpan dan fitur memperbesar foto.
- **Pengelolaan Dokumentasi** — Mengimplementasikan perubahan foto, penghapusan foto lokal, serta pengisian nama dan lokasi file secara otomatis.
- **Integrasi Logout** — Menghubungkan fitur logout Android dengan backend untuk mencabut Refresh Token dan menghapus sesi lokal.
- **Automatic Refresh Token** — Mengimplementasikan pembaruan Access Token secara otomatis menggunakan OkHttp Authenticator.
- **Manajemen Sesi** — Mengarahkan pengguna kembali ke halaman Login ketika Refresh Token sudah kedaluwarsa atau tidak valid.
- **Penanganan Koneksi** — Mempertahankan sesi pengguna ketika terjadi gangguan koneksi atau kesalahan internal server.
- **Refactoring RetrofitClient** — Menyederhanakan konfigurasi Retrofit dan mengurangi duplikasi kode.
- **Perbaikan Backend** — Membedakan respons HTTP 401 untuk token tidak valid dan HTTP 500 untuk kesalahan internal server.
- **Pengujian Autentikasi** — Melakukan pengujian integrasi autentikasi antara aplikasi Android, backend, dan database.

**Status Minggu 6 — Implementasi CRUDS, dokumentasi foto lokal, dan penyempurnaan autentikasi selesai.**

## 6. Hasil Pengujian Autentikasi

Pengujian dilakukan secara manual melalui aplikasi Android, backend Node.js, dan database PostgreSQL Cloud (Neon).

| No. | Skenario Pengujian | Hasil Pengujian | Status |
|---|---|---|---|
| 1 | Access Token kedaluwarsa | Pengguna tetap dapat mengakses data tanpa login ulang | ✅ Berhasil |
| 2 | Logout pengguna | Sesi lokal terhapus dan kolom `revoked_at` pada database terisi | ✅ Berhasil |
| 3 | Refresh Token kedaluwarsa | Pengguna otomatis kembali ke halaman Login | ✅ Berhasil |
| 4 | Koneksi backend terputus | Sesi tetap tersimpan dan pengguna dapat mencoba kembali setelah koneksi tersedia | ✅ Berhasil |

**Total pengujian autentikasi berhasil — 4 dari 4 skenario.**

## 7. Arsitektur Aplikasi

LabLog menggunakan arsitektur Model-View-ViewModel (MVVM) dengan Repository Pattern untuk memisahkan tanggung jawab antarmuka, pengelolaan data, dan logika aplikasi.

### 7.1 Struktur Package

| Package | Fungsi |
|---|---|
| `data` | Mengelola API Service, Repository, RetrofitClient, dan TokenManager |
| `model` | Mendefinisikan struktur data yang digunakan aplikasi |
| `navigation` | Mengatur navigasi dan perpindahan antarhalaman |
| `ui` | Menampung antarmuka utama aplikasi |
| `ui.auth` | Menampung halaman Login dan Register |
| `ui.theme` | Mengatur warna, tema, dan tipografi aplikasi |
| `viewmodel` | Mengelola logika aplikasi, validasi, dan UI State |

### 7.2 Alur Pengelolaan Data

1. Pengguna melakukan interaksi melalui halaman aplikasi.
2. ViewModel menerima tindakan pengguna dan melakukan validasi.
3. Repository meneruskan permintaan ke API Service.
4. Retrofit dan OkHttp mengirimkan permintaan ke backend.
5. Backend memvalidasi permintaan dan mengelola data pada database.
6. Backend mengembalikan respons dalam format JSON.
7. ViewModel memperbarui UI State berdasarkan hasil respons.
8. Jetpack Compose memperbarui tampilan sesuai perubahan state.

## 8. Database dan Penyimpanan Data

LabLog menggunakan PostgreSQL Cloud (Neon) sebagai database utama dengan Sequelize sebagai Object Relational Mapping (ORM).

### 8.1 Entitas Database

| No. | Entitas | Fungsi |
|---|---|---|
| 1 | Users | Menyimpan informasi akun pengguna |
| 2 | RefreshToken | Menyimpan hash refresh token dan status sesi pengguna |
| 3 | MataPraktikum | Menyimpan data mata praktikum |
| 4 | SesiPraktikum | Menyimpan data pertemuan praktikum |
| 5 | LogPraktikum | Menyimpan catatan kegiatan praktikum |
| 6 | AlatBahan | Menyimpan data alat dan bahan praktikum |
| 7 | Dokumentasi | Menyimpan metadata dokumentasi foto |

### 8.2 Relasi Database

- Satu pengguna dapat memiliki banyak mata praktikum.
- Satu pengguna dapat memiliki beberapa refresh token.
- Satu mata praktikum dapat memiliki banyak sesi praktikum.
- Satu sesi praktikum dapat memiliki banyak catatan logbook.
- Satu sesi praktikum dapat memiliki banyak data alat dan bahan.
- Satu catatan logbook dapat memiliki banyak dokumentasi.

### 8.3 Mekanisme Penyimpanan

| Jenis Data | Penyimpanan |
|---|---|
| Data pengguna | PostgreSQL Cloud |
| Data praktikum | PostgreSQL Cloud |
| Metadata dokumentasi | PostgreSQL Cloud |
| File foto dokumentasi | Internal Storage Android |
| Access Token | Preferences DataStore |
| Refresh Token pada Android | Preferences DataStore |
| Hash Refresh Token pada backend | PostgreSQL Cloud |
| Nama pengguna lokal | Preferences DataStore |

> Foto dokumentasi disimpan secara lokal pada perangkat Android. Foto tidak otomatis tersinkronisasi ke perangkat lain. Menghapus data aplikasi atau mencopot aplikasi akan menghapus salinan foto lokal.

## 9. Mekanisme Keamanan

LabLog menerapkan beberapa mekanisme keamanan dan pengelolaan sesi pengguna.

- Password pengguna disimpan dalam bentuk hash menggunakan bcrypt.
- Autentikasi menggunakan JWT Access Token dan Refresh Token.
- Refresh Token disimpan dalam bentuk hash SHA-256 pada database backend.
- Request API yang membutuhkan autentikasi menggunakan Bearer Token.
- Middleware backend melakukan verifikasi Access Token.
- Backend melakukan pemeriksaan kepemilikan data berdasarkan akun pengguna.
- Access Token diperbarui secara otomatis ketika kedaluwarsa selama Refresh Token masih valid.
- Refresh Token dicabut melalui backend ketika logout berhasil.
- Data sesi lokal dihapus ketika pengguna logout.
- Pengguna diarahkan kembali ke halaman Login ketika Refresh Token tidak valid atau kedaluwarsa.
- Pengguna diberikan dialog konfirmasi sebelum melakukan penghapusan data penting.

## 10. Panduan Penggunaan Aplikasi

### 10.1 Registrasi dan Login

1. Buka aplikasi LabLog.
2. Pilih menu Daftar apabila belum memiliki akun.
3. Masukkan nama lengkap, email, password, dan konfirmasi password.
4. Tekan tombol Daftar.
5. Setelah registrasi berhasil, login menggunakan akun yang telah terdaftar.

### 10.2 Mengelola Mata Praktikum

1. Pilih menu Buka Mata Praktikum pada halaman Home.
2. Tekan tombol Tambah Praktikum.
3. Masukkan nama mata praktikum.
4. Tekan tombol Simpan.
5. Pilih salah satu mata praktikum untuk melihat detail dan menu pengelolaan.

### 10.3 Mengelola Sesi Praktikum

1. Buka detail mata praktikum.
2. Pilih menu Sesi Praktikum.
3. Tekan tombol Tambah Sesi.
4. Masukkan judul sesi.
5. Pilih nomor pertemuan 1–16.
6. Pilih tanggal pelaksanaan praktikum.
7. Masukkan deskripsi apabila diperlukan.
8. Tekan tombol Simpan.

### 10.4 Mengelola Log Praktikum

1. Pilih menu Log Praktikum.
2. Pilih sesi praktikum yang diinginkan.
3. Tambahkan catatan kegiatan.
4. Masukkan judul kegiatan, tujuan, langkah kerja, hasil pengamatan, dan kesimpulan.
5. Tekan tombol Simpan.

### 10.5 Mengelola Alat dan Bahan

1. Pilih menu Alat dan Bahan.
2. Pilih sesi praktikum.
3. Tambahkan data alat atau bahan.
4. Masukkan nama, jenis, jumlah, dan keterangan apabila diperlukan.
5. Tekan tombol Simpan.

### 10.6 Mengelola Dokumentasi

1. Pilih menu Dokumentasi.
2. Pilih sesi praktikum.
3. Pilih catatan logbook yang ingin didokumentasikan.
4. Tekan tombol Tambah Dokumentasi.
5. Masukkan judul dokumentasi.
6. Pilih foto dari galeri perangkat.
7. Periksa pratinjau foto.
8. Tekan tombol Simpan.
9. Tekan foto yang telah tersimpan untuk melihat tampilan lebih besar.

### 10.7 Pencarian Data

Pengguna dapat menggunakan kolom pencarian pada setiap halaman pengelolaan data.

| Fitur | Kata Kunci Pencarian |
|---|---|
| Mata Praktikum | Nama mata praktikum |
| Sesi Praktikum | Judul sesi atau nomor pertemuan |
| Log Praktikum | Judul kegiatan |
| Alat dan Bahan | Nama atau jenis |
| Dokumentasi | Judul dokumentasi |

### 10.8 Mengelola Profil

1. Tekan ikon Profil pada halaman Home.
2. Lihat informasi akun pengguna.
3. Ubah nama pengguna apabila diperlukan.
4. Tekan tombol Simpan Perubahan.

### 10.9 Logout

1. Buka halaman Profil.
2. Tekan tombol Keluar dari Akun.
3. Konfirmasi logout.
4. Pengguna akan diarahkan kembali ke halaman Login.

## 11. Spesifikasi Minimum Aplikasi

| Komponen | Spesifikasi |
|---|---|
| Platform | Android |
| Minimum Android SDK | API 24 (Android 7.0) |
| Bahasa Pemrograman | Kotlin |
| UI Framework | Jetpack Compose |
| Arsitektur | MVVM |
| Backend | Node.js dan Express.js |
| Database | PostgreSQL Cloud (Neon) |
| Komunikasi | REST API dan JSON |
| Koneksi Internet | Diperlukan untuk mengakses backend |
| Penyimpanan Lokal | Diperlukan untuk menyimpan foto dokumentasi dan sesi pengguna |

## 12. Status Pengembangan

| No. | Tahapan Pengembangan | Status |
|---|---|---|
| 1 | Penyusunan Software Requirement Specification (SRS) | ✅ Selesai |
| 2 | Perancangan Database dan ERD | ✅ Selesai |
| 3 | Inisialisasi Project Android | ✅ Selesai |
| 4 | Pengembangan Backend REST API | ✅ Selesai |
| 5 | Implementasi Arsitektur MVVM | ✅ Selesai |
| 6 | Integrasi Android dengan Backend | ✅ Selesai |
| 7 | Implementasi Autentikasi JWT | ✅ Selesai |
| 8 | Implementasi CRUDS | ✅ Selesai |
| 9 | Implementasi Dokumentasi Foto Lokal | ✅ Selesai |
| 10 | Implementasi Profil Pengguna | ✅ Selesai |
| 11 | Penyempurnaan UI/UX | ✅ Selesai |
| 12 | Implementasi Automatic Refresh Token | ✅ Selesai |
| 13 | Pengujian Autentikasi dan Manajemen Sesi | ✅ Selesai |
| 14 | Dokumentasi Penggunaan Aplikasi | ✅ Selesai |
| 15 | Pengujian Akhir Keseluruhan Sistem | 🔄 Tahap evaluasi |

## 13. Pengembang

**Drivandi Pratama**  
NIM 20240140061  
Program Studi Teknologi Informasi  
Fakultas Teknik  
Universitas Muhammadiyah Yogyakarta  

**Mata Kuliah**  
Pengembangan Aplikasi Mobile (PAM)

**Tahun Pengembangan**  
2026

## 14. Repository

### Mobile Application

[GitHub - 0061_LabLog](https://github.com/DrivandiPratama/0061_LabLog)

### Backend API

[GitHub - 0061_API_LabLog](https://github.com/DrivandiPratama/0061_API_LabLog)

---

**LabLog — Aplikasi Logbook Praktikum Mahasiswa**

© 2026 Drivandi Pratama  
Universitas Muhammadiyah Yogyakarta
