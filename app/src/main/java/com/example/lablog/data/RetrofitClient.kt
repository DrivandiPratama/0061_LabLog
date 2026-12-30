package com.example.lablog.data

import android.content.Context
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Tag OkHttp ini hanya berlaku di perangkat dan tidak dikirim ke server.
private class Penanda(val id: String, val revisi: Long, val diulang: Boolean)

private fun Request.denganToken(sesi: Sesi, diulang: Boolean): Request =
    newBuilder()
        .header("Authorization", "Bearer ${sesi.akses}")
        .tag(Penanda::class.java, Penanda(sesi.id, sesi.revisi, diulang))
        .build()

// Callback sinkron OkHttp berjalan di thread jaringan untuk API suspend Retrofit.
private fun <T> tunggu(blok: suspend () -> T): T = try {
    runBlocking { blok() }
} catch (e: IOException) {
    throw e
} catch (e: Exception) {
    throw IOException("Gagal memproses sesi.", e)
}

internal fun klienDenganToken(sesi: PengelolaSesi): OkHttpClient =
    OkHttpClient.Builder()
        .followRedirects(false)
        .addInterceptor { chain ->
            val aktif = tunggu { sesi.token.aktif() } ?: throw IOException("Sesi berakhir.")
            chain.proceed(chain.request().denganToken(aktif, diulang = false))
        }
        .authenticator { _, respons ->
            val awal = respons.request
            val tag = awal.tag(Penanda::class.java) ?: return@authenticator null
            if (tag.diulang || awal.body?.isOneShot() == true) return@authenticator null
            val baru = tunggu { sesi.perbarui(tag.id, tag.revisi) }
                ?: return@authenticator null
            awal.denganToken(baru, diulang = true)
        }
        .build()

object RetrofitClient {
    private const val BASE_URL = "http://192.168.101.13:3000/"

    private fun retrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // Login, register, refresh dan logout memakai dispatcher terpisah.
    // Respons 401 pada endpoint ini tidak akan memicu refresh berulang.
    val authApi: AuthApiService by lazy {
        val publik = OkHttpClient.Builder()
            .followRedirects(false)
            .callTimeout(15, TimeUnit.SECONDS)
            .build()
        retrofit(publik).create(AuthApiService::class.java)
    }

    private var pengelola: PengelolaSesi? = null
    private var terlindungi: Retrofit? = null

    @Synchronized
    internal fun sesi(context: Context): PengelolaSesi =
        pengelola ?: PengelolaSesi(TokenManager(context), AuthRepository()).also { pengelola = it }

    @Synchronized
    private fun privat(context: Context): Retrofit =
        terlindungi ?: retrofit(klienDenganToken(sesi(context))).also { terlindungi = it }

    fun createMataPraktikumApi(context: Context) =
        privat(context).create(MataPraktikumApiService::class.java)

    fun createSesiPraktikumApi(context: Context) =
        privat(context).create(SesiPraktikumApiService::class.java)

    fun createLogPraktikumApi(context: Context) =
        privat(context).create(LogPraktikumApiService::class.java)

    fun createAlatBahanApi(context: Context) =
        privat(context).create(AlatBahanApiService::class.java)

    fun createDokumentasiApi(context: Context) =
        privat(context).create(DokumentasiApiService::class.java)

    fun createProfilApi(context: Context) =
        privat(context).create(AuthApiService::class.java)
}
