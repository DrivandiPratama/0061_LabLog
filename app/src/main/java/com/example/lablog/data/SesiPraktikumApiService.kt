package com.example.lablog.data

import com.example.lablog.model.SesiPraktikum
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class SesiPraktikumResponse(
    val status: String,
    val message: String,
    val data: List<SesiPraktikum>
)

data class TambahSesiPraktikumResponse(
    val status: String,
    val message: String,
    val data: SesiPraktikum
)

data class HapusSesiPraktikumResponse(
    val status: String,
    val message: String
)

data class SesiPraktikumRequest(
    val id_mata_praktikum: Int,
    val judul_sesi: String,
    val tanggal: String,
    val pertemuan: Int,
    val deskripsi: String?
)

interface SesiPraktikumApiService {

    @GET("api/sesi-praktikum/mata-praktikum/{id_mata_praktikum}")
    suspend fun getSesiPraktikum(
        @Path("id_mata_praktikum") idMataPraktikum: Int
    ): Response<SesiPraktikumResponse>

    @POST("api/sesi-praktikum")
    suspend fun tambahSesiPraktikum(
        @Body request: SesiPraktikumRequest
    ): Response<TambahSesiPraktikumResponse>

    @PUT("api/sesi-praktikum/{id}")
    suspend fun editSesiPraktikum(
        @Path("id") id: Int,
        @Body request: SesiPraktikumRequest
    ): Response<TambahSesiPraktikumResponse>

    @DELETE("api/sesi-praktikum/{id}")
    suspend fun hapusSesiPraktikum(
        @Path("id") id: Int
    ): Response<HapusSesiPraktikumResponse>
}
