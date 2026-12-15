package com.example.lablog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lablog.data.MataPraktikumRepository
import com.example.lablog.model.MataPraktikum
import kotlinx.coroutines.launch
import com.example.lablog.model.MataPraktikumRequest

data class MataPraktikumUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val dataMataPraktikum: List<MataPraktikum> = emptyList(),
    val pesan: String = "",
    val pesanSukses: String = ""
)

class MataPraktikumViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = MataPraktikumRepository(application)

    var uiState = MataPraktikumUiState()
        private set

    fun ambilMataPraktikum() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, pesan = "")

            try {
                val response = repository.getMataPraktikum()

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = uiState.copy(
                            isLoading = false,
                            dataMataPraktikum = hasil.data
                        )
                    } else {
                        uiState = uiState.copy(
                            isLoading = false,
                            pesan = hasil?.message ?: "Data tidak ditemukan"
                        )
                    }
                } else {
                    uiState = uiState.copy(
                        isLoading = false,
                        pesan = "Gagal mengambil data: ${response.code()}"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    pesan = "Terjadi kesalahan koneksi: ${e.message}"
                )
            }
        }
    }

    fun tambahMataPraktikum(
        nama: String,
        deskripsi: String
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isSaving = true,
                pesan = "",
                pesanSukses = ""
            )

            try {
                val request = MataPraktikumRequest(
                    nama_mata_praktikum = nama.trim(),
                    deskripsi = deskripsi.trim().ifBlank { null }
                )

                val response = repository.tambahMataPraktikum(request)

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = uiState.copy(
                            isSaving = false,
                            dataMataPraktikum = uiState.dataMataPraktikum + hasil.data,
                            pesanSukses = hasil.message
                        )
                    } else {
                        uiState = uiState.copy(
                            isSaving = false,
                            pesan = hasil?.message ?: "Gagal menambahkan data"
                        )
                    }
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        pesan = "Gagal menambahkan data: ${response.code()}"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isSaving = false,
                    pesan = "Terjadi kesalahan koneksi: ${e.message}"
                )
            }
        }
    }
}
