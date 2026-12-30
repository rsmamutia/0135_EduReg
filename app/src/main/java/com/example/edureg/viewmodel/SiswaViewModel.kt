package com.example.edureg.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edureg.modeldata.InfoPpdbData
import com.example.edureg.modeldata.Notifikasi
import com.example.edureg.modeldata.Pendaftaran
import com.example.edureg.modeldata.StatusPengumumanData
import com.example.edureg.modeldata.User
import com.example.edureg.repositori.RepositoryAuth
import com.example.edureg.repositori.RepositoryInfoPpdb
import com.example.edureg.repositori.RepositoryPendaftaran
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

data class SiswaPortalUiState(
    val isLoading: Boolean = true,
    val infoPpdb: InfoPpdbData? = null,
    val pendaftaran: Pendaftaran? = null,
    val statusPengumuman: StatusPengumumanData? = null,
    val notifikasiList: List<Notifikasi> = emptyList(),
    val onlyUnreadNotif: Boolean = false,
    val unreadNotifCount: Int = 0,
    val actionLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class SiswaViewModel(
    private val repositoryPendaftaran: RepositoryPendaftaran,
    private val repositoryInfoPpdb: RepositoryInfoPpdb,
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var uiState by mutableStateOf(SiswaPortalUiState())
        private set

    val currentUser: StateFlow<User?> = repositoryAuth.currentUser
    val baseUrl: StateFlow<String> = repositoryAuth.baseUrl

    init {
        loadPortalData()
    }

    fun loadPortalData() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val info = repositoryInfoPpdb.getInfoPpdb().getOrNull()
            val pendRes = repositoryPendaftaran.getMyPendaftaran()
            val pendaftaran = pendRes.getOrNull()
            val status = if (pendaftaran != null) {
                repositoryPendaftaran.getStatusDanPengumuman().getOrNull()
            } else null
            val allNotifs = repositoryPendaftaran.getMyNotifikasi(null).getOrElse { emptyList() }
            val unread = allNotifs.count { !it.dibaca }

            if (pendRes.isFailure) {
                uiState = uiState.copy(
                    isLoading = false,
                    infoPpdb = info,
                    errorMessage = pendRes.exceptionOrNull()?.message ?: "Gagal memuat data portal"
                )
            } else {
                uiState = uiState.copy(
                    isLoading = false,
                    infoPpdb = info,
                    pendaftaran = pendaftaran,
                    statusPengumuman = status,
                    notifikasiList = allNotifs,
                    unreadNotifCount = unread
                )
            }
        }
    }

    fun setOnlyUnreadNotif(onlyUnread: Boolean) {
        uiState = uiState.copy(onlyUnreadNotif = onlyUnread)
    }

    fun markNotifRead(id: Int) {
        viewModelScope.launch {
            repositoryPendaftaran.markNotifikasiRead(id.toString())
                .onSuccess { loadPortalData() }
        }
    }

    fun markAllNotifRead() {
        viewModelScope.launch {
            repositoryPendaftaran.markNotifikasiRead("all")
                .onSuccess {
                    uiState = uiState.copy(infoMessage = "Semua notifikasi ditandai dibaca")
                    loadPortalData()
                }
        }
    }

    fun konfirmasiDaftarUlang() {
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null, infoMessage = null)
            repositoryPendaftaran.konfirmasiDaftarUlang()
                .onSuccess { res ->
                    uiState = uiState.copy(
                        actionLoading = false,
                        infoMessage = "Daftar ulang berhasil untuk ${res.noPendaftaran}"
                    )
                    loadPortalData()
                }
                .onFailure { err ->
                    uiState = uiState.copy(actionLoading = false, errorMessage = err.message)
                }
        }
    }

    fun downloadBuktiPdf(onFileReady: (File) -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null)
            repositoryPendaftaran.downloadBuktiPdf(uiState.pendaftaran?.noPendaftaran)
                .onSuccess { file ->
                    uiState = uiState.copy(actionLoading = false)
                    onFileReady(file)
                }
                .onFailure { err ->
                    uiState = uiState.copy(actionLoading = false, errorMessage = err.message)
                }
        }
    }

    fun updateProfile(nama: String, noHp: String) {
        val cleanNama = nama.trim()
        val cleanHp = noHp.trim()
        if (cleanNama.length < 2) {
            uiState = uiState.copy(errorMessage = "Nama lengkap minimal 2 karakter.")
            return
        }
        if (!Regex("^\\d{10,15}$").matches(cleanHp)) {
            uiState = uiState.copy(errorMessage = "Nomor HP harus 10–15 digit angka.")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null, infoMessage = null)
            repositoryAuth.updateProfile(cleanNama, cleanHp)
                .onSuccess {
                    uiState = uiState.copy(actionLoading = false, infoMessage = "Profil diperbarui")
                }
                .onFailure { err ->
                    uiState = uiState.copy(actionLoading = false, errorMessage = err.message)
                }
        }
    }

    fun updateServerUrl(newUrl: String) {
        repositoryAuth.setBaseUrl(newUrl)
        loadPortalData()
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repositoryAuth.logout()
            onDone()
        }
    }
}
