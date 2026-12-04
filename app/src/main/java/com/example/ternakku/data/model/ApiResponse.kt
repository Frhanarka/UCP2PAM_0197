package com.example.ternakku.data.model

data class ApiResponse<T>(
    val success: Boolean?,
    val message: String?,
    val data: T?
)

// Backend punya 3 bentuk error: {message}, {success, message}, {success, errors[]}
data class ErrorResponse(
    val message: String?,
    val errors: List<ValidationError>?
)

data class ValidationError(
    val msg: String?
)