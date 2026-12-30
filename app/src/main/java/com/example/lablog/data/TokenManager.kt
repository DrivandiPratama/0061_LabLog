package com.example.lablog.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "lablog_preferences")

// ID lokal membedakan dua login, termasuk login ulang dengan akun yang sama.
internal class Sesi(
    val id: String,
    val revisi: Long,
    val akses: String,
    val refresh: String,
    val nama: String?
)

class TokenManager internal constructor(private val store: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.dataStore)

    private companion object {
        val ACCESS = stringPreferencesKey("access_token")
        val REFRESH = stringPreferencesKey("refresh_token")
        val NAMA = stringPreferencesKey("nama_pengguna")
        val ID = stringPreferencesKey("id_sesi_lokal")
        val REVISI = longPreferencesKey("revisi_token")
    }

    // DataStore versi sebelumnya belum memiliki ID dan revisi.
    private fun baca(p: Preferences): Sesi? {
        val refresh = p[REFRESH]?.takeIf { it.isNotBlank() } ?: return null
        return Sesi(p[ID] ?: "awal", p[REVISI] ?: 0L, p[ACCESS].orEmpty(), refresh, p[NAMA])
    }

    internal val sesi: Flow<Sesi?> = store.data.map(::baca)
    internal suspend fun aktif(): Sesi? = sesi.first()

    internal suspend fun simpanLogin(akses: String, refresh: String, nama: String): Sesi {
        require(akses.isNotBlank() && refresh.isNotBlank())
        val hasil = store.edit { p ->
            p[ID] = UUID.randomUUID().toString()
            p[REVISI] = 0L
            p[ACCESS] = akses
            p[REFRESH] = refresh
            p[NAMA] = nama
        }
        return checkNotNull(baca(hasil))
    }

    internal suspend fun simpanNama(id: String, nama: String) {
        store.edit { p -> if (baca(p)?.id == id) p[NAMA] = nama }
    }

    // Respons yang terlambat tidak boleh menghidupkan sesi yang sudah logout.
    internal suspend fun gantiAkses(awal: Sesi, baru: String): Sesi? {
        require(baru.isNotBlank())
        val hasil = store.edit { p ->
            val sekarang = baca(p)
            if (sekarang?.id == awal.id && sekarang.revisi == awal.revisi) {
                p[ACCESS] = baru
                p[REVISI] = awal.revisi + 1
            }
        }
        return baca(hasil)?.takeIf { it.id == awal.id }
    }

    // Baca token untuk logout dan bersihkan data lokal dalam satu transaksi.
    internal suspend fun keluarkan(jikaSama: Sesi? = null): String? {
        var token: String? = null
        store.edit { p ->
            val sekarang = baca(p)
            if (jikaSama == null ||
                (sekarang?.id == jikaSama.id && sekarang.revisi == jikaSama.revisi)
            ) {
                token = sekarang?.refresh
                p.remove(ACCESS)
                p.remove(REFRESH)
                p.remove(NAMA)
                p.remove(ID)
                p.remove(REVISI)
            }
        }
        return token
    }
}
