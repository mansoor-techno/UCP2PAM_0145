package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanListUiState(
    val items: List<Hewan> = emptyList(),
    val totalCount: Int = 0,
    val query: String = "",
    val statusFilter: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val username: String = "",
)

class HewanListViewModel(
    private val hewanRepository: HewanRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val allItems = MutableStateFlow<List<Hewan>>(emptyList())
    private val query = MutableStateFlow("")
    private val statusFilter = MutableStateFlow<String?>(null)
    private val meta = MutableStateFlow(HewanListUiState())

    /** Daftar + hasil Search digabung secara reaktif. */
    val uiState: StateFlow<HewanListUiState> = combine(
        allItems, query, statusFilter, meta, authRepository.usernameFlow
    ) { list, q, status, m, user ->
        m.copy(
            items = hewanRepository.search(list, q, status),
            totalCount = list.size,
            query = q,
            statusFilter = status,
            username = user.orEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HewanListUiState(isLoading = true))

    // refresh() dipanggil oleh layar setiap ON_RESUME agar data selalu sinkron.

    fun refresh() {
        meta.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = hewanRepository.getAll()) {
                is Resource.Success -> {
                    allItems.value = result.data
                    meta.update { it.copy(isLoading = false) }
                }
                is Resource.Error -> meta.update { it.copy(isLoading = false, errorMessage = result.message) }
                else -> Unit
            }
        }
    }

    fun onQueryChange(value: String) { query.value = value }
    fun onStatusFilterChange(value: String?) { statusFilter.value = value }
    fun dismissError() = meta.update { it.copy(errorMessage = null) }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onDone()
        }
    }
}
