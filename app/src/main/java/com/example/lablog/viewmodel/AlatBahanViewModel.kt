package com.example.lablog.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lablog.data.AlatBahanRepository
import com.example.lablog.data.AlatBahanRequest
import com.example.lablog.model.AlatBahan
import kotlinx.coroutines.launch

data class AlatBahanUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val dataAlatBahan: List<AlatBahan> = emptyList(),
    val pesan: String = "",
    val pesanForm: String = "",
    val pesanSukses: String = ""
)

class AlatBahanViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = AlatBahanRepository(application)

    var uiState by mutableStateOf(AlatBahanUiState())
        private set

    // READ
    fun ambilAlatBahan(idSesi: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                pesan = ""
            )

            try {
                val response = repository.getAlatBahan(idSesi)
                val body = response.body()

                if (response.isSuccessful && body != null) {
                    uiState = uiState.copy(
                        dataAlatBahan = body.data
                    )
                } else {
                    uiState = uiState.copy(
                        pesan = "Gagal mengambil data alat dan bahan"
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
    fun tambahAlatBahan(
        idSesi: Int,
        nama: String,
        jenis: String,
        jumlah: String,
        keterangan: String
    ) {
        val jumlahInt = jumlah.toIntOrNull()

        if (nama.isBlank()) {
            uiState = uiState.copy(
                pesanForm = "Nama wajib diisi"
            )
            return
        }

        if (jenis !in listOf("Alat", "Bahan")) {
            uiState = uiState.copy(
                pesanForm = "Jenis wajib dipilih"
            )
            return
        }

        if (jumlahInt == null || jumlahInt < 1) {
            uiState = uiState.copy(
                pesanForm = "Jumlah minimal 1"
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
                val request = AlatBahanRequest(
                    id_sesi = idSesi,
                    nama = nama.trim(),
                    jenis = jenis,
                    jumlah = jumlahInt,
                    keterangan = keterangan.trim().ifBlank { null }
                )

                val response = repository.tambahAlatBahan(request)
                val body = response.body()

                if (response.isSuccessful && body != null) {
                    uiState = uiState.copy(
                        dataAlatBahan = uiState.dataAlatBahan + body.data,
                        pesanSukses = body.message
                    )
                } else {
                    uiState = uiState.copy(
                        pesanForm = "Gagal menambahkan alat dan bahan"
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
    fun editAlatBahan(
        id: Int,
        idSesi: Int,
        nama: String,
        jenis: String,
        jumlah: String,
        keterangan: String
    ) {
        val jumlahInt = jumlah.toIntOrNull()

        if (nama.isBlank()) {
            uiState = uiState.copy(
                pesanForm = "Nama wajib diisi"
            )
            return
        }

        if (jenis !in listOf("Alat", "Bahan")) {
            uiState = uiState.copy(
                pesanForm = "Jenis wajib dipilih"
            )
            return
        }

        if (jumlahInt == null || jumlahInt < 1) {
            uiState = uiState.copy(
                pesanForm = "Jumlah minimal 1"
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
                val request = AlatBahanRequest(
                    id_sesi = idSesi,
                    nama = nama.trim(),
                    jenis = jenis,
                    jumlah = jumlahInt,
                    keterangan = keterangan.trim().ifBlank { null }
                )

                val response = repository.editAlatBahan(id, request)
                val body = response.body()

                if (response.isSuccessful && body != null) {
                    uiState = uiState.copy(
                        dataAlatBahan = uiState.dataAlatBahan.map {
                            if (it.id_alat_bahan == id) body.data
                            else it
                        },
                        pesanSukses = body.message
                    )
                } else {
                    uiState = uiState.copy(
                        pesanForm = "Gagal memperbarui alat dan bahan"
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
    fun hapusAlatBahan(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isDeleting = true,
                pesan = "",
                pesanSukses = ""
            )

            try {
                val response = repository.hapusAlatBahan(id)
                val body = response.body()

                if (response.isSuccessful && body != null) {
                    uiState = uiState.copy(
                        dataAlatBahan = uiState.dataAlatBahan.filter {
                            it.id_alat_bahan != id
                        },
                        pesanSukses = body.message
                    )
                } else {
                    uiState = uiState.copy(
                        pesan = "Gagal menghapus alat dan bahan"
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
}