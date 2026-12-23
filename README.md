# EduReg PPDB Online — Frontend Android (Jetpack Compose)

Frontend aplikasi Android untuk sistem **EduReg (Education Registration) PPDB Online** sesuai **SRS-EDUREG-v0.1**, disusun menggunakan pola arsitektur **Kotlin + Jetpack Compose + MVVM + Repository** dan terhubung ke REST API backend `0135_Edureg_PWS` (`/api/v1`).

## Struktur Project (`com.example.edureg`)

- `modeldata/` — Model data & DTO sesuai 14 tabel ERD & API EduReg
- `repositori/` — `ContainerApp.kt`, `AplikasiEduReg`, `SessionManager.kt`, `EduRegApiService.kt`, serta repository (`RepositoryAuth.kt`, `RepositoryInfoPpdb.kt`, `RepositoryPendaftaran.kt`, `RepositoryAdmin.kt`)
- `ui/theme/` — `Color.kt`, `Theme.kt`, `Type.kt`
- `view/` —
  - `controllNavigasi/PetaNavigasi.kt`
  - `route/` (`DestinasiNavigasi.kt`, `DestinasiHome.kt`, `DestinasiAuth.kt`, `DestinasiSiswa.kt`, `DestinasiEntryPendaftaran.kt`, `DestinasiBerkas.kt`, `DestinasiNotifikasi.kt`, `DestinasiChatbot.kt`, `DestinasiAdmin.kt`, `DestinasiDetailPendaftar.kt`, `DestinasiManajemenAdmin.kt`)
  - `EduRegTopAppBar.kt` & komponen UI bersama
  - `HalamanHome.kt`, `HalamanAuth.kt`, `HalamanSiswa.kt`, `HalamanEntryPendaftaran.kt`, `HalamanBerkas.kt`, `HalamanNotifikasi.kt`, `HalamanChatbot.kt`, `HalamanAdmin.kt`, `HalamanDetailPendaftar.kt`, `HalamanManajemenAdmin.kt`
- `viewmodel/` — `PenyediaViewModel.kt` dan seluruh ViewModel layar
- `MainActivity.kt`

## Koneksi ke Backend (`0135_Edureg_PWS`)

1. Jalankan backend di `C:\Users\LOQ\.gemini\antigravity\scratch\0135_Edureg_PWS` (`npm run seed` lalu `npm run dev` pada port `3000`).
2. Pada Emulator Android, aplikasi otomatis memakai `http://10.0.2.2:3000/api/v1/`.
3. Jika menggunakan HP fisik, tekan ikon **Pengaturan Server** di pojok kanan atas Halaman Utama lalu masukkan IP LAN PC Anda (contoh: `http://192.168.1.10:3000/api/v1/`).
