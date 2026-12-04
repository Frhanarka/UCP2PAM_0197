package com.example.ternakku.data.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserDto(
    val id: String,
    val username: String
)

data class LoginResponse(
    val message: String?,
    val token: String,
    val user: UserDto
)