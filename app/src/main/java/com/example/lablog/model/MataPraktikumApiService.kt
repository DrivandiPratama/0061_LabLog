package com.example.lablog.data

import com.example.lablog.model.MataPraktikumResponse
import retrofit2.Response
import retrofit2.http.GET

interface MataPraktikumApiService {

    @GET("api/mata-praktikum")
    suspend fun getMataPraktikum(): Response<MataPraktikumResponse>
}