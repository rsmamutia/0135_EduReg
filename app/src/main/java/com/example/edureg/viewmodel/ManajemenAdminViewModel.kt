package com.example.edureg.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edureg.modeldata.*
import com.example.edureg.repositori.RepositoryAdmin
import com.example.edureg.repositori.RepositoryInfoPpdb
import kotlinx.coroutines.launch

data class ManajemenAdminUiState(
    val isLoading: Boolean = true,
    val actionLoading: Boolean = false,
    val periodeList: List<PeriodePpdb> = emptyList(),
    val jalurList: List<Jalur> = emptyList(),
    val userList: List<User> = emptyList(),
    val profilSekolah: ProfilSekolah? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class ManajemenAdminViewModel(
    private val repositoryAdmin: RepositoryAdmin,
    private val repositoryInfoPpdb: RepositoryInfoPpdb
) : ViewModel() {

    var uiState by mutableStateOf(ManajemenAdminUiState())
        private set

    init {
        loadAll()
    }

    fun loadAll() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val periodeRes = repositoryAdmin.listPeriode()
            val jalurRes = repositoryAdmin.listJalur()
            val usersRes = repositoryAdmin.listUsers()
            val infoRes = repositoryInfoPpdb.getInfoPpdb()

            uiState = uiState.copy(
                isLoading = false,
                periodeList = periodeRes.getOrElse { emptyList() },
                jalurList = jalurRes.getOrElse { emptyList() },
                userList = usersRes.getOrElse { emptyList() },
                profilSekolah = infoRes.getOrNull()?.profilSekolah,
                errorMessage = periodeRes.exceptionOrNull()?.message
                    ?: jalurRes.exceptionOrNull()?.message
                    ?: usersRes.exceptionOrNull()?.message
            )
        }
    }

    fun createPeriode(request: CreatePeriodeRequest) {
        if (request.tahunAjaran.isBlank() || request.namaPeriode.isBlank()) {
            uiState = uiState.copy(errorMessage = "Tahun ajaran dan nama periode wajib diisi.")
            return
        }
        if (request.batasUsiaMin !in 5..30 || request.batasUsiaMax !in request.batasUsiaMin..40) {
            uiState = uiState.copy(errorMessage = "Batas usia tidak valid (minimal 5–30 dan maksimal ≥ minimal).")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null, infoMessage = null)
            repositoryAdmin.createPeriode(request)
                .onSuccess {
                    uiState = uiState.copy(actionLoading = false, infoMessage = "Periode PPDB ditambahkan")
                    loadAll()
                }
                .onFailure { err -> uiState = uiState.copy(actionLoading = false, errorMessage = err.message) }
        }
    }

    fun togglePeriodeActive(p: PeriodePpdb) {
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null)
            repositoryAdmin.updatePeriode(
                p.id,
                CreatePeriodeRequest(
                    tahunAjaran = p.tahunAjaran,
                    namaPeriode = p.namaPeriode,
                    tglBuka = p.tglBuka,
                    tglTutup = p.tglTutup,
                    tglVerifikasiSelesai = p.tglVerifikasiSelesai,
                    tglPengumuman = p.tglPengumuman,
                    batasDaftarUlang = p.batasDaftarUlang,
                    batasUsiaMin = p.batasUsiaMin ?: 13,
                    batasUsiaMax = p.batasUsiaMax ?: 21,
                    isActive = !p.isActive,
                    tampilkanPeringkat = p.tampilkanPeringkat
                )
            ).onSuccess {
                uiState = uiState.copy(actionLoading = false, infoMessage = "Status periode diperbarui")
                loadAll()
            }.onFailure { err -> uiState = uiState.copy(actionLoading = false, errorMessage = err.message) }
        }
    }

    fun deletePeriode(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null)
            repositoryAdmin.deletePeriode(id)
                .onSuccess { msg ->
                    uiState = uiState.copy(actionLoading = false, infoMessage = msg)
                    loadAll()
                }
                .onFailure { err -> uiState = uiState.copy(actionLoading = false, errorMessage = err.message) }
        }
    }

    fun createJalur(request: CreateJalurRequest) {
        if (request.namaJalur.isBlank() || request.kodeJalur.isBlank()) {
            uiState = uiState.copy(errorMessage = "Nama jalur dan kode jalur wajib diisi.")
            return
        }
        if (request.kuota <= 0) {
            uiState = uiState.copy(errorMessage = "Kuota jalur harus lebih dari 0.")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null, infoMessage = null)
            repositoryAdmin.createJalur(request)
                .onSuccess {
                    uiState = uiState.copy(actionLoading = false, infoMessage = "Jalur pendaftaran ditambahkan")
                    loadAll()
                }
                .onFailure { err -> uiState = uiState.copy(actionLoading = false, errorMessage = err.message) }
        }
    }

    fun deleteJalur(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null)
            repositoryAdmin.deleteJalur(id)
                .onSuccess { msg ->
                    uiState = uiState.copy(actionLoading = false, infoMessage = msg)
                    loadAll()
                }
                .onFailure { err -> uiState = uiState.copy(actionLoading = false, errorMessage = err.message) }
        }
    }

    fun updateProfilSekolah(request: UpdateProfilSekolahRequest) {
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        if (request.namaSekolah.isBlank()) {
            uiState = uiState.copy(errorMessage = "Nama sekolah wajib diisi.")
            return
        }
        if (!request.npsn.isNullOrBlank() && !Regex("^\\d{8}$").matches(request.npsn.trim())) {
            uiState = uiState.copy(errorMessage = "NPSN sekolah harus 8 digit angka.")
            return
        }
        if (!request.email.isNullOrBlank() && !emailRegex.matches(request.email.trim())) {
            uiState = uiState.copy(errorMessage = "Format email sekolah tidak valid.")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null, infoMessage = null)
            repositoryAdmin.updateProfilSekolah(request)
                .onSuccess {
                    uiState = uiState.copy(actionLoading = false, infoMessage = "Profil sekolah diperbarui")
                    loadAll()
                }
                .onFailure { err -> uiState = uiState.copy(actionLoading = false, errorMessage = err.message) }
        }
    }

    fun createAdminUser(request: CreateAdminUserRequest) {
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        if (request.nama.trim().length < 2) {
            uiState = uiState.copy(errorMessage = "Nama akun admin minimal 2 karakter.")
            return
        }
        if (!emailRegex.matches(request.email.trim())) {
            uiState = uiState.copy(errorMessage = "Format email admin tidak valid.")
            return
        }
        if (request.password.length < 8 || !request.password.any { it.isLetter() } || !request.password.any { it.isDigit() }) {
            uiState = uiState.copy(errorMessage = "Password admin minimal 8 karakter dengan huruf dan angka.")
            return
        }
        if (!request.noHp.isNullOrBlank() && !Regex("^\\d{10,15}$").matches(request.noHp.trim())) {
            uiState = uiState.copy(errorMessage = "Nomor HP admin harus 10–15 digit angka.")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null, infoMessage = null)
            repositoryAdmin.createAdminUser(request)
                .onSuccess {
                    uiState = uiState.copy(actionLoading = false, infoMessage = "Akun admin berhasil dibuat")
                    loadAll()
                }
                .onFailure { err -> uiState = uiState.copy(actionLoading = false, errorMessage = err.message) }
        }
    }

    fun toggleUserStatus(user: User) {
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null)
            repositoryAdmin.updateUserRoleStatus(user.id, UpdateUserRequest(statusAktif = !user.statusAktif))
                .onSuccess {
                    uiState = uiState.copy(actionLoading = false, infoMessage = "Status akun ${user.nama} diperbarui")
                    loadAll()
                }
                .onFailure { err -> uiState = uiState.copy(actionLoading = false, errorMessage = err.message) }
        }
    }

    fun clearMessage() {
        uiState = uiState.copy(errorMessage = null, infoMessage = null)
    }
}
