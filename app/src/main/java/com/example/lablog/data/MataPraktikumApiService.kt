package com.example.lablog.data

import com.example.lablog.model.MataPraktikumRequest
import com.example.lablog.model.MataPraktikumResponse
import com.example.lablog.model.TambahMataPraktikumResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface MataPraktikumApiService {

    @GET("api/mata-praktikum")
    suspend fun getMataPraktikum(): Response<MataPraktikumResponse>

    @POST("api/mata-praktikum")
    suspend fun tambahMataPraktikum(
        @Body request: MataPraktikumRequest
    ): Response<TambahMataPraktikumResponse>
}
