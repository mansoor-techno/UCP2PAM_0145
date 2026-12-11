package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

/** Representasi tabel Hewan (katalog) dari model Sequelize backend. */
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Long,
    val status: String,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

/** Body untuk POST & PUT /hewan */
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Long,
    val status: String,
)

/** Bungkus response standar backend: { success, message, data } */
data class ApiResponse<T>(
    val success: Boolean? = null,
    val message: String? = null,
    val data: T? = null,
)

object StatusHewan {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"
    val all = listOf(TERSEDIA, TERJUAL)
}
