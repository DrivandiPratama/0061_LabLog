
package com.example.lablog.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lablog.model.LogPraktikum
import com.example.lablog.viewmodel.LogPraktikumViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogPraktikumScreen(
    idSesi: Int,
    judulSesi: String,
    onKembali: () -> Unit,
    onPilihDokumentasi: (LogPraktikum) -> Unit,
    logViewModel: LogPraktikumViewModel = viewModel()
) {
    val state = logViewModel.uiState

    var tampilForm by remember { mutableStateOf(false) }
    var logDipilih by remember { mutableStateOf<LogPraktikum?>(null) }
    var tampilKonfirmasiHapus by remember {
        mutableStateOf<LogPraktikum?>(null)
    }

    var judul by remember { mutableStateOf("") }
    var tujuan by remember { mutableStateOf("") }
    var langkahKerja by remember { mutableStateOf("") }
    var hasilPengamatan by remember { mutableStateOf("") }
    var kesimpulan by remember { mutableStateOf("") }

    LaunchedEffect(idSesi) {
        logViewModel.ambilLogPraktikum(idSesi)
    }

    // Menutup form setelah penyimpanan berhasil
    LaunchedEffect(state.pesanSukses) {
        if (state.pesanSukses.isNotBlank()) {
            tampilForm = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log Praktikum") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    logDipilih = null
                    judul = ""
                    tujuan = ""
                    langkahKerja = ""
                    hasilPengamatan = ""
                    kesimpulan = ""
                    tampilForm = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah log")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                judulSesi,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(12.dp))

            if (state.isLoading) {
                CircularProgressIndicator()
            } else if (state.pesan.isNotBlank()) {
                Text(state.pesan)

                TextButton(
                    onClick = {
                        logViewModel.ambilLogPraktikum(idSesi)
                    }
                ) {
                    Text("Coba Lagi")
                }
            } else if (state.dataLogPraktikum.isEmpty()) {
                Text("Belum ada catatan praktikum.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.dataLogPraktikum) { log ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    log.judul_kegiatan,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                if (!log.tujuan.isNullOrBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text("Tujuan: ${log.tujuan}")
                                }

                                if (!log.langkah_kerja.isNullOrBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text("Langkah Kerja: ${log.langkah_kerja}")
                                }

                                if (!log.hasil_pengamatan.isNullOrBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text("Hasil Pengamatan: ${log.hasil_pengamatan}")
                                }

                                if (!log.kesimpulan.isNullOrBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text("Kesimpulan: ${log.kesimpulan}")
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedButton(
                                    onClick = {
                                        onPilihDokumentasi(log)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Dokumentasi Praktikum")
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(
                                        onClick = {
                                            logDipilih = log
                                            judul = log.judul_kegiatan
                                            tujuan = log.tujuan.orEmpty()
                                            langkahKerja = log.langkah_kerja.orEmpty()
                                            hasilPengamatan = log.hasil_pengamatan.orEmpty()
                                            kesimpulan = log.kesimpulan.orEmpty()
                                            tampilForm = true
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit"
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            tampilKonfirmasiHapus = log
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Form tambah dan edit log
    if (tampilForm) {
        AlertDialog(
            onDismissRequest = {
                tampilForm = false
            },
            title = {
                Text(
                    if (logDipilih == null) {
                        "Tambah Log Praktikum"
                    } else {
                        "Edit Log Praktikum"
                    }
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 450.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = judul,
                        onValueChange = { judul = it },
                        label = { Text("Judul Kegiatan") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = tujuan,
                        onValueChange = { tujuan = it },
                        label = { Text("Tujuan") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    OutlinedTextField(
                        value = langkahKerja,
                        onValueChange = { langkahKerja = it },
                        label = { Text("Langkah Kerja") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    OutlinedTextField(
                        value = hasilPengamatan,
                        onValueChange = { hasilPengamatan = it },
                        label = { Text("Hasil Pengamatan") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    OutlinedTextField(
                        value = kesimpulan,
                        onValueChange = { kesimpulan = it },
                        label = { Text("Kesimpulan") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    if (state.pesanForm.isNotBlank()) {
                        Text(
                            state.pesanForm,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {
                        if (logDipilih == null) {
                            logViewModel.tambahLogPraktikum(
                                idSesi,
                                judul,
                                tujuan,
                                langkahKerja,
                                hasilPengamatan,
                                kesimpulan
                            )
                        } else {
                            logViewModel.editLogPraktikum(
                                logDipilih!!.id_log,
                                idSesi,
                                judul,
                                tujuan,
                                langkahKerja,
                                hasilPengamatan,
                                kesimpulan
                            )
                        }
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { tampilForm = false }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // Konfirmasi hapus
    tampilKonfirmasiHapus?.let { log ->
        AlertDialog(
            onDismissRequest = {
                tampilKonfirmasiHapus = null
            },
            title = {
                Text("Hapus Log Praktikum")
            },
            text = {
                Text("Yakin ingin menghapus ${log.judul_kegiatan}?")
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isDeleting,
                    onClick = {
                        logViewModel.hapusLogPraktikum(log.id_log)
                        tampilKonfirmasiHapus = null
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { tampilKonfirmasiHapus = null }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}