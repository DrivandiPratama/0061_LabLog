package com.example.lablog.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lablog.viewmodel.MataPraktikumViewModel
import androidx.compose.material3.ExperimentalMaterial3Api

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MataPraktikumScreen(
    onKembali: () -> Unit,
    mataPraktikumViewModel: MataPraktikumViewModel = viewModel()
) {
    val uiState = mataPraktikumViewModel.uiState

    LaunchedEffect(Unit) {
        mataPraktikumViewModel.ambilMataPraktikum()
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
}
