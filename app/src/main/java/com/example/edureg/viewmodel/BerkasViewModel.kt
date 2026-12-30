package com.example.edureg.viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edureg.modeldata.Berkas
import com.example.edureg.modeldata.PersyaratanBerkas
import com.example.edureg.repositori.RepositoryPendaftaran
import kotlinx.coroutines.launch
import java.io.File

data class BerkasUiState(
    val isLoading: Boolean = true,
    val isActionLoading: Boolean = false,
    val statusPendaftaran: String = "draft",
    val hasPendaftaran: Boolean = false,
    val persyaratanList: List<PersyaratanBerkas> = emptyList(),
    val uploadedList: List<Berkas> = emptyList(),
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class BerkasViewModel(
    private val repositoryPendaftaran: RepositoryPendaftaran
) : ViewModel() {

    var uiState by mutableStateOf(BerkasUiState())
        private set

    init {
        loadBerkas()
    }

    fun loadBerkas() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val pendRes = repositoryPendaftaran.getMyPendaftaran()
            val pendaftaran = pendRes.getOrNull()
            val berkasList = repositoryPendaftaran.listMyBerkas().getOrElse { emptyList() }

            if (pendRes.isFailure) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = pendRes.exceptionOrNull()?.message
                )
            } else {
                uiState = uiState.copy(
                    isLoading = false,
                    hasPendaftaran = pendaftaran != null,
                    statusPendaftaran = pendaftaran?.status ?: "draft",
                    persyaratanList = pendaftaran?.jalur?.persyaratanBerkas ?: emptyList(),
                    uploadedList = berkasList
                )
            }
        }
    }

    fun uploadBerkas(uri: Uri, jenisBerkas: String, persyaratanId: Int?) {
        viewModelScope.launch {
            uiState = uiState.copy(isActionLoading = true, errorMessage = null, infoMessage = null)
            repositoryPendaftaran.uploadBerkas(uri, jenisBerkas, persyaratanId)
                .onSuccess {
                    uiState = uiState.copy(
                        isActionLoading = false,
                        infoMessage = "Berkas $jenisBerkas berhasil diunggah"
                    )
                    loadBerkas()
                }
                .onFailure { err ->
                    uiState = uiState.copy(isActionLoading = false, errorMessage = err.message)
                }
        }
    }

    fun downloadBerkas(berkas: Berkas, onFileReady: (File) -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(isActionLoading = true, errorMessage = null)
            repositoryPendaftaran.downloadBerkas(berkas)
                .onSuccess { file ->
                    uiState = uiState.copy(isActionLoading = false)
                    onFileReady(file)
                }
                .onFailure { err ->
                    uiState = uiState.copy(isActionLoading = false, errorMessage = err.message)
                }
        }
    }

    fun deleteBerkas(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isActionLoading = true, errorMessage = null, infoMessage = null)
            repositoryPendaftaran.deleteBerkas(id)
                .onSuccess { msg ->
                    uiState = uiState.copy(isActionLoading = false, infoMessage = msg)
                    loadBerkas()
                }
                .onFailure { err ->
                    uiState = uiState.copy(isActionLoading = false, errorMessage = err.message)
                }
        }
    }
}
