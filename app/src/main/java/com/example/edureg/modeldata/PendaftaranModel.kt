package com.example.edureg.modeldata

import com.google.gson.annotations.SerializedName

data class DataSiswa(
    val id: Int = 0,
    @SerializedName("pendaftaran_id") val pendaftaranId: Int = 0,
    val nama: String? = null,
    val nisn: String? = null,
    val nik: String? = null,
    @SerializedName("tempat_lahir") val tempatLahir: String? = null,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("jenis_kelamin") val jenisKelamin: String? = null,
    val agama: String? = null,
    val alamat: String? = null,
    @SerializedName("no_hp") val noHp: String? = null,
    val koordinat: String? = null,
    @SerializedName("nama_asal_sekolah") val namaAsalSekolah: String? = null,
    @SerializedName("npsn_asal_sekolah") val npsnAsalSekolah: String? = null,
    @SerializedName("tahun_lulus") val tahunLulus: Int? = null
)

data class DataOrangTua(
    val id: Int = 0,
    @SerializedName("pendaftaran_id") val pendaftaranId: Int = 0,
    val nama: String? = null,
    val nik: String? = null,
    val pekerjaan: String? = null,
    val penghasilan: Long? = null,
    @SerializedName("no_hp") val noHp: String? = null,
    val hubungan: String = "ayah"
)

data class Berkas(
    val id: Int = 0,
    @SerializedName("pendaftaran_id") val pendaftaranId: Int = 0,
    @SerializedName("persyaratan_id") val persyaratanId: Int? = null,
    @SerializedName("jenis_berkas") val jenisBerkas: String = "",
    @SerializedName("nama_file_asli") val namaFileAsli: String = "",
    @SerializedName("path_file") val pathFile: String = "",
    @SerializedName("mime_type") val mimeType: String = "",
    val ukuran: Int = 0,
    @SerializedName("uploaded_at") val uploadedAt: String? = null
)

data class RiwayatStatus(
    val id: Int = 0,
    @SerializedName("pendaftaran_id") val pendaftaranId: Int = 0,
    val status: String = "",
    @SerializedName("admin_id") val adminId: Int? = null,
    val catatan: String? = null,
    val waktu: String = "",
    val admin: User? = null
)

data class Pendaftaran(
    val id: Int = 0,
    @SerializedName("no_pendaftaran") val noPendaftaran: String? = null,
    @SerializedName("user_id") val userId: Int = 0,
    @SerializedName("periode_id") val periodeId: Int = 0,
    @SerializedName("jalur_id") val jalurId: Int = 0,
    val status: String = "draft",
    val skor: Double? = null,
    @SerializedName("jarak_km") val jarakKm: Double? = null,
    @SerializedName("nilai_rapor") val nilaiRapor: Double? = null,
    @SerializedName("catatan_admin") val catatanAdmin: String? = null,
    @SerializedName("qr_token") val qrToken: String? = null,
    @SerializedName("locked_by") val lockedBy: Int? = null,
    @SerializedName("locked_at") val lockedAt: String? = null,
    @SerializedName("submitted_at") val submittedAt: String? = null,
    @SerializedName("daftar_ulang_at") val daftarUlangAt: String? = null,
    val user: User? = null,
    val jalur: Jalur? = null,
    val periode: PeriodePpdb? = null,
    val dataSiswa: DataSiswa? = null,
    val dataOrangTua: List<DataOrangTua> = emptyList(),
    val berkasList: List<Berkas> = emptyList(),
    val riwayatStatus: List<RiwayatStatus> = emptyList()
)

data class DataSiswaInput(
    val nama: String? = null,
    val nisn: String? = null,
    val nik: String? = null,
    @SerializedName("tempat_lahir") val tempatLahir: String? = null,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("jenis_kelamin") val jenisKelamin: String? = null,
    val agama: String? = null,
    val alamat: String? = null,
    @SerializedName("no_hp") val noHp: String? = null,
    val koordinat: String? = null,
    @SerializedName("nama_asal_sekolah") val namaAsalSekolah: String? = null,
    @SerializedName("npsn_asal_sekolah") val npsnAsalSekolah: String? = null,
    @SerializedName("tahun_lulus") val tahunLulus: Int? = null
)

data class DataOrangTuaInput(
    val nama: String? = null,
    val nik: String? = null,
    val pekerjaan: String? = null,
    val penghasilan: Long? = null,
    @SerializedName("no_hp") val noHp: String? = null,
    val hubungan: String = "ayah"
)

