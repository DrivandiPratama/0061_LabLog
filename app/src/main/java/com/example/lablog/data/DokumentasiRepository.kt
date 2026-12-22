package com.example.lablog.data

import android.content.Context

class DokumentasiRepository(context: Context) {

    private val api = RetrofitClient.createDokumentasiApi(context)

    suspend fun getDokumentasi(idLog: Int) =
        api.getDokumentasi(idLog)

    suspend fun tambahDokumentasi(request: DokumentasiRequest) =
        api.tambahDokumentasi(request)

    suspend fun editDokumentasi(id: Int, request: DokumentasiRequest) =
        api.editDokumentasi(id, request)

    suspend fun hapusDokumentasi(id: Int) =
        api.hapusDokumentasi(id)

    suspend fun searchDokumentasi(judul: String) =
        api.searchDokumentasi(judul)
}