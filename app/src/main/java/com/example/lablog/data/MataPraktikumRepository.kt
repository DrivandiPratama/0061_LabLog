package com.example.lablog.data

import android.content.Context
import com.example.lablog.model.MataPraktikumResponse
import retrofit2.Response

class MataPraktikumRepository(context: Context) {

    private val api = RetrofitClient.createMataPraktikumApi(context)

    suspend fun getMataPraktikum(): Response<MataPraktikumResponse> {
        return api.getMataPraktikum()
    }
}
