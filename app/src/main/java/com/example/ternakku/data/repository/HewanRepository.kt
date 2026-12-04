package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.Resource
import com.example.ternakku.data.remote.safeApiCall

class HewanRepository(private val api: ApiService) {

    suspend fun getAll(): Resource<List<Hewan>> =
        when (val r = safeApiCall { api.getHewan() }) {
            is Resource.Success -> Resource.Success(r.data.data ?: emptyList())
            is Resource.Error -> r
        }

    suspend fun getById(id: Int): Resource<Hewan> =
        when (val r = safeApiCall { api.getHewanById(id) }) {
            is Resource.Success -> r.data.data
                ?.let { Resource.Success(it) }
                ?: Resource.Error("Data hewan tidak ditemukan")
            is Resource.Error -> r
        }

    suspend fun create(request: HewanRequest): Resource<Hewan> =
        when (val r = safeApiCall { api.createHewan(request) }) {
            is Resource.Success -> r.data.data
                ?.let { Resource.Success(it) }
                ?: Resource.Error("Server tidak mengembalikan data")
            is Resource.Error -> r
        }

    suspend fun update(id: Int, request: HewanRequest): Resource<Hewan> =
        when (val r = safeApiCall { api.updateHewan(id, request) }) {
            is Resource.Success -> r.data.data
                ?.let { Resource.Success(it) }
                ?: Resource.Error("Server tidak mengembalikan data")
            is Resource.Error -> r
        }

    suspend fun delete(id: Int): Resource<String> =
        when (val r = safeApiCall { api.deleteHewan(id) }) {
            is Resource.Success -> Resource.Success(r.data.message ?: "Data hewan berhasil dihapus")
            is Resource.Error -> r
        }
}