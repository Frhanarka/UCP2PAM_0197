package com.example.ternakku.data

import android.content.Context
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)
    private val api = RetrofitClient.create(tokenManager)

    val authRepository = AuthRepository(api, tokenManager)
    val hewanRepository = HewanRepository(api)
}