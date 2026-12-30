package com.example.edureg.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edureg.modeldata.*
import com.example.edureg.repositori.RepositoryAdmin
import com.example.edureg.repositori.RepositoryAuth
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

data class AdminUiState(
    val isLoading: Boolean = true,
    val actionLoading: Boolean = false,
    val dashboard: DashboardStats? = null,
    val pendaftarList: List<Pendaftaran> = emptyList(),
    val jalurList: List<Jalur> = emptyList(),
    val logs: List<LogAktivitas> = emptyList(),
    val rankingData: RankingJalurData? = null,
    val qrResult: Pendaftaran? = null,
    val filterStatus: String = "",
    val filterJalurId: Int? = null,
    val searchQuery: String = "",
    val selectedRankingJalurId: Int? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class AdminViewModel(
    private val repositoryAdmin: RepositoryAdmin,
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var uiState by mutableStateOf(AdminUiState())
        private set

    val currentUser: StateFlow<User?> = repositoryAuth.currentUser

    init {
        loadAll()
    }

    fun loadAll() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val dashRes = repositoryAdmin.getDashboardStats()
            val listRes = repositoryAdmin.listPendaftar(
                status = uiState.filterStatus.ifBlank { null },
                jalurId = uiState.filterJalurId,
                search = uiState.searchQuery.ifBlank { null }
            )
            val jalurRes = repositoryAdmin.listJalur()
            val logsRes = repositoryAdmin.getLogAktivitas()

            val jalurList = jalurRes.getOrElse { emptyList() }
            val defaultRankJalur = uiState.selectedRankingJalurId ?: jalurList.firstOrNull()?.id

            uiState = uiState.copy(
                isLoading = false,
                dashboard = dashRes.getOrNull(),
                pendaftarList = listRes.getOrElse { emptyList() },
                jalurList = jalurList,
                logs = logsRes.getOrElse { emptyList() },
                selectedRankingJalurId = defaultRankJalur,
                errorMessage = dashRes.exceptionOrNull()?.message ?: listRes.exceptionOrNull()?.message
            )

            if (defaultRankJalur != null && currentUser.value?.role != "kepala_sekolah") {
                loadRanking(defaultRankJalur)
            }
        }
    }

    fun updateFilter(status: String = uiState.filterStatus, jalurId: Int? = uiState.filterJalurId, search: String = uiState.searchQuery) {
        uiState = uiState.copy(filterStatus = status, filterJalurId = jalurId, searchQuery = search)
    }

    fun searchPendaftar() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repositoryAdmin.listPendaftar(
                status = uiState.filterStatus.ifBlank { null },
                jalurId = uiState.filterJalurId,
                search = uiState.searchQuery.ifBlank { null }
            ).onSuccess { list ->
                uiState = uiState.copy(isLoading = false, pendaftarList = list)
            }.onFailure { err ->
                uiState = uiState.copy(isLoading = false, errorMessage = err.message)
            }
        }
    }

    fun verifyQrToken(rawInput: String) {
        if (rawInput.isBlank()) return
        val extracted = extractQrToken(rawInput)
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null, qrResult = null)
            repositoryAdmin.verifyQrCode(extracted)
                .onSuccess { p ->
                    uiState = uiState.copy(
                        actionLoading = false,
                        qrResult = p,
                        infoMessage = "QR Code VALID: ${p.noPendaftaran}"
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(actionLoading = false, errorMessage = err.message)
                }
        }
    }

    private fun extractQrToken(raw: String): String {
        val trimmed = raw.trim()
        val regex = Regex("\"qr_token\"\\s*:\\s*\"([^\"]+)\"")
        return regex.find(trimmed)?.groupValues?.getOrNull(1) ?: trimmed
    }

    fun loadRanking(jalurId: Int) {
        uiState = uiState.copy(selectedRankingJalurId = jalurId)
        viewModelScope.launch {
            repositoryAdmin.getRankingJalur(jalurId)
                .onSuccess { data ->
                    uiState = uiState.copy(rankingData = data)
                }
                .onFailure { err ->
                    uiState = uiState.copy(errorMessage = err.message)
                }
        }
    }

    fun tetapkanSeleksiOtomatis() {
        val ranking = uiState.rankingData ?: return
        val items = ranking.daftarPeringkat.map { ranked ->
            SeleksiItemRequest(
                pendaftaranId = ranked.id,
                status = if (ranked.rekomendasi == "diterima") "diterima" else "cadangan",
                catatan = "Penetapan peringkat #${ranked.peringkat}"
            )
        }
        if (items.isEmpty()) return
        tetapkanSeleksi(items)
    }

    fun tetapkanSeleksi(items: List<SeleksiItemRequest>) {
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null, infoMessage = null)
            repositoryAdmin.tetapkanHasilSeleksi(items)
                .onSuccess { msg ->
                    uiState = uiState.copy(actionLoading = false, infoMessage = msg)
                    loadAll()
                }
                .onFailure { err ->
                    uiState = uiState.copy(actionLoading = false, errorMessage = err.message)
                }
        }
    }

    fun kirimPengumuman(judul: String, isi: String, jalurId: Int?) {
        if (judul.isBlank() || isi.isBlank()) {
            uiState = uiState.copy(errorMessage = "Judul dan isi pengumuman wajib diisi")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null, infoMessage = null)
            repositoryAdmin.createPengumuman(judul, isi, jalurId)
                .onSuccess { msg ->
                    uiState = uiState.copy(actionLoading = false, infoMessage = msg)
                }
                .onFailure { err ->
                    uiState = uiState.copy(actionLoading = false, errorMessage = err.message)
                }
        }
    }

    fun exportExcel(onFileReady: (File) -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null)
            repositoryAdmin.exportExcel()
                .onSuccess { file ->
                    uiState = uiState.copy(actionLoading = false, infoMessage = "Laporan Excel siap dibuka")
                    onFileReady(file)
                }
                .onFailure { err ->
                    uiState = uiState.copy(actionLoading = false, errorMessage = err.message)
                }
        }
    }

    fun exportPdf(onFileReady: (File) -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(actionLoading = true, errorMessage = null)
            repositoryAdmin.exportPdf()
                .onSuccess { file ->
                    uiState = uiState.copy(actionLoading = false, infoMessage = "Laporan PDF siap dibuka")
                    onFileReady(file)
                }
                .onFailure { err ->
                    uiState = uiState.copy(actionLoading = false, errorMessage = err.message)
                }
        }
    }

    fun clearMessage() {
        uiState = uiState.copy(errorMessage = null, infoMessage = null)
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repositoryAuth.logout()
            onDone()
        }
    }
}
