package com.example.edureg.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.edureg.repositori.AplikasiEduReg

fun CreationExtras.aplikasiEduReg(): AplikasiEduReg =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiEduReg

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val container = aplikasiEduReg().container
            HomeViewModel(container.repositoryInfoPpdb, container.repositoryAuth)
        }
        initializer {
            val container = aplikasiEduReg().container
            AuthViewModel(container.repositoryAuth)
        }
        initializer {
            val container = aplikasiEduReg().container
            SiswaViewModel(container.repositoryPendaftaran, container.repositoryInfoPpdb, container.repositoryAuth)
        }
        initializer {
            val container = aplikasiEduReg().container
            EntryPendaftaranViewModel(container.repositoryPendaftaran, container.repositoryInfoPpdb)
        }
        initializer {
            val container = aplikasiEduReg().container
            BerkasViewModel(container.repositoryPendaftaran)
        }
        initializer {
            val container = aplikasiEduReg().container
            NotifikasiViewModel(container.repositoryPendaftaran)
        }
        initializer {
            val container = aplikasiEduReg().container
            ChatbotViewModel(container.repositoryInfoPpdb)
        }
        initializer {
            val container = aplikasiEduReg().container
            AdminViewModel(container.repositoryAdmin, container.repositoryAuth)
        }
        initializer {
            val container = aplikasiEduReg().container
            DetailPendaftarViewModel(
                createSavedStateHandle(),
                container.repositoryAdmin,
                container.repositoryPendaftaran,
                container.repositoryAuth
            )
        }
        initializer {
            val container = aplikasiEduReg().container
            ManajemenAdminViewModel(container.repositoryAdmin, container.repositoryInfoPpdb)
        }
    }
}
