package com.example.edureg.modeldata

import com.google.gson.annotations.SerializedName

data class ProfilSekolah(
    val id: Int = 0,
    @SerializedName("nama_sekolah") val namaSekolah: String = "",
    val npsn: String? = null,
    val alamat: String = "",
    val telepon: String? = null,
    val email: String? = null,
    val website: String? = null,
    val visi: String? = null,
    val misi: String? = null,
    @SerializedName("koordinat_lat") val koordinatLat: Double? = null,
    @SerializedName("koordinat_lng") val koordinatLng: Double? = null
)

data class PersyaratanBerkas(
    val id: Int = 0,
    @SerializedName("jalur_id") val jalurId: Int = 0,
    @SerializedName("nama_berkas") val namaBerkas: String = "",
    @SerializedName("kode_berkas") val kodeBerkas: String = "",
    val deskripsi: String? = null,
    val wajib: Boolean = true
)

data class Jalur(
    val id: Int = 0,
    @SerializedName("periode_id") val periodeId: Int = 0,
    @SerializedName("nama_jalur") val namaJalur: String = "",
    @SerializedName("kode_jalur") val kodeJalur: String = "",
    val deskripsi: String? = null,
    val kuota: Int = 0,
    @SerializedName("kriteria_seleksi") val kriteriaSeleksi: String = "nilai",
    @SerializedName("is_active") val isActive: Boolean = true,
    val terisi: Int = 0,
    @SerializedName("sisa_kuota") val sisaKuota: Int = 0,
    @SerializedName("total_pendaftar") val totalPendaftar: Int = 0,
    val persyaratanBerkas: List<PersyaratanBerkas> = emptyList(),
    val periode: PeriodePpdb? = null
)

data class PeriodePpdb(
    val id: Int = 0,
    @SerializedName("tahun_ajaran") val tahunAjaran: String = "",
    @SerializedName("nama_periode") val namaPeriode: String = "",
    @SerializedName("tgl_buka") val tglBuka: String = "",
    @SerializedName("tgl_tutup") val tglTutup: String = "",
    @SerializedName("tgl_verifikasi_selesai") val tglVerifikasiSelesai: String? = null,
    @SerializedName("tgl_pengumuman") val tglPengumuman: String = "",
    @SerializedName("batas_daftar_ulang") val batasDaftarUlang: String = "",
    @SerializedName("batas_usia_min") val batasUsiaMin: Int? = null,
    @SerializedName("batas_usia_max") val batasUsiaMax: Int? = null,
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("tampilkan_peringkat") val tampilkanPeringkat: Boolean = false,
    val jalurList: List<Jalur> = emptyList()
)

data class InfoPpdbData(
    @SerializedName("profil_sekolah") val profilSekolah: ProfilSekolah? = null,
    @SerializedName("periode_aktif") val periodeAktif: PeriodePpdb? = null
)

data class Notifikasi(
    val id: Int = 0,
    @SerializedName("user_id") val userId: Int = 0,
    val judul: String = "",
    val isi: String = "",
    val tipe: String = "info",
    @SerializedName("referensi_id") val referensiId: Int? = null,
    val dibaca: Boolean = false,
    val waktu: String = ""
)

data class CreatePengumumanRequest(
    val judul: String,
    val isi: String,
    @SerializedName("jalur_id") val jalurId: Int? = null
)

data class PengumumanResult(
    @SerializedName("total_penerima") val totalPenerima: Int = 0
)

data class ChatbotMessageRequest(
    val message: String,
    @SerializedName("session_id") val sessionId: String? = null
)

data class ChatbotSuggestionsData(
    val suggestions: List<String> = emptyList(),
    val authenticated: Boolean = false
)

data class ChatbotReplyData(
    val reply: String = "",
    val intent: String? = null,
    val confidence: Double? = null,
    val source: String? = null,
    @SerializedName("quick_replies") val quickReplies: List<String> = emptyList(),
    @SerializedName("session_id") val sessionId: String? = null,
    val authenticated: Boolean = false,
    val timestamp: String? = null
)

data class ChatMessageItem(
    val id: Long = System.nanoTime(),
    val text: String,
    val isUser: Boolean,
    val quickReplies: List<String> = emptyList()
)
