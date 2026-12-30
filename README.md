# EduReg PPDB Online — Frontend Android (Jetpack Compose)

Frontend aplikasi Android untuk sistem **EduReg (Education Registration) PPDB Online** sesuai `SRS-EDUREG-v0.1`, disusun menggunakan pola arsitektur **Kotlin + Jetpack Compose + MVVM + Repository** dan terhubung ke REST API backend `0135_Edureg_PWS` (`/api/v1`).

## Struktur Project (`com.example.edureg`)

- **`modeldata/`** — Model data & DTO sesuai 14 tabel ERD & API EduReg
- **`repositori/`** — `ContainerApp.kt`, `AplikasiEduReg`, `SessionManager.kt`, `EduRegApiService.kt`, serta repository (`RepositoryAuth.kt`, `RepositoryInfoPpdb.kt`, `RepositoryPendaftaran.kt`, `RepositoryAdmin.kt`)
- **`ui/theme/`** — `Color.kt`, `Theme.kt`, `Type.kt`
- **`view/`** —
  - `controllNavigasi/PetaNavigasi.kt`
  - `route/` (`DestinasiNavigasi.kt`, `DestinasiHome.kt`, `DestinasiAuth.kt`, `DestinasiSiswa.kt`, `DestinasiEntryPendaftaran.kt`, `DestinasiBerkas.kt`, `DestinasiNotifikasi.kt`, `DestinasiChatbot.kt`, `DestinasiAdmin.kt`, `DestinasiDetailPendaftar.kt`, `DestinasiManajemenAdmin.kt`)
  - `EduRegTopAppBar.kt` & komponen UI bersama
  - `HalamanHome.kt`, `HalamanAuth.kt`, `HalamanSiswa.kt`, `HalamanEntryPendaftaran.kt`, `HalamanBerkas.kt`, `HalamanNotifikasi.kt`, `HalamanChatbot.kt`, `HalamanAdmin.kt`, `HalamanDetailPendaftar.kt`, `HalamanManajemenAdmin.kt`
- **`viewmodel/`** — `PenyediaViewModel.kt` dan seluruh ViewModel layar
- **`MainActivity.kt`**

## Koneksi ke Backend (`0135_Edureg_PWS`)

1. Jalankan backend di `C:\Users\LOQ\.gemini\antigravity\scratch\0135_Edureg_PWS` (`npm run seed` lalu `npm run dev` pada port `3000`).
2. Pada Emulator Android, aplikasi otomatis memakai `http://10.0.2.2:3000/api/v1/`.
3. Jika menggunakan HP fisik, tekan ikon **Pengaturan Server** di pojok kanan atas Halaman Utama lalu masukkan IP LAN PC Anda (contoh: `http://192.168.1.10:3000/api/v1/`).

## Progress Harian (Daily Progress)

Berikut adalah linimasa pengembangan proyek **EduReg** yang direkonstruksi secara riil berdasarkan riwayat git commit:

* **Hari 1 (23 Desember 2026) — Inisialisasi Repositori (`6ca4be8`):** Menambahkan file `.gitignore` dan dokumentasi awal `README.md`.
* **Hari 2 (25 Desember 2026) — Konfigurasi Gradle Wrapper (`dd24199`):** Menyiapkan skrip dan properti Gradle wrapper untuk membangun proyek Android Studio.
* **Hari 3 (26 Desember 2026) — Konfigurasi Root Build (`e8ca7eb`):** Mengatur konfigurasi root Gradle build dan `settings.gradle`.
* **Hari 4 (27 Desember 2026) — Version Catalog Dependencies (`410bd52`):** Menambahkan daftar dependensi terpusat melalui version catalog.
* **Hari 5 (28 Desember 2026) — Modul App & Integrasi Firebase (`f1031f4`):** Konfigurasi build pada modul `app` serta integrasi Firebase `google-services`.
* **Hari 6 (30 Desember 2026) — Implementasi Fitur Utama Aplikasi:**
  * **Setup Manifest, Resource & Tema (`e5690cf`, `e66318e`, `8a7dc55`, `53796e1`, `f510315`, `dbd70b0`):** Konfigurasi izin `AndroidManifest` dan layanan FCM, aturan XML backup/extraction/`FileProvider`, warna/dimensi/string/tema, aset drawable & launcher icon mipmap, serta tema Material 3.
  * **Model Data & Entity Offline (`290a3e0`, `3b9840f`, `bf8c1ad`, `2c3a783`, `944acb7`):** Pembuatan model autentikasi, info & jalur PPDB, pendaftaran & dokumen, manajemen & laporan admin, serta entitas Room untuk draf offline.
  * **Repository, Database & Jaringan (`fe6f44d`, `06cef5e`, `a7d92f5`, `5aed8a5`, `6a917eb`, `fb7e1bd`, `0ab3489`, `87cd1b6`, `9aff4ca`):** Implementasi `SessionManager`, Room database draf offline, Retrofit API service, dependency container (dengan fallback emulator), repositori auth/info publik/pendaftaran/admin, dan layanan push notification FCM.
  * **Routing & Navigasi (`6eb75a4`, `b813f3d`, `bbaa45e`):** Penambahan destinasi dasar, onboarding, beranda, autentikasi, portal siswa, formulir, berkas, notifikasi, chatbot, serta halaman admin, detail, dan manajemen.
  * **ViewModel & Logika Bisnis (`c57c0be`, `09de073`, `c73e294`, `9dbf528`, `24fe752`, `ae96cf1`, `8ebc21e`, `f622b62`, `39b6331`, `ee6a1ec`):** Pembuatan `HomeViewModel`, `AuthViewModel` (OTP & validasi), `SiswaViewModel`, `EntryPendaftaranViewModel`, `BerkasViewModel` (upload & kompresi), `NotifikasiViewModel`, `ChatbotViewModel`, `AdminViewModel` (dashboard, cek QR, seleksi), `DetailPendaftarViewModel`, `ManajemenAdminViewModel`, dan factory `PenyediaViewModel`.
  * **Antarmuka Pengguna (UI) & Entry Point (`dbff3be`, `92a61f2`, `7ff4eb4`, `2f76ef0`, `a3facee`, `b9e18d0`, `d72f84c`):** Pembuatan `EduRegTopAppBar` & komponen reusable, layar onboarding & beranda publik, autentikasi OTP, portal siswa 5 tab, formulir pendaftaran 4 langkah & unggah berkas, layar notifikasi/chatbot/admin dengan QR scanner, serta integrasi `PetaNavigasi` dan `MainActivity` dengan inisialisasi FCM.
