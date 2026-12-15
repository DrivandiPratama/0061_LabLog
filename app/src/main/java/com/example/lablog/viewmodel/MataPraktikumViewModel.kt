package com.example.lablog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lablog.data.MataPraktikumRepository
import com.example.lablog.model.MataPraktikum
import kotlinx.coroutines.launch

data class MataPraktikumUiState(
    val isLoading: Boolean = false,
    val dataMataPraktikum: List<MataPraktikum> = emptyList(),
    val pesan: String = ""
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
}
