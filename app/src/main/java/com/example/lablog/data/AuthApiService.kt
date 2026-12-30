package com.example.lablog.data

import com.example.lablog.model.LoginRequest
import com.example.lablog.model.LoginResponse
import com.example.lablog.model.RegisterRequest
import com.example.lablog.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import com.example.lablog.model.RefreshRequest
import com.example.lablog.model.RefreshResponse
import com.example.lablog.model.ProfileResponse
import com.example.lablog.model.UpdateProfileRequest
import retrofit2.http.PUT

data class HealthResponse(
    val status: String,
    val message: String
)
interface AuthApiService {

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @GET("api/health")
    suspend fun checkHealth(): Response<HealthResponse>

    @POST("api/auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshRequest
    ): Response<RefreshResponse>

    // Body logout dan refresh sama-sama berisi refreshToken.
    @POST("api/auth/logout")
    suspend fun logout(
        @Body request: RefreshRequest
    ): Response<LogoutResponse>

    // GET PROFILE
    @GET("api/auth/profile")
    suspend fun getProfile(): Response<ProfileResponse>

    // UPDATE PROFILE
    @PUT("api/auth/profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Response<ProfileResponse>
}

data class LogoutResponse(val message: String)
