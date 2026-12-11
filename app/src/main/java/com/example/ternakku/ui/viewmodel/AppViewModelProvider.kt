package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.TernakApplication

/** Factory untuk semua ViewModel, mengambil repository dari AppContainer. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { SessionViewModel(app().container.authRepository) }
        initializer { LoginViewModel(app().container.authRepository) }
        initializer { RegisterViewModel(app().container.authRepository) }
        initializer { HewanListViewModel(app().container.hewanRepository, app().container.authRepository) }
        initializer { HewanDetailViewModel(createSavedStateHandle(), app().container.hewanRepository) }
        initializer { HewanFormViewModel(createSavedStateHandle(), app().container.hewanRepository) }
    }
}

fun CreationExtras.app(): TernakApplication = this[APPLICATION_KEY] as TernakApplication
