package com.example.lablog.data

import com.example.lablog.model.LoginRequest
import com.example.lablog.model.LoginResponse
import com.example.lablog.model.RegisterRequest
import com.example.lablog.model.RegisterResponse
import retrofit2.Response
import com.example.lablog.model.RefreshRequest
import com.example.lablog.model.RefreshResponse

class AuthRepository {

    private val api = RetrofitClient.authApi

    suspend fun login(request: LoginRequest): Response<LoginResponse> {
        return api.login(request)
    }

    suspend fun register(request: RegisterRequest): Response<RegisterResponse> {
        return api.register(request)
    }

    suspend fun refreshToken(request: RefreshRequest): Response<RefreshResponse> {
        return api.refreshToken(request)
    }
}
