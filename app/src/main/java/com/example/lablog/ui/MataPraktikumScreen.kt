package com.example.lablog.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lablog.model.MataPraktikum
import com.example.lablog.viewmodel.MataPraktikumViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MataPraktikumScreen(
    onKembali: () -> Unit,
    onPilihMataPraktikum: (MataPraktikum) -> Unit,
    mataPraktikumViewModel: MataPraktikumViewModel = viewModel()
) {
    val uiState = mataPraktikumViewModel.uiState

    var tampilForm by remember { mutableStateOf(false) }
    var nama by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var mataDipilih by remember { mutableStateOf<MataPraktikum?>(null) }
    var tampilKonfirmasiHapus by remember { mutableStateOf(false) }

    // Mengambil data saat halaman dibuka
    LaunchedEffect(Unit) {
        mataPraktikumViewModel.ambilMataPraktikum()
    }

    // Menutup form setelah tambah atau edit berhasil
    LaunchedEffect(uiState.pesanSukses) {
        if (uiState.pesanSukses.isNotBlank()) {
            tampilForm = false
            tampilKonfirmasiHapus = false
            mataDipilih = null
            nama = ""
            deskripsi = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Mata Praktikum")
                },
                navigationIcon = {
                    TextButton(onClick = onKembali) {
                        Text("Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    mataDipilih = null
                    nama = ""
                    deskripsi = ""
                    tampilForm = true
                }
            ) {
                Text("+")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.pesan.isNotBlank() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(uiState.pesan)

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                mataPraktikumViewModel.ambilMataPraktikum()
                            }
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }

                uiState.dataMataPraktikum.isEmpty() -> {
                    Text(
                        text = "Belum ada mata praktikum.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = uiState.dataMataPraktikum,
                            key = { it.id_mata_praktikum }
                        ) { mata ->

                            Card(
                                onClick = {
                                    onPilihMataPraktikum(mata)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = mata.nama_mata_praktikum,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(
                                            onClick = {
                                                mataDipilih = mata
                                                nama = mata.nama_mata_praktikum
                                                deskripsi = mata.deskripsi ?: ""
                                                tampilForm = true
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                mataDipilih = mata
                                                tampilKonfirmasiHapus = true
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Hapus",
                                                tint = MaterialTheme.colorScheme.error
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
    }

    // Form tambah dan edit mata praktikum
    if (tampilForm) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isSaving) {
                    tampilForm = false
                    mataDipilih = null
                }
            },
            title = {
                Text(
                    if (mataDipilih == null) {
                        "Tambah Mata Praktikum"
                    } else {
                        "Edit Mata Praktikum"
                    }
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Mata Praktikum") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (uiState.pesanForm.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = uiState.pesanForm,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val dataDipilih = mataDipilih

                        if (dataDipilih == null) {
                            mataPraktikumViewModel.tambahMataPraktikum(
                                nama = nama,
                                deskripsi = ""
                            )
                        } else {
                            mataPraktikumViewModel.editMataPraktikum(
                                id = dataDipilih.id_mata_praktikum,
                                nama = nama,
                                deskripsi = dataDipilih.deskripsi ?: ""
                            )
                        }
                    },
                    enabled = nama.isNotBlank() && !uiState.isSaving
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            if (mataDipilih == null) "Simpan" else "Simpan Perubahan"
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        tampilForm = false
                        mataDipilih = null
                    },
                    enabled = !uiState.isSaving
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog konfirmasi hapus mata praktikum
    if (tampilKonfirmasiHapus && mataDipilih != null) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isDeleting) {
                    tampilKonfirmasiHapus = false
                    mataDipilih = null
                }
            },
            title = {
                Text("Hapus Mata Praktikum")
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus ${mataDipilih?.nama_mata_praktikum}?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mataDipilih?.let {
                            mataPraktikumViewModel.hapusMataPraktikum(
                                it.id_mata_praktikum
                            )
                        }
                    },
                    enabled = !uiState.isDeleting
                ) {
                    if (uiState.isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Hapus")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        tampilKonfirmasiHapus = false
                        mataDipilih = null
                    },
                    enabled = !uiState.isDeleting
                ) {
                    Text("Batal")
                }
            }
        )
    }
}
