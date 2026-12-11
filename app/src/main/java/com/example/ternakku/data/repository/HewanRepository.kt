package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.util.Resource
import com.example.ternakku.util.safeApiCall

/** Satu-satunya sumber data katalog hewan untuk ViewModel (CRUDS). */
class HewanRepository(private val api: ApiService) {

    suspend fun getAll(): Resource<List<Hewan>> =
        safeApiCall { api.getAllHewan().data.orEmpty() }

    suspend fun getById(id: Int): Resource<Hewan> =
        safeApiCall { api.getHewan(id).data ?: error("Hewan tidak ditemukan") }

    suspend fun create(request: HewanRequest): Resource<Hewan> =
        safeApiCall { api.createHewan(request).data ?: error("Gagal menambah data") }

    suspend fun update(id: Int, request: HewanRequest): Resource<Hewan> =
        safeApiCall { api.updateHewan(id, request).data ?: error("Gagal memperbarui data") }

    suspend fun delete(id: Int): Resource<String> =
        safeApiCall { api.deleteHewan(id).message ?: "Data hewan berhasil dihapus" }

    /** Search dilakukan di sisi klien: nama, jenis, atau status. */
    fun search(list: List<Hewan>, query: String, status: String?): List<Hewan> {
        val q = query.trim().lowercase()
        return list.filter { h ->
            (q.isEmpty() || h.nama.lowercase().contains(q) || h.jenis.lowercase().contains(q)) &&
                (status == null || h.status == status)
        }
    }
}
