package com.example.lablog.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailMataPraktikumScreen(
    idMataPraktikum: Int,
    namaMataPraktikum: String,
    deskripsi: String,
    onKembali: () -> Unit,
    onSesiPraktikum: (Int, String) -> Unit,
    onLogPraktikum: (Int, String) -> Unit
){
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(namaMataPraktikum) },
                navigationIcon = {
                    TextButton(onClick = onKembali) {
                        Text("Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = namaMataPraktikum,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (deskripsi.isNotBlank()) {
                Text(
                    text = deskripsi,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Menu Mata Praktikum",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    onSesiPraktikum(idMataPraktikum, namaMataPraktikum)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sesi Praktikum")
            }

            Button(
                onClick = {
                    onLogPraktikum(idMataPraktikum, namaMataPraktikum)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Log Praktikum")
            }

            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Alat & Bahan")
            }

            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Dokumentasi")
            }
        }
    }
}
