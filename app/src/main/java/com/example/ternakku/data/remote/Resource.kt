package com.example.ternakku.data.remote

import com.example.ternakku.data.model.ErrorResponse
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}

suspend fun <T> safeApiCall(call: suspend () -> Response<T>): Resource<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) Resource.Success(body)
            else Resource.Error("Response kosong dari server", response.code())
        } else {
            Resource.Error(parseErrorMessage(response), response.code())
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Resource.Error("Tidak dapat terhubung ke server. Periksa koneksi dan alamat server.")
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Terjadi kesalahan tak terduga")
    }
}

private fun <T> parseErrorMessage(response: Response<T>): String {
    val raw = response.errorBody()?.string()
    if (!raw.isNullOrBlank()) {
        try {
            val err = Gson().fromJson(raw, ErrorResponse::class.java)
            err?.message?.let { return it }
            err?.errors?.firstOrNull()?.msg?.let { return it }
        } catch (e: Exception) {
            // body bukan JSON (misal halaman HTML 404), pakai pesan umum di bawah
        }
    }
    return "Terjadi kesalahan (kode ${response.code()})"
}