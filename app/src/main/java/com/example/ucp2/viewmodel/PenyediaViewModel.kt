package com.example.ucp2.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2.repositori.AplikasiDataHewan

// Mengambil objek aplikasi untuk mengakses container
fun CreationExtras.aplikasiDataHewan(): AplikasiDataHewan = (
        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                as AplikasiDataHewan
        )

// Pembuat semua ViewModel
object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { LoginViewModel(aplikasiDataHewan().container.repositoryAuth) }

        initializer { RegisterViewModel(aplikasiDataHewan().container.repositoryAuth) }

        initializer { HomeViewModel(aplikasiDataHewan().container.repositoryDataHewan) }

        initializer { EntryViewModel(aplikasiDataHewan().container.repositoryDataHewan) }

        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                aplikasiDataHewan().container.repositoryDataHewan
            )
        }

        initializer {
            EditViewModel(
                this.createSavedStateHandle(),
                aplikasiDataHewan().container.repositoryDataHewan
            )
        }
    }
}
