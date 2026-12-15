package com.example.lablog.data

import android.content.Context
import retrofit2.Response

class SesiPraktikumRepository(context: Context) {

    private val api = RetrofitClient
        .createSesiPraktikumApi(context)

    suspend fun getSesiPraktikum(
        idMataPraktikum: Int
    ): Response<SesiPraktikumResponse> {
        return api.getSesiPraktikum(idMataPraktikum)
    }

    suspend fun tambahSesiPraktikum(
        request: SesiPraktikumRequest
    ): Response<TambahSesiPraktikumResponse> {
        return api.tambahSesiPraktikum(request)
    }

    suspend fun editSesiPraktikum(
        id: Int,
        request: SesiPraktikumRequest
    ): Response<TambahSesiPraktikumResponse> {
        return api.editSesiPraktikum(id, request)
    }

    suspend fun hapusSesiPraktikum(
        id: Int
    ): Response<HapusSesiPraktikumResponse> {
        return api.hapusSesiPraktikum(id)
    }
}
