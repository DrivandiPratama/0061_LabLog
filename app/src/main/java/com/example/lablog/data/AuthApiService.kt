package com.example.lablog.data

import com.example.lablog.model.LoginRequest
import com.example.lablog.model.LoginResponse
import com.example.lablog.model.RegisterRequest
import com.example.lablog.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>
}