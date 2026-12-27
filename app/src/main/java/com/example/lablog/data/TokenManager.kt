package com.example.lablog.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(
    name = "lablog_preferences"
)

class TokenManager(private val context: Context) {

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val NAMA_PENGGUNA = stringPreferencesKey("nama_pengguna")
    }

    val accessToken: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[ACCESS_TOKEN]
    }

    val refreshToken: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[REFRESH_TOKEN]
    }

    // MEMBACA NAMA PENGGUNA
    val namaPengguna: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[NAMA_PENGGUNA]
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = accessToken
            preferences[REFRESH_TOKEN] = refreshToken
        }
    }

    // MENYIMPAN NAMA PENGGUNA
    suspend fun saveNama(nama: String) {
        context.dataStore.edit { preferences ->
            preferences[NAMA_PENGGUNA] = nama
        }
    }

    // MENGHAPUS DATA SESI PENGGUNA
    suspend fun clearTokens() {
        context.dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN)
            preferences.remove(REFRESH_TOKEN)
            preferences.remove(NAMA_PENGGUNA)
        }
    }
}