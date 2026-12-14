package com.example.lablog.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lablog.data.RetrofitClient
import kotlinx.coroutines.launch

class ApiTestViewModel : ViewModel() {

    var hasilTes by mutableStateOf("Belum terhubung")
        private set

    fun tesKoneksi() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.authApi.checkHealth()

                hasilTes = if (response.isSuccessful) {
                    response.body()?.message ?: "Respons kosong"
                } else {
                    "Gagal: ${response.code()}"
                }
            } catch (e: Exception) {
                hasilTes = "Error: ${e.message}"
            }
        }
    }
}