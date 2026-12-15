package com.example.lablog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.lablog.data.SesiPraktikumRepository
import com.example.lablog.data.SesiPraktikumRequest
import com.example.lablog.model.SesiPraktikum
import kotlinx.coroutines.launch

data class SesiPraktikumUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val dataSesiPraktikum: List<SesiPraktikum> = emptyList(),
    val pesan: String = "",
    val pesanForm: String = "",
    val pesanSukses: String = ""
)

class SesiPraktikumViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = SesiPraktikumRepository(application)

    var uiState by mutableStateOf(SesiPraktikumUiState())
        private set

    // Mengambil sesi berdasarkan mata praktikum
    fun ambilSesiPraktikum(idMataPraktikum: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, pesan = "")

            try {
                val response = repository.getSesiPraktikum(idMataPraktikum)

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = uiState.copy(
                            isLoading = false,
                            dataSesiPraktikum = hasil.data.sortedBy { it.pertemuan }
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

    // Menambahkan sesi praktikum
    fun tambahSesiPraktikum(
        idMataPraktikum: Int,
        judul: String,
        tanggal: String,
        pertemuan: Int,
        deskripsi: String
    ) {
        if (uiState.isSaving) return

        val judulBersih = judul.trim()
        val deskripsiBersih = deskripsi.trim()

        if (judulBersih.isBlank()) {
            uiState = uiState.copy(pesanForm = "Judul sesi wajib diisi.")
            return
        }

        if (pertemuan !in 1..16) {
            uiState = uiState.copy(
                pesanForm = "Nomor pertemuan harus antara 1 sampai 16."
            )
            return
        }

        if (tanggal.isBlank()) {
            uiState = uiState.copy(pesanForm = "Tanggal wajib diisi.")
            return
        }

        val duplikat = uiState.dataSesiPraktikum.any {
            it.pertemuan == pertemuan
        }

        if (duplikat) {
            uiState = uiState.copy(
                pesanForm = "Nomor pertemuan tersebut sudah digunakan."
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, pesanForm = "", pesanSukses = "")

            try {
                val request = SesiPraktikumRequest(
                    id_mata_praktikum = idMataPraktikum,
                    judul_sesi = judulBersih,
                    tanggal = tanggal,
                    pertemuan = pertemuan,
                    deskripsi = deskripsiBersih.ifBlank { null }
                )

                val response = repository.tambahSesiPraktikum(request)

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = uiState.copy(
                            isSaving = false,
                            dataSesiPraktikum = (
                                    uiState.dataSesiPraktikum + hasil.data
                                    ).sortedBy { it.pertemuan },
                            pesanSukses = hasil.message
                        )
                    } else {
                        uiState = uiState.copy(
                            isSaving = false,
                            pesanForm = hasil?.message ?: "Gagal menambahkan sesi."
                        )
                    }
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        pesanForm = "Gagal menambahkan sesi: ${response.code()}"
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

    // Mengedit sesi praktikum
    fun editSesiPraktikum(
        id: Int,
        idMataPraktikum: Int,
        judul: String,
        tanggal: String,
        pertemuan: Int,
        deskripsi: String
    ) {
        if (uiState.isSaving) return

        val judulBersih = judul.trim()
        val deskripsiBersih = deskripsi.trim()

        if (judulBersih.isBlank()) {
            uiState = uiState.copy(pesanForm = "Judul sesi wajib diisi.")
            return
        }

        if (pertemuan !in 1..16) {
            uiState = uiState.copy(
                pesanForm = "Nomor pertemuan harus antara 1 sampai 16."
            )
            return
        }

        if (tanggal.isBlank()) {
            uiState = uiState.copy(pesanForm = "Tanggal wajib diisi.")
            return
        }

        val duplikat = uiState.dataSesiPraktikum.any {
            it.id_sesi != id && it.pertemuan == pertemuan
        }

        if (duplikat) {
            uiState = uiState.copy(
                pesanForm = "Nomor pertemuan tersebut sudah digunakan."
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, pesanForm = "", pesanSukses = "")

            try {
                val request = SesiPraktikumRequest(
                    id_mata_praktikum = idMataPraktikum,
                    judul_sesi = judulBersih,
                    tanggal = tanggal,
                    pertemuan = pertemuan,
                    deskripsi = deskripsiBersih.ifBlank { null }
                )

                val response = repository.editSesiPraktikum(id, request)

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = uiState.copy(
                            isSaving = false,
                            dataSesiPraktikum = uiState.dataSesiPraktikum
                                .map { if (it.id_sesi == id) hasil.data else it }
                                .sortedBy { it.pertemuan },
                            pesanSukses = hasil.message
                        )
                    } else {
                        uiState = uiState.copy(
                            isSaving = false,
                            pesanForm = hasil?.message ?: "Gagal mengubah sesi."
                        )
                    }
                } else {
                    uiState = uiState.copy(
                        isSaving = false,
                        pesanForm = "Gagal mengubah sesi: ${response.code()}"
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

    // Menghapus sesi praktikum
    fun hapusSesiPraktikum(id: Int) {
        if (uiState.isDeleting) return

        viewModelScope.launch {
            uiState = uiState.copy(
                isDeleting = true,
                pesan = "",
                pesanSukses = ""
            )

            try {
                val response = repository.hapusSesiPraktikum(id)

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = uiState.copy(
                            isDeleting = false,
                            dataSesiPraktikum = uiState.dataSesiPraktikum
                                .filter { it.id_sesi != id },
                            pesanSukses = hasil.message
                        )
                    } else {
                        uiState = uiState.copy(
                            isDeleting = false,
                            pesan = hasil?.message ?: "Gagal menghapus sesi."
                        )
                    }
                } else {
                    uiState = uiState.copy(
                        isDeleting = false,
                        pesan = "Gagal menghapus sesi: ${response.code()}"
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
