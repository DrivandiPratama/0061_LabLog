package com.example.lablog.model

data class LoginResponse(
    val status: String,
    val message: String,
    val data: LoginData
)

data class LoginData(
    val id_user: Int,
    val nama: String,
    val email: String,
    val role: String,
    val accessToken: String,
    val refreshToken: String
)

data class RegisterResponse(
    val status: String,
    val message: String,
    val data: RegisterData
)

data class RegisterData(
    val id_user: Int,
    val nama: String,
    val email: String,
    val role: String
)

data class ProfileResponse(
    val status: String,
    val message: String,
    val data: RegisterData
)