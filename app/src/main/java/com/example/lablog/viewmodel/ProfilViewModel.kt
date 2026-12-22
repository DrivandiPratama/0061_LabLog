package com.example.lablog.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lablog.data.ProfilRepository
import com.example.lablog.model.RegisterData
import com.example.lablog.model.UpdateProfileRequest
import kotlinx.coroutines.launch

data class ProfilUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val dataProfil: RegisterData? = null,
    val pesan: String = "",
    val pesanForm: String = "",
    val pesanSukses: String = ""
)

class ProfilViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = ProfilRepository(application)

    var uiState by mutableStateOf(ProfilUiState())
        private set

    // GET PROFILE
    fun ambilProfil() {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                pesan = ""
            )

            try {
                val response = repository.getProfile()
                val body = response.body()

                if (response.isSuccessful && body != null) {
                    uiState = uiState.copy(
                        dataProfil = body.data
                    )
                } else {
                    uiState = uiState.copy(
                        pesan = if (response.code() == 401)
                            "Sesi telah berakhir. Silakan login kembali"
                        else
                            "Gagal mengambil profil"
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

    // UPDATE PROFILE
    fun editProfil(nama: String) {

        uiState = uiState.copy(
            pesanForm = "",
            pesanSukses = ""
        )

        if (nama.isBlank()) {
            uiState = uiState.copy(
                pesanForm = "Nama wajib diisi"
            )
            return
        }

        if (nama.trim().length > 100) {
            uiState = uiState.copy(
                pesanForm = "Nama maksimal 100 karakter"
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isSaving = true
            )

            try {
                val request = UpdateProfileRequest(
                    nama = nama.trim()
                )

                val response = repository.updateProfile(request)
                val body = response.body()

                if (response.isSuccessful && body != null) {
                    uiState = uiState.copy(
                        dataProfil = body.data,
                        pesanSukses = body.message
                    )
                } else {
                    uiState = uiState.copy(
                        pesanForm = if (response.code() == 401)
                            "Sesi telah berakhir. Silakan login kembali"
                        else
                            "Gagal memperbarui profil"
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
}