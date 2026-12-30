package com.example.lablog.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lablog.data.RetrofitClient
import com.example.lablog.data.Sesi
import com.example.lablog.model.LoginRequest
import com.example.lablog.model.RegisterRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Response

data class AuthUiState(
    val isLoading: Boolean = false,
    val pesan: String = "",
    val loginBerhasil: Boolean = false,
    val registerBerhasil: Boolean = false,
    val nama: String? = null,
    val sedangMemeriksaSesi: Boolean = false,
    val perluCobaLagi: Boolean = false,
    val idSesi: String? = null
) {
    val sudahLogin: Boolean get() = idSesi != null
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val sesi = RetrofitClient.sesi(application)
    private val repository = sesi.repo
    private var pengamat: Job? = null

    var uiState by mutableStateOf(AuthUiState())
        private set

    init {
        cekStatusLogin()
    }

    private fun gagalPeriksa() {
        uiState = AuthUiState(
            perluCobaLagi = true,
            pesan = "Sesi belum bisa diperiksa. Periksa koneksi lalu coba lagi."
        )
    }

    private fun aktifkan(aktif: Sesi, baruLogin: Boolean = false) {
        uiState = AuthUiState(
            idSesi = aktif.id, nama = aktif.nama, loginBerhasil = baruLogin
        )
        // Jika refresh ditolak saat membuka halaman mana pun, tutup semua layar privat.
        pengamat?.cancel()
        pengamat = viewModelScope.launch {
            try {
                sesi.token.sesi.collect { data ->
                    if (data?.id != aktif.id) {
                        uiState = AuthUiState(pesan = "Sesi berakhir. Silakan login kembali.")
                    } else if (uiState.idSesi == aktif.id && data.nama != uiState.nama) {
                        uiState = uiState.copy(nama = data.nama)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                gagalPeriksa()
            }
        }
    }

    fun cekStatusLogin() {
        if (uiState.sedangMemeriksaSesi || uiState.isLoading) return
        pengamat?.cancel()
        uiState = AuthUiState(sedangMemeriksaSesi = true)
        viewModelScope.launch {
            try {
                val awal = sesi.token.aktif()
                if (awal == null) {
                    uiState = AuthUiState()
                    return@launch
                }
                val baru = sesi.perbarui(awal.id, awal.revisi)
                if (baru != null) aktifkan(baru)
                else uiState = AuthUiState(pesan = "Sesi berakhir. Silakan login kembali.")
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                gagalPeriksa()
            }
        }
    }

    fun login(email: String, password: String) {
        if (uiState.isLoading || uiState.sudahLogin || uiState.sedangMemeriksaSesi) return
        uiState = AuthUiState(isLoading = true)
        viewModelScope.launch {
            try {
                val response = repository.login(LoginRequest(email.trim(), password))
                val hasil = response.body()
                if (response.isSuccessful && hasil?.status == "success") {
                    val data = hasil.data
                    val aktif = sesi.token.simpanLogin(data.accessToken, data.refreshToken, data.nama)
                    aktifkan(aktif, baruLogin = true)
                } else {
                    uiState = AuthUiState(pesan = hasil?.message ?: response.pesanGagal("Login gagal"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = AuthUiState(pesan = "Login gagal. Periksa koneksi dan coba lagi.")
            }
        }
    }

    fun register(nama: String, email: String, password: String, confirmPassword: String) {
        if (uiState.isLoading || uiState.sudahLogin || uiState.sedangMemeriksaSesi) return
        uiState = AuthUiState(isLoading = true)
        viewModelScope.launch {
            try {
                val response = repository.register(
                    RegisterRequest(nama.trim(), email.trim(), password, confirmPassword)
                )
                val hasil = response.body()
                uiState = AuthUiState(
                    registerBerhasil = response.isSuccessful && hasil?.status == "success",
                    pesan = hasil?.message ?: response.pesanGagal("Registrasi gagal")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = AuthUiState(pesan = "Registrasi gagal. Periksa koneksi dan coba lagi.")
            }
        }
    }

    private fun Response<*>.pesanGagal(default: String): String = try {
        JSONObject(errorBody()?.string() ?: "{}").optString("message", default)
    } catch (_: Exception) {
        default
    }

    fun resetState() {
        if (!uiState.isLoading && !uiState.sudahLogin) uiState = AuthUiState()
    }

    fun perbaruiNama(namaBaru: String) {
        val id = uiState.idSesi ?: return
        val nama = namaBaru.trim()
        if (nama.isBlank()) return
        uiState = uiState.copy(nama = nama)
        viewModelScope.launch {
            try {
                sesi.token.simpanNama(id, nama)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Nama di server sudah diperbarui. Tampilkan nama tersebut selama sesi ini.
            }
        }
    }

    fun logout() {
        if (uiState.sedangMemeriksaSesi || uiState.isLoading) return
        pengamat?.cancel()
        uiState = AuthUiState(sedangMemeriksaSesi = true)
        viewModelScope.launch {
            try {
                val dikonfirmasi = sesi.logout()
                uiState = AuthUiState(
                    pesan = if (dikonfirmasi) "" else
                        "Sudah keluar di perangkat ini. Pencabutan sesi di server belum terkonfirmasi."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = AuthUiState(
                    perluCobaLagi = true,
                    pesan = "Sesi lokal gagal dihapus. Tekan Keluar untuk mencoba lagi."
                )
            }
        }
    }
}
