package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.Resource
import com.example.ternakku.data.remote.safeApiCall
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    val token: Flow<String?> = tokenManager.token
    val username: Flow<String?> = tokenManager.username

    suspend fun login(email: String, password: String): Resource<Unit> {
        // Backend menyimpan email dalam bentuk ternormalisasi (huruf kecil)
        val request = LoginRequest(email.trim().lowercase(), password)

        return when (val result = safeApiCall { api.login(request) }) {
            is Resource.Success -> {
                val body = result.data
                tokenManager.saveSession(body.token, body.user.username)
                Resource.Success(Unit)
            }
            is Resource.Error -> result
        }
    }

    suspend fun logout() {
        tokenManager.clear()
    }
}