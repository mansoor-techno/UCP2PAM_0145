package com.example.ternakku.ui.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.util.Resource
import kotlinx.coroutines.launch

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var uiState by mutableStateOf(RegisterUiState())
        private set

    fun onUsernameChange(v: String) { uiState = uiState.copy(username = v, fieldErrors = uiState.fieldErrors - "username") }
    fun onEmailChange(v: String) { uiState = uiState.copy(email = v, fieldErrors = uiState.fieldErrors - "email") }
    fun onPasswordChange(v: String) { uiState = uiState.copy(password = v, fieldErrors = uiState.fieldErrors - "password") }
    fun onConfirmChange(v: String) { uiState = uiState.copy(confirmPassword = v, fieldErrors = uiState.fieldErrors - "confirm") }

    /** Aturan validasi sama dengan express-validator di backend. */
    private fun validate(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        val username = uiState.username.trim()
        when {
            username.isEmpty() -> errors["username"] = "Username wajib diisi"
            username.length < 3 -> errors["username"] = "Username minimal 3 karakter"
            username.any { it.isWhitespace() } -> errors["username"] = "Username tidak boleh mengandung spasi"
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(uiState.email.trim()).matches()) errors["email"] = "Format email salah"
        if (uiState.password.length < 8) errors["password"] = "Password minimal 8 karakter"
        if (uiState.confirmPassword != uiState.password) errors["confirm"] = "Konfirmasi password tidak sama"
        return errors
    }

    fun register() {
        val errors = validate()
        if (errors.isNotEmpty()) {
            uiState = uiState.copy(fieldErrors = errors)
            return
        }
        uiState = uiState.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            val result = authRepository.register(
                uiState.username.trim(), uiState.email.trim(), uiState.password
            )
            uiState = when (result) {
                is Resource.Success -> uiState.copy(isLoading = false, successMessage = result.data)
                is Resource.Error -> uiState.copy(isLoading = false, errorMessage = result.message)
                else -> uiState.copy(isLoading = false)
            }
        }
    }

    fun dismissError() { uiState = uiState.copy(errorMessage = null) }
}
