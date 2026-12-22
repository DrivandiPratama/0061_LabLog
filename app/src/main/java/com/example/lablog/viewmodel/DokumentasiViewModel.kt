package com.example.lablog.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lablog.data.DokumentasiRepository
import com.example.lablog.data.DokumentasiRequest
import com.example.lablog.model.Dokumentasi
import kotlinx.coroutines.launch

data class DokumentasiUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val dataDokumentasi: List<Dokumentasi> = emptyList(),
    val pesan: String = "",
    val pesanForm: String = "",
    val pesanSukses: String = ""
)

class DokumentasiViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = DokumentasiRepository(application)

    var uiState by mutableStateOf(DokumentasiUiState())
        private set

    // READ
    fun ambilDokumentasi(idLog: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                pesan = ""
            )

            try {
                val response = repository.getDokumentasi(idLog)
                val body = response.body()

                if (response.isSuccessful && body != null) {
                    uiState = uiState.copy(
                        dataDokumentasi = body.data
                    )
                } else {
                    uiState = uiState.copy(
                        pesan = "Gagal mengambil dokumentasi"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    pesan = "Terjadi kesalahan koneksi"
                )
            } finally {
                uiState = uiState.copy(isLoading = false)
            }
        }
    }

    // CREATE
    fun tambahDokumentasi(
        idLog: Int,
        judul: String,
        namaFile: String,
        lokasiFile: String
    ) {
        if (judul.isBlank() || namaFile.isBlank() || lokasiFile.isBlank()) {
            uiState = uiState.copy(
                pesanForm = "Semua field wajib diisi"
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
                val request = DokumentasiRequest(
                    id_log = idLog,
                    judul = judul.trim(),
                    nama_file = namaFile.trim(),
                    lokasi_file = lokasiFile.trim()
                )

                val response = repository.tambahDokumentasi(request)
                val body = response.body()

                if (response.isSuccessful && body != null) {
                    uiState = uiState.copy(
                        dataDokumentasi = uiState.dataDokumentasi + body.data,
                        pesanSukses = body.message
                    )
                } else {
                    uiState = uiState.copy(
                        pesanForm = "Gagal menambahkan dokumentasi"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    pesanForm = "Terjadi kesalahan koneksi"
                )
            } finally {
                uiState = uiState.copy(isSaving = false)
            }
        }
    }

    // UPDATE
    fun editDokumentasi(
        id: Int,
        idLog: Int,
        judul: String,
        namaFile: String,
        lokasiFile: String
    ) {
        if (judul.isBlank() || namaFile.isBlank() || lokasiFile.isBlank()) {
            uiState = uiState.copy(
                pesanForm = "Semua field wajib diisi"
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
                val request = DokumentasiRequest(
                    id_log = idLog,
                    judul = judul.trim(),
                    nama_file = namaFile.trim(),
                    lokasi_file = lokasiFile.trim()
                )

                val response = repository.editDokumentasi(id, request)
                val body = response.body()

                if (response.isSuccessful && body != null) {
                    uiState = uiState.copy(
                        dataDokumentasi = uiState.dataDokumentasi.map {
                            if (it.id_dokumentasi == id) body.data
                            else it
                        },
                        pesanSukses = body.message
                    )
                } else {
                    uiState = uiState.copy(
                        pesanForm = "Gagal memperbarui dokumentasi"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    pesanForm = "Terjadi kesalahan koneksi"
                )
            } finally {
                uiState = uiState.copy(isSaving = false)
            }
        }
    }

    // DELETE
    fun hapusDokumentasi(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isDeleting = true,
                pesan = "",
                pesanSukses = ""
            )

            try {
                val response = repository.hapusDokumentasi(id)
                val body = response.body()

                if (response.isSuccessful && body != null) {
                    uiState = uiState.copy(
                        dataDokumentasi = uiState.dataDokumentasi.filter {
                            it.id_dokumentasi != id
                        },
                        pesanSukses = body.message
                    )
                } else {
                    uiState = uiState.copy(
                        pesan = "Gagal menghapus dokumentasi"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    pesan = "Terjadi kesalahan koneksi"
                )
            } finally {
                uiState = uiState.copy(isDeleting = false)
            }
        }
    }

    // SEARCH
    fun cariDokumentasi(idLog: Int, judul: String) {

        if (judul.isBlank()) {
            ambilDokumentasi(idLog)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                pesan = ""
            )

            try {
                val response = repository.searchDokumentasi(judul.trim())
                val body = response.body()

                if (response.isSuccessful && body != null) {
                    uiState = uiState.copy(
                        dataDokumentasi = body.data.filter {
                            it.id_log == idLog
                        }
                    )
                } else {
                    uiState = uiState.copy(
                        pesan = "Gagal mencari dokumentasi"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    pesan = "Terjadi kesalahan koneksi"
                )
            } finally {
                uiState = uiState.copy(isLoading = false)
            }
        }
    }
}