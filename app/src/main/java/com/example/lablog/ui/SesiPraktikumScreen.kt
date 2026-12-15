
package com.example.lablog.ui

import androidx.compose.foundation.layout.*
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
import com.example.lablog.model.SesiPraktikum
import com.example.lablog.viewmodel.SesiPraktikumViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SesiPraktikumScreen(
    idMataPraktikum: Int,
    namaMataPraktikum: String,
    onKembali: () -> Unit,
    sesiViewModel: SesiPraktikumViewModel = viewModel()
) {
    val state = sesiViewModel.uiState

    var tampilForm by remember { mutableStateOf(false) }
    var sesiDipilih by remember { mutableStateOf<SesiPraktikum?>(null) }
    var tampilKonfirmasiHapus by remember { mutableStateOf<SesiPraktikum?>(null) }

    var judul by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf("") }
    var pertemuan by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }

    LaunchedEffect(idMataPraktikum) {
        sesiViewModel.ambilSesiPraktikum(idMataPraktikum)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sesi Praktikum") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                sesiDipilih = null
                judul = ""
                tanggal = ""
                pertemuan = ""
                deskripsi = ""
                tampilForm = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah sesi")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(namaMataPraktikum, style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(12.dp))

            if (state.isLoading) {
                CircularProgressIndicator()
            } else if (state.pesan.isNotBlank()) {
                Text(state.pesan)
                TextButton(onClick = {
                    sesiViewModel.ambilSesiPraktikum(idMataPraktikum)
                }) {
                    Text("Coba Lagi")
                }
            } else if (state.dataSesiPraktikum.isEmpty()) {
                Text("Belum ada sesi praktikum.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.dataSesiPraktikum) { sesi ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Pertemuan ${sesi.pertemuan}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    sesi.judul_sesi,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("Tanggal: ${sesi.tanggal}")

                                if (!sesi.deskripsi.isNullOrBlank()) {
                                    Text(sesi.deskripsi)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(onClick = {
                                        sesiDipilih = sesi
                                        judul = sesi.judul_sesi
                                        tanggal = sesi.tanggal
                                        pertemuan = sesi.pertemuan.toString()
                                        deskripsi = sesi.deskripsi.orEmpty()
                                        tampilForm = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                                    }

                                    IconButton(onClick = {
                                        tampilKonfirmasiHapus = sesi
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (tampilForm) {
        AlertDialog(
            onDismissRequest = { tampilForm = false },
            title = {
                Text(if (sesiDipilih == null) "Tambah Sesi" else "Edit Sesi")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = judul,
                        onValueChange = { judul = it },
                        label = { Text("Judul Sesi") }
                    )
                    OutlinedTextField(
                        value = tanggal,
                        onValueChange = { tanggal = it },
                        label = { Text("Tanggal (YYYY-MM-DD)") }
                    )
                    OutlinedTextField(
                        value = pertemuan,
                        onValueChange = { pertemuan = it.filter(Char::isDigit) },
                        label = { Text("Nomor Pertemuan") }
                    )
                    OutlinedTextField(
                        value = deskripsi,
                        onValueChange = { deskripsi = it },
                        label = { Text("Deskripsi") }
                    )

                    if (state.pesanForm.isNotBlank()) {
                        Text(state.pesanForm, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {
                        val nomor = pertemuan.toIntOrNull()

                        if (nomor == null || nomor < 1 ||
                            judul.isBlank() || tanggal.isBlank()
                        ) {
                            return@TextButton
                        }

                        if (sesiDipilih == null) {
                            sesiViewModel.tambahSesiPraktikum(
                                idMataPraktikum,
                                judul,
                                tanggal,
                                nomor,
                                deskripsi
                            )
                        } else {
                            sesiViewModel.editSesiPraktikum(
                                sesiDipilih!!.id_sesi,
                                idMataPraktikum,
                                judul,
                                tanggal,
                                nomor,
                                deskripsi
                            )
                        }

                        tampilForm = false
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilForm = false }) {
                    Text("Batal")
                }
            }
        )
    }

    tampilKonfirmasiHapus?.let { sesi ->
        AlertDialog(
            onDismissRequest = { tampilKonfirmasiHapus = null },
            title = { Text("Hapus Sesi") },
            text = {
                Text("Yakin ingin menghapus ${sesi.judul_sesi}?")
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isDeleting,
                    onClick = {
                        sesiViewModel.hapusSesiPraktikum(sesi.id_sesi)
                        tampilKonfirmasiHapus = null
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilKonfirmasiHapus = null }) {
                    Text("Batal")
                }
            }
        )
    }
}
