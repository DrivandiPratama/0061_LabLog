package com.example.lablog.data

import android.content.Context
import com.example.lablog.model.MataPraktikumResponse
import retrofit2.Response
import com.example.lablog.model.MataPraktikumRequest
import com.example.lablog.model.TambahMataPraktikumResponse
import com.example.lablog.model.HapusMataPraktikumResponse

class MataPraktikumRepository(context: Context) {

    private val api = RetrofitClient.createMataPraktikumApi(context)

    suspend fun getMataPraktikum(): Response<MataPraktikumResponse> {
        return api.getMataPraktikum()
    }

    suspend fun tambahMataPraktikum(
        request: MataPraktikumRequest
    ): Response<TambahMataPraktikumResponse> {
        return api.tambahMataPraktikum(request)
    }

    suspend fun editMataPraktikum(
        id: Int,
        request: MataPraktikumRequest
    ): Response<TambahMataPraktikumResponse> {
        return api.editMataPraktikum(id, request)
    }

    suspend fun hapusMataPraktikum(
        id: Int
    ): Response<HapusMataPraktikumResponse> {
        return api.hapusMataPraktikum(id)
    }
}
