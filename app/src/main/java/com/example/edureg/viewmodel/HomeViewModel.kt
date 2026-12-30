package com.example.edureg.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edureg.modeldata.InfoPpdbData
import com.example.edureg.modeldata.User
import com.example.edureg.repositori.RepositoryAuth
import com.example.edureg.repositori.RepositoryInfoPpdb
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface StatusUiHome {
    data class Success(val info: InfoPpdbData) : StatusUiHome
    data class Error(val message: String) : StatusUiHome
    object Loading : StatusUiHome
}

class HomeViewModel(
    private val repositoryInfoPpdb: RepositoryInfoPpdb,
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var statusUiHome: StatusUiHome by mutableStateOf(StatusUiHome.Loading)
        private set

    val currentUser: StateFlow<User?> = repositoryAuth.currentUser
    val baseUrl: StateFlow<String> = repositoryAuth.baseUrl

    init {
        loadInfoPpdb()
    }

    fun loadInfoPpdb() {
        viewModelScope.launch {
            statusUiHome = StatusUiHome.Loading
            repositoryInfoPpdb.getInfoPpdb()
                .onSuccess { statusUiHome = StatusUiHome.Success(it) }
                .onFailure { statusUiHome = StatusUiHome.Error(it.message ?: "Gagal memuat info PPDB") }
        }
    }

    fun updateServerUrl(newUrl: String) {
        repositoryAuth.setBaseUrl(newUrl)
        loadInfoPpdb()
    }

    fun logout() {
        viewModelScope.launch {
            repositoryAuth.logout()
        }
    }
}
