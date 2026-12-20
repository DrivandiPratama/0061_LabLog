package com.example.lablog.data

import com.example.lablog.model.LogPraktikum
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class LogPraktikumResponse(
    val status: String,
    val message: String,
    val data: List<LogPraktikum>
)

data class TambahLogPraktikumResponse(
    val status: String,
    val message: String,
    val data: LogPraktikum
)

data class HapusLogPraktikumResponse(
    val status: String,
    val message: String
)

data class LogPraktikumRequest(
    val id_sesi: Int,
    val judul_kegiatan: String,
    val tujuan: String?,
    val langkah_kerja: String?,
    val hasil_pengamatan: String?,
    val kesimpulan: String?
)

interface LogPraktikumApiService {

    // Mengambil log berdasarkan sesi
    @GET("api/log-praktikum/sesi/{id_sesi}")
    suspend fun getLogPraktikum(
        @Path("id_sesi") idSesi: Int
    ): Response<LogPraktikumResponse>

    // Menambahkan log
    @POST("api/log-praktikum")
    suspend fun tambahLogPraktikum(
        @Body request: LogPraktikumRequest
    ): Response<TambahLogPraktikumResponse>

    // Mengedit log
    @PUT("api/log-praktikum/{id}")
    suspend fun editLogPraktikum(
        @Path("id") id: Int,
        @Body request: LogPraktikumRequest
    ): Response<TambahLogPraktikumResponse>

    // Menghapus log
    @DELETE("api/log-praktikum/{id}")
    suspend fun hapusLogPraktikum(
        @Path("id") id: Int
    ): Response<HapusLogPraktikumResponse>
}