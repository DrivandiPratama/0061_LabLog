package com.example.lablog.data

import com.example.lablog.model.AlatBahan
import retrofit2.Response
import retrofit2.http.*

data class AlatBahanResponse(
    val status: String,
    val message: String,
    val data: List<AlatBahan>
)

data class TambahAlatBahanResponse(
    val status: String,
    val message: String,
    val data: AlatBahan
)

data class HapusAlatBahanResponse(
    val status: String,
    val message: String
)

data class AlatBahanRequest(
    val id_sesi: Int,
    val nama: String,
    val jenis: String,
    val jumlah: Int,
    val keterangan: String?
)

interface AlatBahanApiService {

    @GET("api/alat-bahan/sesi/{id_sesi}")
    suspend fun getAlatBahan(
        @Path("id_sesi") idSesi: Int
    ): Response<AlatBahanResponse>

    @POST("api/alat-bahan")
    suspend fun tambahAlatBahan(
        @Body request: AlatBahanRequest
    ): Response<TambahAlatBahanResponse>

    @PUT("api/alat-bahan/{id}")
    suspend fun editAlatBahan(
        @Path("id") id: Int,
        @Body request: AlatBahanRequest
    ): Response<TambahAlatBahanResponse>

    @DELETE("api/alat-bahan/{id}")
    suspend fun hapusAlatBahan(
        @Path("id") id: Int
    ): Response<HapusAlatBahanResponse>
}