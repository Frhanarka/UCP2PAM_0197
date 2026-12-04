package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "session")

class TokenManager(context: Context) {

    private val appContext = context.applicationContext

    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val USERNAME = stringPreferencesKey("username")
    }

    val token: Flow<String?> = appContext.dataStore.data.map { it[Keys.TOKEN] }
    val username: Flow<String?> = appContext.dataStore.data.map { it[Keys.USERNAME] }

    suspend fun saveSession(token: String, username: String) {
        appContext.dataStore.edit {
            it[Keys.TOKEN] = token
            it[Keys.USERNAME] = username
        }
    }

    suspend fun clear() {
        appContext.dataStore.edit { it.clear() }
    }
}