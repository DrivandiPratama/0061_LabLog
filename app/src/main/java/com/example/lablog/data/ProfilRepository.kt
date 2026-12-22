package com.example.lablog.data

import android.content.Context
import com.example.lablog.model.ProfileResponse
import com.example.lablog.model.UpdateProfileRequest
import retrofit2.Response

class ProfilRepository(context: Context) {

    private val api = RetrofitClient.createProfilApi(context)

    suspend fun getProfile(): Response<ProfileResponse> {
        return api.getProfile()
    }

    suspend fun updateProfile(
        request: UpdateProfileRequest
    ): Response<ProfileResponse> {
        return api.updateProfile(request)
    }
}