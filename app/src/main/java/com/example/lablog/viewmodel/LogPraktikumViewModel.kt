
package com.example.lablog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.lablog.data.LogPraktikumRepository
import com.example.lablog.data.LogPraktikumRequest
import com.example.lablog.model.LogPraktikum
import kotlinx.coroutines.launch

data class LogPraktikumUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val dataLogPraktikum: List<LogPraktikum> = emptyList(),
    val pesan: String = "",
    val pesanForm: String = "",
    val pesanSukses: String = ""
)

class LogPraktikumViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = LogPraktikumRepository(application)

    var uiState by mutableStateOf(LogPraktikumUiState())
        private set

    // Mengambil log berdasarkan sesi
    fun ambilLogPraktikum(idSesi: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, pesan = "")

            try {
                val response = repository.getLogPraktikum(idSesi)

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = uiState.copy(
                            isLoading = false,
                            dataLogPraktikum = hasil.data
                        )
                    } else {
                        uiState = uiState.copy(
                            isLoading = false,
                            pesan = hasil?.message ?: "Data tidak ditemukan."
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

    // Menambahkan log praktikum
    fun tambahLogPraktikum(
        idSesi: Int,
        judul: String,
        tujuan: String,
        langkahKerja: String,
        hasilPengamatan: String,
        kesimpulan: String
    ) {
        if (uiState.isSaving) return

        val judulBersih = judul.trim()

        if (judulBersih.isBlank()) {
            uiState = uiState.copy(
                pesanForm = "Judul kegiatan wajib diisi."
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
                val request = LogPraktikumRequest(
                    id_sesi = idSesi,
                    judul_kegiatan = judulBersih,
                    tujuan = tujuan.trim().ifBlank { null },
                    langkah_kerja = langkahKerja.trim().ifBlank { null },
                    hasil_pengamatan = hasilPengamatan.trim().ifBlank { null },
                    kesimpulan = kesimpulan.trim().ifBlank { null }
                )

                val response = repository.tambahLogPraktikum(request)

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = uiState.copy(
                            isSaving = false,
                            dataLogPraktikum = uiState.dataLogPraktikum + hasil.data,
                            pesanSukses = hasil.message
                        )
                    } else {
                        uiState = uiState.copy(
                            isSaving = false,
                            pesanForm = hasil?.message ?: "Gagal menambahkan log."
                        )
                    }
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        pesanForm = "Gagal menambahkan log: ${response.code()}"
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

    // Mengedit log praktikum
    fun editLogPraktikum(
        id: Int,
        idSesi: Int,
        judul: String,
        tujuan: String,
        langkahKerja: String,
        hasilPengamatan: String,
        kesimpulan: String
    ) {
        if (uiState.isSaving) return

        val judulBersih = judul.trim()

        if (judulBersih.isBlank()) {
            uiState = uiState.copy(
                pesanForm = "Judul kegiatan wajib diisi."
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
                val request = LogPraktikumRequest(
                    id_sesi = idSesi,
                    judul_kegiatan = judulBersih,
                    tujuan = tujuan.trim().ifBlank { null },
                    langkah_kerja = langkahKerja.trim().ifBlank { null },
                    hasil_pengamatan = hasilPengamatan.trim().ifBlank { null },
                    kesimpulan = kesimpulan.trim().ifBlank { null }
                )

                val response = repository.editLogPraktikum(id, request)

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = uiState.copy(
                            isSaving = false,
                            dataLogPraktikum = uiState.dataLogPraktikum.map {
                                if (it.id_log == id) hasil.data else it
                            },
                            pesanSukses = hasil.message
                        )
                    } else {
                        uiState = uiState.copy(
                            isSaving = false,
                            pesanForm = hasil?.message ?: "Gagal mengubah log."
                        )
                    }
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        pesanForm = "Gagal mengubah log: ${response.code()}"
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

    // Menghapus log praktikum
    fun hapusLogPraktikum(id: Int) {
        if (uiState.isDeleting) return

        viewModelScope.launch {
            uiState = uiState.copy(
                isDeleting = true,
                pesan = "",
                pesanSukses = ""
            )

            try {
                val response = repository.hapusLogPraktikum(id)

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = uiState.copy(
                            isDeleting = false,
                            dataLogPraktikum = uiState.dataLogPraktikum.filter {
                                it.id_log != id
                            },
                            pesanSukses = hasil.message
                        )
                    } else {
                        uiState = uiState.copy(
                            isDeleting = false,
                            pesan = hasil?.message ?: "Gagal menghapus log."
                        )
                    }
                } else {
                    uiState = uiState.copy(
                        isDeleting = false,
                        pesan = "Gagal menghapus log: ${response.code()}"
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
