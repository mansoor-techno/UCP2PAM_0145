package com.example.ternakku.util

import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/** Status hasil operasi jaringan yang diamati oleh UI. */
sealed class Resource<out T> {
    data object Idle : Resource<Nothing>()
    data object Loading : Resource<Nothing>()
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
}

/**
 * Menjalankan pemanggilan API dan mengubah semua kemungkinan error
 * (HTTP 4xx/5xx, timeout, tidak ada koneksi) menjadi pesan yang mudah dibaca.
 */
suspend fun <T> safeApiCall(block: suspend () -> T): Resource<T> = try {
    Resource.Success(block())
} catch (e: HttpException) {
    Resource.Error(parseHttpError(e))
} catch (e: SocketTimeoutException) {
    Resource.Error("Server tidak merespons (timeout). Coba lagi.")
} catch (e: IOException) {
    Resource.Error("Tidak dapat terhubung ke server. Pastikan backend berjalan dan koneksi aktif.")
} catch (e: Exception) {
    Resource.Error(e.message ?: "Terjadi kesalahan tidak diketahui")
}

/** Membaca field "message" atau "errors[].msg" dari body error backend. */
private fun parseHttpError(e: HttpException): String {
    val fallback = when (e.code()) {
        400 -> "Data yang dikirim tidak valid"
        401 -> "Sesi tidak valid, silakan login kembali"
        403 -> "Token tidak valid atau kadaluarsa, silakan login kembali"
        404 -> "Data tidak ditemukan"
        in 500..599 -> "Terjadi kesalahan pada server"
        else -> "Error ${e.code()}"
    }
    return try {
        val body = e.response()?.errorBody()?.string().orEmpty()
        val json = JsonParser.parseString(body).asJsonObject
        when {
            json.has("errors") && json.get("errors").isJsonArray ->
                json.getAsJsonArray("errors").joinToString("\n") {
                    it.asJsonObject.get("msg")?.asString ?: ""
                }.ifBlank { fallback }
            json.has("message") -> json.get("message").asString
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
