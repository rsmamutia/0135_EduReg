package com.example.edureg.modeldata

import com.google.gson.annotations.SerializedName

data class PerJalurStat(
    @SerializedName("jalur_id") val jalurId: Int = 0,
    @SerializedName("nama_jalur") val namaJalur: String = "",
    val kuota: Int = 0,
    @SerializedName("jumlah_pendaftar") val jumlahPendaftar: Int = 0,
    @SerializedName("jumlah_diterima") val jumlahDiterima: Int = 0,
    @SerializedName("sisa_kuota") val sisaKuota: Int = 0
)

data class DashboardStats(
    val periode: PeriodePpdb? = null,
    @SerializedName("total_pendaftar") val totalPendaftar: Int = 0,
    @SerializedName("per_status") val perStatus: Map<String, Int> = emptyMap(),
    @SerializedName("per_jalur") val perJalur: List<PerJalurStat> = emptyList()
)

data class RankedPendaftar(
    val peringkat: Int = 0,
    val rekomendasi: String = "",
    val id: Int = 0,
    @SerializedName("no_pendaftaran") val noPendaftaran: String? = null,
    val status: String = "",
    val skor: Double? = null,
    @SerializedName("submitted_at") val submittedAt: String? = null,
    val dataSiswa: DataSiswa? = null
)

data class RankingJalurData(
    val jalur: Jalur = Jalur(),
    @SerializedName("total_peserta") val totalPeserta: Int = 0,
    @SerializedName("daftar_peringkat") val daftarPeringkat: List<RankedPendaftar> = emptyList()
)

data class SeleksiItemRequest(
    @SerializedName("pendaftaran_id") val pendaftaranId: Int,
    val status: String,
    val catatan: String? = null
)

data class TetapkanSeleksiRequest(
    val items: List<SeleksiItemRequest>
)

data class VerifikasiStatusRequest(
    val status: String,
    val catatan: String? = null
)

data class LogAktivitas(
    val id: Int = 0,
    @SerializedName("admin_id") val adminId: Int? = null,
    val aksi: String = "",
    val objek: String = "",
    val detail: Any? = null,
    @SerializedName("ip_address") val ipAddress: String? = null,
    val waktu: String = "",
    val admin: User? = null
)

data class CreatePeriodeRequest(
    @SerializedName("tahun_ajaran") val tahunAjaran: String,
    @SerializedName("nama_periode") val namaPeriode: String,
    @SerializedName("tgl_buka") val tglBuka: String,
    @SerializedName("tgl_tutup") val tglTutup: String,
    @SerializedName("tgl_verifikasi_selesai") val tglVerifikasiSelesai: String? = null,
    @SerializedName("tgl_pengumuman") val tglPengumuman: String,
    @SerializedName("batas_daftar_ulang") val batasDaftarUlang: String,
    @SerializedName("batas_usia_min") val batasUsiaMin: Int = 13,
    @SerializedName("batas_usia_max") val batasUsiaMax: Int = 21,
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("tampilkan_peringkat") val tampilkanPeringkat: Boolean = false
)

data class CreateJalurRequest(
    @SerializedName("periode_id") val periodeId: Int,
    @SerializedName("nama_jalur") val namaJalur: String,
    @SerializedName("kode_jalur") val kodeJalur: String,
    val deskripsi: String? = null,
    val kuota: Int,
    @SerializedName("kriteria_seleksi") val kriteriaSeleksi: String = "nilai",
    @SerializedName("is_active") val isActive: Boolean = true
)

data class UpdateProfilSekolahRequest(
    @SerializedName("nama_sekolah") val namaSekolah: String,
    val npsn: String? = null,
    val alamat: String,
    val telepon: String? = null,
    val email: String? = null,
    val website: String? = null,
    val visi: String? = null,
    val misi: String? = null
)

data class CreateAdminUserRequest(
    val nama: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String,
    val password: String,
    val role: String
)

data class UpdateUserRequest(
    val role: String? = null,
    @SerializedName("status_aktif") val statusAktif: Boolean? = null,
    val nama: String? = null,
    @SerializedName("no_hp") val noHp: String? = null
)
