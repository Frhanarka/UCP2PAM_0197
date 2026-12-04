package com.example.ternakku.data.remote

import com.example.ternakku.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("hewan")
    suspend fun getHewan(): Response<ApiResponse<List<Hewan>>>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<ApiResponse<Hewan>>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<ApiResponse<Hewan>>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<ApiResponse<Hewan>>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<ApiResponse<Any>>
}