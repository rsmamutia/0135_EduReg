package com.example.edureg.modeldata

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entitas Room untuk menyimpan draft formulir pendaftaran secara lokal (SRS 4.3 & NFR-SAFE-2)
 * agar data calon siswa tidak hilang saat aplikasi tertutup atau koneksi terputus.
 */
@Entity(tableName = "draft_pendaftaran")
data class DraftPendaftaranEntity(
    @PrimaryKey val userId: Int,
    val jalurId: Int = 0,
    val jarakKm: String = "",
    val nilaiRapor: String = "",
    val nama: String = "",
    val nisn: String = "",
    val nik: String = "",
    val tempatLahir: String = "",
    val tanggalLahir: String = "",
    val jenisKelamin: String = "L",
    val agama: String = "Islam",
    val alamat: String = "",
    val noHp: String = "",
    val koordinat: String = "",
    val namaAsalSekolah: String = "",
    val npsnAsalSekolah: String = "",
    val tahunLulus: String = "2026",
    val ortuHubungan: String = "ayah",
    val ortuNama: String = "",
    val ortuNik: String = "",
    val ortuPekerjaan: String = "",
    val ortuPenghasilan: String = "",
    val ortuNoHp: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

fun DraftPendaftaranEntity.toDetailFormulirSiswa(): DetailFormulirSiswa = DetailFormulirSiswa(
    jalurId = jalurId,
    jarakKm = jarakKm,
    nilaiRapor = nilaiRapor,
    nama = nama,
    nisn = nisn,
    nik = nik,
    tempatLahir = tempatLahir,
    tanggalLahir = tanggalLahir,
    jenisKelamin = jenisKelamin,
    agama = agama,
    alamat = alamat,
    noHp = noHp,
    koordinat = koordinat,
    namaAsalSekolah = namaAsalSekolah,
    npsnAsalSekolah = npsnAsalSekolah,
    tahunLulus = tahunLulus,
    ortuHubungan = ortuHubungan,
    ortuNama = ortuNama,
    ortuNik = ortuNik,
    ortuPekerjaan = ortuPekerjaan,
    ortuPenghasilan = ortuPenghasilan,
    ortuNoHp = ortuNoHp
)

fun DetailFormulirSiswa.toDraftLokalEntity(userId: Int): DraftPendaftaranEntity = DraftPendaftaranEntity(
    userId = userId,
    jalurId = jalurId,
    jarakKm = jarakKm,
    nilaiRapor = nilaiRapor,
    nama = nama,
    nisn = nisn,
    nik = nik,
    tempatLahir = tempatLahir,
    tanggalLahir = tanggalLahir,
    jenisKelamin = jenisKelamin,
    agama = agama,
    alamat = alamat,
    noHp = noHp,
    koordinat = koordinat,
    namaAsalSekolah = namaAsalSekolah,
    npsnAsalSekolah = npsnAsalSekolah,
    tahunLulus = tahunLulus,
    ortuHubungan = ortuHubungan,
    ortuNama = ortuNama,
    ortuNik = ortuNik,
    ortuPekerjaan = ortuPekerjaan,
    ortuPenghasilan = ortuPenghasilan,
    ortuNoHp = ortuNoHp
)
