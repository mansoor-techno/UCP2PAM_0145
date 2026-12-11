package com.example.ternakku.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.navigation.Routes
import com.example.ternakku.util.Resource
import com.example.ternakku.util.isValidDate
import kotlinx.coroutines.launch

data class HewanFormUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = StatusHewan.TERSEDIA,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val saved: Boolean = false,
)

/** Dipakai untuk Create (id = -1) maupun Update (id > 0). */
class HewanFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: HewanRepository,
) : ViewModel() {

    private val hewanId: Int = savedStateHandle[Routes.ARG_ID] ?: -1
    val isEdit: Boolean = hewanId > 0

    var uiState by mutableStateOf(HewanFormUiState(isLoading = isEdit))
        private set

    init { if (isEdit) loadExisting() }

    private fun loadExisting() {
        viewModelScope.launch {
            uiState = when (val r = repository.getById(hewanId)) {
                is Resource.Success -> uiState.copy(
                    isLoading = false,
                    nama = r.data.nama,
                    jenis = r.data.jenis,
                    tanggalLahir = r.data.tanggalLahir.orEmpty(),
                    harga = r.data.harga.toString(),
                    status = r.data.status,
                )
                is Resource.Error -> uiState.copy(isLoading = false, errorMessage = r.message)
                else -> uiState
            }
        }
    }

    fun onNamaChange(v: String) { uiState = uiState.copy(nama = v, fieldErrors = uiState.fieldErrors - "nama") }
    fun onJenisChange(v: String) { uiState = uiState.copy(jenis = v, fieldErrors = uiState.fieldErrors - "jenis") }
    fun onTanggalChange(v: String) { uiState = uiState.copy(tanggalLahir = v, fieldErrors = uiState.fieldErrors - "tanggal") }
    fun onHargaChange(v: String) {
        if (v.all { it.isDigit() } && v.length <= 12) {
            uiState = uiState.copy(harga = v, fieldErrors = uiState.fieldErrors - "harga")
        }
    }
    fun onStatusChange(v: String) { uiState = uiState.copy(status = v) }

    private fun validate(): Map<String, String> {
        val e = mutableMapOf<String, String>()
        if (uiState.nama.isBlank()) e["nama"] = "Nama hewan wajib diisi"
        if (uiState.jenis.isBlank()) e["jenis"] = "Jenis hewan wajib diisi"
        if (uiState.tanggalLahir.isNotBlank() && !isValidDate(uiState.tanggalLahir.trim()))
            e["tanggal"] = "Format tanggal salah (YYYY-MM-DD)"
        val harga = uiState.harga.toLongOrNull()
        if (harga == null || harga <= 0) e["harga"] = "Harga harus berupa angka lebih dari 0"
        return e
    }

    fun save() {
        val errors = validate()
        if (errors.isNotEmpty()) {
            uiState = uiState.copy(fieldErrors = errors)
            return
        }
        val request = HewanRequest(
            nama = uiState.nama.trim(),
            jenis = uiState.jenis.trim(),
            tanggalLahir = uiState.tanggalLahir.trim().ifBlank { null },
            harga = uiState.harga.toLong(),
            status = uiState.status,
        )
        uiState = uiState.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            val result = if (isEdit) repository.update(hewanId, request) else repository.create(request)
            uiState = when (result) {
                is Resource.Success -> uiState.copy(isSaving = false, saved = true)
                is Resource.Error -> uiState.copy(isSaving = false, errorMessage = result.message)
                else -> uiState
            }
        }
    }

    fun dismissError() { uiState = uiState.copy(errorMessage = null) }
}
