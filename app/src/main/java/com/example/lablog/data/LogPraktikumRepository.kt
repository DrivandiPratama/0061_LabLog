package com.example.lablog.data

import android.content.Context
import retrofit2.Response

class LogPraktikumRepository(context: Context) {

    private val api = RetrofitClient.createLogPraktikumApi(context)

    // Mengambil log berdasarkan sesi
    suspend fun getLogPraktikum(
        idSesi: Int
    ): Response<LogPraktikumResponse> {
        return api.getLogPraktikum(idSesi)
    }

    // Menambahkan log
    suspend fun tambahLogPraktikum(
        request: LogPraktikumRequest
    ): Response<TambahLogPraktikumResponse> {
        return api.tambahLogPraktikum(request)
    }

    // Mengedit log
    suspend fun editLogPraktikum(
        id: Int,
        request: LogPraktikumRequest
    ): Response<TambahLogPraktikumResponse> {
        return api.editLogPraktikum(id, request)
    }

    // Menghapus log
    suspend fun hapusLogPraktikum(
        id: Int
    ): Response<HapusLogPraktikumResponse> {
        return api.hapusLogPraktikum(id)
    }
}