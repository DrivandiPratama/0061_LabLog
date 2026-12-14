package com.example.lablog.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.lablog.data.AuthRepository
import com.example.lablog.model.LoginRequest
import com.example.lablog.model.RegisterRequest
import kotlinx.coroutines.launch
import org.json.JSONObject
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.lablog.data.TokenManager
import kotlinx.coroutines.flow.first
data class AuthUiState(
    val isLoading: Boolean = false,
    val pesan: String = "",
    val loginBerhasil: Boolean = false,
    val registerBerhasil: Boolean = false,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val nama: String? = null,
    val sedangMemeriksaSesi: Boolean = false,
    val sudahLogin: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository()
    private val tokenManager = TokenManager(application)

    var uiState by mutableStateOf(AuthUiState())
        private set

    init {
        cekStatusLogin()
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            uiState = AuthUiState(isLoading = true)

            try {
                val response = repository.login(
                    LoginRequest(email, password)
                )

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {

                        tokenManager.saveTokens(
                            accessToken = hasil.data.accessToken,
                            refreshToken = hasil.data.refreshToken
                        )

                        uiState = AuthUiState(
                            pesan = hasil.message,
                            loginBerhasil = true,
                            accessToken = hasil.data.accessToken,
                            refreshToken = hasil.data.refreshToken,
                                nama = hasil.data.nama,
                            sudahLogin = true
                        )
                    } else {
                        uiState = AuthUiState(
                            pesan = hasil?.message ?: "Login gagal"
                        )
                    }
                } else {
                    val error = response.errorBody()?.string()
                    val pesan = try {
                        JSONObject(error ?: "{}").optString(
                            "message",
                            "Login gagal"
                        )
                    } catch (e: Exception) {
                        "Login gagal"
                    }

                    uiState = AuthUiState(pesan = pesan)
                }
            } catch (e: Exception) {
                uiState = AuthUiState(
                    pesan = e.message ?: "Terjadi kesalahan koneksi"
                )
            }
        }
    }

    fun register(
        nama: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            uiState = AuthUiState(isLoading = true)

            try {
                val response = repository.register(
                    RegisterRequest(
                        nama,
                        email,
                        password,
                        confirmPassword
                    )
                )

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil != null && hasil.status == "success") {
                        uiState = AuthUiState(
                            pesan = hasil.message,
                            registerBerhasil = true
                        )
                    } else {
                        uiState = AuthUiState(
                            pesan = hasil?.message ?: "Registrasi gagal"
                        )
                    }
                } else {
                    val error = response.errorBody()?.string()
                    val pesan = try {
                        JSONObject(error ?: "{}").optString(
                            "message",
                            "Registrasi gagal"
                        )
                    } catch (e: Exception) {
                        "Registrasi gagal"
                    }

                    uiState = AuthUiState(pesan = pesan)
                }
            } catch (e: Exception) {
                uiState = AuthUiState(
                    pesan = e.message ?: "Terjadi kesalahan koneksi"
                )
            }
        }
    }

    fun resetState() {
        uiState = AuthUiState()
    }

    fun cekStatusLogin() {
        viewModelScope.launch {
            uiState = uiState.copy(sedangMemeriksaSesi = true)

            try {
                val token = tokenManager.accessToken.first()

                uiState = uiState.copy(
                    sedangMemeriksaSesi = false,
                    sudahLogin = !token.isNullOrBlank()
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    sedangMemeriksaSesi = false,
                    sudahLogin = false
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clearTokens()
            uiState = AuthUiState()
        }
    }
}
