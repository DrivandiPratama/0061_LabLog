package com.example.lablog.data

import com.example.lablog.model.LoginRequest
import com.example.lablog.model.RefreshRequest
import com.example.lablog.model.RegisterRequest
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AuthRepository(private val api: AuthApiService = RetrofitClient.authApi) {
    suspend fun login(request: LoginRequest) = api.login(request)
    suspend fun register(request: RegisterRequest) = api.register(request)
    suspend fun refreshToken(request: RefreshRequest) = api.refreshToken(request)
    suspend fun logout(request: RefreshRequest) = api.logout(request)
}

internal class PengelolaSesi(
    val token: TokenManager,
    val repo: AuthRepository
) {
    private val kunciRefresh = Mutex()

    // null berarti sesi telah berakhir. Gangguan sementara diteruskan ke pemanggil.
    suspend fun perbarui(id: String, revisi: Long): Sesi? = kunciRefresh.withLock {
        val sesi = token.aktif() ?: return@withLock null
        if (sesi.id != id) return@withLock null
        // Permintaan lain sudah berhasil memperbarui token saat kita menunggu.
        if (sesi.revisi != revisi) return@withLock sesi

        val respons = repo.refreshToken(RefreshRequest(sesi.refresh))
        if (respons.code() == 401) {
            token.keluarkan(jikaSama = sesi)
            return@withLock null
        }
        if (!respons.isSuccessful) throw IOException("Layanan sesi belum tersedia.")
        val akses = respons.body()?.accessToken
        if (akses.isNullOrBlank()) throw IOException("Respons sesi tidak lengkap.")
        token.gantiAkses(sesi, akses)
    }

    // Keluar lokal tetap berhasil jika jaringan putus. Jangan melaporkan
    // pencabutan di server sebagai sukses jika belum ada konfirmasi.
    suspend fun logout(): Boolean {
        val refresh = token.keluarkan() ?: return true
        return try {
            val respons = repo.logout(RefreshRequest(refresh))
            // Backend juga mengembalikan 404 bila token sudah tidak aktif.
            respons.isSuccessful || (respons.code() == 404 &&
                    respons.errorBody()?.string()?.contains("Refresh token tidak ditemukan") == true)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }
}
