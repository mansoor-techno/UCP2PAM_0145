package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Authentication: menyisipkan header "Authorization: Bearer <token>" ke setiap request
 * yang membutuhkan token. Endpoint /auth/ tidak diberi token.
 * Bila server membalas 401/403 (token tidak ada / kadaluarsa), sesi dihapus
 * dan [onUnauthorized] dipanggil agar UI kembali ke halaman Login.
 */
class AuthInterceptor(
    private val tokenManager: TokenManager,
    private val onUnauthorized: () -> Unit,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val isAuthEndpoint = original.url.encodedPath.contains("/auth/")

        val request = if (isAuthEndpoint) original else {
            val token = runBlocking { tokenManager.getToken() }
            if (token.isNullOrBlank()) original
            else original.newBuilder().header("Authorization", "Bearer $token").build()
        }

        val response = chain.proceed(request)
        if (!isAuthEndpoint && (response.code == 401 || response.code == 403)) {
            runBlocking { tokenManager.clear() }
            onUnauthorized()
        }
        return response
    }
}
