package com.example.lablog.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lablog.data.DokumentasiRepository
import com.example.lablog.data.DokumentasiRequest
import com.example.lablog.data.FotoLokal
import com.example.lablog.model.Dokumentasi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DokumentasiUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val dataDokumentasi: List<Dokumentasi> = emptyList(),
    val pesan: String = "",
    val pesanForm: String = "",
    val pesanSukses: String = ""
)

class DokumentasiViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DokumentasiRepository(application)
    private val foto = FotoLokal(application)
    private var pemuatan: Job? = null
    private var logAktif: Int? = null

    var uiState by mutableStateOf(DokumentasiUiState())
        private set

    fun pesanForm(pesan: String = "") {
        uiState = uiState.copy(pesanForm = pesan)
    }

    fun selesaiMenampilkanPesan() {
        uiState = uiState.copy(pesanSukses = "")
    }

    fun ambilDokumentasi(idLog: Int) = cariDokumentasi(idLog, "")

    fun muatJikaPerlu(idLog: Int, kata: String) {
        if (logAktif != idLog) cariDokumentasi(idLog, kata)
    }

    fun cariDokumentasi(idLog: Int, judul: String) {
        if (uiState.isSaving || uiState.isDeleting) return
        pemuatan?.cancel()
        if (logAktif != idLog) uiState = DokumentasiUiState()
        logAktif = idLog
        pemuatan = viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, pesan = "")
            try {
                val response = if (judul.isBlank()) {
                    repository.getDokumentasi(idLog)
                } else {
                    repository.searchDokumentasi(judul.trim())
                }
                val body = response.body()
                uiState = if (response.isSuccessful && body?.status == "success") {
                    uiState.copy(
                        isLoading = false,
                        dataDokumentasi = body.data.filter { it.id_log == idLog }
                    )
                } else {
                    uiState.copy(isLoading = false, pesan = "Gagal memuat dokumentasi.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(isLoading = false, pesan = "Periksa koneksi lalu coba lagi.")
            }
        }
    }

    // Tambah dan edit memakai kontrak API yang sama. Foto baru bersifat opsional saat edit.
    fun simpanDokumentasi(idLog: Int, judul: String, pilihan: Uri?, lama: Dokumentasi?) {
        if (uiState.isSaving || uiState.isDeleting) return
        val judulBersih = judul.trim()
        when {
            idLog <= 0 || (lama != null && lama.id_log != idLog) ->
                return pesanForm("Log tidak valid. Buka ulang halaman ini.")
            judulBersih.isEmpty() -> return pesanForm("Judul dokumentasi wajib diisi.")
            judulBersih.length > 150 -> return pesanForm("Judul maksimal 150 karakter.")
            lama == null && pilihan == null -> return pesanForm("Pilih foto dari galeri terlebih dahulu.")
        }

        pemuatan?.cancel()
        uiState = uiState.copy(
            isSaving = true, isLoading = false, pesanForm = "", pesan = "", pesanSukses = ""
        )
        viewModelScope.launch {
            try {
                val baru = try {
                    pilihan?.let { withContext(Dispatchers.IO) { foto.simpan(idLog, it) } }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    pesanForm("Foto gagal disalin. Pilih ulang foto atau cek ruang penyimpanan.")
                    return@launch
                }

                val request = DokumentasiRequest(
                    id_log = idLog,
                    judul = judulBersih,
                    nama_file = baru?.nama ?: requireNotNull(lama).nama_file,
                    lokasi_file = baru?.lokasi ?: requireNotNull(lama).lokasi_file
                )
                val response = if (lama == null) {
                    repository.tambahDokumentasi(request)
                } else {
                    repository.editDokumentasi(lama.id_dokumentasi, request)
                }
                val body = response.body()
                if (!response.isSuccessful || body?.status != "success") {
                    // Bila hasil permintaan tidak pasti, pertahankan salinan agar referensi
                    // yang mungkin sudah tersimpan di server tetap bisa dibuka.
                    if (baru != null && response.code() in 400..499) {
                        withContext(Dispatchers.IO) { foto.hapus(idLog, baru.nama, baru.lokasi) }
                    }
                    pesanForm("Gagal menyimpan dokumentasi (HTTP ${response.code()}).")
                    return@launch
                }

                val hasil = body.data
                if (hasil.id_log != idLog || hasil.lokasi_file != request.lokasi_file ||
                    (lama != null && hasil.id_dokumentasi != lama.id_dokumentasi)
                ) {
                    pesanForm("Respons server berbeda. Muat ulang daftar dokumentasi.")
                    return@launch
                }
                val daftar = if (lama == null) {
                    uiState.dataDokumentasi + hasil
                } else {
                    uiState.dataDokumentasi.map {
                        if (it.id_dokumentasi == lama.id_dokumentasi) hasil else it
                    }
                }
                // Bersihkan salinan sebelumnya hanya setelah server mengonfirmasi penggantian.
                val bersih = lama == null || baru == null || hapusSalinan(lama)
                uiState = uiState.copy(
                    dataDokumentasi = daftar,
                    pesanSukses = if (bersih) "Dokumentasi tersimpan." else
                        "Data tersimpan, tetapi salinan lama belum terhapus."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                pesanForm("Belum ada konfirmasi server. Cek daftar sebelum mencoba lagi.")
            } finally {
                uiState = uiState.copy(isSaving = false)
            }
        }
    }

    private suspend fun hapusSalinan(data: Dokumentasi): Boolean = withContext(Dispatchers.IO) {
        foto.hapus(data.id_log, data.nama_file, data.lokasi_file)
    }

    fun hapusDokumentasi(data: Dokumentasi) {
        if (uiState.isSaving || uiState.isDeleting || data.id_log != logAktif) return
        pemuatan?.cancel()
        uiState = uiState.copy(isDeleting = true, isLoading = false, pesan = "", pesanSukses = "")
        viewModelScope.launch {
            try {
                val response = repository.hapusDokumentasi(data.id_dokumentasi)
                if (response.isSuccessful && response.body()?.status == "success") {
                    val bersih = hapusSalinan(data)
                    uiState = uiState.copy(
                        dataDokumentasi = uiState.dataDokumentasi.filter {
                            it.id_dokumentasi != data.id_dokumentasi
                        },
                        pesanSukses = if (bersih) "Dokumentasi dihapus." else
                            "Data terhapus, tetapi salinan lokal belum terhapus."
                    )
                } else {
                    uiState = uiState.copy(pesan = "Dokumentasi gagal dihapus.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                uiState = uiState.copy(pesan = "Koneksi terputus. Periksa daftar dokumentasi.")
            } finally {
                uiState = uiState.copy(isDeleting = false)
            }
        }
    }
}
