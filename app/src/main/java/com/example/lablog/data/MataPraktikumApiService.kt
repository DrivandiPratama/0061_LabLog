package com.example.lablog.data

import com.example.lablog.model.MataPraktikumRequest
import com.example.lablog.model.MataPraktikumResponse
import com.example.lablog.model.TambahMataPraktikumResponse
import com.example.lablog.model.HapusMataPraktikumResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Path

interface MataPraktikumApiService {

    @GET("api/mata-praktikum")
    suspend fun getMataPraktikum(): Response<MataPraktikumResponse>

    @POST("api/mata-praktikum")
    suspend fun tambahMataPraktikum(
        @Body request: MataPraktikumRequest
    ): Response<TambahMataPraktikumResponse>

    @PUT("api/mata-praktikum/{id}")
    suspend fun editMataPraktikum(
        @Path("id") id: Int,
        @Body request: MataPraktikumRequest
    ): Response<TambahMataPraktikumResponse>

    @DELETE("api/mata-praktikum/{id}")
    suspend fun hapusMataPraktikum(
        @Path("id") id: Int
    ): Response<HapusMataPraktikumResponse>
}
