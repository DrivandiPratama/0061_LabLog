package com.example.lablog.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    val confirmPassword: String
)

data class UpdateProfileRequest(
    val nama: String
)