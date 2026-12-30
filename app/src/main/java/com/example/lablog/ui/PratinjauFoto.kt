package com.example.lablog.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.lablog.data.FotoLokal
import com.example.lablog.model.Dokumentasi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun PratinjauFoto(
    data: Dokumentasi?,
    pilihan: Uri? = null,
    judul: String = data?.judul.orEmpty(),
    besar: Boolean = false
) {
    val context = LocalContext.current.applicationContext
    // Ganti state ketika pengguna memilih foto yang berbeda agar gambar lama tidak tertinggal.
    key(pilihan, data?.lokasi_file, besar) {
        var gambar by remember { mutableStateOf<Bitmap?>(null) }
        var memuat by remember { mutableStateOf(true) }
        var perbesar by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            try {
                gambar = withContext(Dispatchers.IO) {
                    FotoLokal(context).baca(pilihan, data, if (besar) 2048 else 960)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                gambar = null
            } finally {
                memuat = false
            }
        }

        val foto = gambar
        when {
            memuat -> Box(
                modifier = Modifier.fillMaxWidth().height(96.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            foto == null -> Text(
                text = when {
                    pilihan != null -> "Foto tidak terbaca. Pilih foto lain."
                    data?.lokasi_file?.startsWith("foto/") == true ->
                        "Foto tidak tersedia di perangkat ini. Pilih ulang lewat Edit."
                    else -> "Dokumentasi lama. Tambahkan foto lewat Edit."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )

            else -> Image(
                bitmap = foto.asImageBitmap(),
                contentDescription = judul.ifBlank { "Pratinjau foto dokumentasi" },
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth()
                    .heightIn(max = if (besar) 500.dp else 208.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (besar) Modifier else Modifier.clickable(
                            onClickLabel = "Perbesar foto"
                        ) { perbesar = true }
                    )
            )
        }

        if (perbesar && !besar) {
            Dialog(onDismissRequest = { perbesar = false }) {
                Surface(shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Box(Modifier.weight(1f, fill = false)) {
                            PratinjauFoto(data, pilihan, judul, besar = true)
                        }
                        TextButton(
                            onClick = { perbesar = false },
                            modifier = Modifier.align(Alignment.End)
                        ) { Text("Tutup") }
                    }
                }
            }
        }
    }
}
