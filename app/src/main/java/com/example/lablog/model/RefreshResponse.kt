package com.example.lablog.model

data class RefreshRequest(
    val refreshToken: String
)

data class RefreshResponse(
    val message: String,
    val accessToken: String
)