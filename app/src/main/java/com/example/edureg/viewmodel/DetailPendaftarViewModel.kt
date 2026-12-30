package com.example.edureg.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edureg.modeldata.Berkas
import com.example.edureg.modeldata.Pendaftaran
import com.example.edureg.repositori.RepositoryAdmin
import com.example.edureg.repositori.RepositoryAuth
import com.example.edureg.repositori.RepositoryPendaftaran
import com.example.edureg.view.route.DestinasiDetailPendaftar
import kotlinx.coroutines.launch
import java.io.File

data class DetailPendaftarUiState(
    val isLoading: Boolean = true,
    val actionLoading: Boolean = false,
    val pendaftar: Pendaftaran? = null,
    val selectedStatus: String = "terverifikasi",
    val catatan: String = "",
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class DetailPendaftarViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryAdmin: RepositoryAdmin,
    private val repositoryPendaftaran: RepositoryPendaftaran,
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    private val pendaftarId: Int = checkNotNull(savedStateHandle[DestinasiDetailPendaftar.pendaftarIdArg])

    var uiState by mutableStateOf(DetailPendaftarUiState())
        private set

    val userRole: String
        get() = repositoryAuth.currentUser.value?.role ?: "admin"

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repositoryAdmin.detailPendaftar(pendaftarId)
                .onSuccess { data ->
                    uiState = uiState.copy(
                        isLoading = false,
                        pendaftar = data,
                        catatan = data.catatanAdmin ?: ""
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun updateVerifikasiInput(status: String = uiState.selectedStatus, catatan: String = uiState.catatan) {
        uiState = uiState.copy(selectedStatus = status, catatan = catatan, errorMessage = null)
    }

    fun lockPendaftar() {
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null, infoMessage = null)
            repositoryAdmin.lockPendaftar(pendaftarId)
                .onSuccess { msg ->
                    uiState = uiState.copy(actionLoading = false, infoMessage = msg)
                    loadDetail()
                }
                .onFailure { err ->
                    uiState = uiState.copy(actionLoading = false, errorMessage = err.message)
                }
        }
    }

    fun unlockPendaftar() {
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null, infoMessage = null)
            repositoryAdmin.unlockPendaftar(pendaftarId)
                .onSuccess { msg ->
                    uiState = uiState.copy(actionLoading = false, infoMessage = msg)
                    loadDetail()
                }
                .onFailure { err ->
                    uiState = uiState.copy(actionLoading = false, errorMessage = err.message)
                }
        }
    }

    fun simpanVerifikasi() {
        if (uiState.selectedStatus in listOf("perlu_perbaikan", "ditolak") && uiState.catatan.isBlank()) {
            uiState = uiState.copy(errorMessage = "Catatan wajib diisi untuk status ${uiState.selectedStatus}")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null, infoMessage = null)
            repositoryAdmin.verifikasiPendaftar(pendaftarId, uiState.selectedStatus, uiState.catatan.trim().ifBlank { null })
                .onSuccess { msg ->
                    uiState = uiState.copy(actionLoading = false, infoMessage = msg)
                    loadDetail()
                }
                .onFailure { err ->
                    uiState = uiState.copy(actionLoading = false, errorMessage = err.message)
                }
        }
    }

    fun softDelete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null)
            repositoryAdmin.softDeletePendaftar(pendaftarId)
                .onSuccess {
                    uiState = uiState.copy(actionLoading = false)
                    onDeleted()
                }
                .onFailure { err ->
                    uiState = uiState.copy(actionLoading = false, errorMessage = err.message)
                }
        }
    }

    fun downloadBerkas(berkas: Berkas, onFileReady: (File) -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null)
            repositoryPendaftaran.downloadBerkas(berkas)
                .onSuccess { file ->
                    uiState = uiState.copy(actionLoading = false)
                    onFileReady(file)
                }
                .onFailure { err ->
                    uiState = uiState.copy(actionLoading = false, errorMessage = err.message)
                }
        }
    }
}
