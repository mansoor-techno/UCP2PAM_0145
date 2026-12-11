package com.example.ternakku

import android.content.Context
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.AuthInterceptor
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

/** Dependency injection manual: satu instance untuk seluruh aplikasi. */
class AppContainer(context: Context) {
    private val tokenManager = TokenManager(context)

    private val _sessionExpired = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    /** Dipancarkan saat server menolak token (401/403). */
    val sessionExpired: SharedFlow<Unit> = _sessionExpired

    private val api = RetrofitClient.create(
        AuthInterceptor(tokenManager) { _sessionExpired.tryEmit(Unit) }
    )

    val authRepository = AuthRepository(api, tokenManager)
    val hewanRepository = HewanRepository(api)
}
