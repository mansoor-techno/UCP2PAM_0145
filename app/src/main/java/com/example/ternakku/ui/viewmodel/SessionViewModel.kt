package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class SessionState { CHECKING, LOGGED_IN, LOGGED_OUT }

/** Menentukan halaman awal (Login atau Home) berdasarkan token yang tersimpan. */
class SessionViewModel(authRepository: AuthRepository) : ViewModel() {
    val state: StateFlow<SessionState> = authRepository.tokenFlow
        .map { if (it.isNullOrBlank()) SessionState.LOGGED_OUT else SessionState.LOGGED_IN }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.CHECKING)
}
