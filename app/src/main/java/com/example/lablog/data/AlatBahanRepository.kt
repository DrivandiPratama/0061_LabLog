package com.example.lablog.data

import android.content.Context

class AlatBahanRepository(context: Context) {

    private val api = RetrofitClient.createAlatBahanApi(context)

    suspend fun getAlatBahan(idSesi: Int) =
        api.getAlatBahan(idSesi)

    suspend fun tambahAlatBahan(request: AlatBahanRequest) =
        api.tambahAlatBahan(request)

    suspend fun editAlatBahan(id: Int, request: AlatBahanRequest) =
        api.editAlatBahan(id, request)

    suspend fun hapusAlatBahan(id: Int) =
        api.hapusAlatBahan(id)
}