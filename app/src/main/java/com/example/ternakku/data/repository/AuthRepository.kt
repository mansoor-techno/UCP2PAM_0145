package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.UserDto
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.util.Resource
import com.example.ternakku.util.safeApiCall
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager,
) {
    val tokenFlow: Flow<String?> = tokenManager.tokenFlow
    val usernameFlow: Flow<String?> = tokenManager.usernameFlow

    suspend fun login(email: String, password: String): Resource<UserDto> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        return when (result) {
            is Resource.Success -> {
                tokenManager.saveSession(result.data.token, result.data.user.username)
                Resource.Success(result.data.user)
            }
            is Resource.Error -> result
            else -> Resource.Error("Login gagal")
        }
    }

    suspend fun register(username: String, email: String, password: String): Resource<String> {
        val result = safeApiCall { api.register(RegisterRequest(username, email, password)) }
        return when (result) {
            is Resource.Success -> Resource.Success(result.data.message ?: "Registrasi berhasil")
            is Resource.Error -> result
            else -> Resource.Error("Registrasi gagal")
        }
    }

    suspend fun logout() = tokenManager.clear()
}
