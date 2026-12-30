package com.example.edureg.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edureg.modeldata.Notifikasi
import com.example.edureg.repositori.RepositoryPendaftaran
import kotlinx.coroutines.launch

data class NotifikasiUiState(
    val isLoading: Boolean = true,
    val onlyUnread: Boolean = false,
    val items: List<Notifikasi> = emptyList(),
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class NotifikasiViewModel(
    private val repositoryPendaftaran: RepositoryPendaftaran
) : ViewModel() {

    var uiState by mutableStateOf(NotifikasiUiState())
        private set

    init {
        loadNotifikasi()
    }

    fun setFilterUnread(onlyUnread: Boolean) {
        uiState = uiState.copy(onlyUnread = onlyUnread)
        loadNotifikasi()
    }

    fun loadNotifikasi() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val dibacaParam = if (uiState.onlyUnread) false else null
            repositoryPendaftaran.getMyNotifikasi(dibacaParam)
                .onSuccess { list ->
                    uiState = uiState.copy(isLoading = false, items = list)
                }
                .onFailure { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun markAsRead(id: Int) {
        viewModelScope.launch {
            repositoryPendaftaran.markNotifikasiRead(id.toString())
                .onSuccess { loadNotifikasi() }
                .onFailure { err -> uiState = uiState.copy(errorMessage = err.message) }
        }
    }

    fun markAllRead() {
        viewModelScope.launch {
            repositoryPendaftaran.markNotifikasiRead("all")
                .onSuccess {
                    uiState = uiState.copy(infoMessage = "Semua notifikasi ditandai dibaca")
                    loadNotifikasi()
                }
                .onFailure { err -> uiState = uiState.copy(errorMessage = err.message) }
        }
    }
}
