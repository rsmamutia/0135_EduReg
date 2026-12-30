package com.example.edureg.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edureg.modeldata.DetailFormulirSiswa
import com.example.edureg.modeldata.Jalur
import com.example.edureg.modeldata.PeriodePpdb
import com.example.edureg.modeldata.toDetailFormulirSiswa
import com.example.edureg.modeldata.toDraftRequest
import com.example.edureg.repositori.RepositoryInfoPpdb
import com.example.edureg.repositori.RepositoryPendaftaran
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId

data class EntryPendaftaranUiState(
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val currentStep: Int = 0,
    val periodeAktif: PeriodePpdb? = null,
    val jalurList: List<Jalur> = emptyList(),
    val detail: DetailFormulirSiswa = DetailFormulirSiswa(),
    val statusPendaftaran: String = "draft",
    val isEditable: Boolean = true,
    val isEntryValid: Boolean = false,
    val savedLocally: Boolean = false,
    val restoredFromLocal: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class EntryPendaftaranViewModel(
    private val repositoryPendaftaran: RepositoryPendaftaran,
    private val repositoryInfoPpdb: RepositoryInfoPpdb
) : ViewModel() {

    var uiState by mutableStateOf(EntryPendaftaranUiState())
        private set

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val infoRes = repositoryInfoPpdb.getInfoPpdb()
            val periodeAktif = infoRes.getOrNull()?.periodeAktif
            var jalurList = periodeAktif?.jalurList ?: emptyList()

            val pendRes = repositoryPendaftaran.getMyPendaftaran()
            val existing = pendRes.getOrNull()
            val localDraft = repositoryPendaftaran.getDraftLokal()

            if (jalurList.isEmpty() && existing?.jalur != null) {
                jalurList = listOf(existing.jalur)
            }

            val status = existing?.status ?: "draft"
            val editable = status in listOf("draft", "perlu_perbaikan")

            val detail: DetailFormulirSiswa
            val restored: Boolean
            if (editable && localDraft != null && (existing == null || localDraft.nama.isNotBlank())) {
                detail = localDraft
                restored = true
            } else {
                detail = existing?.toDetailFormulirSiswa() ?: DetailFormulirSiswa(
                    jalurId = jalurList.firstOrNull()?.id ?: 0,
                    tahunLulus = LocalDate.now(ZoneId.of("Asia/Jakarta")).year.toString()
                )
                restored = false
            }

            val fixedDetail = if (detail.jalurId == 0 && jalurList.isNotEmpty()) {
                detail.copy(jalurId = jalurList.first().id)
            } else detail

            val errors = computeFieldErrors(fixedDetail, periodeAktif)
            uiState = uiState.copy(
                isLoading = false,
                periodeAktif = periodeAktif,
                jalurList = jalurList,
                detail = fixedDetail,
                statusPendaftaran = status,
                isEditable = editable,
                restoredFromLocal = restored,
                fieldErrors = errors,
                isEntryValid = errors.isEmpty() && fixedDetail.jalurId > 0,
                errorMessage = infoRes.exceptionOrNull()?.message
            )
        }
    }

    fun setStep(step: Int) {
        uiState = uiState.copy(currentStep = step.coerceIn(0, 3))
    }

    fun updateDetail(newDetail: DetailFormulirSiswa) {
        val errors = computeFieldErrors(newDetail, uiState.periodeAktif)
        uiState = uiState.copy(
            detail = newDetail,
            fieldErrors = errors,
            isEntryValid = errors.isEmpty() && newDetail.jalurId > 0,
            errorMessage = null,
            successMessage = null
        )
        // NFR-SAFE-2: Simpan otomatis draft ke Room lokal setiap perubahan input
        if (uiState.isEditable) {
            viewModelScope.launch {
                repositoryPendaftaran.saveDraftLokal(newDetail)
                uiState = uiState.copy(savedLocally = true)
            }
        }
    }

    private fun computeFieldErrors(
        d: DetailFormulirSiswa,
        periode: PeriodePpdb? = uiState.periodeAktif
    ): Map<String, String> {
        val today = LocalDate.now(ZoneId.of("Asia/Jakarta"))
        val err = mutableMapOf<String, String>()

        if (d.nama.isBlank()) err["nama"] = "Nama lengkap siswa wajib diisi"
        if (!d.nisn.trim().matches(Regex("^\\d{10}$"))) err["nisn"] = "NISN harus 10 digit angka"
        if (!d.nik.trim().matches(Regex("^\\d{16}$"))) err["nik"] = "NIK siswa harus 16 digit angka"
        if (d.tempatLahir.isBlank()) err["tempatLahir"] = "Tempat lahir wajib diisi"

        if (d.jarakKm.isNotBlank()) {
            val jarak = d.jarakKm.toDoubleOrNull()
            if (jarak == null || jarak < 0.0) err["jarakKm"] = "Jarak rumah harus berupa angka valid"
        }
        if (d.nilaiRapor.isNotBlank()) {
            val rapor = d.nilaiRapor.toDoubleOrNull()
            if (rapor == null || rapor < 0.0 || rapor > 100.0) err["nilaiRapor"] = "Nilai rapor harus 0–100"
        }

        val tglRaw = d.tanggalLahir.trim()
        val parsedBirth = runCatching { LocalDate.parse(tglRaw) }.getOrNull()
        if (parsedBirth == null) {
            err["tanggalLahir"] = "Pilih tanggal lahir calon siswa"
        } else if (parsedBirth.isAfter(today)) {
            err["tanggalLahir"] = "Tanggal lahir tidak boleh melebihi tanggal hari ini"
        } else {
            val usia = Period.between(parsedBirth, today).years
            val minAge = periode?.batasUsiaMin
            val maxAge = periode?.batasUsiaMax
            if (minAge != null && usia < minAge) {
                err["tanggalLahir"] = "Usia ($usia thn) kurang dari batas minimal $minAge tahun"
            } else if (maxAge != null && usia > maxAge) {
                err["tanggalLahir"] = "Usia ($usia thn) melebihi batas maksimal $maxAge tahun"
            }
        }

        if (d.alamat.isBlank()) err["alamat"] = "Alamat lengkap wajib diisi"
        if (!d.noHp.trim().matches(Regex("^\\d{10,15}$"))) err["noHp"] = "Nomor HP harus 10–15 digit angka"
        if (d.namaAsalSekolah.isBlank()) err["namaAsalSekolah"] = "Nama sekolah asal wajib diisi"
        if (!d.npsnAsalSekolah.trim().matches(Regex("^\\d{8}$"))) err["npsnAsalSekolah"] = "NPSN sekolah asal harus 8 digit angka"

        val tahun = d.tahunLulus.trim().toIntOrNull()
        if (tahun == null) {
            err["tahunLulus"] = "Pilih tahun lulus"
        } else if (tahun > today.year) {
            err["tahunLulus"] = "Tahun lulus tidak boleh melebihi tahun sekarang (${today.year})"
        } else if (tahun < 1990) {
            err["tahunLulus"] = "Tahun lulus tidak valid"
        }

        if (d.ortuNama.isBlank()) err["ortuNama"] = "Nama orang tua/wali wajib diisi"
        if (!d.ortuNik.trim().matches(Regex("^\\d{16}$"))) err["ortuNik"] = "NIK orang tua harus 16 digit angka"
        if (d.ortuPekerjaan.isBlank()) err["ortuPekerjaan"] = "Pekerjaan orang tua wajib diisi"
        if (d.ortuPenghasilan.isNotBlank() && !d.ortuPenghasilan.trim().matches(Regex("^\\d+$"))) {
            err["ortuPenghasilan"] = "Penghasilan harus berupa angka"
        }
        if (!d.ortuNoHp.trim().matches(Regex("^\\d{10,15}$"))) err["ortuNoHp"] = "Nomor HP orang tua harus 10–15 digit angka"
        return err
    }

    fun saveDraft(onSaved: () -> Unit = {}) {
        if (uiState.detail.jalurId <= 0) {
            uiState = uiState.copy(errorMessage = "Pilih jalur pendaftaran terlebih dahulu")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            repositoryPendaftaran.saveDraftLokal(uiState.detail)
            repositoryPendaftaran.saveDraft(uiState.detail.toDraftRequest())
                .onSuccess {
                    uiState = uiState.copy(
                        isSubmitting = false,
                        savedLocally = true,
                        successMessage = "Draft formulir tersimpan di server & cache lokal Room"
                    )
                    onSaved()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isSubmitting = false,
                        savedLocally = true,
                        errorMessage = "${err.message} (Draft tetap aman tersimpan di perangkat)"
                    )
                }
        }
    }

    fun submitPendaftaran(onSubmitted: (String) -> Unit) {
        val errors = computeFieldErrors(uiState.detail, uiState.periodeAktif)
        if (errors.isNotEmpty() || uiState.detail.jalurId <= 0) {
            uiState = uiState.copy(
                fieldErrors = errors,
                errorMessage = "Lengkapi seluruh kolom wajib dengan format yang benar sebelum mengirim."
            )
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, errorMessage = null, successMessage = null)
            repositoryPendaftaran.saveDraft(uiState.detail.toDraftRequest())
                .onFailure { err ->
                    uiState = uiState.copy(isSubmitting = false, errorMessage = err.message)
                    return@launch
                }
            repositoryPendaftaran.submitPendaftaran()
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isSubmitting = false,
                        statusPendaftaran = res.status,
                        isEditable = false,
                        successMessage = "Pendaftaran berhasil dikirim! No: ${res.noPendaftaran}"
                    )
                    onSubmitted(res.noPendaftaran)
                }
                .onFailure { err ->
                    uiState = uiState.copy(isSubmitting = false, errorMessage = err.message)
                }
        }
    }
}
