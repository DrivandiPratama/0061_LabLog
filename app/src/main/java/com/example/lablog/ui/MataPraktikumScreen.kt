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
import com.example.lablog.viewmodel.MataPraktikumViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MataPraktikumScreen(
    onKembali: () -> Unit,
    mataPraktikumViewModel: MataPraktikumViewModel = viewModel()
) {
    val uiState = mataPraktikumViewModel.uiState

    var tampilForm by remember { mutableStateOf(false) }
    var nama by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }

    // Mengambil data mata praktikum saat halaman dibuka
    LaunchedEffect(Unit) {
        mataPraktikumViewModel.ambilMataPraktikum()
    }

    // Menutup form dan mengosongkan input setelah berhasil menyimpan
    LaunchedEffect(uiState.pesanSukses) {
        if (uiState.pesanSukses.isNotBlank()) {
            tampilForm = false
            nama = ""
            deskripsi = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mata Praktikum") },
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
                        items(uiState.dataMataPraktikum) { mata ->
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = mata.nama_mata_praktikum,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = mata.deskripsi
                                            ?: "Tidak ada deskripsi",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Form tambah mata praktikum
    if (tampilForm) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isSaving) {
                    tampilForm = false
                }
            },
            title = {
                Text("Tambah Mata Praktikum")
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

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = deskripsi,
                        onValueChange = { deskripsi = it },
                        label = { Text("Deskripsi") },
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
                        mataPraktikumViewModel.tambahMataPraktikum(
                            nama = nama,
                            deskripsi = deskripsi
                        )
                    },
                    enabled = nama.isNotBlank() && !uiState.isSaving
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Simpan")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        tampilForm = false
                    },
                    enabled = !uiState.isSaving
                ) {
                    Text("Batal")
                }
            }
        )
    }
}