data class DraftPendaftaranRequest(
    @SerializedName("jalur_id") val jalurId: Int,
    @SerializedName("jarak_km") val jarakKm: Double? = null,
    @SerializedName("nilai_rapor") val nilaiRapor: Double? = null,
    @SerializedName("data_siswa") val dataSiswa: DataSiswaInput,
    @SerializedName("data_orang_tua") val dataOrangTua: List<DataOrangTuaInput>
)

data class SubmitPendaftaranResult(
    val id: Int = 0,
    @SerializedName("no_pendaftaran") val noPendaftaran: String = "",
    val status: String = "",
    @SerializedName("submitted_at") val submittedAt: String? = null
)

data class StatusPengumumanData(
    @SerializedName("no_pendaftaran") val noPendaftaran: String? = null,
    val jalur: String = "",
    val status: String = "",
    @SerializedName("catatan_admin") val catatanAdmin: String? = null,
    val skor: Double? = null,
    val peringkat: Int? = null,
    @SerializedName("pengumuman_dibuka") val pengumumanDibuka: Boolean = false,
    @SerializedName("tgl_pengumuman") val tglPengumuman: String? = null,
    @SerializedName("batas_daftar_ulang") val batasDaftarUlang: String? = null,
    @SerializedName("riwayat_status") val riwayatStatus: List<RiwayatStatus> = emptyList()
)

data class DaftarUlangResult(
    @SerializedName("no_pendaftaran") val noPendaftaran: String = "",
    val status: String = "",
    @SerializedName("daftar_ulang_at") val daftarUlangAt: String? = null
)

data class DetailFormulirSiswa(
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
    val ortuNoHp: String = ""
)

fun DetailFormulirSiswa.toDraftRequest(): DraftPendaftaranRequest = DraftPendaftaranRequest(
    jalurId = jalurId,
    jarakKm = jarakKm.toDoubleOrNull(),
    nilaiRapor = nilaiRapor.toDoubleOrNull(),
    dataSiswa = DataSiswaInput(
        nama = nama.trim(),
        nisn = nisn.trim(),
        nik = nik.trim(),
        tempatLahir = tempatLahir.trim(),
        tanggalLahir = tanggalLahir.trim(),
        jenisKelamin = jenisKelamin,
        agama = agama.trim(),
        alamat = alamat.trim(),
        noHp = noHp.trim(),
        koordinat = koordinat.trim().ifBlank { null },
        namaAsalSekolah = namaAsalSekolah.trim(),
        npsnAsalSekolah = npsnAsalSekolah.trim(),
        tahunLulus = tahunLulus.toIntOrNull()
    ),
    dataOrangTua = listOf(
        DataOrangTuaInput(
            nama = ortuNama.trim(),
            nik = ortuNik.trim(),
            pekerjaan = ortuPekerjaan.trim(),
            penghasilan = ortuPenghasilan.toLongOrNull(),
            noHp = ortuNoHp.trim(),
            hubungan = ortuHubungan
        )
    )
)

fun Pendaftaran.toDetailFormulirSiswa(): DetailFormulirSiswa {
    val siswa = this.dataSiswa
    val ortu = this.dataOrangTua.firstOrNull()
    return DetailFormulirSiswa(
        jalurId = this.jalurId,
        jarakKm = this.jarakKm?.toString() ?: "",
        nilaiRapor = this.nilaiRapor?.toString() ?: "",
        nama = siswa?.nama.orEmpty(),
        nisn = siswa?.nisn.orEmpty(),
        nik = siswa?.nik.orEmpty(),
        tempatLahir = siswa?.tempatLahir.orEmpty(),
        tanggalLahir = siswa?.tanggalLahir.orEmpty(),
        jenisKelamin = siswa?.jenisKelamin ?: "L",
        agama = siswa?.agama ?: "Islam",
        alamat = siswa?.alamat.orEmpty(),
        noHp = siswa?.noHp.orEmpty(),
        koordinat = siswa?.koordinat.orEmpty(),
        namaAsalSekolah = siswa?.namaAsalSekolah.orEmpty(),
        npsnAsalSekolah = siswa?.npsnAsalSekolah.orEmpty(),
        tahunLulus = siswa?.tahunLulus?.toString() ?: "2026",
        ortuHubungan = ortu?.hubungan ?: "ayah",
        ortuNama = ortu?.nama.orEmpty(),
        ortuNik = ortu?.nik.orEmpty(),
        ortuPekerjaan = ortu?.pekerjaan.orEmpty(),
        ortuPenghasilan = ortu?.penghasilan?.toString() ?: "",
        ortuNoHp = ortu?.noHp.orEmpty()
    )
}
