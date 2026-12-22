package com.example.lablog.data

import com.example.lablog.model.Dokumentasi
import retrofit2.Response
import retrofit2.http.*

data class DokumentasiResponse(
    val status: String,
    val message: String,
    val data: List<Dokumentasi>
)

data class TambahDokumentasiResponse(
    val status: String,
    val message: String,
    val data: Dokumentasi
)

data class HapusDokumentasiResponse(
    val status: String,
    val message: String
)

data class DokumentasiRequest(
    val id_log: Int,
    val judul: String,
    val nama_file: String,
    val lokasi_file: String
)

interface DokumentasiApiService {

    @GET("api/dokumentasi/log/{id_log}")
    suspend fun getDokumentasi(
        @Path("id_log") idLog: Int
    ): Response<DokumentasiResponse>

    @POST("api/dokumentasi")
    suspend fun tambahDokumentasi(
        @Body request: DokumentasiRequest
    ): Response<TambahDokumentasiResponse>

    @PUT("api/dokumentasi/{id}")
    suspend fun editDokumentasi(
        @Path("id") id: Int,
        @Body request: DokumentasiRequest
    ): Response<TambahDokumentasiResponse>

    @DELETE("api/dokumentasi/{id}")
    suspend fun hapusDokumentasi(
        @Path("id") id: Int
    ): Response<HapusDokumentasiResponse>

    @GET("api/dokumentasi/search")
    suspend fun searchDokumentasi(
        @Query("judul") judul: String
    ): Response<DokumentasiResponse>
}