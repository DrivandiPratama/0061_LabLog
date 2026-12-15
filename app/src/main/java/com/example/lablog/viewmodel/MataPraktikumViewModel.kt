package com.example.lablog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lablog.data.MataPraktikumRepository
import com.example.lablog.model.MataPraktikum
import kotlinx.coroutines.launch
import com.example.lablog.model.MataPraktikumRequest
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import android.util.Log

data class MataPraktikumUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val dataMataPraktikum: List<MataPraktikum> = emptyList(),
    val pesan: String = "",
    val pesanForm: String = "",
    val pesanSukses: String = ""
)
class MataPraktikumViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = MataPraktikumRepository(application)

    var uiState by mutableStateOf(MataPraktikumUiState())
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
        if (uiState.isSaving) return

        val namaBersih = nama.trim()
        val deskripsiBersih = deskripsi.trim()

        if (namaBersih.isBlank()) {
            uiState = uiState.copy(
                pesanForm = "Nama mata praktikum wajib diisi."
            )
            return
        }

        Log.d("CEK_DUPLIKAT", "Jumlah data: ${uiState.dataMataPraktikum.size}")
        Log.d("CEK_DUPLIKAT", "Input nama: $namaBersih")
        Log.d("CEK_DUPLIKAT", "Input deskripsi: $deskripsiBersih")

        uiState.dataMataPraktikum.forEach {
            Log.d(
                "CEK_DUPLIKAT",
                "Data tersimpan: ${it.nama_mata_praktikum} | ${it.deskripsi}"
            )
        }

        // Memeriksa kombinasi nama dan deskripsi
        val dataDuplikat = uiState.dataMataPraktikum.any {
            it.nama_mata_praktikum.trim().equals(
                namaBersih,
                ignoreCase = true
            ) &&
                    (it.deskripsi ?: "").trim().equals(
                        deskripsiBersih,
                        ignoreCase = true
                    )
        }

        if (dataDuplikat) {
            uiState = uiState.copy(
                pesanForm = "Mata praktikum dengan nama dan deskripsi tersebut sudah ada."
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isSaving = true,
                pesanForm = "",
                pesanSukses = ""
            )

            try {
                val request = MataPraktikumRequest(
                    nama_mata_praktikum = namaBersih,
                    deskripsi = deskripsiBersih.ifBlank { null }
                )

                val response = repository.tambahMataPraktikum(request)

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = uiState.copy(
                            isSaving = false,
                            dataMataPraktikum = uiState.dataMataPraktikum + hasil.data,
                            pesanForm = "",
                            pesanSukses = hasil.message
                        )
                    } else {
                        uiState = uiState.copy(
                            isSaving = false,
                            pesanForm = hasil?.message ?: "Gagal menambahkan data."
                        )
                    }
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        pesanForm = "Gagal menambahkan data: ${response.code()}"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isSaving = false,
                    pesanForm = "Terjadi kesalahan koneksi: ${e.message}"
                )
            }
        }
    }

    fun editMataPraktikum(
        id: Int,
        nama: String,
        deskripsi: String
    ) {
        if (uiState.isSaving) return

        val namaBersih = nama.trim()
        val deskripsiBersih = deskripsi.trim()

        if (namaBersih.isBlank()) {
            uiState = uiState.copy(
                pesanForm = "Nama mata praktikum wajib diisi."
            )
            return
        }

        // Cek duplikasi, kecuali data yang sedang diedit
        val dataDuplikat = uiState.dataMataPraktikum.any {
            it.id_mata_praktikum != id &&
                    it.nama_mata_praktikum.trim().equals(
                        namaBersih,
                        ignoreCase = true
                    ) &&
                    (it.deskripsi ?: "").trim().equals(
                        deskripsiBersih,
                        ignoreCase = true
                    )
        }

        if (dataDuplikat) {
            uiState = uiState.copy(
                pesanForm = "Nama dan deskripsi tersebut sudah digunakan."
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isSaving = true,
                pesanForm = "",
                pesanSukses = ""
            )

            try {
                val request = MataPraktikumRequest(
                    nama_mata_praktikum = namaBersih,
                    deskripsi = deskripsiBersih.ifBlank { null }
                )

                val response = repository.editMataPraktikum(id, request)

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = uiState.copy(
                            isSaving = false,
                            dataMataPraktikum = uiState.dataMataPraktikum.map {
                                if (it.id_mata_praktikum == id) hasil.data else it
                            },
                            pesanForm = "",
                            pesanSukses = hasil.message
                        )
                    } else {
                        uiState = uiState.copy(
                            isSaving = false,
                            pesanForm = hasil?.message ?: "Gagal mengubah data."
                        )
                    }
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        pesanForm = "Gagal mengubah data: ${response.code()}"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isSaving = false,
                    pesanForm = "Terjadi kesalahan koneksi: ${e.message}"
                )
            }
        }
    }

    fun hapusMataPraktikum(id: Int) {
        if (uiState.isDeleting) return

        viewModelScope.launch {
            uiState = uiState.copy(
                isDeleting = true,
                pesan = "",
                pesanSukses = ""
            )

            try {
                val response = repository.hapusMataPraktikum(id)

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = uiState.copy(
                            isDeleting = false,
                            dataMataPraktikum = uiState.dataMataPraktikum.filter {
                                it.id_mata_praktikum != id
                            },
                            pesanSukses = hasil.message
                        )
                    } else {
                        uiState = uiState.copy(
                            isDeleting = false,
                            pesan = hasil?.message ?: "Gagal menghapus data."
                        )
                    }
                } else {
                    uiState = uiState.copy(
                        isDeleting = false,
                        pesan = "Gagal menghapus data: ${response.code()}"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isDeleting = false,
                    pesan = "Terjadi kesalahan koneksi: ${e.message}"
                )
            }
        }
    }
}
