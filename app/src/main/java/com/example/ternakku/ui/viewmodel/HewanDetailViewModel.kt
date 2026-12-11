package com.example.ternakku.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.navigation.Routes
import com.example.ternakku.util.Resource
import kotlinx.coroutines.launch

data class HewanDetailUiState(
    val hewan: Hewan? = null,
    val isLoading: Boolean = true,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null,
    val deleted: Boolean = false,
)

class HewanDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: HewanRepository,
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[Routes.ARG_ID])

    var uiState by mutableStateOf(HewanDetailUiState())
        private set

    // load() dipanggil layar setiap ON_RESUME (pertama tampil & setelah kembali dari edit).

    fun load() {
        uiState = uiState.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            uiState = when (val r = repository.getById(hewanId)) {
                is Resource.Success -> uiState.copy(isLoading = false, hewan = r.data)
                is Resource.Error -> uiState.copy(isLoading = false, errorMessage = r.message)
                else -> uiState
            }
        }
    }

    fun delete() {
        uiState = uiState.copy(isDeleting = true, errorMessage = null)
        viewModelScope.launch {
            uiState = when (val r = repository.delete(hewanId)) {
                is Resource.Success -> uiState.copy(isDeleting = false, deleted = true)
                is Resource.Error -> uiState.copy(isDeleting = false, errorMessage = r.message)
                else -> uiState
            }
        }
    }

    fun dismissError() { uiState = uiState.copy(errorMessage = null) }
}
